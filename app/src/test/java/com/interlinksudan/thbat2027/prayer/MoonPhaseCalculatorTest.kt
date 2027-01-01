package com.interlinksudan.thbat2027.prayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoonPhaseCalculatorTest {
    @Test
    fun referenceNewMoonIsDarkAndNamedNewMoon() {
        val phase = MoonPhaseCalculator.calculate(947182440_000L)
        assertEquals("المحاق", phase.name)
        assertTrue(phase.illumination <= 1)
        assertTrue(phase.waxing)
    }

    @Test
    fun halfSynodicMonthIsFullMoon() {
        val halfMonthMillis = (29.530588853 * 86_400_000.0 / 2.0).toLong()
        val phase = MoonPhaseCalculator.calculate(947182440_000L + halfMonthMillis)
        assertEquals("البدر", phase.name)
        assertTrue(phase.illumination >= 99)
        assertTrue(phase.waxing)
    }

    @Test
    fun phaseFractionAndIlluminationStayInRange() {
        for (day in 0L..60L) {
            val phase = MoonPhaseCalculator.calculate(947182440_000L + day * 86_400_000L)
            assertTrue(phase.fraction >= 0.0 && phase.fraction < 1.0)
            assertTrue(phase.illumination in 0..100)
        }
    }
}
