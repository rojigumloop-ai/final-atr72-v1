package com.example.fuelguide

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.fuelguide.fuel.DensityUnit
import com.example.fuelguide.fuel.FuelCalculator
import com.example.fuelguide.fuel.ReadingMode
import com.example.fuelguide.probe.ProbeTraceCalculator
import com.example.fuelguide.probe.TankSide
import java.io.File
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
class FuelGuideTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `fuel calculator parses chart_data and calculates all modes`() {
    val file =
      listOf(
          File("src/main/assets/chart_data.json"),
          File("app/src/main/assets/chart_data.json"),
        )
        .first { it.exists() }
    val data = file.inputStream().use(FuelCalculator::parseChartData)
    assertEquals(9, data.xTicks.size)
    assertEquals(25, data.yTicks.size)
    assertEquals(29, data.innerCurves.size)
    assertEquals(19, data.outerCurves.size)

    val outerRes =
      FuelCalculator.calculate(
        data = data,
        mode = ReadingMode.OUTER,
        outerRaw = "14",
        innerRaw = "",
        rollRaw = "0",
        densityRaw = "800",
        densityUnit = DensityUnit.KG_PER_M3,
      )
    assertTrue(outerRes.liters in 2000.0..2800.0)
    assertNotNull(outerRes.kg)

    val innerRes =
      FuelCalculator.calculate(
        data = data,
        mode = ReadingMode.INNER,
        outerRaw = "",
        innerRaw = "15",
        rollRaw = "-1",
        densityRaw = "0.80",
        densityUnit = DensityUnit.KG_PER_L,
      )
    assertTrue(innerRes.liters in 500.0..2000.0)

    val pairRes =
      FuelCalculator.calculate(
        data = data,
        mode = ReadingMode.PAIR,
        outerRaw = "6",
        innerRaw = "20",
        rollRaw = "",
        densityRaw = "0.80",
        densityUnit = DensityUnit.KG_PER_L,
      )
    assertTrue(pairRes.liters in 1000.0..2000.0)
    assertTrue(pairRes.roll in -2.0..2.0)
  }

  @Test
  fun `probe trace calculator identifies PDF example and nearest match`() {
    val res = ProbeTraceCalculator.calculate("1800", "1350", TankSide.LH)
    assertTrue(res.printed)
    assertTrue(res.matches.isNotEmpty())
    assertEquals("Probe 2", res.matches.first().probeName)
    assertEquals("LH-17QT", res.matches.first().fin)
    assertEquals(null, res.nearestMatch)

    val between = ProbeTraceCalculator.calculate("1600", "1200", TankSide.LH)
    assertTrue(!between.printed)
    assertTrue(between.matches.isEmpty())
    assertNotNull(between.nearestMatch)
    assertEquals("Probe 2", between.nearestMatch?.probeName)
    assertEquals("LH-17QT", between.nearestMatch?.fin)
  }

  @Test
  fun `FuelGuideApp shows 3 tools, opens Picture schematic, and calls onBackToMenu`() {
    var exited = false
    composeTestRule.setContent {
      FuelGuideApp(onBackToMenu = { exited = true })
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Fuel Indication Troubleshooting").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_quantity_manual_check").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_fuel_probe_trace").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_fuel_picture").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Fuel Tank Picture").assertIsDisplayed()

    composeTestRule.onNodeWithTag("picture_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("fuel_guide_back_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(exited)
  }
}
