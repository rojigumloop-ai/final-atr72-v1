package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R

internal const val SMART_COCKPIT_MIN_ZOOM = 1f
internal const val SMART_COCKPIT_MAX_ZOOM = 8f
internal const val SMART_COCKPIT_DOUBLE_TAP_ZOOM = 3f

internal fun calculateSmartCockpitPanBounds(
  containerSize: IntSize,
  intrinsicSize: Size,
  scale: Float,
): Offset {
  if (containerSize.width <= 0 || containerSize.height <= 0 || scale <= 1.01f) {
    return Offset.Zero
  }

  val fittedWidth: Float
  val fittedHeight: Float
  if (intrinsicSize.isSpecified && intrinsicSize.width > 0f && intrinsicSize.height > 0f) {
    val fitScale =
      minOf(
        containerSize.width.toFloat() / intrinsicSize.width,
        containerSize.height.toFloat() / intrinsicSize.height,
      )
    fittedWidth = intrinsicSize.width * fitScale
    fittedHeight = intrinsicSize.height * fitScale
  } else {
    fittedWidth = containerSize.width.toFloat()
    fittedHeight = containerSize.height.toFloat()
  }

  val maxX = (((fittedWidth * scale) - containerSize.width) / 2f).coerceAtLeast(0f)
  val maxY = (((fittedHeight * scale) - containerSize.height) / 2f).coerceAtLeast(0f)
  return Offset(maxX, maxY)
}

internal fun clampSmartCockpitOffset(
  offset: Offset,
  containerSize: IntSize,
  intrinsicSize: Size,
  scale: Float,
): Offset {
  if (scale <= 1.01f) return Offset.Zero
  val bounds = calculateSmartCockpitPanBounds(containerSize, intrinsicSize, scale)
  return Offset(
    x = offset.x.coerceIn(-bounds.x, bounds.x),
    y = offset.y.coerceIn(-bounds.y, bounds.y),
  )
}

@Composable
fun SmartCockpitScreen(
  onBack: () -> Unit,
) {
  val painter = painterResource(id = R.drawable.smart_cockpit_atr72_600)
  var scale by remember { mutableFloatStateOf(SMART_COCKPIT_MIN_ZOOM) }
  var offset by remember { mutableStateOf(Offset.Zero) }
  var containerSize by remember { mutableStateOf(IntSize.Zero) }
  var intrinsicSize by remember { mutableStateOf(painter.intrinsicSize) }
  intrinsicSize = painter.intrinsicSize
  var showControls by remember { mutableStateOf(true) }

  fun updateScale(newScale: Float, focalPoint: Offset? = null) {
    val oldScale = scale
    val clamped = newScale.coerceIn(SMART_COCKPIT_MIN_ZOOM, SMART_COCKPIT_MAX_ZOOM)
    scale = clamped
    if (clamped <= 1.01f) {
      offset = Offset.Zero
      return
    }
    val rawOffset =
      if (focalPoint != null && containerSize.width > 0 && containerSize.height > 0) {
        val center = Offset(containerSize.width / 2f, containerSize.height / 2f)
        val focus = focalPoint - center
        (offset - focus) * (clamped / oldScale) + focus
      } else {
        offset * (clamped / oldScale)
      }
    offset = clampSmartCockpitOffset(rawOffset, containerSize, intrinsicSize, clamped)
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color(0xFF0A0F17))
        .testTag("smart_cockpit_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      painter = painter,
      contentDescription = "Smart Cockpit ATR 72-600",
      contentScale = ContentScale.Fit,
      modifier =
        Modifier.fillMaxSize()
          .onSizeChanged { newSize ->
            containerSize = newSize
            offset = clampSmartCockpitOffset(offset, newSize, intrinsicSize, scale)
          }
          .pointerInput(Unit) {
            detectTapGestures(
              onTap = { showControls = !showControls },
              onDoubleTap = { tapOffset ->
                if (scale > 1.2f) {
                  updateScale(SMART_COCKPIT_MIN_ZOOM)
                } else {
                  updateScale(SMART_COCKPIT_DOUBLE_TAP_ZOOM, focalPoint = tapOffset)
                }
              },
            )
          }
          .pointerInput(Unit) {
            awaitEachGesture {
              awaitFirstDown(requireUnconsumed = false)
              do {
                val event = awaitPointerEvent()
                val pressedCount = event.changes.count { it.pressed }
                if (pressedCount >= 2) {
                  val zoomChange = event.calculateZoom()
                  val panChange = event.calculatePan()
                  val centroid = event.calculateCentroid(useCurrent = true)
                  val oldScale = scale
                  val newScale =
                    (oldScale * zoomChange).coerceIn(
                      SMART_COCKPIT_MIN_ZOOM,
                      SMART_COCKPIT_MAX_ZOOM,
                    )
                  scale = newScale
                  if (newScale > 1.01f) {
                    val center = Offset(containerSize.width / 2f, containerSize.height / 2f)
                    val focus =
                      if (centroid.isSpecified && containerSize.width > 0 && containerSize.height > 0) {
                        centroid - center
                      } else {
                        Offset.Zero
                      }
                    val rawOffset = (offset - focus) * (newScale / oldScale) + focus + panChange
                    offset =
                      clampSmartCockpitOffset(rawOffset, containerSize, intrinsicSize, newScale)
                  } else {
                    offset = Offset.Zero
                  }
                  event.changes.forEach { if (it.positionChanged()) it.consume() }
                } else if (scale > 1.02f && pressedCount == 1) {
                  val panChange = event.calculatePan()
                  val nextOffset = offset + panChange
                  offset =
                    clampSmartCockpitOffset(nextOffset, containerSize, intrinsicSize, scale)
                  event.changes.forEach { if (it.positionChanged()) it.consume() }
                }
              } while (event.changes.any { it.pressed })
            }
          }
          .graphicsLayer {
            scaleX = scale
            scaleY = scale
            translationX = offset.x
            translationY = offset.y
          }
          .testTag("smart_cockpit_image"),
    )

    // Top Floating App Bar
    AnimatedVisibility(
      visible = showControls,
      enter = slideInVertically { -it } + fadeIn(),
      exit = slideOutVertically { -it } + fadeOut(),
      modifier = Modifier.align(Alignment.TopCenter),
    ) {
      Surface(
        color = Color(0xFF0E2544).copy(alpha = 0.92f),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .statusBarsPadding()
              .padding(horizontal = 8.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBack,
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("smart_cockpit_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = Color.White,
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Smart Cockpit ATR 72-600",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Pinch, double-tap, or +/− up to 8× for panel details",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFD0E1F9),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = { updateScale(SMART_COCKPIT_MIN_ZOOM) },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("smart_cockpit_reset_zoom"),
          ) {
            Icon(
              imageVector = Icons.Rounded.CenterFocusStrong,
              contentDescription = stringResource(R.string.cd_zoom_reset),
              tint = Color.White,
            )
          }
        }
      }
    }

    // Bottom Zoom Control Bar
    AnimatedVisibility(
      visible = showControls,
      enter = slideInVertically { it } + fadeIn(),
      exit = slideOutVertically { it } + fadeOut(),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0E2544).copy(alpha = 0.92f),
        shadowElevation = 6.dp,
        modifier =
          Modifier.navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .widthIn(max = 360.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          IconButton(
            onClick = { updateScale(scale - 0.5f) },
            enabled = scale > SMART_COCKPIT_MIN_ZOOM + 0.01f,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .testTag("smart_cockpit_zoom_out"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Remove,
              contentDescription = "Zoom out",
              tint =
                if (scale > SMART_COCKPIT_MIN_ZOOM + 0.01f) Color.White
                else Color.White.copy(alpha = 0.38f),
              modifier = Modifier.size(18.dp),
            )
          }

          Text(
            text = "Zoom ${(scale * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable { updateScale(SMART_COCKPIT_MIN_ZOOM) }
                .padding(horizontal = 10.dp, vertical = 12.dp)
                .testTag("smart_cockpit_zoom_label"),
          )

          IconButton(
            onClick = { updateScale(scale + 0.5f) },
            enabled = scale < SMART_COCKPIT_MAX_ZOOM - 0.01f,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f))
                .testTag("smart_cockpit_zoom_in"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = "Zoom in",
              tint =
                if (scale < SMART_COCKPIT_MAX_ZOOM - 0.01f) Color.White
                else Color.White.copy(alpha = 0.38f),
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}
