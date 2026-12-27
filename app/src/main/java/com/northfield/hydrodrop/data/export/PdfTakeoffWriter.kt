package com.northfield.hydrodrop.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.northfield.hydrodrop.domain.FixtureType
import com.northfield.hydrodrop.domain.HydraulicJobInput
import com.northfield.hydrodrop.domain.HydraulicResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

private data class PdfDocData(
    val job: HydraulicJobInput,
    val result: HydraulicResult,
    val fixtureLabels: Map<FixtureType, String>,
)

private class PdfPaints {
    val header = Paint().apply {
        color = Color.rgb(2, 107, 168)
        textSize = 18f
        isFakeBoldText = true
    }
    val title = Paint().apply {
        color = Color.rgb(11, 25, 34)
        textSize = 13f
        isFakeBoldText = true
    }
    val body = Paint().apply {
        color = Color.rgb(30, 48, 60)
        textSize = 11f
    }
    val rule = Paint().apply {
        color = Color.rgb(180, 206, 222)
        strokeWidth = 1f
    }
}

object PdfTakeoffWriter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 40f

    suspend fun writeCalculationPdf(
        context: Context,
        job: HydraulicJobInput,
        result: HydraulicResult,
        fixtureLabels: Map<FixtureType, String>,
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = job.name.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32).ifBlank { "job" }
        val outFile = File(exportDir, "HydroDrop_$safeName.pdf")

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        val paints = PdfPaints()

        val docData = PdfDocData(job, result, fixtureLabels)
        val yAfterSummary = drawSummaryBlock(page.canvas, docData, paints)
        drawFixtureBlock(page.canvas, yAfterSummary, docData, paints)

        doc.finishPage(page)
        FileOutputStream(outFile).use { stream -> doc.writeTo(stream) }
        doc.close()
        outFile
    }

    private fun drawSummaryBlock(
        canvas: Canvas,
        data: PdfDocData,
        paints: PdfPaints,
    ): Float {
        val job = data.job
        val result = data.result
        var y = 48f
        canvas.drawText("HydroDrop Hydraulic Calculation Sheet", MARGIN_X, y, paints.header)
        y += 22f
        val jobMeta = "Job: ${job.name} | System: ${job.systemType.name} | Branch: ${job.branchType.name}"
        canvas.drawText(jobMeta, MARGIN_X, y, paints.body)
        y += 16f
        val pipeMeta = "Pipe: ${job.material.displayName} @ ${job.selectedSize.label} | " +
            "Rec: ${result.recommendedSize.label}"
        canvas.drawText(pipeMeta, MARGIN_X, y, paints.body)
        y += 14f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, paints.rule)
        y += 22f

        canvas.drawText("Hydraulic Telemetry Summary", MARGIN_X, y, paints.title)
        y += 18f
        val lines = listOf(
            String.format(Locale.US, "Total WSFU / DFU: %.1f WSFU / %.1f DFU", result.totalWsfu, result.totalDfu),
            String.format(Locale.US, "Peak Demand Flow: %.2f GPM", result.demandGpm),
            String.format(
                Locale.US,
                "Velocity: %.2f ft/s (Limit %.1f ft/s)",
                result.selectedEvaluation.velocityFps,
                job.branchType.maxVelocityFps,
            ),
            String.format(
                Locale.US,
                "Hazen-Williams Loss: %.2f PSI | Static: %.2f PSI | Valve dP: %.2f PSI",
                result.selectedEvaluation.frictionLossPsi,
                result.staticHeadLossPsi,
                result.valveLossPsi,
            ),
            String.format(
                Locale.US,
                "Residual Pressure: %.1f PSI (from %.1f PSI static)",
                result.selectedEvaluation.residualPsi,
                job.staticSupplyPsi,
            ),
            "DWV Stack Sizing: ${result.recommendedDwvSize} (up to ${result.maxDwvDfuCapacity} DFU)",
        )
        for (line in lines) {
            canvas.drawText(line, MARGIN_X, y, paints.body)
            y += 16f
        }
        y += 10f
        canvas.drawLine(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y, paints.rule)
        return y + 22f
    }

    private fun drawFixtureBlock(
        canvas: Canvas,
        startY: Float,
        data: PdfDocData,
        paints: PdfPaints,
    ) {
        val job = data.job
        val result = data.result
        val fixtureLabels = data.fixtureLabels
        var y = startY
        canvas.drawText("Fixture Schedule", MARGIN_X, y, paints.title)
        y += 18f
        job.fixtureCounts.forEach { (type, count) ->
            if (count > 0 && y < PAGE_HEIGHT - 80f) {
                val label = fixtureLabels[type] ?: type.name
                val line = String.format(
                    Locale.US,
                    "%s x%d  -  %.1f WSFU / %.1f DFU",
                    label,
                    count,
                    type.wsfu * count,
                    type.dfu * count,
                )
                canvas.drawText(line, MARGIN_X, y, paints.body)
                y += 15f
            }
        }
        y += 14f
        val bomLine = "BOM: ${job.developedLengthFt.toInt()} ft pipe | ${result.estimatedElbows} elbows | " +
            "${result.estimatedTees} tees | ${result.estimatedValves} valves"
        canvas.drawText(bomLine, MARGIN_X, y, paints.body)
    }
}
