package com.northfield.hydrodrop.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HydraulicSolverTest {

    @Test
    fun `empty fixture map produces zero flow and zero friction loss`() {
        val result = HydraulicSolver.solve(HydraulicJobInput(fixtureCounts = emptyMap()))
        assertEquals(0.0, result.totalWsfu, 0.001)
        assertEquals(0.0, result.totalDfu, 0.001)
        assertEquals(0.0, result.demandGpm, 0.001)
        assertEquals(0.0, result.selectedEvaluation.frictionLossPsi, 0.001)
        assertTrue(result.selectedEvaluation.isVelocitySafe)
    }

    @Test
    fun `flush valve curve returns higher GPM than flush tank at equal WSFU`() {
        val tankGpm = HydraulicSolver.wsfuToGpm(20.0, SupplySystemType.FLUSH_TANK)
        val valveGpm = HydraulicSolver.wsfuToGpm(20.0, SupplySystemType.FLUSH_VALVE)
        assertEquals(22.0, tankGpm, 0.05)
        assertEquals(36.5, valveGpm, 0.05)
        assertTrue(valveGpm > tankGpm)
    }

    @Test
    fun `hazen williams loss decreases sharply with larger pipe diameter`() {
        val halfLoss = HydraulicSolver.hazenWilliamsLossPsi(
            flowGpm = 12.0,
            lengthFt = 100.0,
            cFactor = 150.0,
            insideDiameterIn = 0.475,
        )
        val oneInchLoss = HydraulicSolver.hazenWilliamsLossPsi(
            flowGpm = 12.0,
            lengthFt = 100.0,
            cFactor = 150.0,
            insideDiameterIn = 0.862,
        )
        assertTrue(halfLoss > 20.0)
        assertTrue(oneInchLoss < halfLoss * 0.1)
    }

    @Test
    fun `hot branch enforces stricter 5 fps velocity limit than cold 8 fps`() {
        val fixtures = mapOf(
            FixtureType.SHOWER to 4,
            FixtureType.DISHWASHER to 2,
            FixtureType.KITCHEN_SINK to 2,
        )
        val hotResult = HydraulicSolver.solve(
            HydraulicJobInput(
                branchType = BranchType.HOT,
                selectedSize = NominalPipeSize.HALF,
                fixtureCounts = fixtures,
            ),
        )
        assertFalse(hotResult.selectedEvaluation.isVelocitySafe)
        assertTrue(hotResult.recommendedSize.inches >= 0.75)
    }

    @Test
    fun `dfu sizing maps drainage fixture units to proper stack diameter`() {
        val (smallSize, _) = HydraulicSolver.recommendDwvPipe(3.0)
        val (medSize, _) = HydraulicSolver.recommendDwvPipe(18.0)
        val (stackSize, _) = HydraulicSolver.recommendDwvPipe(35.0)
        val (mainSize, _) = HydraulicSolver.recommendDwvPipe(120.0)
        assertEquals("1-1/2\"", smallSize)
        assertEquals("2\"", medSize)
        assertEquals("3\"", stackSize)
        assertEquals("4\"", mainSize)
    }

    @Test
    fun `static elevation gain reduces residual pressure by 0_4335 psi per foot`() {
        val base = HydraulicSolver.solve(
            HydraulicJobInput(
                staticSupplyPsi = 60.0,
                elevationGainFt = 0.0,
                fixtureCounts = mapOf(FixtureType.LAVATORY to 1),
            ),
        )
        val elevated = HydraulicSolver.solve(
            HydraulicJobInput(
                staticSupplyPsi = 60.0,
                elevationGainFt = 20.0,
                fixtureCounts = mapOf(FixtureType.LAVATORY to 1),
            ),
        )
        assertEquals(8.67, base.selectedEvaluation.residualPsi - elevated.selectedEvaluation.residualPsi, 0.05)
    }
}
