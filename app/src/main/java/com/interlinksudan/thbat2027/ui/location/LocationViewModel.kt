package com.interlinksudan.thbat2027.ui.location

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.interlinksudan.thbat2027.data.location.DeviceLocationResult
import com.interlinksudan.thbat2027.data.location.LocationLookup
import com.interlinksudan.thbat2027.data.location.LocationRepository
import com.interlinksudan.thbat2027.data.location.LocationDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LocationUiState(
    val loading: Boolean = false,
    val message: String = "",
    val result: DeviceLocationResult? = null
)

class LocationViewModel(private val repository: LocationDataSource) : ViewModel() {
    private val _state = MutableStateFlow(LocationUiState())
    val state: StateFlow<LocationUiState> = _state.asStateFlow()

    fun fetchCurrentLocation(hasFineLocation: Boolean) {
        if (_state.value.loading) return
        _state.update { it.copy(loading = true, message = "جارٍ تحديد موقعك...", result = null) }
        viewModelScope.launch {
            val result = repository.resolveCurrentLocation(hasFineLocation)
            _state.value = when (result) {
                is LocationLookup.Success -> LocationUiState(
                    loading = false,
                    message = result.value.areaLabel?.let { "تم تحديد المنطقة: $it. المواقيت محسوبة على إحداثياتك الفعلية." }
                        ?: "تم اعتماد إحداثياتك الفعلية، لكن تعذّر الحصول على اسم الحي أو المنطقة.",
                    result = result.value
                )
                LocationLookup.Disabled -> LocationUiState(false, "خدمة الموقع مغلقة. شغّلها من إعدادات الهاتف ثم حاول مجدداً.")
                LocationLookup.Unavailable -> LocationUiState(false, "تعذّر تحديد الموقع الآن. تحقق من تشغيل خدمة الموقع أو اختر المدينة يدوياً.")
                is LocationLookup.Failed -> LocationUiState(false, result.reason)
            }
        }
    }

    fun clearResult() {
        _state.update { it.copy(result = null) }
    }
}

class LocationViewModelFactory(private val applicationContext: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(LocationViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return LocationViewModel(LocationRepository(applicationContext)) as T
    }
}
