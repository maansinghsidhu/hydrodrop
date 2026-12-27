package com.northfield.hydrodrop.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.hydrodrop.domain.FixtureImportParser
import com.northfield.hydrodrop.domain.FixtureType
import com.northfield.hydrodrop.domain.HydraulicJobInput
import com.northfield.hydrodrop.domain.HydraulicSolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
data class AiTakeoffPayload(
    val fixtures: Map<String, Int> = emptyMap(),
    val developedLengthFt: Double? = null,
    val fittingAllowancePct: Double? = null,
    val auditSummary: String = "",
)

data class AiExtractionResult(
    val extractedCounts: Map<FixtureType, Int>,
    val suggestedLengthFt: Double?,
    val suggestedFittingPct: Double?,
    val auditSummary: String,
    val usedLiveGemini: Boolean,
)

class HydraulicAiExtractor(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun analyzeTakeoff(
        notes: String,
        imageUri: Uri?,
        currentJob: HydraulicJobInput,
    ): AiExtractionResult = withContext(Dispatchers.IO) {
        val bitmap = imageUri?.let { decodeSampledBitmap(it) }
        val firebaseReady = FirebaseApp.getApps(context).isNotEmpty()
        if (firebaseReady && (notes.isNotBlank() || bitmap != null)) {
            val live = runCatching { callGeminiFlash(notes, bitmap, currentJob) }.getOrNull()
            if (live != null) {
                return@withContext live
            }
        }
        offlineDeterministicAudit(notes, bitmap != null, currentJob)
    }

    private suspend fun callGeminiFlash(
        notes: String,
        bitmap: Bitmap?,
        currentJob: HydraulicJobInput,
    ): AiExtractionResult {
        val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-2.5-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                temperature = 0.2f
            },
        )
        val promptText = buildString {
            appendLine("You are a master plumbing engineer auditing a riser/fixture takeoff.")
            appendLine("Return strict JSON matching:")
            appendLine(
                "{\"fixtures\":{\"LAVATORY\":0,\"WC_TANK\":0,\"WC_VALVE\":0,\"SHOWER\":0," +
                    "\"KITCHEN_SINK\":0,\"DISHWASHER\":0,\"CLOTHES_WASHER\":0,\"BATHTUB\":0," +
                    "\"HOSE_BIBB\":0,\"URINAL\":0,\"FLOOR_DRAIN\":0,\"LAUNDRY_TUB\":0}," +
                    "\"developedLengthFt\":85.0,\"fittingAllowancePct\":25.0,\"auditSummary\":\"...\"}",
            )
            appendLine(
                "Current job: ${currentJob.name}, ${currentJob.material.displayName} " +
                    "${currentJob.selectedSize.label}, supply=${currentJob.staticSupplyPsi} PSI.",
            )
            if (notes.isNotBlank()) {
                appendLine("Plumber notes: ${notes.take(4000)}")
            }
        }
        val response = model.generateContent(
            content {
                if (bitmap != null) image(bitmap)
                text(promptText)
            },
        )
        val rawJson = response.text.orEmpty().trim()
        val parsed = json.decodeFromString<AiTakeoffPayload>(rawJson)
        val mapped = mutableMapOf<FixtureType, Int>()
        parsed.fixtures.forEach { (key, count) ->
            if (count > 0) {
                runCatching { FixtureType.valueOf(key.uppercase(Locale.US)) }
                    .getOrNull()
                    ?.let { mapped[it] = count.coerceAtMost(500) }
            }
        }
        return AiExtractionResult(
            extractedCounts = mapped,
            suggestedLengthFt = parsed.developedLengthFt?.coerceIn(5.0, 2000.0),
            suggestedFittingPct = parsed.fittingAllowancePct?.coerceIn(0.0, 100.0),
            auditSummary = parsed.auditSummary.ifBlank {
                buildEngineeringAuditText(currentJob)
            },
            usedLiveGemini = true,
        )
    }

    private fun offlineDeterministicAudit(
        notes: String,
        hadImage: Boolean,
        currentJob: HydraulicJobInput,
    ): AiExtractionResult {
        val parsed = if (notes.isNotBlank()) {
            FixtureImportParser.parse(notes).parsedCounts
        } else {
            emptyMap()
        }
        val previewJob = if (parsed.isNotEmpty()) {
            currentJob.copy(fixtureCounts = parsed)
        } else {
            currentJob
        }
        val audit = buildString {
            if (hadImage) {
                append("Sketch bitmap loaded locally (offline preview mode). ")
            }
            append(buildEngineeringAuditText(previewJob))
        }
        return AiExtractionResult(
            extractedCounts = parsed,
            suggestedLengthFt = null,
            suggestedFittingPct = null,
            auditSummary = audit,
            usedLiveGemini = false,
        )
    }

    private fun buildEngineeringAuditText(job: HydraulicJobInput): String {
        val solved = HydraulicSolver.solve(job)
        val velocityNote = if (solved.selectedEvaluation.isVelocitySafe) {
            "Velocity ${String.format(Locale.US, "%.2f", solved.selectedEvaluation.velocityFps)} ft/s " +
                "passes ${job.branchType.maxVelocityFps} ft/s erosion limit."
        } else {
            "Velocity ${String.format(Locale.US, "%.2f", solved.selectedEvaluation.velocityFps)} ft/s " +
                "exceeds limit; upsize to ${solved.recommendedSize.label}."
        }
        return String.format(
            Locale.US,
            "%s Residual %.1f PSI after %.1f PSI friction + %.1f PSI static head. DWV stack: %s.",
            velocityNote,
            solved.selectedEvaluation.residualPsi,
            solved.selectedEvaluation.frictionLossPsi,
            solved.staticHeadLossPsi,
            solved.recommendedDwvSize,
        )
    }

    private fun decodeSampledBitmap(uri: Uri): Bitmap? {
        return runCatching {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                val data = stream.readBytes()
                if (data.size > MAX_IMAGE_BYTES) return@runCatching null
                data
            } ?: return@runCatching null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 1280) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
        }.getOrNull()
    }

    companion object {
        private const val MAX_IMAGE_BYTES = 12 * 1024 * 1024
    }
}
