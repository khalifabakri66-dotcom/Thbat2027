package com.interlinksudan.thbat2027.ui.navigation

import androidx.lifecycle.ViewModel
import com.interlinksudan.thbat2027.domain.features.FeatureId
import com.interlinksudan.thbat2027.domain.features.FeatureSectionId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The three persistent root destinations. Their visual order is handled by the RTL UI. */
enum class RootTab {
    HOME,
    QURAN,
    SETTINGS
}

data class RootNavigationState(
    val selectedTab: RootTab = RootTab.HOME,
    val selectedFeature: FeatureId? = null,
    val selectedSection: FeatureSectionId? = null
) {
    val isFeatureDetailOpen: Boolean get() = selectedFeature != null
}

class RootNavigationViewModel : ViewModel() {
    private val _state = MutableStateFlow(RootNavigationState())
    val state: StateFlow<RootNavigationState> = _state.asStateFlow()

    fun selectTab(tab: RootTab) {
        _state.update {
            RootNavigationState(selectedTab = tab)
        }
    }

    fun openFeature(feature: FeatureId) {
        _state.update {
            it.copy(selectedTab = RootTab.HOME, selectedFeature = feature, selectedSection = null)
        }
    }

    fun openSection(section: FeatureSectionId) {
        _state.update { current ->
            if (current.selectedFeature == null) current
            else current.copy(selectedSection = section)
        }
    }

    fun closeSection() {
        _state.update { it.copy(selectedSection = null) }
    }

    fun closeFeature() {
        _state.update { it.copy(selectedFeature = null, selectedSection = null) }
    }

    fun navigateBack(): Boolean {
        val current = _state.value
        return when {
            current.selectedSection != null -> {
                closeSection()
                true
            }
            current.selectedFeature != null -> {
                closeFeature()
                true
            }
            current.selectedTab != RootTab.HOME -> {
                selectTab(RootTab.HOME)
                true
            }
            else -> false
        }
    }
}
