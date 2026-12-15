package com.example.fuelguide.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class AtrColors(
  val isDark: Boolean,
  val mastheadBg: Color,
  val screenBg: Color,
  val cardBg: Color,
  val cardBorder: Color,
  val inkPrimary: Color,
  val inkSecondary: Color,
  val fieldBg: Color,
  val fieldBorder: Color,
  val fieldText: Color,
  val fieldPlaceholder: Color,
  val segmentTrackBg: Color,
  val segmentTrackBorder: Color,
  val segmentSelectedBg: Color,
  val segmentUnselectedInk: Color,
  val mintSurface: Color,
  val mintResultInk: Color,
  val mintDivider: Color,
  val noteBg: Color,
  val noteStripe: Color,
  val noteText: Color,
  val errorBg: Color,
  val errorStripe: Color,
  val errorText: Color,
  val secondaryBtnBg: Color,
  val secondaryBtnInk: Color,
  val secondaryBtnBorder: Color,
  val tealAccent: Color,
  val orangeAccent: Color,
  val guideBlue: Color,
  val dividerColor: Color,
  val chartBg: Color,
  val chartShadedBg: Color,
  val chartGridMinor: Color,
  val chartGridMajor: Color,
  val chartAxisLine: Color,
  val chartNominalCurve: Color,
  val chartNominalDot: Color,
  val chartInnerMajor: Color,
  val chartInnerMinor: Color,
  val chartOuterMajor: Color,
  val chartOuterMinor: Color,
  val navBarBg: Color,
  val navBarIndicator: Color,
  val navBarSelectedInk: Color,
  val navBarUnselectedInk: Color,
)

private val LightAtrColors =
  AtrColors(
    isDark = false,
    mastheadBg = MastNavy,
    screenBg = PaperCream,
    cardBg = Color.White,
    cardBorder = BorderSage,
    inkPrimary = InkDark,
    inkSecondary = Color(0xFF4F6561),
    fieldBg = Color(0xFFFCFDFB),
    fieldBorder = Color(0xFFACBDB8),
    fieldText = Color(0xFF142F39),
    fieldPlaceholder = Color(0xFF737F7E),
    segmentTrackBg = Color(0xFFEDF1ED),
    segmentTrackBorder = Color(0xFFDCE4DE),
    segmentSelectedBg = Color(0xFF123842),
    segmentUnselectedInk = Color(0xFF415B5E),
    mintSurface = MintSurface,
    mintResultInk = Color(0xFF104F49),
    mintDivider = Color(0xFFBCD0C5),
    noteBg = Color(0xFFFFF7E8),
    noteStripe = Color(0xFFBB762C),
    noteText = Color(0xFF47351C),
    errorBg = Color(0xFFFFF1EA),
    errorStripe = Color(0xFFB94229),
    errorText = Color(0xFF82321E),
    secondaryBtnBg = Color(0xFFF4FAF6),
    secondaryBtnInk = Color(0xFF185B56),
    secondaryBtnBorder = Color(0xFF96B7A9),
    tealAccent = TealPrimary,
    orangeAccent = InnerOrange,
    guideBlue = Color(0xFF1F3E67),
    dividerColor = Color(0xFFDCE4DB),
    chartBg = Color.White,
    chartShadedBg = Color(0xFFF2F4F3),
    chartGridMinor = Color(0xFFE3E9E6),
    chartGridMajor = Color(0xFFCCD8D3),
    chartAxisLine = Color(0xFF576D72),
    chartNominalCurve = Color(0xFFB3C6BE),
    chartNominalDot = Color(0xFF304347),
    chartInnerMajor = Color(0xFFB9907B),
    chartInnerMinor = Color(0xFFD6C4B8),
    chartOuterMajor = Color(0xFF73A5A0),
    chartOuterMinor = Color(0xFFB5CDC9),
    navBarBg = Color.White,
    navBarIndicator = Color(0xFFD7ECE5),
    navBarSelectedInk = Color(0xFF0A4F4A),
    navBarUnselectedInk = Color(0xFF546A67),
  )

private val DarkAtrColors =
  AtrColors(
    isDark = true,
    mastheadBg = Color(0xFF091A23),
    screenBg = Color(0xFF0B161D),
    cardBg = Color(0xFF12232D),
    cardBorder = Color(0xFF233D4A),
    inkPrimary = Color(0xFFE5F1ED),
    inkSecondary = Color(0xFF9FBAB3),
    fieldBg = Color(0xFF0D1B23),
    fieldBorder = Color(0xFF365564),
    fieldText = Color(0xFFF0F8F6),
    fieldPlaceholder = Color(0xFF73908D),
    segmentTrackBg = Color(0xFF0C181F),
    segmentTrackBorder = Color(0xFF233D4A),
    segmentSelectedBg = Color(0xFF13736D),
    segmentUnselectedInk = Color(0xFFA7C1BA),
    mintSurface = Color(0xFF153437),
    mintResultInk = Color(0xFF83E5D8),
    mintDivider = Color(0xFF2B5C5A),
    noteBg = Color(0xFF271E14),
    noteStripe = Color(0xFFE29B4D),
    noteText = Color(0xFFF3DEC2),
    errorBg = Color(0xFF331B18),
    errorStripe = Color(0xFFE56E57),
    errorText = Color(0xFFFFC8BD),
    secondaryBtnBg = Color(0xFF132D32),
    secondaryBtnInk = Color(0xFF88DFD2),
    secondaryBtnBorder = Color(0xFF2E6660),
    tealAccent = Color(0xFF35C2B3),
    orangeAccent = Color(0xFFF09660),
    guideBlue = Color(0xFF78B4F2),
    dividerColor = Color(0xFF25404B),
    chartBg = Color(0xFF0E1D25),
    chartShadedBg = Color(0xFF142731),
    chartGridMinor = Color(0xFF1D333F),
    chartGridMajor = Color(0xFF2A4554),
    chartAxisLine = Color(0xFF6B8A91),
    chartNominalCurve = Color(0xFF47666C),
    chartNominalDot = Color(0xFFA5C4BF),
    chartInnerMajor = Color(0xFF9E6B53),
    chartInnerMinor = Color(0xFF5D4236),
    chartOuterMajor = Color(0xFF478882),
    chartOuterMinor = Color(0xFF2C5552),
    navBarBg = Color(0xFF0D1D26),
    navBarIndicator = Color(0xFF164746),
    navBarSelectedInk = Color(0xFF8CE6D9),
    navBarUnselectedInk = Color(0xFF8BA7A2),
  )

val LocalAtrColors = staticCompositionLocalOf { LightAtrColors }

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFF2FB8A9),
    onPrimary = Color(0xFF052421),
    secondary = AviationAmber,
    tertiary = Color(0xFFF09660),
    background = Color(0xFF0B161D),
    surface = Color(0xFF12232D),
    onBackground = Color(0xFFE5F1ED),
    onSurface = Color(0xFFE5F1ED),
    surfaceVariant = Color(0xFF153437),
    outline = Color(0xFF233D4A),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    secondary = AviationAmber,
    tertiary = InnerOrange,
    background = PaperCream,
    surface = Color.White,
    onBackground = InkDark,
    onSurface = InkDark,
    surfaceVariant = MintSurface,
    outline = BorderSage,
  )

@Composable
fun FuelGuideTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }
  val atrColors = if (darkTheme) DarkAtrColors else LightAtrColors

  CompositionLocalProvider(LocalAtrColors provides atrColors) {
    MaterialTheme(colorScheme = colorScheme, typography = FuelGuideTypography, content = content)
  }
}
