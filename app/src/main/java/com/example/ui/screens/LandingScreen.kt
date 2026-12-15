package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Abc
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

@Composable
fun LandingScreen(
  onOpenCircuitBreaker: () -> Unit,
  onOpenSmartCockpit: () -> Unit = {},
  onOpenCdl: () -> Unit = {},
  onOpenFinNumb: () -> Unit = {},
  onOpenAlphaCallUp: () -> Unit = {},
  onOpenAbbreviations: () -> Unit = {},
  onOpenMfcCode: () -> Unit = {},
  onOpenFuelTroubleshooting: () -> Unit = {},
) {
  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Aircraft Cover Header (transparent background, aircraft only)
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.atr72_cover),
            contentDescription = stringResource(R.string.cd_landing_aircraft),
            contentScale = ContentScale.Fit,
            modifier =
              Modifier.fillMaxWidth()
                .aspectRatio(1271f / 423f)
                .testTag("landing_aircraft_image"),
          )

          Spacer(modifier = Modifier.size(2.dp))

          Text(
            text = stringResource(R.string.landing_aircraft_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("landing_aircraft_title"),
          )

          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
          ) {
            Text(
              text = stringResource(R.string.landing_aircraft_subtitle),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.8.sp,
              color = MaterialTheme.colorScheme.secondary,
              textAlign = TextAlign.Center,
              modifier =
                Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                  .testTag("landing_aircraft_subtitle"),
            )
          }
        }

        // Primary Action Buttons
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          LandingMenuButtonCard(
            title = stringResource(R.string.cb_title),
            subtitle = stringResource(R.string.cb_menu_subtitle),
            icon = Icons.Rounded.ElectricalServices,
            contentColor = MaterialTheme.colorScheme.onSurface,
            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconBadgeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            iconTint = MaterialTheme.colorScheme.primary,
            onClick = onOpenCircuitBreaker,
            modifier = Modifier.testTag("landing_circuit_breaker_button"),
          )

          LandingMenuButtonCard(
            title = "Smart Cockpit",
            subtitle = "Interactive ATR 72-600 Cockpit Panorama",
            icon = Icons.Rounded.Speed,
            contentColor = MaterialTheme.colorScheme.onSurface,
            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconBadgeColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
            iconTint = MaterialTheme.colorScheme.secondary,
            onClick = onOpenSmartCockpit,
            modifier = Modifier.testTag("landing_smart_cockpit_button"),
          )

          LandingMenuButtonCard(
            title = "CDL",
            subtitle = "CDL 72-600 • Configuration Deviation List",
            icon = Icons.Rounded.AssignmentTurnedIn,
            contentColor = MaterialTheme.colorScheme.onSurface,
            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconBadgeColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
            iconTint = MaterialTheme.colorScheme.tertiary,
            onClick = onOpenCdl,
            modifier = Modifier.testTag("landing_cdl_button"),
          )

          LandingMenuButtonCard(
            title = stringResource(R.string.fin_numb_title),
            subtitle = stringResource(R.string.fin_numb_menu_subtitle),
            icon = Icons.Rounded.Tag,
            contentColor = MaterialTheme.colorScheme.onSurface,
            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconBadgeColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
            iconTint = MaterialTheme.colorScheme.secondary,
            onClick = onOpenFinNumb,
            modifier = Modifier.testTag("landing_fin_numb_button"),
          )

          LandingMenuButtonCard(
            title = stringResource(R.string.alpha_call_up_title),
            subtitle = stringResource(R.string.alpha_call_up_menu_subtitle),
            icon = Icons.Rounded.Memory,
            contentColor = MaterialTheme.colorScheme.onSurface,
            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconBadgeColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
            iconTint = MaterialTheme.colorScheme.tertiary,
            onClick = onOpenAlphaCallUp,
            modifier = Modifier.testTag("landing_alpha_call_up_button"),
          )

          LandingMenuButtonCard(
            title = "Abbreviations",
            subtitle = "ATR ATA-100 Abbreviations Dictionary • 1,485 Entries",
            icon = Icons.Rounded.Abc,
            contentColor = MaterialTheme.colorScheme.onSurface,
            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconBadgeColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
            iconTint = MaterialTheme.colorScheme.primary,
            onClick = onOpenAbbreviations,
            modifier = Modifier.testTag("landing_abbreviations_button"),
          )

          LandingMenuButtonCard(
            title = stringResource(R.string.mfc_code_title),
            subtitle = stringResource(R.string.mfc_code_menu_subtitle),
            icon = Icons.Rounded.DeveloperBoard,
            contentColor = MaterialTheme.colorScheme.onSurface,
            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconBadgeColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
            iconTint = MaterialTheme.colorScheme.secondary,
            onClick = onOpenMfcCode,
            modifier = Modifier.testTag("landing_mfc_code_button"),
          )

          LandingMenuButtonCard(
            title = stringResource(R.string.fuel_troubleshoot_title),
            subtitle = stringResource(R.string.fuel_troubleshoot_menu_subtitle),
            icon = Icons.Rounded.LocalGasStation,
            contentColor = MaterialTheme.colorScheme.onSurface,
            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            iconBadgeColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
            iconTint = MaterialTheme.colorScheme.tertiary,
            onClick = onOpenFuelTroubleshooting,
            modifier = Modifier.testTag("landing_fuel_troubleshooting_button"),
          )
        }
      }
    }
  }
}

@Composable
private fun LandingMenuButtonCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  contentColor: Color,
  subtitleColor: Color,
  iconBadgeColor: Color,
  iconTint: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  ElevatedCard(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    colors =
      CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.surface,
      ),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
    modifier = modifier.fillMaxWidth().minimumInteractiveComponentSize(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = iconBadgeColor,
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp),
          )
        }
      }

      Spacer(modifier = Modifier.width(16.dp))

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = contentColor,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = subtitleColor,
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Surface(
        shape = CircleShape,
        color = iconBadgeColor,
        modifier = Modifier.size(38.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
