package com.interlinksudan.thbat2027

import com.batoulapps.adhan.Prayer
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.prayer.PrayerCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PrayerCalculatorTest {
    private val khartoum = City("الخرطوم", "الخرطوم", 15.5007, 32.5599)

    @Test
    fun calculatesAllDailyPrayerMomentsInOrder() {
        val moments = PrayerCalculator.calculateForDate(khartoum, LocalDate.of(2027, 1, 2))

        assertEquals(
            listOf(Prayer.FAJR, Prayer.SUNRISE, Prayer.DHUHR, Prayer.ASR, Prayer.MAGHRIB, Prayer.ISHA),
            moments.map { it.prayer }
        )
        assertTrue(moments.zipWithNext().all { (a, b) -> a.time.before(b.time) })
    }

    @Test
    fun shariaDateChangesAtMaghrib() {
        val civilDate = LocalDate.of(2027, 1, 2)
        val maghrib = 1_800_000L

        assertEquals(civilDate, PrayerCalculator.shariaDate(civilDate, maghrib - 1, maghrib))
        assertEquals(civilDate.plusDays(1), PrayerCalculator.shariaDate(civilDate, maghrib, maghrib))
    }

    @Test
    fun manualPrayerTimeUsesKhartoumLocalDate() {
        val date = LocalDate.of(2027, 1, 2)
        val time = PrayerCalculator.manualPrayerTime(date, 5 * 60 + 30)

        assertEquals(date.atTime(5, 30).atZone(java.time.ZoneId.of("Africa/Khartoum")).toInstant().toEpochMilli(), time.time)
    }
}
