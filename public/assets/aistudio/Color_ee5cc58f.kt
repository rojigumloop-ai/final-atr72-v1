package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Minimalist Aviation Slate Palette (Light)
val SlateCanvas = Color(0xFFF8FAFC)
val PureWhite = Color(0xFFFFFFFF)
val SlateSurfaceSubtle = Color(0xFFF1F5F9)
val SlateInk = Color(0xFF0F172A)
val SlateMuted = Color(0xFF475569)
val SlateBorder = Color(0xFFE2E8F0)
val SlateOutline = Color(0xFFCBD5E1)

val AccentTeal = Color(0xFF0F766E)
val AccentTealContainer = Color(0xFFCCFBF1)
val AccentTealInk = Color(0xFF134E4A)

val ErrorRed = Color(0xFFB91C1C)
val ErrorContainerLight = Color(0xFFFEE2E2)
val OnErrorContainerLight = Color(0xFF7F1D1D)

// Minimalist Aviation Slate Palette (Dark)
val DarkCanvas = Color(0xFF0B1120)
val DarkSurface = Color(0xFF111827)
val DarkSurfaceElevated = Color(0xFF1E293B)
val DarkInk = Color(0xFFF8FAFC)
val DarkMuted = Color(0xFF94A3B8)
val DarkBorder = Color(0xFF1E293B)
val DarkOutline = Color(0xFF334155)

val DarkAccentTeal = Color(0xFF2DD4BF)
val DarkAccentTealContainer = Color(0xFF134E4A)
val DarkAccentTealInk = Color(0xFFCCFBF1)

val DarkError = Color(0xFFF87171)
val DarkErrorContainer = Color(0xFF450A0A)
val DarkOnErrorContainer = Color(0xFFFECACA)

@Immutable
data class CdlSemanticColors(
  val okContainer: Color,
  val okContent: Color,
  val warnContainer: Color,
  val warnContent: Color,
  val dangerContainer: Color,
  val dangerContent: Color,
  val subtleBorder: Color,
  val cardSurface: Color,
)

val LightCdlSemanticColors =
  CdlSemanticColors(
    okContainer = Color(0xFFDCFCE7),
    okContent = Color(0xFF166534),
    warnContainer = Color(0xFFFEF3C7),
    warnContent = Color(0xFF92400E),
    dangerContainer = Color(0xFFFEE2E2),
    dangerContent = Color(0xFF991B1B),
    subtleBorder = SlateBorder,
    cardSurface = PureWhite,
  )

val DarkCdlSemanticColors =
  CdlSemanticColors(
    okContainer = Color(0xFF052E16),
    okContent = Color(0xFF4ADE80),
    warnContainer = Color(0xFF451A03),
    warnContent = Color(0xFFFCD34D),
    dangerContainer = Color(0xFF450A0A),
    dangerContent = Color(0xFFFCA5A5),
    subtleBorder = DarkBorder,
    cardSurface = DarkSurface,
  )

val LocalCdlSemanticColors = staticCompositionLocalOf { LightCdlSemanticColors }
