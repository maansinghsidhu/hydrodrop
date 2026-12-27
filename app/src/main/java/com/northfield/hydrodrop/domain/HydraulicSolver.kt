package com.northfield.hydrodrop.domain

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

object HydraulicSolver {

    private const val FT_TO_M = 0.3048
    private const val IN_TO_M = 0.0254
    private const val GPM_TO_M3_PER_S = 0.0000630901964
    private const val HEAD_M_TO_PSI = 1.42197
    private const val STATIC_PSI_PER_FT = 0.4335
    private const val VELOCITY_FACTOR = 0.4085
    private const val MIN_RESIDUAL_PSI = 15.0

    private val flushTankCurve = listOf(
        0.0 to 0.0,
        1.0 to 3.0,
        2.0 to 5.0,
        3.0 to 6.5,
        5.0 to 9.4,
        8.0 to 12.8,
        10.0 to 14.6,
        15.0 to 18.6,
        20.0 to 22.0,
        30.0 to 27.6,
        40.0 to 32.5,
        50.0 to 37.0,
        75.0 to 46.5,
        100.0 to 54.5,
        150.0 to 68.5,
        200.0 to 81.0,
        300.0 to 102.0,
        500.0 to 138.0,
    )

    private val flushValveCurve = listOf(
        0.0 to 0.0,
        5.0 to 22.0,
        8.0 to 26.0,
        10.0 to 28.0,
        15.0 to 32.5,
        20.0 to 36.5,
        30.0 to 43.0,
        40.0 to 48.0,
        50.0 to 52.5,
        75.0 to 62.5,
        100.0 to 71.0,
        150.0 to 85.0,
        200.0 to 97.0,
        300.0 to 118.0,
        500.0 to 152.0,
    )

    private val insideDiametersIn: Map<PipeMaterial, Map<NominalPipeSize, Double>> = mapOf(
        PipeMaterial.PEX_A to mapOf(
            NominalPipeSize.HALF to 0.475,
            NominalPipeSize.THREE_QUARTER to 0.671,
            NominalPipeSize.ONE to 0.862,
            NominalPipeSize.ONE_QUARTER to 1.054,
            NominalPipeSize.ONE_HALF to 1.244,
            NominalPipeSize.TWO to 1.629,
        ),
        PipeMaterial.PEX_B to mapOf(
            NominalPipeSize.HALF to 0.475,
            NominalPipeSize.THREE_QUARTER to 0.671,
            NominalPipeSize.ONE to 0.862,
            NominalPipeSize.ONE_QUARTER to 1.054,
            NominalPipeSize.ONE_HALF to 1.244,
            NominalPipeSize.TWO to 1.629,
        ),
        PipeMaterial.COPPER_L to mapOf(
            NominalPipeSize.HALF to 0.545,
            NominalPipeSize.THREE_QUARTER to 0.785,
            NominalPipeSize.ONE to 1.025,
            NominalPipeSize.ONE_QUARTER to 1.265,
            NominalPipeSize.ONE_HALF to 1.505,
            NominalPipeSize.TWO to 1.985,
        ),
        PipeMaterial.COPPER_M to mapOf(
            NominalPipeSize.HALF to 0.569,
            NominalPipeSize.THREE_QUARTER to 0.811,
            NominalPipeSize.ONE to 1.055,
            NominalPipeSize.ONE_QUARTER to 1.291,
            NominalPipeSize.ONE_HALF to 1.527,
            NominalPipeSize.TWO to 2.009,
        ),
        PipeMaterial.CPVC to mapOf(
            NominalPipeSize.HALF to 0.469,
            NominalPipeSize.THREE_QUARTER to 0.695,
            NominalPipeSize.ONE to 0.901,
            NominalPipeSize.ONE_QUARTER to 1.105,
            NominalPipeSize.ONE_HALF to 1.309,
            NominalPipeSize.TWO to 1.716,
        ),
    )

    fun insideDiameterInches(material: PipeMaterial, size: NominalPipeSize): Double {
        return insideDiametersIn[material]?.get(size) ?: size.inches
    }

    /**
     * Converts Water Supply Fixture Units (WSFU) to peak demand GPM via IPC/UPC Hunter's curve.
     */
    fun wsfuToGpm(wsfu: Double, systemType: SupplySystemType): Double {
        if (wsfu <= 0.0) return 0.0
        val table = when (systemType) {
            SupplySystemType.FLUSH_TANK -> flushTankCurve
            SupplySystemType.FLUSH_VALVE -> flushValveCurve
        }
        for (i in 1 until table.size) {
            val (x0, y0) = table[i - 1]
            val (x1, y1) = table[i]
            if (wsfu <= x1) {
                val fraction = (wsfu - x0) / (x1 - x0)
                return y0 + fraction * (y1 - y0)
            }
        }
        val (xPrev, yPrev) = table[table.size - 2]
        val (xLast, yLast) = table.last()
        val tailSlope = (yLast - yPrev) / (xLast - xPrev)
        return yLast + (wsfu - xLast) * tailSlope
    }

    /**
     * Hazen-Williams head loss: h_f = 10.67 * L * Q^1.852 / (C^1.852 * d^4.87) in meters,
     * returned in PSI.
     */
    fun hazenWilliamsLossPsi(
        flowGpm: Double,
        lengthFt: Double,
        cFactor: Double,
        insideDiameterIn: Double,
    ): Double {
        if (flowGpm <= 0.0 || lengthFt <= 0.0 || cFactor <= 0.0 || insideDiameterIn <= 0.0) {
            return 0.0
        }
        val lengthM = lengthFt * FT_TO_M
        val flowM3s = flowGpm * GPM_TO_M3_PER_S
        val diameterM = insideDiameterIn * IN_TO_M
        val numerator = 10.67 * lengthM * flowM3s.pow(1.852)
        val denominator = cFactor.pow(1.852) * diameterM.pow(4.87)
        val headLossMeters = numerator / denominator
        return headLossMeters * HEAD_M_TO_PSI
    }

    fun velocityFps(flowGpm: Double, insideDiameterIn: Double): Double {
        if (flowGpm <= 0.0 || insideDiameterIn <= 0.0) return 0.0
        return VELOCITY_FACTOR * flowGpm / (insideDiameterIn * insideDiameterIn)
    }

    fun valvePressureDropPsi(flowGpm: Double, cv: Double): Double {
        if (flowGpm <= 0.0 || cv <= 0.0) return 0.0
        val ratio = flowGpm / cv
        return ratio * ratio
    }

    fun recommendDwvPipe(totalDfu: Double): Pair<String, Int> {
        return when {
            totalDfu <= 0.0 -> "1-1/2\"" to 3
            totalDfu <= 1.0 -> "1-1/4\"" to 1
            totalDfu <= 3.0 -> "1-1/2\"" to 3
            totalDfu <= 20.0 -> "2\"" to 20
            totalDfu <= 42.0 -> "3\"" to 42
            totalDfu <= 240.0 -> "4\"" to 240
            else -> "6\"" to 960
        }
    }

    fun solve(input: HydraulicJobInput): HydraulicResult {
        var totalWsfu = 0.0
        var totalDfu = 0.0
        var coldWsfu = 0.0
        var hotWsfu = 0.0
        var totalFixtureCount = 0
        var hasFlushValve = input.systemType == SupplySystemType.FLUSH_VALVE

        input.fixtureCounts.forEach { (fixture, rawCount) ->
            val count = max(0, rawCount)
            if (count > 0) {
                totalFixtureCount += count
                totalWsfu += fixture.wsfu * count
                totalDfu += fixture.dfu * count
                coldWsfu += fixture.coldWsfu * count
                hotWsfu += fixture.hotWsfu * count
                if (fixture.defaultFlushValve) hasFlushValve = true
            }
        }

        val effectiveSystem = if (hasFlushValve) SupplySystemType.FLUSH_VALVE else input.systemType
        val totalGpm = wsfuToGpm(totalWsfu, effectiveSystem)
        val coldGpm = wsfuToGpm(coldWsfu, effectiveSystem)
        val hotGpm = wsfuToGpm(hotWsfu, SupplySystemType.FLUSH_TANK)
        val branchGpm = when (input.branchType) {
            BranchType.COLD -> if (coldGpm > 0.0) coldGpm else totalGpm
            BranchType.HOT -> hotGpm
            BranchType.DWV -> totalGpm
        }

        val lengthFt = max(0.0, input.developedLengthFt)
        val fittingPct = max(0.0, input.fittingAllowancePct)
        val equivalentFittingFt = lengthFt * (fittingPct / 100.0) * input.material.fittingLossFactor
        val effectiveLengthFt = lengthFt + equivalentFittingFt
        val staticLossPsi = input.elevationGainFt * STATIC_PSI_PER_FT
        val valveLossPsi = valvePressureDropPsi(branchGpm, input.valveCv)

        val evaluations = evaluateMaterialSizes(
            material = input.material,
            flowGpm = branchGpm,
            effectiveLengthFt = effectiveLengthFt,
            staticSupplyPsi = input.staticSupplyPsi,
            staticLossPsi = staticLossPsi,
            valveLossPsi = valveLossPsi,
            maxVelocityFps = input.branchType.maxVelocityFps,
        )
        val selectedEval = evaluations.first { it.nominalSize == input.selectedSize }
        val recommendedSize = evaluations
            .firstOrNull { it.isVelocitySafe && it.isPressureAdequate }
            ?.nominalSize ?: NominalPipeSize.TWO

        val comparisons = PipeMaterial.entries.map { mat ->
            val matEvals = evaluateMaterialSizes(
                material = mat,
                flowGpm = branchGpm,
                effectiveLengthFt = lengthFt * (1.0 + (fittingPct / 100.0) * mat.fittingLossFactor),
                staticSupplyPsi = input.staticSupplyPsi,
                staticLossPsi = staticLossPsi,
                valveLossPsi = valveLossPsi,
                maxVelocityFps = input.branchType.maxVelocityFps,
            )
            val rec = matEvals.firstOrNull { it.isVelocitySafe && it.isPressureAdequate } ?: matEvals.last()
            MaterialComparisonRow(
                material = mat,
                recommendedSize = rec.nominalSize,
                insideDiameterIn = rec.insideDiameterIn,
                velocityFps = rec.velocityFps,
                frictionLossPsi = rec.frictionLossPsi,
                residualPsi = rec.residualPsi,
                isCompliant = rec.isVelocitySafe && rec.isPressureAdequate,
            )
        }

        val (dwvSize, dwvCap) = recommendDwvPipe(totalDfu)
        val elbows = if (totalFixtureCount == 0) 0 else max(2, (lengthFt / 12.0).roundToInt())
        val tees = if (totalFixtureCount == 0) 0 else max(1, totalFixtureCount - 1)
        val valves = if (totalFixtureCount == 0) 0 else max(1, ceil(totalFixtureCount / 2.0).toInt())

        return HydraulicResult(
            totalWsfu = totalWsfu,
            totalDfu = totalDfu,
            coldWsfu = coldWsfu,
            hotWsfu = hotWsfu,
            demandGpm = branchGpm,
            coldGpm = coldGpm,
            hotGpm = hotGpm,
            equivalentFittingFt = equivalentFittingFt,
            effectiveLengthFt = effectiveLengthFt,
            staticHeadLossPsi = staticLossPsi,
            valveLossPsi = valveLossPsi,
            selectedEvaluation = selectedEval,
            allSizeEvaluations = evaluations,
            recommendedSize = recommendedSize,
            recommendedDwvSize = dwvSize,
            maxDwvDfuCapacity = dwvCap,
            materialComparison = comparisons,
            estimatedElbows = elbows,
            estimatedTees = tees,
            estimatedValves = valves,
        )
    }

    private fun evaluateMaterialSizes(
        material: PipeMaterial,
        flowGpm: Double,
        effectiveLengthFt: Double,
        staticSupplyPsi: Double,
        staticLossPsi: Double,
        valveLossPsi: Double,
        maxVelocityFps: Double,
    ): List<PipeSizeEvaluation> {
        return NominalPipeSize.entries.map { size ->
            val idIn = insideDiameterInches(material, size)
            val fps = velocityFps(flowGpm, idIn)
            val frictionPsi = hazenWilliamsLossPsi(
                flowGpm = flowGpm,
                lengthFt = effectiveLengthFt,
                cFactor = material.hazenWilliamsC,
                insideDiameterIn = idIn,
            )
            val per100 = hazenWilliamsLossPsi(
                flowGpm = flowGpm,
                lengthFt = 100.0,
                cFactor = material.hazenWilliamsC,
                insideDiameterIn = idIn,
            )
            val residual = staticSupplyPsi - staticLossPsi - frictionPsi - valveLossPsi
            PipeSizeEvaluation(
                nominalSize = size,
                insideDiameterIn = idIn,
                velocityFps = fps,
                frictionLossPsi = frictionPsi,
                frictionPer100FtPsi = per100,
                residualPsi = residual,
                isVelocitySafe = fps <= maxVelocityFps,
                isPressureAdequate = residual >= MIN_RESIDUAL_PSI || flowGpm <= 0.0,
            )
        }
    }
}
