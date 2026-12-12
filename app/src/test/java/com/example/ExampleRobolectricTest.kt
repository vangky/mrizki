package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("RunwayLab", appName)
    }

    @Test
    fun `navigate tabs and verify core cockpit model and metrics screens`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("cockpit_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("runway_hero_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_model").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("model_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_metrics").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("metrics_screen").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_cockpit").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pin_baseline_chip").performClick()
        composeTestRule.waitForIdle()
    }
}
