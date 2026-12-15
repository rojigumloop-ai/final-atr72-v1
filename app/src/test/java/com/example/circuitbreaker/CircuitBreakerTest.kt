package com.example.circuitbreaker

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.example.ui.screens.CircuitBreakerScreen
import com.example.ui.theme.AtrBookletTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class CircuitBreakerTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `circuit breaker dataset loads all 438 entries and exact VU panel counts`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val entries = CircuitBreakerRepository.loadEntries(context)

    assertEquals(438, entries.size)
    assertEquals("A/SKID/INBD WHL CTL", entries.first().acronym)
    assertEquals("121", entries.first().vu)
    assertEquals("1GG", entries.first().fin)
    assertEquals("F5", entries.first().position)
    assertEquals("A", entries.first().section)

    assertEquals("WIPER/F/O", entries.last().acronym)
    assertEquals("122", entries.last().vu)
    assertEquals("2DB", entries.last().fin)
    assertEquals("P6", entries.last().position)
    assertEquals("W", entries.last().section)

    val vuPanels = extractVuPanels(entries)
    assertEquals(
      listOf("21", "121", "122", "124", "125", "126", "127", "128", "129", "130"),
      vuPanels.map { it.vu },
    )
    assertEquals(95, vuPanels.first { it.vu == "21" }.count)
    assertEquals(79, vuPanels.first { it.vu == "121" }.count)
    assertEquals(179, vuPanels.first { it.vu == "122" }.count)
    assertEquals(13, vuPanels.first { it.vu == "130" }.count)

    val sections = extractSections(entries)
    assertEquals(18, sections.size)
    assertEquals(
      listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "L", "M", "N", "O", "P", "R", "S", "T", "W"),
      sections,
    )
  }

  @Test
  fun `searchCircuitBreakers supports multi-term query, FIN, position, VU, and section filters`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val entries = CircuitBreakerRepository.loadEntries(context)

    val fuelPump = searchCircuitBreakers(entries, "fuel pump")
    assertTrue(fuelPump.isNotEmpty())
    assertTrue(fuelPump.all { it.acronym.contains("FUEL", ignoreCase = true) && it.acronym.contains("PUMP", ignoreCase = true) })

    val byFin = searchCircuitBreakers(entries, "1QA")
    assertTrue(byFin.any { it.fin == "1QA" })

    val byVu = searchCircuitBreakers(entries, "", selectedVu = "128")
    assertEquals(3, byVu.size)

    val byVuAndLetter = searchCircuitBreakers(entries, "", selectedVu = "21", selectedSection = "W")
    assertTrue(byVuAndLetter.all { it.vu == "21" && it.section == "W" })
  }

  @Test
  fun `panel map drawable is decoded cleanly with transparent background`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val bitmap =
      BitmapFactory.decodeResource(context.resources, R.drawable.circuit_breaker_panel_map)
    assertNotNull(bitmap)
    assertEquals(793, bitmap.width)
    assertEquals(484, bitmap.height)
    assertEquals(0, android.graphics.Color.alpha(bitmap.getPixel(0, 0)))
    assertEquals(255, android.graphics.Color.alpha(bitmap.getPixel(100, 240)))
  }

  @Test
  fun `CircuitBreakerScreen hides letter filter chips, shows panel map below search, and filters by VU and query`() {
    var backPressed = false

    composeTestRule.setContent {
      AtrBookletTheme {
        CircuitBreakerScreen(
          onBack = { backPressed = true },
        )
      }
    }

    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("cb_search_input").fetchSemanticsNodes().isNotEmpty()
    }

    composeTestRule.onNodeWithText("ATR72-600").assertIsDisplayed()
    composeTestRule.onNodeWithText("Showing 438 of 438 circuit breakers").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cb_letter_filter_row").assertDoesNotExist()
    composeTestRule.onNodeWithTag("cb_letter_chip_A").assertDoesNotExist()

    val searchBottom =
      composeTestRule.onNodeWithTag("cb_search_input").fetchSemanticsNode().boundsInRoot.bottom
    val bannerNode = composeTestRule.onNodeWithTag("cb_panel_map_banner")
    bannerNode.assertIsDisplayed()
    val bannerImageNode =
      composeTestRule.onNodeWithTag("cb_panel_map_banner_image", useUnmergedTree = true)
    bannerImageNode.assertIsDisplayed()
    val bannerTop = bannerNode.fetchSemanticsNode().boundsInRoot.top
    assertTrue(bannerTop >= searchBottom)

    composeTestRule.onNodeWithTag("cb_list").performScrollToNode(hasTestTag("cb_table_header"))
    composeTestRule.onNodeWithTag("cb_table_header").assertIsDisplayed()
    composeTestRule.onNodeWithText("PANEL").assertIsDisplayed()
    composeTestRule.onNodeWithText("DESIGNATION").assertIsDisplayed()
    composeTestRule.onNodeWithText("FIN").assertIsDisplayed()
    composeTestRule.onNodeWithText("LOCATION").assertIsDisplayed()

    composeTestRule.onNodeWithTag("cb_list").performScrollToNode(hasTestTag("cb_card_121_1GG_F5"))
    composeTestRule.onNodeWithTag("cb_card_121_1GG_F5").assertIsDisplayed()

    // Open zoomable panel map dialog
    composeTestRule.onNodeWithTag("cb_map_toggle_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cb_panel_map_image").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cb_map_close_button").performClick()
    composeTestRule.waitForIdle()

    // Filter by VU 128 (3 items)
    composeTestRule.onNodeWithTag("cb_vu_filter_row").performScrollToNode(hasTestTag("cb_vu_chip_128"))
    composeTestRule.onNodeWithTag("cb_vu_chip_128").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Showing 3 of 438 circuit breakers").assertIsDisplayed()

    // Reset filters
    composeTestRule.onNodeWithTag("cb_reset_filters").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Showing 438 of 438 circuit breakers").assertIsDisplayed()

    // Search WIPER by FIN 2DB
    composeTestRule.onNodeWithTag("cb_search_input").performTextInput("2DB")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cb_card_122_2DB_P6").assertIsDisplayed()
    composeTestRule.onNodeWithText("122VU").assertIsDisplayed()
    composeTestRule.onNodeWithText("WIPER/F/O").assertIsDisplayed()
    composeTestRule.onNodeWithText("P6").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cb_card_122_2DB_P6").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Copied 2DB (122VU · P6)").assertIsDisplayed()

    composeTestRule.onNodeWithTag("cb_back_button").performClick()
    assertTrue(backPressed)
  }

  @Test
  fun `all circuit breaker entries map to valid ATA chapters and support ATA sorting and filtering`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val entries = CircuitBreakerRepository.loadEntries(context)

    assertTrue(entries.all { it.ataCode.isNotBlank() && it.ataCode != "99" && it.ataTitle.isNotBlank() })

    val byFin = entries.associateBy { it.fin }
    assertEquals("32", byFin.getValue("1GG").ataCode)
    assertEquals("24", byFin.getValue("1XB").ataCode)
    assertEquals("36", byFin.getValue("1HA").ataCode)
    assertEquals("21", byFin.getValue("4HH").ataCode)
    assertEquals("30", byFin.getValue("2DB").ataCode)
    assertEquals("22", byFin.getValue("6CA").ataCode)
    assertEquals("70", byFin.getValue("1JH").ataCode)
    assertEquals("61", byFin.getValue("65KH").ataCode)
    assertEquals("70", byFin.getValue("22KH").ataCode)
    assertEquals("23", byFin.getValue("15XA").ataCode)

    val ataChapters = extractCbAtaChapters(entries)
    assertEquals(438, ataChapters.sumOf { it.count })
    val ata32Count = ataChapters.first { it.code == "32" }.count
    assertEquals(8, ata32Count)

    val sortedByAta =
      searchCircuitBreakers(
        entries = entries,
        query = "",
        sortMode = CircuitBreakerSortMode.ATA_CHAPTER,
      )
    assertEquals(438, sortedByAta.size)
    assertEquals(ataChapters.first().code, sortedByAta.first().ataCode)
    val numericAtas = sortedByAta.map { it.ataCode.toInt() }
    assertEquals(numericAtas.sorted(), numericAtas)

    val sortedByVu =
      searchCircuitBreakers(
        entries = entries,
        query = "",
        sortMode = CircuitBreakerSortMode.PANEL_VU,
      )
    assertEquals("21", sortedByVu.first().vu)
    assertEquals("130", sortedByVu.last().vu)

    val ata32Entries =
      searchCircuitBreakers(
        entries = entries,
        query = "",
        selectedAta = "32",
        sortMode = CircuitBreakerSortMode.ATA_CHAPTER,
      )
    assertEquals(8, ata32Entries.size)
    assertTrue(ata32Entries.all { it.ataCode == "32" })
  }

  @Test
  fun `CircuitBreakerScreen supports sort by ATA Chapter and ATA filtering`() {
    composeTestRule.setContent {
      AtrBookletTheme {
        CircuitBreakerScreen(
          onBack = {},
        )
      }
    }

    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("cb_sort_button").fetchSemanticsNodes().isNotEmpty()
    }

    // Verify Sort chip shows default label and A-Z option is removed
    composeTestRule.onNodeWithText("Sort").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cb_sort_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cb_sort_option_az").assertDoesNotExist()
    composeTestRule.onNodeWithTag("cb_sort_option_ata").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("cb_ata_chip_row").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cb_list").performScrollToNode(hasTestTag("cb_ata_group_21"))
    composeTestRule.onNodeWithTag("cb_ata_group_21").assertIsDisplayed()

    // Filter to ATA 32 using quick chip row
    composeTestRule.onNodeWithTag("cb_ata_chip_row").performScrollToNode(hasTestTag("cb_ata_chip_32"))
    composeTestRule.onNodeWithTag("cb_ata_chip_32").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Showing 8 of 438 circuit breakers").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cb_ata_group_32").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cb_card_121_1GG_F5").assertIsDisplayed()

    // Reset filter and confirm full count returns while staying sorted by ATA
    composeTestRule.onNodeWithTag("cb_reset_filters").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Showing 438 of 438 circuit breakers").assertIsDisplayed()

    // Filter via ATA dropdown menu
    composeTestRule.onNodeWithTag("cb_ata_filter_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cb_ata_option_32").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Showing 8 of 438 circuit breakers").assertIsDisplayed()
  }
}
