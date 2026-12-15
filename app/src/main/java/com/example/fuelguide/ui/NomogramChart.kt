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
import androidx.compose.ui.geometry.Size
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
import com.example.fuelguide.fuel.ChartData
import com.example.fuelguide.fuel.ChartPoint
import com.example.fuelguide.fuel.FuelCalculator
import com.example.fuelguide.fuel.FuelResult
import com.example.fuelguide.ui.theme.LocalAtrColors
import kotlin.math.min

@Composable
fun NomogramChartCanvas(
  chartData: ChartData,
  result: FuelResult?,
  modifier: Modifier = Modifier,
) {
  val colors = LocalAtrColors.current
  val chartBg = colors.chartBg
  val shadedBg = colors.chartShadedBg
  val gridMinor = colors.chartGridMinor
  val gridMajor = colors.chartGridMajor
  val axisLineColor = colors.chartAxisLine
  val innerInk = colors.orangeAccent
  val outerInk = colors.tealAccent
  val innerMajor = colors.chartInnerMajor
  val innerMinor = colors.chartInnerMinor
  val outerMajor = colors.chartOuterMajor
  val outerMinor = colors.chartOuterMinor
  val guideColor = colors.guideBlue
  val inkArgb = colors.inkPrimary.toArgb()
  val innerInkArgb = innerInk.toArgb()
  val outerInkArgb = outerInk.toArgb()

  Canvas(
    modifier =
      modifier.semantics {
        contentDescription = "ATR 72 MMI and roll chart"
      },
  ) {
    val s = minOf(size.width, size.height) / 640f
    val x0 = 72f * s
    val x1 = 585f * s
    val y0 = 41f * s
    val y1 = 574f * s
    val minX = chartData.xTicks.first().toFloat()
    val maxX = chartData.xTicks.last().toFloat()
    val maxY = chartData.yTicks.first().toFloat()

    fun mapX(x: Double): Float = x0 + ((x.toFloat() - minX) * (x1 - x0) / (maxX - minX))
    fun mapY(y: Double): Float = y0 + ((y.toFloat() - 60f) * (y1 - y0) / (maxY - 60f))

    drawRect(color = chartBg, size = size)

    val textPaint =
      AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        color = inkArgb
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textSize = 17f * s
      }
    drawContext.canvas.nativeCanvas.drawText("Volume (L)", x0, 24f * s, textPaint)

    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.textSize = 14f * s
    textPaint.textAlign = AndroidPaint.Align.RIGHT
    drawContext.canvas.nativeCanvas.drawText("MMI (cm)", 627f * s, 24f * s, textPaint)

    val shadedHeight = mapY(chartData.yTicks[24]) - y0
    if (shadedHeight > 0f) {
      drawRect(
        color = shadedBg,
        topLeft = Offset(x0, y0),
        size = Size(x1 - x0, shadedHeight),
      )
    }

    textPaint.textSize = 15f * s
    chartData.yTicks.forEachIndexed { i, y ->
      val py = mapY(y)
      drawLine(
        color = if (i % 2 == 1) gridMinor else gridMajor,
        start = Offset(x0, py),
        end = Offset(x1, py),
        strokeWidth = 1f * s,
      )
      if (i % 2 == 0) {
        textPaint.textAlign = AndroidPaint.Align.RIGHT
        drawContext.canvas.nativeCanvas.drawText(
          FuelCalculator.formatNumber(i * 125.0),
          x0 - 9f * s,
          py + 5f * s,
          textPaint,
        )
      }
    }

    textPaint.textAlign = AndroidPaint.Align.CENTER
    chartData.xTicks.forEachIndexed { i, x ->
      val px = mapX(x)
      drawLine(
        color = if (i == 4) axisLineColor else gridMajor,
        start = Offset(px, y0),
        end = Offset(px, y1),
        strokeWidth = 1f * s,
      )
      drawContext.canvas.nativeCanvas.drawText(
        FuelCalculator.formatSigned(i / 2.0 - 2.0, 1),
        px,
        y1 + 25f * s,
        textPaint,
      )
    }

    drawLine(gridMajor, Offset(x0, y0), Offset(x1, y0), strokeWidth = 1f * s)
    drawLine(axisLineColor, Offset(x0, y1), Offset(x1, y1), strokeWidth = 1f * s)
    drawLine(axisLineColor, Offset(x0, y0), Offset(x0, y1), strokeWidth = 1f * s)

    val innerBold = setOf(1, 5, 10, 15, 20, 25, 29)
    val outerBold = setOf(1, 5, 10, 14, 19)

    fun drawCurves(
      curves: List<List<ChartPoint>>,
      bold: Set<Int>,
      ink: Color,
      inkInt: Int,
      majorColor: Color,
      minorColor: Color,
    ) {
      curves.forEachIndexed { idx, pts ->
        val major = (idx + 1) in bold
        val path = Path()
        pts.forEachIndexed { pIdx, pt ->
          val px = mapX(pt.x)
          val py = mapY(pt.y)
          if (pIdx == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        drawPath(
          path = path,
          color = if (major) majorColor else minorColor,
          style = Stroke(width = (if (major) 1.35f else 0.8f) * s, join = StrokeJoin.Round),
        )
      }

      var lastLabel = Float.POSITIVE_INFINITY
      bold.sorted().forEach { cm ->
        val end = curves[cm - 1].last()
        val yy = mapY(end.y)
        val ly = min(yy, lastLabel - 14f * s)
        drawLine(ink, Offset(x1, yy), Offset(x1 + 10f * s, ly), strokeWidth = 1f * s)
        textPaint.color = inkInt
        textPaint.textSize = 13f * s
        textPaint.textAlign = AndroidPaint.Align.LEFT
        drawContext.canvas.nativeCanvas.drawText(cm.toString(), x1 + 13f * s, ly + 4f * s, textPaint)
        lastLabel = ly
      }
    }

    drawCurves(
      curves = chartData.innerCurves,
      bold = innerBold,
      ink = innerInk,
      inkInt = innerInkArgb,
      majorColor = innerMajor,
      minorColor = innerMinor,
    )
    drawCurves(
      curves = chartData.outerCurves,
      bold = outerBold,
      ink = outerInk,
      inkInt = outerInkArgb,
      majorColor = outerMajor,
      minorColor = outerMinor,
    )

    if (result != null) {
      fun highlight(pts: List<ChartPoint>, color: Color) {
        val path = Path()
        pts.forEachIndexed { i, pt ->
          val px = mapX(pt.x)
          val py = mapY(pt.y)
          if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        drawPath(path, chartBg, style = Stroke(width = 5.3f * s, join = StrokeJoin.Round))
        drawPath(path, color, style = Stroke(width = 3.5f * s, join = StrokeJoin.Round))
      }
      result.selectedInner?.let { highlight(it, innerInk) }
      result.selectedOuter?.let { highlight(it, outerInk) }

      val gx = mapX(result.x)
      val gy = mapY(result.y)

      drawLine(chartBg, Offset(gx, y1), Offset(gx, gy), strokeWidth = 4.7f * s)
      drawLine(chartBg, Offset(x0, gy), Offset(gx, gy), strokeWidth = 4.7f * s)

      val dash = PathEffect.dashPathEffect(floatArrayOf(7f * s, 4f * s), 0f)
      drawLine(guideColor, Offset(gx, y1), Offset(gx, gy), strokeWidth = 2.8f * s, pathEffect = dash)
      drawLine(guideColor, Offset(x0, gy), Offset(gx, gy), strokeWidth = 2.8f * s, pathEffect = dash)

      val arrows =
        Path().apply {
          moveTo(x0, gy)
          lineTo(x0 + 9f * s, gy - 4f * s)
          lineTo(x0 + 9f * s, gy + 4f * s)
          close()
          moveTo(gx, y1)
          lineTo(gx - 4f * s, y1 - 9f * s)
          lineTo(gx + 4f * s, y1 - 9f * s)
          close()
        }
      drawPath(arrows, guideColor)

      drawCircle(color = chartBg, radius = 6.1f * s, center = Offset(gx, gy))
      drawCircle(
        color = guideColor,
        radius = 6.1f * s,
        center = Offset(gx, gy),
        style = Stroke(width = 3.2f * s),
      )
      drawCircle(color = guideColor, radius = 2.2f * s, center = Offset(gx, gy))
    }

    textPaint.color = inkArgb
    textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    textPaint.textSize = 17f * s
    textPaint.textAlign = AndroidPaint.Align.CENTER
    drawContext.canvas.nativeCanvas.drawText(
      "A/C roll attitude (°)",
      (x0 + x1) / 2f,
      629f * s,
      textPaint,
    )
  }
}

@Composable
fun EnlargedChartDialog(
  chartData: ChartData,
  result: FuelResult?,
  zoomLevel: Int,
  onZoomIn: () -> Unit,
  onZoomOut: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = LocalAtrColors.current
  val multiplier =
    when (zoomLevel) {
      0 -> 1.0f
      1 -> 1.5f
      2 -> 2.1f
      else -> 3.0f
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
            text = "MMI chart",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ZoomBarButton(
              label = "−",
              enabled = zoomLevel > 0,
              onClick = onZoomOut,
              testTag = "zoom_out_button",
            )
            ZoomBarButton(
              label = "+",
              enabled = zoomLevel < 3,
              onClick = onZoomIn,
              testTag = "zoom_in_button",
            )
            ZoomBarButton(
              label = "Close",
              enabled = true,
              onClick = onDismiss,
              testTag = "zoom_close_button",
            )
          }
        }

        val summary =
          if (result != null) {
            "${FuelCalculator.formatInputLine(result)} · ≈ ${FuelCalculator.formatNumber(result.liters)} L"
          } else {
            "Inner MMI (orange) · Outer MMI (teal)"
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
          val chartSide = maxWidth * multiplier
          Box(
            modifier =
              Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .horizontalScroll(rememberScrollState()),
          ) {
            NomogramChartCanvas(
              chartData = chartData,
              result = result,
              modifier = Modifier.width(chartSide).aspectRatio(1f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ZoomBarButton(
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
