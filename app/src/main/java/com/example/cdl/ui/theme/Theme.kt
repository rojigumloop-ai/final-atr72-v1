package com.example.cdl.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkInk,
    onPrimary = DarkCanvas,
    primaryContainer = DarkSurfaceElevated,
    onPrimaryContainer = DarkInk,
    secondary = DarkAccentTeal,
    onSecondary = DarkCanvas,
    secondaryContainer = DarkAccentTealContainer,
    onSecondaryContainer = DarkAccentTealInk,
    tertiary = DarkMuted,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkMuted,
    surfaceContainerLowest = DarkCanvas,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceElevated,
    outline = DarkOutline,
    outlineVariant = DarkBorder,
    error = DarkError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SlateInk,
    onPrimary = PureWhite,
    primaryContainer = SlateSurfaceSubtle,
    onPrimaryContainer = SlateInk,
    secondary = AccentTeal,
    onSecondary = PureWhite,
    secondaryContainer = AccentTealContainer,
    onSecondaryContainer = AccentTealInk,
    tertiary = SlateMuted,
    background = SlateCanvas,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = SlateSurfaceSubtle,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = SlateCanvas,
    surfaceContainer = PureWhite,
    surfaceContainerHigh = SlateSurfaceSubtle,
    outline = SlateOutline,
    outlineVariant = SlateBorder,
    error = ErrorRed,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
  )

@Composable
fun CdlTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkCdlSemanticColors else LightCdlSemanticColors

  CompositionLocalProvider(LocalCdlSemanticColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = CdlAppTypography,
      content = content,
    )
  }
}
