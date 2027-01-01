package com.interlinksudan.thbat2027.prayer

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class PrayerCalculatorTest {
    private val khartoum = ZoneId.of("Africa/Khartoum")

    @Test
    fun shariaDateChangesAtMaghribNotMidnight() {
        val civilDate = LocalDate.of(2027, 1, 1)
        val maghrib = ZonedDateTime.of(2027, 1, 1, 18, 0, 0, 0, khartoum).toInstant().toEpochMilli()

        assertEquals(civilDate, PrayerCalculator.shariaDate(civilDate, maghrib - 1, maghrib))
        assertEquals(civilDate.plusDays(1), PrayerCalculator.shariaDate(civilDate, maghrib, maghrib))
        assertEquals(civilDate.plusDays(1), PrayerCalculator.shariaDate(civilDate, maghrib + 1, maghrib))
    }

    @Test
    fun manualPrayerTimeUsesKhartoumLocalTime() {
        val date = LocalDate.of(2027, 1, 1)
        val actual = PrayerCalculator.manualPrayerTime(date, 13 * 60 + 30)
        val expected = ZonedDateTime.of(2027, 1, 1, 13, 30, 0, 0, khartoum).toInstant()

        assertEquals(expected, actual.toInstant())
    }

    @Test
    fun manualPrayerTimeSupportsDayBoundaries() {
        val date = LocalDate.of(2027, 1, 1)
        val midnight = PrayerCalculator.manualPrayerTime(date, 0)
        val lastMinute = PrayerCalculator.manualPrayerTime(date, 1439)

        assertEquals(date.atStartOfDay(khartoum).toInstant(), midnight.toInstant())
        assertEquals(date.atTime(23, 59).atZone(khartoum).toInstant(), lastMinute.toInstant())
    }
}
