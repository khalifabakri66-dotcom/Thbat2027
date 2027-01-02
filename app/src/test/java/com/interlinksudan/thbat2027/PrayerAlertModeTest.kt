package com.interlinksudan.thbat2027

import com.interlinksudan.thbat2027.notifications.PrayerAlerts.PrayerAlertMode
import org.junit.Assert.assertEquals
import org.junit.Test

class PrayerAlertModeTest {

    @Test
    fun storedSoundModeIsRestored() {
        assertEquals(PrayerAlertMode.SOUND, PrayerAlertMode.fromStoredValue("SOUND"))
    }

    @Test
    fun legacyVisualModesAreNormalizedToVideo() {
        assertEquals(PrayerAlertMode.VIDEO, PrayerAlertMode.fromStoredValue("VIDEO"))
        assertEquals(PrayerAlertMode.VIDEO, PrayerAlertMode.fromStoredValue("SCREEN"))
        assertEquals(PrayerAlertMode.VIDEO, PrayerAlertMode.fromStoredValue("FULL"))
    }

    @Test
    fun nullAndUnknownModesFailClosedToOff() {
        assertEquals(PrayerAlertMode.OFF, PrayerAlertMode.fromStoredValue(null))
        assertEquals(PrayerAlertMode.OFF, PrayerAlertMode.fromStoredValue("UNKNOWN"))
        assertEquals(PrayerAlertMode.OFF, PrayerAlertMode.fromStoredValue(""))
    }
}
