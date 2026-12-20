package com.aliaygor.taptoflip

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

class AdaptiveLayoutTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun menuAndInstructionsRemainUsableAcrossRotation() {
        val activity = compose.activity
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, activity.requestedOrientation)
        compose.onNodeWithText(gameText("OYNA", "LET'S PLAY")).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(gameText("Nasıl oynanır", "How to play")).performScrollTo().performClick()
        compose.onNodeWithText(gameText("ZIPLAYALIM", "LET'S HOP")).performScrollTo().assertIsDisplayed()
        compose.runOnUiThread { activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE }
        compose.waitUntil(10_000) { activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE }
        awaitText(gameText("ZIPLAYALIM", "LET'S HOP"))
        compose.onNodeWithText(gameText("ZIPLAYALIM", "LET'S HOP")).performScrollTo().assertIsDisplayed()
        saveScreenshot("adaptive-instructions-landscape.png")
        compose.onNodeWithText(gameText("GERİ", "BACK")).performScrollTo().performClick()
        compose.onNodeWithText(gameText("OYNA", "LET'S PLAY")).performScrollTo().assertIsDisplayed()
        saveScreenshot("adaptive-menu-landscape.png")
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText(gameText("OYNA", "LET'S PLAY")).performClick()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("Ⅱ").performClick()
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.autoAdvance = true
        compose.onNodeWithText(gameText("DEVAM ET", "RESUME")).assertIsDisplayed()
        compose.onNodeWithText(gameText("ANA MENÜ", "MAIN MENU")).assertIsDisplayed()
        saveScreenshot("adaptive-game-landscape.png")
        compose.runOnUiThread { activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT }
        compose.waitUntil(10_000) { activity.resources.configuration.orientation == Configuration.ORIENTATION_PORTRAIT }
        awaitText(gameText("DEVAM ET", "RESUME"))
        compose.onNodeWithText(gameText("DEVAM ET", "RESUME")).assertIsDisplayed()
        compose.onNodeWithText(gameText("ANA MENÜ", "MAIN MENU")).performScrollTo().performClick()
        awaitText(gameText("OYNA", "LET'S PLAY"))
        compose.onNodeWithText(gameText("OYNA", "LET'S PLAY")).performScrollTo().assertIsDisplayed()
        compose.runOnUiThread { activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    }

    private fun awaitText(text: String) {
        compose.waitUntil(15_000) {
            runCatching { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false)
        }
    }

    private fun saveScreenshot(name: String) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: error("No screenshot")
        File(instrumentation.targetContext.filesDir, name).outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        bitmap.recycle()
    }
}
