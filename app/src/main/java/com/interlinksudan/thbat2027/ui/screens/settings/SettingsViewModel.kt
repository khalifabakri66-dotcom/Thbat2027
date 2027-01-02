package com.interlinksudan.thbat2027.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.interlinksudan.thbat2027.data.City
import com.interlinksudan.thbat2027.data.adhan.AdhanPreviewController
import com.interlinksudan.thbat2027.data.adhan.AdhanPreviewDataSource
import com.interlinksudan.thbat2027.data.adhan.AdhanPreviewState
import com.interlinksudan.thbat2027.data.settings.SettingsRepository
import com.interlinksudan.thbat2027.data.settings.SettingsDataSource
import com.interlinksudan.thbat2027.data.settings.SettingsSnapshot
import com.interlinksudan.thbat2027.notifications.PrayerAlerts.PrayerAlertMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * يحتفظ بحالة الإعدادات ويعالج أحداث المستخدم.
 * لا يحتوي على Activity أو عناصر Compose.
 */
class SettingsViewModel(
    private val repository: SettingsDataSource,
    private val audioPreviewController: AdhanPreviewDataSource? = null
) : ViewModel() {
    private val _audioPreviewState = MutableStateFlow(AdhanPreviewState())
    val audioPreviewState: StateFlow<AdhanPreviewState> = _audioPreviewState.asStateFlow()

    private fun loadAudioPreview(uri: String?) {
        val controller = audioPreviewController ?: return
        val loaded = controller.load(
            uri,
            onCompletion = { _audioPreviewState.value = controller.snapshot().copy(positionMs = 0, isPlaying = false) },
            onError = { message -> _audioPreviewState.update { it.copy(isPlaying = false, message = message) } }
        )
        _audioPreviewState.value = loaded
    }

    private val _state = MutableStateFlow(repository.load())
    val state: StateFlow<SettingsSnapshot> = _state.asStateFlow()

    init {
        loadAudioPreview(_state.value.adhanAudioUri)
        if (audioPreviewController != null) {
            viewModelScope.launch {
                while (isActive) {
                    if (_audioPreviewState.value.isPlaying) {
                        _audioPreviewState.value = audioPreviewController.snapshot()
                    }
                    delay(250L)
                }
            }
        }
    }

    fun toggleAudioPreview() {
        _audioPreviewState.value = audioPreviewController?.toggle() ?: AdhanPreviewState(message = "معاينة الصوت غير متاحة.")
    }

    fun stopAudioPreview() {
        _audioPreviewState.value = audioPreviewController?.stopAndReset() ?: AdhanPreviewState()
    }

    fun seekAudioPreview(positionMs: Int) {
        _audioPreviewState.value = audioPreviewController?.seekTo(positionMs) ?: AdhanPreviewState()
    }

    fun selectCity(city: City) {
        repository.saveCity(city)
        _state.update { it.copy(city = city) }
    }

    fun setDeviceLocation(city: City, latitude: Double, longitude: Double) {
        val savedCity = repository.saveDeviceLocation(city, latitude, longitude)
        _state.update { it.copy(city = savedCity) }
    }

    fun setDark(enabled: Boolean) {
        repository.saveDark(enabled)
        _state.update { it.copy(dark = enabled) }
    }

    fun setFont(name: String) {
        repository.saveFont(name)
        _state.update { it.copy(fontName = name) }
    }

    fun setFontScale(scale: Float) {
        val normalized = scale.coerceIn(0.8f, 1.4f)
        repository.saveFontScale(normalized)
        _state.update { it.copy(fontScale = normalized) }
    }

    fun setStatusNotifications(enabled: Boolean) {
        val currentCity = _state.value.city
        repository.saveStatusNotifications(enabled, currentCity)
        _state.update { it.copy(statusNotificationsEnabled = enabled) }
    }

    fun setPrayerMode(prayerName: String, mode: PrayerAlertMode) {
        repository.savePrayerMode(prayerName, mode, _state.value.city)
        _state.update { it.copy(prayerModes = it.prayerModes + (prayerName to mode)) }
    }

    fun setAdhanAudioUri(uri: String?) {
        repository.saveAdhanAudioUri(uri)
        _state.update { it.copy(adhanAudioUri = uri) }
        loadAudioPreview(uri)
    }

    fun setAdhanScreenMedia(uri: String?, type: String?) {
        repository.saveAdhanScreenMedia(uri, type)
        _state.update { it.copy(adhanScreenMediaUri = uri, adhanScreenMediaType = type) }
    }

    override fun onCleared() {
        audioPreviewController?.release()
        super.onCleared()
    }

    fun isFirstRunLocationProcessed() = repository.isFirstRunLocationProcessed()
    fun isFirstRunLocationPrompted() = repository.isFirstRunLocationPrompted()
    fun markFirstRunLocationProcessed() = repository.markFirstRunLocationProcessed()
    fun markFirstRunLocationPrompted() = repository.markFirstRunLocationPrompted()
    fun isFirstRunNotificationsPrompted() = repository.isFirstRunNotificationsPrompted()
    fun markFirstRunNotificationsPrompted() = repository.markFirstRunNotificationsPrompted()

    fun refreshStatusNotifications() {
        _state.update { it.copy(statusNotificationsEnabled = repository.load().statusNotificationsEnabled) }
    }
}

class SettingsViewModelFactory(
    private val applicationContext: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return SettingsViewModel(SettingsRepository(applicationContext), AdhanPreviewController(applicationContext)) as T
    }
}
