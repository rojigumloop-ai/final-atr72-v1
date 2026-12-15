package com.example.fuelguide

import com.example.R

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.fuelguide.ui.theme.AviationAmber
import com.example.fuelguide.ui.theme.LocalAtrColors
import kotlin.math.roundToInt

private data class ProbePictureLegendItem(
  val fin: String,
  val label: String,
  val note: String,
)

private val pictureLegendItems =
  listOf(
    ProbePictureLegendItem("204QT", "Fuel Control Unit", "Channel 1 & Channel 2 · A429 to DU MFD"),
    ProbePictureLegendItem("15QT (16QT)", "Probe No. 1", "With detector · Failure for feeder tank boosting"),
    ProbePictureLegendItem("17QT (18QT)", "Probe No. 2", "Inner / mid tank section (near Rib 5–13)"),
    ProbePictureLegendItem("152QT (151QT)", "Probe No. 3", "With sensor · High level tank inner"),
    ProbePictureLegendItem("19QT (20QT)", "Probe No. 4", "Mid tank section (between Rib 13–23)"),
    ProbePictureLegendItem("21QT (22QT)", "Probe No. 5", "Outer / mid tank section (between Rib 13–23)"),
    ProbePictureLegendItem("28QT (29QT)", "Probe No. 6", "Outer wing tank section (near Rib 23–24)"),
    ProbePictureLegendItem("12QU (11QU)", "High Level Sensor", "High level R. (L) tank outer (near Rib 24)"),
  )

@Composable
fun FuelTankPictureScreen(
  isDarkTheme: Boolean,
  onToggleDarkTheme: () -> Unit,
  onBack: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val colors = LocalAtrColors.current
  val scrollState = rememberScrollState()
  var isExpanded by remember { mutableStateOf(false) }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(colors.screenBg)
        .imePadding()
        .verticalScroll(scrollState),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Masthead
    Column(modifier = Modifier.fillMaxWidth().background(colors.mastheadBg)) {
      Column(
        modifier =
          Modifier.widthIn(max = 700.dp)
            .fillMaxWidth()
            .align(Alignment.CenterHorizontally)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 22.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (onBack != null) {
              IconButton(
                onClick = onBack,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("picture_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                  contentDescription = "Back to tool list",
                  tint = Color(0xFFD7E5DF),
                )
              }
            }
            Icon(
              imageVector = Icons.Rounded.PhotoLibrary,
              contentDescription = null,
              tint = Color(0xFFAFD6C9),
              modifier = Modifier.size(22.dp),
            )
            Text(
              text =
                buildAnnotatedString {
                  withStyle(SpanStyle(color = Color(0xFFC5E0D6), fontWeight = FontWeight.Bold)) {
                    append("ATR 72")
                  }
                  withStyle(SpanStyle(color = Color(0xFF799997))) { append(" / ") }
                  withStyle(SpanStyle(color = Color(0xFFC5E0D6), fontWeight = FontWeight.Bold)) {
                    append("FUEL TANK")
                  }
                },
              fontSize = 11.sp,
              letterSpacing = 1.6.sp,
            )
          }

          IconButton(
            onClick = onToggleDarkTheme,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("dark_mode_toggle"),
          ) {
            Icon(
              imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
              contentDescription =
                if (isDarkTheme) "Switch to light theme" else "Switch to dark hangar theme",
              tint = Color(0xFFD7E5DF),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.picture_screen_title),
          color = Color.White,
          fontSize = 34.sp,
          lineHeight = 36.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = (-1.2).sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.picture_screen_subtitle),
          color = Color(0xFFD7E5DF),
          fontSize = 15.sp,
        )
      }
      Spacer(modifier = Modifier.fillMaxWidth().height(4.dp).background(AviationAmber))
    }

    // Main Content Column
    Column(
      modifier =
        Modifier.widthIn(max = 700.dp)
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 14.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Schematic Picture Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.cardBorder),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Fuel tank monitoring",
              fontSize = 20.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = (-0.5).sp,
              color = colors.inkPrimary,
            )
            TextButton(
              onClick = { isExpanded = true },
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("picture_enlarge_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ZoomOutMap,
                contentDescription = null,
                tint = colors.tealAccent,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Full screen",
                color = colors.tealAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          // PNG schematic in rounded frame (tap to enlarge)
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .aspectRatio(1600f / 1370f)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, colors.cardBorder, RoundedCornerShape(10.dp))
                .background(Color(0xFFEEF3F5))
                .pointerInput(Unit) { detectTapGestures(onTap = { isExpanded = true }) }
                .testTag("picture_schematic_image"),
          ) {
            Image(
              painter = painterResource(id = R.drawable.img_fuel_probes_schematic),
              contentDescription = stringResource(R.string.picture_schematic_cd),
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize(),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Tap the schematic or select Full screen to pinch-zoom and inspect probe FINs and rib stations.",
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = colors.inkSecondary,
          )
        }
      }

      // Probe & Sensor Key Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.cardBorder),
      ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
          Spacer(modifier = Modifier.width(4.dp).fillMaxHeight().background(colors.guideBlue))
          Column(modifier = Modifier.weight(1f).padding(18.dp)) {
            Text(
              text = "Schematic legend (LH / RH)",
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = colors.inkPrimary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Left FIN shown first; right wing counterpart in parentheses.",
              fontSize = 13.sp,
              color = colors.inkSecondary,
            )
            Spacer(modifier = Modifier.height(10.dp))

            pictureLegendItems.forEachIndexed { index, item ->
              if (index > 0) {
                HorizontalDivider(color = colors.dividerColor)
              }
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Box(
                  modifier =
                    Modifier.clip(RoundedCornerShape(6.dp))
                      .background(colors.mintSurface)
                      .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                  Text(
                    text = item.fin,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.mintResultInk,
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = item.label,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.inkPrimary,
                  )
                  Text(
                    text = item.note,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = colors.inkSecondary,
                  )
                }
              }
            }
          }
        }
      }

      Text(
        text = "Training illustration only. Verify against current approved ATR maintenance data.",
        fontSize = 12.sp,
        lineHeight = 18.sp,
        color = colors.inkSecondary,
        modifier = Modifier.padding(horizontal = 5.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))
    }
  }

  if (isExpanded) {
    EnlargedFuelPictureDialog(onDismiss = { isExpanded = false })
  }
}

@Composable
private fun EnlargedFuelPictureDialog(onDismiss: () -> Unit) {
  val colors = LocalAtrColors.current
  var scale by remember { mutableFloatStateOf(1f) }
  var offset by remember { mutableStateOf(Offset.Zero) }
  var containerSize by remember { mutableStateOf(IntSize.Zero) }

  fun clampOffset(candidate: Offset, currentScale: Float): Offset {
    if (currentScale <= 1f || containerSize == IntSize.Zero) return Offset.Zero
    val maxX = (containerSize.width * (currentScale - 1f)) / 2f
    val maxY = (containerSize.height * (currentScale - 1f)) / 2f
    return Offset(
      x = candidate.x.coerceIn(-maxX, maxX),
      y = candidate.y.coerceIn(-maxY, maxY),
    )
  }

  fun updateZoom(newScale: Float) {
    val clamped = newScale.coerceIn(1f, 4f)
    scale = clamped
    offset = clampOffset(offset, clamped)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        usePlatformDefaultWidth = false,
        decorFitsSystemWindows = false,
      ),
  ) {
    BackHandler { onDismiss() }

    Surface(
      modifier = Modifier.fillMaxSize().testTag("picture_expanded_dialog"),
      color = colors.cardBg,
    ) {
      Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Fuel Tank Schematic",
              fontSize = 18.sp,
              fontWeight = FontWeight.Bold,
              color = colors.inkPrimary,
            )
            Text(
              text = "Pinch or double-tap to zoom · ${(scale * 100).roundToInt()}%",
              fontSize = 12.sp,
              color = colors.inkSecondary,
            )
          }

          Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            IconButton(
              onClick = { updateZoom(scale - 0.5f) },
              enabled = scale > 1f,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("picture_zoom_out"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ZoomOut,
                contentDescription = "Zoom out",
                tint = if (scale > 1f) colors.inkPrimary else colors.inkSecondary.copy(alpha = 0.4f),
              )
            }
            IconButton(
              onClick = { updateZoom(scale + 0.5f) },
              enabled = scale < 4f,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("picture_zoom_in"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ZoomIn,
                contentDescription = "Zoom in",
                tint = if (scale < 4f) colors.inkPrimary else colors.inkSecondary.copy(alpha = 0.4f),
              )
            }
            Button(
              onClick = onDismiss,
              shape = RoundedCornerShape(8.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = colors.tealAccent,
                  contentColor = if (colors.isDark) Color(0xFF052421) else Color.White,
                ),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("picture_dialog_close"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(text = "Close", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
          }
        }

        HorizontalDivider(color = colors.cardBorder)

        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .background(Color(0xFFEEF3F5))
              .onSizeChanged { containerSize = it }
              .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                  val newScale = (scale * zoom).coerceIn(1f, 4f)
                  val newOffset =
                    if (newScale > 1f) clampOffset(offset + pan, newScale) else Offset.Zero
                  scale = newScale
                  offset = newOffset
                }
              }
              .pointerInput(Unit) {
                detectTapGestures(
                  onDoubleTap = {
                    if (scale > 1.2f) {
                      scale = 1f
                      offset = Offset.Zero
                    } else {
                      updateZoom(2.2f)
                    }
                  }
                )
              },
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_fuel_probes_schematic),
            contentDescription = stringResource(R.string.picture_schematic_cd),
            contentScale = ContentScale.Fit,
            modifier =
              Modifier.fillMaxSize().graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
              },
          )
        }
      }
    }
  }
}
