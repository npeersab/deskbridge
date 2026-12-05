package io.github.npeersab.deskbridge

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
@Config(sdk = [35])
class DeskBridgeAppTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("DeskBridge", appName)
    }

    @Test
    fun `deskbridge renders touchpad and switches to keyboard and macros tabs`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("precision_touchpad_surface").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_keyboard").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mod_ctrl_chip").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_macros").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Media & Volume").assertIsDisplayed()
    }
}
