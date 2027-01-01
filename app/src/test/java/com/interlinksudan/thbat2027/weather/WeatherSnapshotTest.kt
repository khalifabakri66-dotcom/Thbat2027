package com.interlinksudan.thbat2027.weather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class WeatherSnapshotTest {
    @Test
    fun cacheRoundTripPreservesWeatherAndUpcomingEvents() {
        val original = WeatherSnapshot(
            temperatureC = 34.5,
            apparentC = 36.2,
            weatherCode = 2,
            modelCount = 8,
            modelTotal = 9,
            sourceNames = listOf("ECMWF IFS", "NOAA GFS", "DWD ICON"),
            temperatureSpreadC = 1.2,
            fetchedAtMillis = 1_800_000_000_000L,
            events = listOf(
                WeatherEvent("dust", "غبار أو أتربة", "≋", 1_800_003_600_000L, 1_800_007_200_000L)
            ),
            dustUgM3 = 72.0,
            pm10UgM3 = 118.0
        )

        val restored = WeatherSnapshot.fromCacheJson(original.toCacheJson())

        assertNotNull(restored)
        assertEquals(original, restored)
    }

    @Test
    fun modelsFromTheSameNationalCentreShareOneVote() {
        assertEquals(13, GLOBAL_WEATHER_MODELS.size)
        assertEquals(10, GLOBAL_WEATHER_MODELS.map { it.family }.distinct().size)
    }
}
