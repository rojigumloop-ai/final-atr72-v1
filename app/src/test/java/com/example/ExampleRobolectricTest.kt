package com.example

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.abbreviations.ui.AbbreviationsApp
import com.example.abbreviations.ui.theme.AbbreviationsTheme
import com.example.cdl.ui.CdlApp
import com.example.cdl.ui.theme.CdlTheme
import com.example.fuelguide.FuelGuideApp
import com.example.ui.screens.AlphaCallUpScreen
import com.example.ui.screens.CircuitBreakerScreen
import com.example.ui.screens.FinNumbScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.MfcCodeScreen
import com.example.ui.screens.SmartCockpitScreen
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
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("ATR Booklet", appName)
  }

  @Test
  fun `landing aircraft cover has transparent background and opaque fuselage`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.atr72_cover)
    assertEquals(1271, bitmap.width)
    assertEquals(423, bitmap.height)
    assertEquals(0, Color.alpha(bitmap.getPixel(0, 0)))
    assertEquals(0, Color.alpha(bitmap.getPixel(300, 390)))
    assertEquals(255, Color.alpha(bitmap.getPixel(420, 265)))
  }

  @Test
  fun `landing page replaces System with Circuit Breaker and navigates across all menus`() {
    var currentScreen by mutableStateOf("landing")

    composeTestRule.setContent {
      AtrBookletTheme {
        when (currentScreen) {
          "landing" -> {
            LandingScreen(
              onOpenCircuitBreaker = { currentScreen = "circuit_breaker" },
              onOpenSmartCockpit = { currentScreen = "smart_cockpit" },
              onOpenCdl = { currentScreen = "cdl" },
              onOpenFinNumb = { currentScreen = "fin_numb" },
              onOpenAlphaCallUp = { currentScreen = "alpha_call_up" },
              onOpenAbbreviations = { currentScreen = "abbreviations" },
              onOpenMfcCode = { currentScreen = "mfc_code" },
              onOpenFuelTroubleshooting = { currentScreen = "fuel_troubleshooting" },
            )
          }
          "circuit_breaker" -> {
            CircuitBreakerScreen(
              onBack = { currentScreen = "landing" },
            )
          }
          "smart_cockpit" -> {
            SmartCockpitScreen(
              onBack = { currentScreen = "landing" },
            )
          }
          "cdl" -> {
            CdlTheme {
              CdlApp(
                onExitCdl = { currentScreen = "landing" },
              )
            }
          }
          "fin_numb" -> {
            FinNumbScreen(
              onBack = { currentScreen = "landing" },
            )
          }
          "alpha_call_up" -> {
            AlphaCallUpScreen(
              onBack = { currentScreen = "landing" },
            )
          }
          "abbreviations" -> {
            AbbreviationsTheme {
              AbbreviationsApp(
                onBack = { currentScreen = "landing" },
              )
            }
          }
          "mfc_code" -> {
            MfcCodeScreen(
              onBack = { currentScreen = "landing" },
            )
          }
          "fuel_troubleshooting" -> {
            FuelGuideApp(
              onBackToMenu = { currentScreen = "landing" },
            )
          }
        }
      }
    }

    composeTestRule.waitForIdle()
    // 1. Verify initial landing screen shows aircraft image, ATR 72-600, ATR QUICK REFFERENCE, and menu buttons
    val imageNode = composeTestRule.onNodeWithTag("landing_aircraft_image").performScrollTo()
    val titleNode = composeTestRule.onNodeWithText("ATR 72-600").performScrollTo()
    val subtitleNode = composeTestRule.onNodeWithText("ATR QUICK REFFERENCE").performScrollTo()
    imageNode.assertIsDisplayed()
    titleNode.assertIsDisplayed()
    subtitleNode.assertIsDisplayed()
    val imageBottom = imageNode.fetchSemanticsNode().boundsInRoot.bottom
    val titleTop = titleNode.fetchSemanticsNode().boundsInRoot.top
    val titleBottom = titleNode.fetchSemanticsNode().boundsInRoot.bottom
    val subtitleTop = subtitleNode.fetchSemanticsNode().boundsInRoot.top
    assertTrue(imageBottom <= titleTop)
    assertTrue(titleBottom <= subtitleTop)

    composeTestRule.onNodeWithTag("landing_booklet_button").assertDoesNotExist()
    composeTestRule.onNodeWithText("Booklet").assertDoesNotExist()
    composeTestRule.onNodeWithTag("landing_system_button").assertDoesNotExist()
    composeTestRule.onNodeWithText("System").assertDoesNotExist()

    val cbNode = composeTestRule.onNodeWithTag("landing_circuit_breaker_button").performScrollTo()
    cbNode.assertIsDisplayed()
    composeTestRule.onNodeWithText("Circuit Breaker").assertIsDisplayed()
    val smartCockpitNode =
      composeTestRule.onNodeWithTag("landing_smart_cockpit_button").performScrollTo()
    smartCockpitNode.assertIsDisplayed()
    val cdlNode = composeTestRule.onNodeWithTag("landing_cdl_button").performScrollTo()
    cdlNode.assertIsDisplayed()
    val finNumbNode = composeTestRule.onNodeWithTag("landing_fin_numb_button").performScrollTo()
    finNumbNode.assertIsDisplayed()
    composeTestRule.onNodeWithText("Fin Numb").assertIsDisplayed()
    val alphaCallUpNode =
      composeTestRule.onNodeWithTag("landing_alpha_call_up_button").performScrollTo()
    alphaCallUpNode.assertIsDisplayed()
    composeTestRule.onNodeWithText("Alpha Call Up").assertIsDisplayed()
    val abbrevNode = composeTestRule.onNodeWithTag("landing_abbreviations_button").performScrollTo()
    abbrevNode.assertIsDisplayed()
    composeTestRule.onNodeWithText("Abbreviations").assertIsDisplayed()
    val mfcCodeNode = composeTestRule.onNodeWithTag("landing_mfc_code_button").performScrollTo()
    mfcCodeNode.assertIsDisplayed()
    composeTestRule.onNodeWithText("MFC Code").assertIsDisplayed()

    val cbBottom = cbNode.fetchSemanticsNode().boundsInRoot.bottom
    val cockpitTop = smartCockpitNode.fetchSemanticsNode().boundsInRoot.top
    val cdlBottom = cdlNode.fetchSemanticsNode().boundsInRoot.bottom
    val finTop = finNumbNode.fetchSemanticsNode().boundsInRoot.top
    val finBottom = finNumbNode.fetchSemanticsNode().boundsInRoot.bottom
    val alphaTop = alphaCallUpNode.fetchSemanticsNode().boundsInRoot.top
    val alphaBottom = alphaCallUpNode.fetchSemanticsNode().boundsInRoot.bottom
    val abbrevTop = abbrevNode.fetchSemanticsNode().boundsInRoot.top
    val abbrevBottom = abbrevNode.fetchSemanticsNode().boundsInRoot.bottom
    val mfcTop = mfcCodeNode.fetchSemanticsNode().boundsInRoot.top
    assertTrue(cbBottom <= cockpitTop)
    assertTrue(cdlBottom <= finTop)
    assertTrue(finBottom <= alphaTop)
    assertTrue(alphaBottom <= abbrevTop)
    assertTrue(abbrevBottom <= mfcTop)

    // Verify Circuit Breaker navigation opens 438-item list from HTML dataset, filters, and returns cleanly
    cbNode.performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("cb_search_input").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithText("ATR72-600").assertIsDisplayed()
    composeTestRule.onNodeWithText("Showing 438 of 438 circuit breakers").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cb_panel_map_banner").assertIsDisplayed()
    composeTestRule
      .onNodeWithTag("cb_panel_map_banner_image", useUnmergedTree = true)
      .assertIsDisplayed()
    composeTestRule.onNodeWithTag("cb_letter_filter_row").assertDoesNotExist()
    composeTestRule.onNodeWithTag("cb_search_input").performTextInput("WIPER/F/O")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cb_card_122_2DB_P6").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cb_back_button").performClick()
    composeTestRule.waitForIdle()

    // Verify Alpha Call Up navigation opens list from HTML dataset and returns cleanly
    composeTestRule.onNodeWithTag("landing_alpha_call_up_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("alpha_call_up_search_input").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithText("421 Alpha Call Up items").assertIsDisplayed()
    composeTestRule.onNodeWithTag("alpha_card_26AC2").assertIsDisplayed()
    composeTestRule.onNodeWithTag("alpha_call_up_search_input").performTextInput("YWTSP")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("alpha_card_YWTSP").assertIsDisplayed()
    composeTestRule.onNodeWithTag("alpha_call_up_back_button").performClick()
    composeTestRule.waitForIdle()

    // Verify Fin Numb navigation opens list from Annex 1 pages 10-13 and returns cleanly
    composeTestRule.onNodeWithTag("landing_fin_numb_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("143 FIN items").assertIsDisplayed()
    composeTestRule.onNodeWithTag("fin_card_10WK1").assertIsDisplayed()
    composeTestRule.onNodeWithTag("fin_numb_search_input").performTextInput("MAGVAR")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("fin_card_MAGVAR-DB-DU2").assertIsDisplayed()
    composeTestRule.onNodeWithTag("fin_numb_back_button").performClick()
    composeTestRule.waitForIdle()

    // Verify Abbreviations navigation opens English dictionary with JSON data, search, and back
    composeTestRule.onNodeWithTag("landing_abbreviations_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Abbreviations").assertIsDisplayed()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("abbrev_search_input").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("abbrev_search_input").performTextInput("AC")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("abbrev_card_AC").assertIsDisplayed()
    composeTestRule.onNodeWithText("Alternate Current").assertIsDisplayed()
    composeTestRule.onNodeWithTag("abbrev_back_button").performClick()
    composeTestRule.waitForIdle()

    // Verify CDL 72-600 navigation and core flow (column-table UI)
    composeTestRule.onNodeWithTag("landing_cdl_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("CDL 72-600").assertIsDisplayed()
    composeTestRule.onNodeWithText("ATA Chapters").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cdl_chapter_table_header").assertIsDisplayed()
    composeTestRule.onNodeWithText("ATA").assertIsDisplayed()
    composeTestRule.onNodeWithText("CHAPTER").assertIsDisplayed()
    composeTestRule.onNodeWithText("ITEMS").assertIsDisplayed()
    composeTestRule.onNodeWithText("STATUS").assertIsDisplayed()
    composeTestRule.onNodeWithTag("ata_chapter_card_32").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cdl_items_table_header").assertIsDisplayed()
    composeTestRule.onNodeWithText("CODE").assertIsDisplayed()
    composeTestRule.onNodeWithText("DESIGNATION").assertIsDisplayed()
    composeTestRule.onNodeWithText("NI/NR").assertIsDisplayed()
    composeTestRule.onNodeWithText("CHECK").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cdl_item_card_32.01").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("detail_toggle_check_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("detail_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_tab_checker").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("DISPATCH ALLOWED").assertIsDisplayed()
    composeTestRule.onNodeWithTag("remove_checked_32.01").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_tab_catalog").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("chapter_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cdl_back_button").performClick()
    composeTestRule.waitForIdle()

    // Verify Smart Cockpit navigation
    composeTestRule.onNodeWithTag("landing_smart_cockpit_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("smart_cockpit_image").assertIsDisplayed()
    composeTestRule.onNodeWithText("Smart Cockpit ATR 72-600").assertIsDisplayed()
    composeTestRule.onNodeWithTag("smart_cockpit_back_button").performClick()
    composeTestRule.waitForIdle()

    // Verify MFC Code navigation (chapter menu -> MISC 1 detail -> back)
    composeTestRule.onNodeWithTag("landing_mfc_code_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule.onAllNodesWithTag("mfc_chapter_card_MISC_1").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithText("MFC Code").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mfc_chapter_card_MISC_1").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("mfc_item_card_MISC_1_1").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mfc_detail_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("mfc_back_button").performClick()
    composeTestRule.waitForIdle()

    // Verify Fuel Indication Troubleshooting navigates into FuelGuideApp from repo and back
    composeTestRule.onNodeWithTag("landing_fuel_troubleshooting_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Fuel Indication Troubleshooting").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_quantity_manual_check").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_fuel_probe_trace").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_fuel_picture").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("fuel_guide_back_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("landing_aircraft_title").performScrollTo().assertIsDisplayed()
  }
}
