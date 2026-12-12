package com.example

import com.example.model.Department
import com.example.model.PlannedHire
import com.example.model.RunwayCalculatorEngine
import com.example.model.StartupInputs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RunwayCalculatorEngineTest {

    @Test
    fun zeroGrowthBurnCalculatesExactFractionalZeroCashMonth() {
        val inputs = StartupInputs(
            startingCash = 100_000.0,
            currentMonthlyPayroll = 30_000.0,
            baseFixedOpEx = 10_000.0,
            startingMrr = 0.0,
            monthlyNewMrrGrowthPct = 0.0,
            monthlyChurnPct = 0.0,
            plannedHires = emptyList()
        )
        val result = RunwayCalculatorEngine.simulate(inputs)
        assertFalse(result.isDefaultAlive)
        assertNotNull(result.runwayMonths)
        assertEquals(2.5, result.runwayMonths!!, 0.01)
    }

    @Test
    fun plannedHireAcceleratesBurnAndReducesRunway() {
        val baseInputs = StartupInputs(
            startingCash = 600_000.0,
            currentMonthlyPayroll = 40_000.0,
            baseFixedOpEx = 10_000.0,
            startingMrr = 0.0,
            monthlyNewMrrGrowthPct = 0.0,
            monthlyChurnPct = 0.0,
            plannedHires = emptyList()
        )
        val baseResult = RunwayCalculatorEngine.simulate(baseInputs)

        val withHireInputs = baseInputs.copy(
            plannedHires = listOf(
                PlannedHire(
                    id = "h1",
                    roleTitle = "Senior Engineer",
                    department = Department.ENGINEERING,
                    startMonth = 2,
                    annualSalary = 180_000.0
                )
            ),
            payrollBurdenMultiplier = 1.2
        )
        val hireResult = RunwayCalculatorEngine.simulate(withHireInputs)

        assertTrue(hireResult.runwayMonths!! < baseResult.runwayMonths!!)
        assertEquals(68_000.0, hireResult.projections[2].totalOpEx, 1.0)
    }

    @Test
    fun compoundingMrrReachesBreakEvenBeforeZeroCashAsDefaultAlive() {
        val inputs = StartupInputs(
            startingCash = 1_000_000.0,
            currentMonthlyPayroll = 30_000.0,
            baseFixedOpEx = 10_000.0,
            startingMrr = 25_000.0,
            monthlyNewMrrGrowthPct = 15.0,
            monthlyChurnPct = 2.0,
            grossMarginPct = 80.0,
            plannedHires = emptyList()
        )
        val result = RunwayCalculatorEngine.simulate(inputs)
        assertTrue(result.isDefaultAlive)
        assertNull(result.zeroCashMonth)
        assertNotNull(result.breakEvenMonth)
        assertTrue(result.breakEvenMonth!! in 1..12)
    }

    @Test
    fun unitEconomicsComputesLtvCacAndPaybackAccurately() {
        val inputs = StartupInputs(
            arpa = 500.0,
            grossMarginPct = 80.0,
            monthlyChurnPct = 4.0,
            cac = 2_000.0
        )
        val result = RunwayCalculatorEngine.simulate(inputs)
        // Gross margin per account = 500 * 0.8 = 400; LTV = 400 / 0.04 = 10,000
        assertEquals(10_000.0, result.unitEconomics.ltv, 0.1)
        // LTV:CAC = 10,000 / 2,000 = 5.0
        assertEquals(5.0, result.unitEconomics.ltvCacRatio, 0.01)
        // Payback = 2,000 / 400 = 5.0 months
        assertEquals(5.0, result.unitEconomics.cacPaybackMonths, 0.01)
    }
}
