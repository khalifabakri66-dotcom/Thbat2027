package com.interlinksudan.thbat2027

import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.adhan.AdhanPreviewDataSource
import com.interlinksudan.thbat2027.data.adhan.AdhanPreviewState
import com.interlinksudan.thbat2027.data.settings.SettingsDataSource
import com.interlinksudan.thbat2027.data.settings.SettingsSnapshot
import com.interlinksudan.thbat2027.ui.screens.settings.SettingsViewModel
import com.interlinksudan.thbat2027.notifications.PrayerAlerts.PrayerAlertMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Before
import org.junit.After
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

class SettingsViewModelTest {
    @Before fun setMainDispatcher() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @After fun resetMainDispatcher() { Dispatchers.resetMain() }

    private val khartoum = City("الخرطوم", "الخرطوم", 15.5007, 32.5599)

    @Test
    fun changingAppearancePersistsAndUpdatesState() {
        val source = FakeSettingsSource(khartoum)
        val viewModel = SettingsViewModel(source, FakePreview())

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
        val viewModel = SettingsViewModel(FakeSettingsSource(khartoum), FakePreview())

        viewModel.setFontScale(2.0f)

        assertEquals(1.4f, viewModel.state.value.fontScale, 0.001f)
    }

    @Test
    fun adhanSettingsUpdateStateAndRepository() {
        val source = FakeSettingsSource(khartoum)
        val viewModel = SettingsViewModel(source, FakePreview())

        viewModel.setPrayerMode("FAJR", PrayerAlertMode.SOUND)
        viewModel.setAdhanAudioUri("content://audio/test")
        viewModel.setAdhanScreenMedia("content://video/test", "video")

        assertEquals(PrayerAlertMode.SOUND, viewModel.state.value.prayerModes["FAJR"])
        assertEquals("content://audio/test", viewModel.state.value.adhanAudioUri)
        assertEquals("content://video/test", viewModel.state.value.adhanScreenMediaUri)
        assertEquals("video", viewModel.state.value.adhanScreenMediaType)
        assertEquals(viewModel.state.value, source.snapshot)
    }

    @Test
    fun selectingCityUpdatesCurrentState() {
        val source = FakeSettingsSource(khartoum)
        val viewModel = SettingsViewModel(source, FakePreview())
        val omdurman = City("أم درمان", "الخرطوم", 15.6445, 32.4777)

        viewModel.selectCity(omdurman)

        assertEquals(omdurman, viewModel.state.value.city)
        assertEquals(omdurman, source.snapshot.city)
        assertTrue(source.citySaved)
    }

    private class FakePreview : AdhanPreviewDataSource {
        override fun load(uri: String?, onCompletion: () -> Unit, onError: (String) -> Unit) = AdhanPreviewState(available = true)
        override fun toggle() = AdhanPreviewState(available = true)
        override fun pause() = AdhanPreviewState(available = true)
        override fun stopAndReset() = AdhanPreviewState(available = true)
        override fun seekTo(positionMs: Int) = AdhanPreviewState(available = true, positionMs = positionMs)
        override fun snapshot() = AdhanPreviewState(available = true)
        override fun release() = Unit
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
        override fun persistDocumentPermission(uri: String) = true
    }
}
