package com.northfield.hydrodrop.domain

import java.util.Locale

object TakeoffExporter {

    fun buildTextSummary(
        job: HydraulicJobInput,
        result: HydraulicResult,
        fixtureLabels: Map<FixtureType, String>,
    ): String {
        return buildString {
            appendLine("HydroDrop Hydraulic Takeoff — ${job.name}")
            appendLine("System: ${job.systemType.name} | Branch: ${job.branchType.name}")
            val pipeDesc = "${job.material.displayName} @ ${job.selectedSize.label}"
            appendLine("Pipe: $pipeDesc (Rec: ${result.recommendedSize.label})")
            appendLine(
                String.format(
                    Locale.US,
                    "Load: %.1f WSFU / %.1f DFU -> %.1f GPM",
                    result.totalWsfu,
                    result.totalDfu,
                    result.demandGpm,
                ),
            )
            appendLine(
                String.format(
                    Locale.US,
                    "Telemetry: %.2f ft/s | Loss %.2f PSI | Residual %.1f PSI",
                    result.selectedEvaluation.velocityFps,
                    result.selectedEvaluation.frictionLossPsi,
                    result.selectedEvaluation.residualPsi,
                ),
            )
            appendLine("DWV Stack: ${result.recommendedDwvSize} (up to ${result.maxDwvDfuCapacity} DFU)")
            val fittingsLine = "${result.estimatedElbows} elbows | " +
                "${result.estimatedTees} tees | ${result.estimatedValves} valves"
            appendLine("BOM: ${job.developedLengthFt.toInt()} ft pipe | $fittingsLine")
            appendLine("--- Fixtures ---")
            job.fixtureCounts.forEach { (type, count) ->
                if (count > 0) {
                    val label = fixtureLabels[type] ?: type.name
                    appendLine("- $label x$count (${type.wsfu * count} WSFU / ${type.dfu * count} DFU)")
                }
            }
        }
    }

    fun buildCsv(
        job: HydraulicJobInput,
        result: HydraulicResult,
        fixtureLabels: Map<FixtureType, String>,
    ): String {
        return buildString {
            appendLine("Section,Item,Quantity,Unit,Notes")
            appendLine(
                listOf(
                    "Job",
                    job.name,
                    "1",
                    job.material.displayName,
                    "${job.selectedSize.label} | ${job.branchType.name}",
                ).joinToString(",") { CsvSanitizer.sanitizeCell(it) },
            )
            appendLine(
                listOf(
                    "Hydraulic",
                    "Peak Demand",
                    String.format(Locale.US, "%.2f", result.demandGpm),
                    "GPM",
                    String.format(Locale.US, "%.1f WSFU / %.1f DFU", result.totalWsfu, result.totalDfu),
                ).joinToString(",") { CsvSanitizer.sanitizeCell(it) },
            )
            appendLine(
                listOf(
                    "Hydraulic",
                    "Velocity & Residual",
                    String.format(Locale.US, "%.2f", result.selectedEvaluation.velocityFps),
                    "ft/s",
                    String.format(Locale.US, "Residual %.1f PSI", result.selectedEvaluation.residualPsi),
                ).joinToString(",") { CsvSanitizer.sanitizeCell(it) },
            )
            appendLine(
                listOf(
                    "BOM",
                    "${job.material.displayName} ${job.selectedSize.label}",
                    job.developedLengthFt.toInt().toString(),
                    "ft",
                    "Elbows:${result.estimatedElbows} Tees:${result.estimatedTees} Valves:${result.estimatedValves}",
                ).joinToString(",") { CsvSanitizer.sanitizeCell(it) },
            )
            job.fixtureCounts.forEach { (type, count) ->
                if (count > 0) {
                    val label = fixtureLabels[type] ?: type.name
                    appendLine(
                        listOf(
                            "Fixture",
                            label,
                            count.toString(),
                            "ea",
                            String.format(Locale.US, "%.1f WSFU / %.1f DFU", type.wsfu * count, type.dfu * count),
                        ).joinToString(",") { CsvSanitizer.sanitizeCell(it) },
                    )
                }
            }
        }
    }
}
