package com.interlinksudan.thbat2027.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeSettingsEntryTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingsEntryIsVisibleAndOpensSettingsWhenTapped() {
        var clicks = 0

        composeRule.setContent {
            Row {
                HomeSettingsEntry(dark = true, onClick = { clicks++ })
            }
        }

        composeRule.onNodeWithTag("home_settings_entry").assertIsDisplayed()
        composeRule.onNodeWithText("الإعدادات").assertTextEquals("الإعدادات")
        composeRule.onNodeWithTag("home_settings_entry").performClick()

        composeRule.runOnIdle {
            assertEquals(1, clicks)
        }
    }
}
