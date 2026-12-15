package com.example.fuelguide

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.fuelguide.fuel.FuelViewModel
import com.example.fuelguide.probe.ProbeTraceViewModel
import com.example.fuelguide.ui.theme.AtrColors
import com.example.fuelguide.ui.theme.AviationAmber
import com.example.fuelguide.ui.theme.FuelGuideTheme
import com.example.fuelguide.ui.theme.LocalAtrColors

private enum class AtrPage {
  HOME,
  MANUAL_CHECK,
  PROBE_TRACE,
  PICTURE,
}

@Composable
fun FuelGuideApp(
  onBackToMenu: () -> Unit,
) {
  val systemDark = isSystemInDarkTheme()
  var isDarkTheme by rememberSaveable { mutableStateOf(systemDark) }

  FuelGuideTheme(darkTheme = isDarkTheme) {
    Atr72FuelApp(
      isDarkTheme = isDarkTheme,
      onToggleDarkTheme = { isDarkTheme = !isDarkTheme },
      onBackToMenu = onBackToMenu,
    )
  }
}

@Composable
private fun Atr72FuelApp(
  isDarkTheme: Boolean,
  onToggleDarkTheme: () -> Unit,
  onBackToMenu: () -> Unit,
  fuelViewModel: FuelViewModel = viewModel(),
  probeViewModel: ProbeTraceViewModel = viewModel(),
) {
  var activePage by rememberSaveable { mutableStateOf(AtrPage.HOME) }

  BackHandler(enabled = activePage != AtrPage.HOME) { activePage = AtrPage.HOME }

  when (activePage) {
    AtrPage.HOME ->
      AtrHomeScreen(
        isDarkTheme = isDarkTheme,
        onToggleDarkTheme = onToggleDarkTheme,
        onBackToMenu = onBackToMenu,
        onManualCheck = { activePage = AtrPage.MANUAL_CHECK },
        onProbeTrace = { activePage = AtrPage.PROBE_TRACE },
        onPicture = { activePage = AtrPage.PICTURE },
      )
    AtrPage.MANUAL_CHECK ->
      FuelNomogramScreen(
        viewModel = fuelViewModel,
        isDarkTheme = isDarkTheme,
        onToggleDarkTheme = onToggleDarkTheme,
        onBack = { activePage = AtrPage.HOME },
      )
    AtrPage.PROBE_TRACE ->
      ProbeTraceScreen(
        viewModel = probeViewModel,
        isDarkTheme = isDarkTheme,
        onToggleDarkTheme = onToggleDarkTheme,
        onBack = { activePage = AtrPage.HOME },
      )
    AtrPage.PICTURE ->
      FuelTankPictureScreen(
        isDarkTheme = isDarkTheme,
        onToggleDarkTheme = onToggleDarkTheme,
        onBack = { activePage = AtrPage.HOME },
      )
  }
}

@Composable
private fun AtrHomeScreen(
  isDarkTheme: Boolean,
  onToggleDarkTheme: () -> Unit,
  onBackToMenu: () -> Unit,
  onManualCheck: () -> Unit,
  onProbeTrace: () -> Unit,
  onPicture: () -> Unit,
) {
  val colors = LocalAtrColors.current
  val scrollState = rememberScrollState()
  val mastheadGradient =
    Brush.verticalGradient(
      colors =
        if (isDarkTheme) listOf(colors.mastheadBg, Color(0xFF06131A))
        else listOf(colors.mastheadBg, Color(0xFF0C232D))
    )

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = colors.screenBg,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .imePadding()
          .verticalScroll(scrollState),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top Masthead
      Column(modifier = Modifier.fillMaxWidth().background(mastheadGradient)) {
        Column(
          modifier =
            Modifier.widthIn(max = 720.dp)
              .fillMaxWidth()
              .align(Alignment.CenterHorizontally)
              .statusBarsPadding()
              .padding(horizontal = 22.dp, vertical = 20.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                onClick = onBackToMenu,
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("fuel_guide_back_button"),
              ) {
                Box(
                  modifier = Modifier.size(38.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color(0xFFE4F2ED),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }

              Row(
                modifier =
                  Modifier.clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.11f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Flight,
                  contentDescription = null,
                  tint = AviationAmber,
                  modifier = Modifier.size(15.dp),
                )
                Text(
                  text = stringResource(R.string.home_kicker),
                  color = Color(0xFFD5E9E2),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.4.sp,
                )
              }
            }

            Surface(
              onClick = onToggleDarkTheme,
              shape = RoundedCornerShape(50),
              color = Color.White.copy(alpha = 0.11f),
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("home_dark_mode_toggle"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                  contentDescription =
                    if (isDarkTheme) "Switch to light theme" else "Switch to dark hangar theme",
                  tint = Color(0xFFE4F2ED),
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text =
                    stringResource(
                      if (isDarkTheme) R.string.theme_light_label else R.string.theme_dark_label
                    ),
                  color = Color(0xFFE4F2ED),
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = stringResource(R.string.home_title),
            color = Color.White,
            fontSize = 32.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.8).sp,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.home_subtitle),
            color = Color(0xFFCFE2DC),
            fontSize = 15.sp,
            lineHeight = 21.sp,
          )
        }
        Spacer(modifier = Modifier.fillMaxWidth().height(4.dp).background(AviationAmber))
      }

      // Main Body
      Column(
        modifier =
          Modifier.widthIn(max = 720.dp)
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Aviation Blueprint Hero Card
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(18.dp),
          colors = CardDefaults.cardColors(containerColor = colors.mastheadBg),
          border = BorderStroke(1.dp, colors.cardBorder),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
          Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
            Image(
              painter = painterResource(id = R.drawable.img_atr_hero_banner_1797143364216),
              contentDescription = stringResource(R.string.home_hero_cd),
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      colors =
                        listOf(
                          Color.Transparent,
                          Color(0x66091B24),
                          Color(0xEB091B24),
                        )
                    )
                  )
            )
            Column(
              modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
            ) {
              Text(
                text = stringResource(R.string.home_hero_caption),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = stringResource(R.string.home_hero_subcaption),
                color = Color(0xFFC8DFD8),
                fontSize = 12.sp,
              )
            }
          }
        }

        // Section Header
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.home_section_title),
            color = colors.inkPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
          )
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(50))
                .background(colors.mintSurface)
                .border(1.dp, colors.mintDivider, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp),
          ) {
            Text(
              text = stringResource(R.string.home_section_badge),
              color = colors.mintResultInk,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }

        // Tool 1: Quantity Manual Check
        AtrToolCard(
          icon = Icons.Rounded.Straighten,
          title = stringResource(R.string.home_manual_check_title),
          description = stringResource(R.string.home_manual_check_desc),
          tags = listOf("Outer & Inner MMI", "Roll −2° to +2°", "kg / L & PNG"),
          accentColor = colors.tealAccent,
          iconBgColor = colors.navBarIndicator,
          iconTint = colors.navBarSelectedInk,
          colors = colors,
          onClick = onManualCheck,
          testTag = "home_quantity_manual_check",
        )

        // Tool 2: Fuel Probe Trace
        AtrToolCard(
          icon = Icons.Rounded.Insights,
          title = stringResource(R.string.home_probe_trace_title),
          description = stringResource(R.string.home_probe_trace_desc),
          tags = listOf("LH & RH Tanks", "6 Probe Columns", "±50 kg Match"),
          accentColor = colors.orangeAccent,
          iconBgColor = if (isDarkTheme) Color(0xFF3E261B) else Color(0xFFF6DFCE),
          iconTint = colors.orangeAccent,
          colors = colors,
          onClick = onProbeTrace,
          testTag = "home_fuel_probe_trace",
        )

        // Tool 3: Picture (Fuel Tank & Probe Schematic)
        AtrToolCard(
          icon = Icons.Rounded.PhotoLibrary,
          title = stringResource(R.string.home_picture_title),
          description = stringResource(R.string.home_picture_desc),
          tags = listOf("204QT FCU", "Probes 1–6 & 12QU", "Rib Layout"),
          accentColor = colors.guideBlue,
          iconBgColor = if (isDarkTheme) Color(0xFF1A2D3D) else Color(0xFFE3EEF6),
          iconTint = colors.guideBlue,
          colors = colors,
          onClick = onPicture,
          testTag = "home_fuel_picture",
        )

        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = stringResource(R.string.home_footer_note),
          color = colors.inkSecondary,
          fontSize = 12.sp,
          lineHeight = 18.sp,
          modifier = Modifier.padding(horizontal = 4.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AtrToolCard(
  icon: ImageVector,
  title: String,
  description: String,
  tags: List<String>,
  accentColor: Color,
  iconBgColor: Color,
  iconTint: Color,
  colors: AtrColors,
  onClick: () -> Unit,
  testTag: String,
) {
  Card(
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = colors.cardBg),
    border = BorderStroke(1.dp, colors.cardBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
      Spacer(modifier = Modifier.width(4.dp).fillMaxHeight().background(accentColor))
      Column(modifier = Modifier.weight(1f).padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier =
              Modifier.size(50.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBgColor),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = title,
              tint = iconTint,
              modifier = Modifier.size(26.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = title,
              color = colors.inkPrimary,
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = (-0.3).sp,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = description,
              color = colors.inkSecondary,
              fontSize = 14.sp,
              lineHeight = 20.sp,
            )
          }
          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(18.dp),
            )
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          tags.forEach { tag ->
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(6.dp))
                  .background(colors.segmentTrackBg)
                  .border(1.dp, colors.segmentTrackBorder, RoundedCornerShape(6.dp))
                  .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
              Text(
                text = tag,
                color = colors.inkSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
              )
            }
          }
        }
      }
    }
  }
}
