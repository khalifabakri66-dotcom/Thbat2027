package com.interlinksudan.thbat2027.prayer

import java.time.Instant
import kotlin.math.PI
import kotlin.math.cos

data class MoonPhase(
    val fraction: Double,
    val illumination: Int,
    val waxing: Boolean,
    val name: String
)

object MoonPhaseCalculator {
    // Mean new-moon reference: 2000-01-06 18:14 UTC.
    private const val REFERENCE_NEW_MOON = 947182440_000.0
    private const val SYNODIC_MONTH = 29.530588853

    fun calculate(epochMillis: Long = System.currentTimeMillis()): MoonPhase {
        val days = (epochMillis - REFERENCE_NEW_MOON) / 86_400_000.0
        val fraction = ((days / SYNODIC_MONTH) % 1.0 + 1.0) % 1.0
        val illumination = ((1.0 - cos(2.0 * PI * fraction)) * 50.0).toInt().coerceIn(0, 100)
        val waxing = fraction <= 0.5
        val age = fraction * SYNODIC_MONTH
        val name = when {
            age < 1.85 || age >= 27.68 -> "المحاق"
            age < 5.54 -> "الهلال المتزايد"
            age < 9.23 -> "التربيع الأول"
            age < 12.92 -> "الأحدب المتزايد"
            age < 16.61 -> "البدر"
            age < 20.30 -> "الأحدب المتناقص"
            age < 23.99 -> "التربيع الأخير"
            else -> "الهلال المتناقص"
        }
        return MoonPhase(fraction, illumination, waxing, name)
    }
}
