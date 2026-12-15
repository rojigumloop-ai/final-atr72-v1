package com.example.fuelguide.ui

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.fuelguide.probe.ProbeTraceCalculator
import com.example.fuelguide.probe.ProbeTraceResult
import com.example.fuelguide.probe.TankSide
import com.example.fuelguide.ui.theme.LocalAtrColors

@Composable
fun LossOfChartCanvas(
  result: ProbeTraceResult?,
  tank: TankSide,
  modifier: Modifier = Modifier,
) {
  val colors = LocalAtrColors.current
  val chartBg = colors.chartBg
  val inkColor = colors.inkPrimary
  val inkArgb = inkColor.toArgb()
  val secondaryTextArgb = colors.inkSecondary.toArgb()
  val tealColor = colors.tealAccent
  val orangeColor = colors.orangeAccent
  val orangeArgb = orangeColor.toArgb()
  val gridColor = colors.chartGridMinor
  val colGridColor = colors.chartGridMajor
  val nominalCurveColor = colors.chartNominalCurve
  val nominalDotColor = colors.chartNominalDot
  val haloColor = chartBg

  Canvas(
    modifier =
      modifier.semantics {
        contentDescription = "Fuel quantity loss-of chart for ${tank.fullName}"
      },
  ) {
    val s = minOf(size.width / 672f, size.height / 445f)
    fun xAt(i: Int): Float = (65f + 93f * i) * s
    fun yAt(kg: Double): Float = (353f - 313f * kg.toFloat() / 2550f) * s

    drawRect(color = chartBg, size = size)

    val textPaint =
      AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = inkArgb
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textSize = 16f * s
      }
    drawContext.canvas.nativeCanvas.drawText("Fuel quantity (kg)", 8f * s, 23f * s, textPaint)

    textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    textPaint.textAlign = AndroidPaint.Align.RIGHT
    drawContext.canvas.nativeCanvas.drawText("${tank.code} tank", 630f * s, 23f * s, textPaint)

    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.textSize = 16f * s
    textPaint.color = secondaryTextArgb
    for (kg in 0..2550 step 150) {
      val py = yAt(kg.toDouble())
      drawLine(
        color = gridColor,
        start = Offset(xAt(0), py),
        end = Offset(xAt(6), py),
        strokeWidth = 1f * s,
      )
      if (kg % 300 == 0 || kg == 2550) {
        textPaint.textAlign = AndroidPaint.Align.RIGHT
        drawContext.canvas.nativeCanvas.drawText(
          ProbeTraceCalculator.formatNumber(kg.toDouble()),
          xAt(0) - 7f * s,
          py + 5f * s,
          textPaint,
        )
      }
    }

    for (i in 0..6) {
      val px = xAt(i)
      drawLine(
        color = colGridColor,
        start = Offset(px, yAt(2550.0)),
        end = Offset(px, yAt(0.0)),
        strokeWidth = 1f * s,
      )
      textPaint.textAlign = AndroidPaint.Align.CENTER
      if (i == 0) {
        textPaint.color = inkArgb
        textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textPaint.textSize = 16f * s
        drawContext.canvas.nativeCanvas.drawText("Real", px, 379f * s, textPaint)
      } else {
        val probe = ProbeTraceCalculator.probeLabel(i - 1, tank)
        val matched =
          result?.matches?.any { it.col == i - 1 } == true ||
            result?.nearestMatch?.col == i - 1
        textPaint.color = if (matched) orangeArgb else inkArgb
        textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textPaint.textSize = 16f * s
        drawContext.canvas.nativeCanvas.drawText(probe.name, px, 379f * s, textPaint)
        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.textSize = 15f * s
        drawContext.canvas.nativeCanvas.drawText(probe.fin, px, 398f * s, textPaint)
      }
    }

    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.textSize = 17f * s
    textPaint.color = secondaryTextArgb
    textPaint.textAlign = AndroidPaint.Align.CENTER
    drawContext.canvas.nativeCanvas.drawText(
      "Loss-of series by probe",
      350f * s,
      431f * s,
      textPaint,
    )

    for (nominal in ProbeTraceCalculator.nominalRows) {
      val row = ProbeTraceCalculator.traceRows[nominal] ?: continue
      val path =
        Path().apply {
          moveTo(xAt(0), yAt(nominal.toDouble()))
          row.forEachIndexed { idx, mass -> lineTo(xAt(idx + 1), yAt(mass.toDouble())) }
        }
      drawPath(
        path = path,
        color = nominalCurveColor,
        style = Stroke(width = 1.4f * s, join = StrokeJoin.Round),
      )
      row.forEachIndexed { idx, mass ->
        drawCircle(
          color = nominalDotColor,
          radius = 2.25f * s,
          center = Offset(xAt(idx + 1), yAt(mass.toDouble())),
        )
      }
    }

    if (result != null) {
      val curvePath =
        Path().apply {
          moveTo(xAt(0), yAt(result.real))
          result.curve.forEachIndexed { idx, mass -> lineTo(xAt(idx + 1), yAt(mass)) }
        }
      val curveDash =
        if (result.printed) null
        else PathEffect.dashPathEffect(floatArrayOf(9f * s, 5f * s), 0f)
      drawPath(
        path = curvePath,
        color = haloColor,
        style = Stroke(width = 6f * s, join = StrokeJoin.Round, pathEffect = curveDash),
      )
      drawPath(
        path = curvePath,
        color = tealColor,
        style = Stroke(width = 3.5f * s, join = StrokeJoin.Round, pathEffect = curveDash),
      )

      drawCircle(color = tealColor, radius = 5f * s, center = Offset(xAt(0), yAt(result.real)))
      drawCircle(
        color = haloColor,
        radius = 5f * s,
        center = Offset(xAt(0), yAt(result.real)),
        style = Stroke(width = 1.4f * s),
      )

      if (result.printed) {
        result.curve.forEachIndexed { idx, mass ->
          drawCircle(
            color = nominalDotColor,
            radius = 3f * s,
            center = Offset(xAt(idx + 1), yAt(mass)),
          )
        }
      }

      val yMin = yAt(result.minimum)
      drawLine(
        color = haloColor,
        start = Offset(xAt(0), yMin),
        end = Offset(xAt(6), yMin),
        strokeWidth = 4f * s,
      )
      drawLine(
        color = orangeColor,
        start = Offset(xAt(0), yMin),
        end = Offset(xAt(6), yMin),
        strokeWidth = 2.2f * s,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f * s, 5f * s), 0f),
      )

      val dropDash = PathEffect.dashPathEffect(floatArrayOf(5f * s, 5f * s), 0f)
      val markers = result.matches.ifEmpty { listOfNotNull(result.nearestMatch) }
      for (m in markers) {
        val mx = xAt(m.col + 1)
        val my = yAt(m.mass)
        drawLine(
          color = orangeColor,
          start = Offset(mx, my),
          end = Offset(mx, yAt(0.0)),
          strokeWidth = 2f * s,
          pathEffect = dropDash,
        )
        drawCircle(color = haloColor, radius = 7f * s, center = Offset(mx, my))
        drawCircle(
          color = orangeColor,
          radius = 7f * s,
          center = Offset(mx, my),
          style = Stroke(width = 3f * s),
        )
        drawCircle(color = inkColor, radius = 2.6f * s, center = Offset(mx, my))
        drawCircle(color = orangeColor, radius = 2.1f * s, center = Offset(mx, yMin))
      }
    }
  }
}

@Composable
fun EnlargedLossOfChartDialog(
  result: ProbeTraceResult?,
  tank: TankSide,
  zoomLevel: Int,
  onZoomIn: () -> Unit,
  onZoomOut: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = LocalAtrColors.current
  val multiplier =
    when (zoomLevel) {
      0 -> 1.0f
      1 -> 1.45f
      2 -> 2.0f
      else -> 2.85f
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
  ) {
    BackHandler { onDismiss() }
    Surface(modifier = Modifier.fillMaxSize(), color = colors.chartBg) {
      Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .background(colors.mastheadBg)
              .statusBarsPadding()
              .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Loss-of chart",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ProbeZoomBarButton(
              label = "−",
              enabled = zoomLevel > 0,
              onClick = onZoomOut,
              testTag = "probe_zoom_out_button",
            )
            ProbeZoomBarButton(
              label = "+",
              enabled = zoomLevel < 3,
              onClick = onZoomIn,
              testTag = "probe_zoom_in_button",
            )
            ProbeZoomBarButton(
              label = "Close",
              enabled = true,
              onClick = onDismiss,
              testTag = "probe_zoom_close_button",
            )
          }
        }

        val summary =
          if (result != null) {
            "${result.tank.code} tank · Real ${ProbeTraceCalculator.formatNumber(result.real)} kg · Minimum ${ProbeTraceCalculator.formatNumber(result.minimum)} kg"
          } else {
            "${tank.fullName} · Printed curves 150–2,550 kg"
          }
        Text(
          text = summary,
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = colors.inkSecondary,
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        )
        HorizontalDivider(color = colors.dividerColor)

        BoxWithConstraints(modifier = Modifier.fillMaxSize().weight(1f)) {
          val chartWidth = maxWidth * multiplier
          Box(
            modifier =
              Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .horizontalScroll(rememberScrollState()),
          ) {
            LossOfChartCanvas(
              result = result,
              tank = tank,
              modifier = Modifier.width(chartWidth).aspectRatio(672f / 445f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProbeZoomBarButton(
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(6.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = Color(0xFF204550),
        contentColor = Color.White,
        disabledContainerColor = Color(0xFF17333C),
        disabledContentColor = Color(0xFF779491),
      ),
    border = BorderStroke(1.dp, Color(0xFF62827E)),
    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
    modifier = Modifier.height(42.dp).testTag(testTag),
  ) {
    Text(text = label, fontSize = 15.sp)
  }
}
