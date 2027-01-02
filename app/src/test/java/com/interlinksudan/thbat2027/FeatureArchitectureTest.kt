package com.interlinksudan.thbat2027

import com.interlinksudan.thbat2027.domain.features.FeatureCatalog
import com.interlinksudan.thbat2027.domain.features.FeatureId
import com.interlinksudan.thbat2027.domain.features.FeatureSectionId
import com.interlinksudan.thbat2027.ui.navigation.RootNavigationViewModel
import com.interlinksudan.thbat2027.ui.navigation.RootTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeatureArchitectureTest {
    @Test
    fun approvedHomeFeaturesExcludeQuranAndSettings() {
        assertEquals(
            listOf(
                FeatureId.PRAYER_TIMES,
                FeatureId.ISLAMIC_OCCASIONS,
                FeatureId.HADITH,
                FeatureId.DUAS,
                FeatureId.ADHKAR,
                FeatureId.QIBLA
            ),
            FeatureCatalog.homeFeatures
        )
        assertFalse(FeatureCatalog.homeFeatures.contains(FeatureId.QURAN))
    }

    @Test
    fun approvedSectionCountsAndOrderAreStable() {
        assertEquals(
            listOf(
                FeatureSectionId.QURAN_READ_ONLY,
                FeatureSectionId.QURAN_READ_AND_LISTEN,
                FeatureSectionId.QURAN_LISTEN_ONLY,
                FeatureSectionId.QURAN_TAFSIR
            ),
            FeatureCatalog.definition(FeatureId.QURAN).sections.map { it.id }
        )
        assertEquals(3, FeatureCatalog.definition(FeatureId.DUAS).sections.size)
        assertEquals(6, FeatureCatalog.definition(FeatureId.ADHKAR).sections.size)
        assertEquals(6, FeatureCatalog.definition(FeatureId.HADITH).sections.size)
    }

    @Test
    fun navigationBackClosesNestedDestinationsBeforeLeavingTab() {
        val navigation = RootNavigationViewModel()
        navigation.selectTab(RootTab.QURAN)
        navigation.openFeature(FeatureId.HADITH)
        navigation.openSection(FeatureSectionId.HADITH_ETHICS)

        assertTrue(navigation.navigateBack())
        assertNull(navigation.state.value.selectedSection)
        assertTrue(navigation.navigateBack())
        assertNull(navigation.state.value.selectedFeature)
        assertEquals(RootTab.HOME, navigation.state.value.selectedTab)
    }

    @Test
    fun backAtHomeRootIsNotConsumed() {
        val navigation = RootNavigationViewModel()
        assertFalse(navigation.navigateBack())
    }
}
