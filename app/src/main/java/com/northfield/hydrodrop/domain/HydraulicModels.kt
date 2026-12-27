package com.northfield.hydrodrop.domain

import kotlinx.serialization.Serializable

@Serializable
enum class SupplySystemType {
    FLUSH_TANK,
    FLUSH_VALVE,
}

@Serializable
enum class BranchType(val maxVelocityFps: Double) {
    COLD(8.0),
    HOT(5.0),
    DWV(8.0),
}

@Serializable
enum class PipeMaterial(
    val displayName: String,
    val hazenWilliamsC: Double,
    val fittingLossFactor: Double,
) {
    PEX_A("PEX-A (F1960)", 150.0, 1.0),
    PEX_B("PEX-B (F1807)", 150.0, 1.15),
    COPPER_L("Type L Copper", 140.0, 1.0),
    COPPER_M("Type M Copper", 140.0, 1.0),
    CPVC("CPVC CTS", 150.0, 1.0),
}

@Serializable
enum class NominalPipeSize(
    val label: String,
    val inches: Double,
) {
    HALF("1/2\"", 0.5),
    THREE_QUARTER("3/4\"", 0.75),
    ONE("1\"", 1.0),
    ONE_QUARTER("1-1/4\"", 1.25),
    ONE_HALF("1-1/2\"", 1.5),
    TWO("2\"", 2.0),
}

@Serializable
enum class FixtureType(
    val wsfu: Double,
    val dfu: Double,
    val coldWsfu: Double,
    val hotWsfu: Double,
    val defaultFlushValve: Boolean,
    val importAliases: List<String>,
) {
    LAVATORY(1.0, 1.0, 0.75, 0.75, false, listOf("lavatory", "lav", "basin", "hand sink")),
    WC_TANK(2.2, 3.0, 2.2, 0.0, false, listOf("water closet", "toilet", "wc tank", "wc", "commode")),
    WC_VALVE(5.0, 4.0, 5.0, 0.0, true, listOf("flush valve", "wc valve", "flushometer")),
    SHOWER(1.4, 2.0, 1.0, 1.0, false, listOf("shower", "shower head")),
    KITCHEN_SINK(1.5, 2.0, 1.0, 1.0, false, listOf("kitchen sink", "kitchen", "ks")),
    DISHWASHER(1.4, 2.0, 0.0, 1.4, false, listOf("dishwasher", "dw")),
    CLOTHES_WASHER(1.4, 2.0, 1.0, 1.0, false, listOf("clothes washer", "washer", "washing machine")),
    BATHTUB(1.4, 2.0, 1.0, 1.0, false, listOf("bathtub", "tub", "bath")),
    HOSE_BIBB(2.5, 0.0, 2.5, 0.0, false, listOf("hose bibb", "hose", "sillcock", "spigot")),
    URINAL(3.0, 2.0, 3.0, 0.0, true, listOf("urinal")),
    FLOOR_DRAIN(0.0, 2.0, 0.0, 0.0, false, listOf("floor drain", "fd", "drain")),
    LAUNDRY_TUB(1.4, 2.0, 1.0, 1.0, false, listOf("laundry tub", "laundry tray", "utility sink")),
}

@Serializable
data class HydraulicJobInput(
    val id: String = "active-job",
    val name: String = "2.5-Bath Residence",
    val systemType: SupplySystemType = SupplySystemType.FLUSH_TANK,
    val branchType: BranchType = BranchType.COLD,
    val material: PipeMaterial = PipeMaterial.PEX_A,
    val selectedSize: NominalPipeSize = NominalPipeSize.THREE_QUARTER,
    val staticSupplyPsi: Double = 60.0,
    val elevationGainFt: Double = 14.0,
    val developedLengthFt: Double = 85.0,
    val fittingAllowancePct: Double = 25.0,
    val valveCv: Double = 12.0,
    val fixtureCounts: Map<FixtureType, Int> = emptyMap(),
)

data class PipeSizeEvaluation(
    val nominalSize: NominalPipeSize,
    val insideDiameterIn: Double,
    val velocityFps: Double,
    val frictionLossPsi: Double,
    val frictionPer100FtPsi: Double,
    val residualPsi: Double,
    val isVelocitySafe: Boolean,
    val isPressureAdequate: Boolean,
)

data class MaterialComparisonRow(
    val material: PipeMaterial,
    val recommendedSize: NominalPipeSize,
    val insideDiameterIn: Double,
    val velocityFps: Double,
    val frictionLossPsi: Double,
    val residualPsi: Double,
    val isCompliant: Boolean,
)

data class HydraulicResult(
    val totalWsfu: Double,
    val totalDfu: Double,
    val coldWsfu: Double,
    val hotWsfu: Double,
    val demandGpm: Double,
    val coldGpm: Double,
    val hotGpm: Double,
    val equivalentFittingFt: Double,
    val effectiveLengthFt: Double,
    val staticHeadLossPsi: Double,
    val valveLossPsi: Double,
    val selectedEvaluation: PipeSizeEvaluation,
    val allSizeEvaluations: List<PipeSizeEvaluation>,
    val recommendedSize: NominalPipeSize,
    val recommendedDwvSize: String,
    val maxDwvDfuCapacity: Int,
    val materialComparison: List<MaterialComparisonRow>,
    val estimatedElbows: Int,
    val estimatedTees: Int,
    val estimatedValves: Int,
)
