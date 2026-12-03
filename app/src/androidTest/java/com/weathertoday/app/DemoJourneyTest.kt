package com.weathertoday.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class DemoJourneyTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun demoDashboardUsesGlobalTemperaturePreference() {
        compose.onNodeWithText("Settings").performClick()
        compose.onNodeWithContentDescription("Fahrenheit").performClick()
        compose.onNodeWithContentDescription("Demo mode").performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Demo Mode · Sunny Bengaluru").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Home").performClick()
        compose.onAllNodesWithText("81°F").onFirst().assertIsDisplayed()
        compose.onNodeWithText("Forecast charts").performClick()
        compose.onNodeWithText("Forecast trends").assertIsDisplayed()
        compose.onNodeWithText("Settings").performClick()
        compose.onNodeWithContentDescription("Demo mode").performClick()
        compose.onNodeWithContentDescription("Celsius").performClick()
    }
}
