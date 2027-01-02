package com.interlinksudan.thbat2027

import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.settings.SettingsDataSource
import com.interlinksudan.thbat2027.data.settings.SettingsSnapshot
import com.interlinksudan.thbat2027.ui.screens.settings.SettingsViewModel
import com.interlinksudan.thbat2027.notifications.PrayerAlerts.PrayerAlertMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsViewModelTest {
    private val khartoum = City("الخرطوم", "الخرطوم", 15.5007, 32.5599)

    @Test
    fun changingAppearancePersistsAndUpdatesState() {
        val source = FakeSettingsSource(khartoum)
        val viewModel = SettingsViewModel(source)

        viewModel.setDark(false)
        viewModel.setFont("amiri")
        viewModel.setFontScale(1.2f)

        assertFalse(viewModel.state.value.dark)
        assertEquals("amiri", viewModel.state.value.fontName)
        assertEquals(1.2f, viewModel.state.value.fontScale, 0.001f)
        assertEquals(false, source.snapshot.dark)
        assertEquals("amiri", source.snapshot.fontName)
    }

    @Test
    fun fontScaleIsClampedToSupportedRange() {
        val viewModel = SettingsViewModel(FakeSettingsSource(khartoum))

        viewModel.setFontScale(2.0f)

        assertEquals(1.4f, viewModel.state.value.fontScale, 0.001f)
    }

    @Test
    fun selectingCityUpdatesCurrentState() {
        val source = FakeSettingsSource(khartoum)
        val viewModel = SettingsViewModel(source)
        val omdurman = City("أم درمان", "الخرطوم", 15.6445, 32.4777)

        viewModel.selectCity(omdurman)

        assertEquals(omdurman, viewModel.state.value.city)
        assertEquals(omdurman, source.snapshot.city)
        assertTrue(source.citySaved)
    }

    private class FakeSettingsSource(initialCity: City) : SettingsDataSource {
        var snapshot = SettingsSnapshot(initialCity, true, "kufi", 1.0f, true, emptyMap(), null, null, null)
        var citySaved = false

        override fun load() = snapshot
        override fun saveCity(city: City) {
            citySaved = true
            snapshot = snapshot.copy(city = city)
        }
        override fun saveDeviceLocation(city: City, latitude: Double, longitude: Double): City {
            snapshot = snapshot.copy(city = city)
            return city
        }
        override fun saveDark(enabled: Boolean) {
            snapshot = snapshot.copy(dark = enabled)
        }
        override fun saveFont(name: String) {
            snapshot = snapshot.copy(fontName = name)
        }
        override fun saveFontScale(scale: Float) {
            snapshot = snapshot.copy(fontScale = scale)
        }
        override fun saveStatusNotifications(enabled: Boolean, city: City) {
            snapshot = snapshot.copy(statusNotificationsEnabled = enabled, city = city)
        }
        override fun savePrayerMode(prayerName: String, mode: PrayerAlertMode, city: City) {
            snapshot = snapshot.copy(prayerModes = snapshot.prayerModes + (prayerName to mode))
        }
        override fun saveAdhanAudioUri(uri: String?) {
            snapshot = snapshot.copy(adhanAudioUri = uri)
        }
        override fun saveAdhanScreenMedia(uri: String?, type: String?) {
            snapshot = snapshot.copy(adhanScreenMediaUri = uri, adhanScreenMediaType = type)
        }
    }
}
