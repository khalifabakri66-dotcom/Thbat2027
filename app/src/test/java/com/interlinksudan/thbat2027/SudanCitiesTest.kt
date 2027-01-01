package com.interlinksudan.thbat2027

import com.interlinksudan.thbat2027.data.SudanCities
import com.interlinksudan.thbat2027.prayer.PrayerCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SudanCitiesTest {
    @Test fun hasEighteenStatesAndFiftyFourCities() {
        assertEquals(54, SudanCities.cities.size)
        assertEquals(18, SudanCities.cities.map { it.state }.distinct().size)
        assertEquals(3, SudanCities.cities.groupBy { it.state }.values.minOf { it.size })
        assertEquals(3, SudanCities.cities.groupBy { it.state }.values.maxOf { it.size })
    }

    @Test fun defaultCityIsAlHasaheisaInAlJazirah() {
        assertEquals("الحصاحيصا", SudanCities.default.name)
        assertEquals("الجزيرة", SudanCities.default.state)
    }

    @Test fun prayerScheduleContainsSixChronologicalTimes() {
        val schedule = PrayerCalculator.calculate(SudanCities.default, LocalDate.of(2027, 1, 1))
        assertEquals(6, schedule.moments.size)
        assertEquals(listOf("الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"), schedule.moments.map { it.name })
        val times = schedule.moments.map { it.time.time }
        assertTrue(times.zipWithNext().all { (first, second) -> first < second })
    }
    @Test fun distantDeviceLocationIsNotLabeledAsNearASudaneseCity() {
        val location = SudanCities.nearestCity(0.0, 0.0)
        assertEquals("موقعك الحالي", location.name)
        assertEquals("", location.state)
        assertTrue(location.isDeviceLocation)
        assertEquals("موقعك الحالي", location.locationLabel)
    }

    @Test fun locationInsideKhartoumUsesNearestKnownCity() {
        val location = SudanCities.nearestCity(15.5007, 32.5599)
        assertEquals("الخرطوم", location.name)
        assertEquals("الخرطوم", location.state)
    }

}
