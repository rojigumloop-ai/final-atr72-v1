package com.example.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntSize
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.ui.theme.AtrBookletTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class SmartCockpitScreenTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `smart cockpit drawable preserves original 2898x4096 resolution`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeResource(context.resources, R.drawable.smart_cockpit_atr72_600, options)
    assertEquals(2898, options.outWidth)
    assertEquals(4096, options.outHeight)
  }

  @Test
  fun `pan bounds follow actually visible fitted image dimensions`() {
    // Portrait container (1000 x 2000) with 2898 x 4096 portrait image -> width-fitted (1000 x 1413.39)
    val portraitBoundsAt120 =
      calculateSmartCockpitPanBounds(
        containerSize = IntSize(1000, 2000),
        intrinsicSize = Size(2898f, 4096f),
        scale = 1.2f,
      )
    assertEquals(100f, portraitBoundsAt120.x, 0.5f)
    // At 1.2x, fittedHeight * 1.2 = 1696 < 2000 so vertical pan must stay 0
    assertEquals(0f, portraitBoundsAt120.y, 0.01f)

    // Landscape container (2000 x 1000) -> height-fitted (707.52 x 1000)
    val landscapeBoundsAt120 =
      calculateSmartCockpitPanBounds(
        containerSize = IntSize(2000, 1000),
        intrinsicSize = Size(2898f, 4096f),
        scale = 1.2f,
      )
    // At 1.2x, fittedWidth * 1.2 = 849 < 2000 so horizontal pan must stay 0
    assertEquals(0f, landscapeBoundsAt120.x, 0.01f)
    assertEquals(100f, landscapeBoundsAt120.y, 0.5f)

    // At 8x zoom, clamped offset cannot exceed calculated bounds
    val maxAt8x =
      calculateSmartCockpitPanBounds(
        containerSize = IntSize(1000, 2000),
        intrinsicSize = Size(2898f, 4096f),
        scale = 8f,
      )
    val clamped =
      clampSmartCockpitOffset(
        offset = Offset(99999f, -99999f),
        containerSize = IntSize(1000, 2000),
        intrinsicSize = Size(2898f, 4096f),
        scale = 8f,
      )
    assertEquals(maxAt8x.x, clamped.x, 0.01f)
    assertEquals(-maxAt8x.y, clamped.y, 0.01f)
  }

  @Test
  fun `zoom buttons double tap and reset support up to 8x zoom`() {
    composeTestRule.setContent {
      AtrBookletTheme {
        SmartCockpitScreen(onBack = {})
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("smart_cockpit_image").assertIsDisplayed()
    composeTestRule.onNodeWithText("Zoom 100%").assertIsDisplayed()
    composeTestRule.onNodeWithTag("smart_cockpit_zoom_out").assertIsNotEnabled()
    composeTestRule.onNodeWithTag("smart_cockpit_zoom_in").assertIsEnabled()

    // Double-tap zooms in to 300%
    composeTestRule.onNodeWithTag("smart_cockpit_image").performTouchInput { doubleClick() }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Zoom 300%").assertIsDisplayed()
    composeTestRule.onNodeWithTag("smart_cockpit_zoom_out").assertIsEnabled()

    // Zoom in with + button until 800% (10 steps of +50% from 300%)
    repeat(10) {
      composeTestRule.onNodeWithTag("smart_cockpit_zoom_in").performClick()
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Zoom 800%").assertIsDisplayed()
    composeTestRule.onNodeWithTag("smart_cockpit_zoom_in").assertIsNotEnabled()

    // Zoom out once -> 750%
    composeTestRule.onNodeWithTag("smart_cockpit_zoom_out").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Zoom 750%").assertIsDisplayed()

    // Reset button returns to 100%
    composeTestRule.onNodeWithTag("smart_cockpit_reset_zoom").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Zoom 100%").assertIsDisplayed()
    composeTestRule.onNodeWithTag("smart_cockpit_zoom_out").assertIsNotEnabled()
  }
}
