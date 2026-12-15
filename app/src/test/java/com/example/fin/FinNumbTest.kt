package com.example.fin

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.ui.screens.FinNumbScreen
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
class FinNumbTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `catalog contains all 143 unique FIN entries across PDF pages 10 to 13`() {
    val entries = FinCatalog.entries
    assertEquals(143, entries.size)
    assertEquals(143, entries.map { it.fin }.toSet().size)

    // Verify page boundaries
    assertEquals(43, entries.count { it.pdfPage == 10 })
    assertEquals(47, entries.count { it.pdfPage == 11 })
    assertEquals(46, entries.count { it.pdfPage == 12 })
    assertEquals(7, entries.count { it.pdfPage == 13 })

    // Spot-check first, boundaries, blank designations, and last entry
    assertEquals("10WK1", entries.first().fin)
    assertEquals("MULTIPURPOSE CONTROL & DISPLAY UNIT, MCDU 1", entries.first().designation)
    assertEquals("1TF1F1", entries[42].fin)
    assertEquals("1TF1G1", entries[43].fin)
    assertEquals("44KF2", entries[89].fin)
    assertEquals("48DA", entries[90].fin)
    assertEquals("ITT-SENSOR-2", entries[135].fin)
    assertEquals("MAGVAR-DB-DU2", entries[136].fin)
    assertEquals("SVS-DB-HMD", entries.last().fin)

    val du2 = entries.first { it.fin == "30WKSW-DU2" }
    val du4 = entries.first { it.fin == "30WKSW-DU4" }
    assertEquals("", du2.designation)
    assertEquals("", du4.designation)
    assertTrue(du2.isRevised)
    assertTrue(du4.isRevised)
  }

  @Test
  fun `searchFinEntries prioritizes prefix matches and supports revised filter`() {
    val mcdu = searchFinEntries(FinCatalog.entries, "MCDU")
    assertEquals(listOf("10WK1", "10WK2"), mcdu.map { it.fin })

    val pitot = searchFinEntries(FinCatalog.entries, "PITOT")
    assertEquals(listOf("48DA", "55DA"), pitot.map { it.fin })

    val revisedOnly = searchFinEntries(FinCatalog.entries, "", FinFilter.REVISED)
    assertEquals(FinCatalog.revisedCount, revisedOnly.size)
    assertTrue(revisedOnly.all { it.isRevised })
  }

  @Test
  fun `FinNumbScreen filters by search query, revision chip, and handles empty state`() {
    composeTestRule.setContent {
      AtrBookletTheme {
        FinNumbScreen(onBack = {})
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("143 FIN items").assertIsDisplayed()
    composeTestRule.onNodeWithTag("fin_card_10WK1").assertIsDisplayed()

    composeTestRule.onNodeWithTag("fin_filter_revised").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("fin_card_191TU").assertIsDisplayed()

    composeTestRule.onNodeWithTag("fin_filter_all").performClick()
    composeTestRule.onNodeWithTag("fin_numb_search_input").performTextInput("EFVS")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("fin_card_7FH").assertIsDisplayed()
    composeTestRule.onNodeWithText("ENHANCED FLIGHT VISION SYSTEM (EFVS) CONTROL PANEL").assertIsDisplayed()

    composeTestRule.onNodeWithTag("fin_numb_clear_search").performClick()
    composeTestRule.onNodeWithTag("fin_numb_search_input").performTextInput("NON_EXISTENT_FIN_XYZ")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("fin_numb_empty_state").assertIsDisplayed()
  }
}
