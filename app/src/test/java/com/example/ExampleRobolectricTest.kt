package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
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
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Master Calculator", appName)
    }

    @Test
    fun `perform calculation and toggle scientific mode`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("key_7").performClick()
        composeRule.onNodeWithTag("key_plus").performClick()
        composeRule.onNodeWithTag("key_8").performClick()
        composeRule.onNodeWithTag("key_equals").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("15").assertIsDisplayed()

        composeRule.onNodeWithTag("key_sci").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sci_sin").assertIsDisplayed()
    }
}
