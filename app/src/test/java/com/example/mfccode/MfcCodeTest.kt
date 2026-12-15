package com.example.mfccode

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.MfcCodeScreen
import com.example.ui.theme.AtrBookletTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class MfcCodeTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `repository loads all 135 MFC codes across 11 chapters from json asset`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val document = MfcCodeRepository.loadDocument(context)

    assertEquals(135, document.items.size)
    assertEquals(document.items.size, document.items.map { it.id }.toSet().size)

    val chapters = extractMfcChapters(document.items)
    assertEquals(
      listOf(
        "WOW & L/G",
        "DOORS",
        "BOOTS",
        "NAVIGATION",
        "BRAKE",
        "FLT CONTROL",
        "MISC 1",
        "MISC 2",
        "MISC 3",
        "MFC",
        "MISC 4",
      ),
      chapters.map { it.system },
    )
    assertEquals(14, chapters.first { it.system == "MISC 1" }.itemCount)
    assertEquals(12, chapters.first { it.system == "FLT CONTROL" }.itemCount)
    assertEquals(8, chapters.first { it.system == "MISC 4" }.itemCount)
  }

  @Test
  fun `filterMfcItems filters by chapter and multi-token query`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val items = MfcCodeRepository.loadDocument(context).items

    val fltControl = filterMfcItems(items, systemFilter = "FLT CONTROL")
    assertEquals(12, fltControl.size)
    assertTrue(fltControl.all { it.system == "FLT CONTROL" })

    val pinQuery = filterMfcItems(items, query = "23PU")
    assertEquals(1, pinQuery.size)
    assertEquals("MISC_1_3", pinQuery.first().id)
  }

  @Test
  fun `MfcCodeScreen shows chapter menu, opens chapter detail on click, and filters items`() {
    composeTestRule.setContent {
      AtrBookletTheme {
        MfcCodeScreen(onBack = {})
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("mfc_chapter_list").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("MFC Chapters (11)").assertIsDisplayed()
    composeTestRule.onNodeWithText("Pg.", substring = true).assertDoesNotExist()
    composeTestRule.onNodeWithTag("mfc_chapter_list").performScrollToNode(hasTestTag("mfc_chapter_card_WOW_L_G"))
    composeTestRule.onNodeWithTag("mfc_chapter_card_WOW_L_G").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mfc_chapter_list").performScrollToNode(hasTestTag("mfc_chapter_card_FLT_CONTROL"))
    composeTestRule.onNodeWithTag("mfc_chapter_card_FLT_CONTROL").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mfc_chapter_list").performScrollToNode(hasTestTag("mfc_chapter_card_MISC_1"))
    composeTestRule.onNodeWithTag("mfc_chapter_card_MISC_1").assertIsDisplayed()

    // Click FLT CONTROL chapter and inspect its contents
    composeTestRule.onNodeWithTag("mfc_chapter_list").performScrollToNode(hasTestTag("mfc_chapter_card_FLT_CONTROL"))
    composeTestRule.onNodeWithTag("mfc_chapter_card_FLT_CONTROL").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("FLT CONTROL").assertIsDisplayed()
    composeTestRule.onNodeWithText("12 fault codes").assertIsDisplayed()
    composeTestRule.onNodeWithText("Showing 12 of 12 codes").assertIsDisplayed()
    composeTestRule.onNodeWithText("Pg.", substring = true).assertDoesNotExist()
    composeTestRule.onNodeWithTag("mfc_item_card_FLT_CONTROL_1").assertIsDisplayed()
    composeTestRule.onNodeWithText("TORQUE 1 FAULT").assertIsDisplayed()

    // Filter by code chip C inside FLT CONTROL
    composeTestRule.onNodeWithTag("mfc_code_chip_row").performScrollToNode(hasTestTag("mfc_code_chip_C"))
    composeTestRule.onNodeWithTag("mfc_code_chip_C").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Showing 1 of 12 codes").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mfc_item_card_FLT_CONTROL_C").assertIsDisplayed()

    // Return to chapter menu
    composeTestRule.onNodeWithTag("mfc_detail_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("MFC Chapters (11)").assertIsDisplayed()

    // Global search from menu -> empty state check
    composeTestRule.onNodeWithTag("mfc_search_input").performTextInput("NONEXISTENT_XYZ")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("mfc_empty_state").assertIsDisplayed()
  }
}
