package com.example.alphacallup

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
import com.example.ui.screens.AlphaCallUpScreen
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
class AlphaCallUpTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `repository loads all 421 unique Alpha Call Up entries from asset`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val entries = AlphaCallUpRepository.loadEntries(context)

    assertEquals(421, entries.size)
    assertEquals(421, entries.map { it.alphaCallUp }.toSet().size)

    assertEquals("26AC2", entries.first().alphaCallUp)
    assertEquals("FDAU (DISCRETE)", entries.first().source)
    assertEquals("BUS2_26VAC", entries.first().parameter1)
    assertEquals("24", entries.first().ata)

    assertEquals("YWTSP", entries.last().alphaCallUp)
    assertEquals("YAW_TSURF_POS", entries.last().parameter1)
    assertEquals("27", entries.last().ata)

    val atas = extractAtaChapters(entries)
    assertEquals(
      listOf("0", "21", "23", "24", "27", "28", "29", "30", "31", "32", "33", "34", "36", "45", "61", "70"),
      atas,
    )
  }

  @Test
  fun `searchAlphaCallUpEntries supports ATA filtering and multi-column search`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val entries = AlphaCallUpRepository.loadEntries(context)

    val ata29 = searchAlphaCallUpEntries(entries, "", selectedAta = "29")
    assertEquals(5, ata29.size)
    assertTrue(ata29.all { it.ata == "29" })

    val hydSearch = searchAlphaCallUpEntries(entries, "HYD_BLUE_PR")
    assertEquals(listOf("HYBPR"), hydSearch.map { it.alphaCallUp })

    val prefixFirst = searchAlphaCallUpEntries(entries, "AC1")
    assertTrue(prefixFirst.take(2).map { it.alphaCallUp }.all { it.startsWith("AC1") })
  }

  @Test
  fun `AlphaCallUpScreen renders entries, ATA filter chips, search, and empty state`() {
    composeTestRule.setContent {
      AtrBookletTheme {
        AlphaCallUpScreen(onBack = {})
      }
    }

    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("alpha_call_up_search_input").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithText("421 Alpha Call Up items").assertIsDisplayed()
    composeTestRule.onNodeWithTag("alpha_card_26AC2").assertIsDisplayed()

    composeTestRule
      .onNodeWithTag("alpha_ata_filter_row")
      .performScrollToNode(hasTestTag("alpha_ata_chip_29"))
    composeTestRule.onNodeWithTag("alpha_ata_chip_29").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("5 Alpha Call Up items").assertIsDisplayed()
    composeTestRule.onNodeWithTag("alpha_card_HYBPR").assertIsDisplayed()

    composeTestRule
      .onNodeWithTag("alpha_ata_filter_row")
      .performScrollToNode(hasTestTag("alpha_ata_chip_ALL"))
    composeTestRule.onNodeWithTag("alpha_ata_chip_ALL").performClick()
    composeTestRule.onNodeWithTag("alpha_call_up_search_input").performTextInput("NON_EXISTENT_ALPHA_XYZ")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("alpha_call_up_empty_state").assertIsDisplayed()
  }
}
