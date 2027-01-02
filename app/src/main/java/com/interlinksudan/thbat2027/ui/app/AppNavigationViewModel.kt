package com.interlinksudan.thbat2027.ui.app

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AppNavigationState(
    val showSettings: Boolean = false,
    val showAdhanDetails: Boolean = false
)

class AppNavigationViewModel : ViewModel() {
    private val _state = MutableStateFlow(AppNavigationState())
    val state: StateFlow<AppNavigationState> = _state.asStateFlow()

    fun openSettings() {
        _state.update { it.copy(showSettings = true, showAdhanDetails = false) }
    }

    fun closeSettings() {
        _state.update { it.copy(showSettings = false) }
    }

    fun openAdhanDetails() {
        _state.update { it.copy(showSettings = false, showAdhanDetails = true) }
    }

    fun closeAdhanDetails() {
        _state.update { it.copy(showAdhanDetails = false) }
    }
}
