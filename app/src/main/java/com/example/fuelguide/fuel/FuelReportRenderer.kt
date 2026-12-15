package com.example.fuelguide.fuel

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.min

object FuelReportRenderer {
  private const val SCALE = 2f
  private const val REPORT_W = 760f
  private const val REPORT_H = 1060f

  fun renderReportBitmap(data: ChartData, result: FuelResult): Bitmap {
    val bitmap =
      Bitmap.createBitmap(
        (REPORT_W * SCALE).toInt(),
        (REPORT_H * SCALE).toInt(),
        Bitmap.Config.ARGB_8888,
      )
    val canvas = Canvas(bitmap)
    canvas.scale(SCALE, SCALE)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F5F5EE") }
    canvas.drawRect(0f, 0f, REPORT_W, REPORT_H, bgPaint)

    val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#102D3A") }
    canvas.drawRect(0f, 0f, REPORT_W, 131f, headerPaint)

    val textPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        color = Color.parseColor("#B8D4CC")
        textSize = 17f
        letterSpacing = 0.08f
      }
    canvas.drawText("ATR 72   /   use MMI (master magnetic indicator)   /   Per tank", 34f, 38f, textPaint)

    textPaint.letterSpacing = 0f
    textPaint.color = Color.WHITE
    textPaint.textSize = 43f
    textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    canvas.drawText("Fuel Quantity Manual Check", 32f, 95f, textPaint)

    val darkInk = Color.parseColor("#173844")
    textPaint.color = darkInk
    textPaint.textSize = 25f
    val modeTitle =
      when (result.mode) {
        ReadingMode.INNER -> "Inner MMI + roll"
        ReadingMode.OUTER -> "Outer MMI + roll"
        ReadingMode.PAIR -> "Outer MMI + inner MMI"
      }
    canvas.drawText(modeTitle, 34f, 172f, textPaint)

    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.textSize = 19f
    canvas.drawText(FuelCalculator.formatInputLine(result), 34f, 205f, textPaint)

    textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    textPaint.textSize = 38f
    canvas.drawText("≈ ${FuelCalculator.formatNumber(result.liters)} L", 34f, 254f, textPaint)
    val kgText = result.kg?.let { "≈ ${FuelCalculator.formatNumber(it)} kg" } ?: "— kg"
    canvas.drawText(kgText, 335f, 254f, textPaint)

    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.textSize = 18f
    val densityText =
      result.density?.let { "Density ${FuelCalculator.formatNumber(it, 6)} kg/L" }
        ?: "Fuel density not entered."
    canvas.drawText(densityText, 34f, 288f, textPaint)

    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    canvas.drawRoundRect(RectF(24f, 314f, 736f, 966f), 12f, 12f, cardPaint)

    canvas.save()
    canvas.translate(60f, 318f)
    drawNomogramOnCanvas(canvas, data, result)
    canvas.restore()

    textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    textPaint.textSize = 16f
    textPaint.color = Color.parseColor("#A9481E")
    canvas.drawText("Inner MMI", 35f, 990f, textPaint)
    textPaint.color = Color.parseColor("#007E7A")
    canvas.drawText("Outer MMI", 141f, 990f, textPaint)
    textPaint.color = Color.parseColor("#1F3E67")
    canvas.drawText("– –  Reading line", 260f, 990f, textPaint)

    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.color = darkInk
    textPaint.textSize = 15f
    canvas.drawText("ref MP ATR-A-12-11-28-A-FB429-00TTQ-A-003-01", 35f, 1023f, textPaint)
    textPaint.textSize = 14f
    canvas.drawText(
      "Chart estimate for training. Verify against the applicable maintenance data.",
      35f,
      1045f,
      textPaint,
    )

    return bitmap
  }

  private fun drawNomogramOnCanvas(canvas: Canvas, data: ChartData, result: FuelResult) {
    val x0 = 72f
    val x1 = 585f
    val y0 = 41f
    val y1 = 574f
    val minX = data.xTicks.first().toFloat()
    val maxX = data.xTicks.last().toFloat()
    val maxY = data.yTicks.first().toFloat()

    fun mapX(x: Double): Float = x0 + ((x.toFloat() - minX) * (x1 - x0) / (maxX - minX))
    fun mapY(y: Double): Float = y0 + ((y.toFloat() - 60f) * (y1 - y0) / (maxY - 60f))

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    fillPaint.color = Color.WHITE
    canvas.drawRect(0f, 0f, 640f, 640f, fillPaint)

    val textPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#173844")
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textSize = 17f
      }
    canvas.drawText("Volume (L)", x0, 24f, textPaint)
    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.textSize = 14f
    textPaint.textAlign = Paint.Align.RIGHT
    canvas.drawText("MMI (cm)", 627f, 24f, textPaint)

    fillPaint.color = Color.parseColor("#F2F4F3")
    canvas.drawRect(x0, y0, x1, mapY(data.yTicks[24]), fillPaint)

    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    textPaint.textSize = 15f
    data.yTicks.forEachIndexed { i, y ->
      val py = mapY(y)
      linePaint.color = Color.parseColor(if (i % 2 == 1) "#E3E9E6" else "#CCD8D3")
      linePaint.strokeWidth = 1f
      canvas.drawLine(x0, py, x1, py, linePaint)
      if (i % 2 == 0) {
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(FuelCalculator.formatNumber(i * 125.0), x0 - 9f, py + 5f, textPaint)
      }
    }

    textPaint.textAlign = Paint.Align.CENTER
    data.xTicks.forEachIndexed { i, x ->
      val px = mapX(x)
      linePaint.color = Color.parseColor(if (i == 4) "#A5B8B1" else "#D7E0DC")
      linePaint.strokeWidth = 1f
      canvas.drawLine(px, y0, px, y1, linePaint)
      canvas.drawText(FuelCalculator.formatSigned(i / 2.0 - 2.0, 1), px, y1 + 25f, textPaint)
    }

    linePaint.color = Color.parseColor("#D7E0DC")
    canvas.drawLine(x0, y0, x1, y0, linePaint)
    linePaint.color = Color.parseColor("#576D72")
    canvas.drawLine(x0, y1, x1, y1, linePaint)
    canvas.drawLine(x0, y0, x0, y1, linePaint)

    val innerColor = Color.parseColor("#A9481E")
    val outerColor = Color.parseColor("#007E7A")
    val innerBold = setOf(1, 5, 10, 15, 20, 25, 29)
    val outerBold = setOf(1, 5, 10, 14, 19)

    linePaint.strokeJoin = Paint.Join.ROUND
    fun drawFamily(curves: List<List<ChartPoint>>, bold: Set<Int>, ink: Int, majorHex: String, minorHex: String) {
      curves.forEachIndexed { idx, curve ->
        val major = (idx + 1) in bold
        linePaint.color = Color.parseColor(if (major) majorHex else minorHex)
        linePaint.strokeWidth = if (major) 1.35f else 0.8f
        val path = Path()
        curve.forEachIndexed { pIdx, pt ->
          val px = mapX(pt.x)
          val py = mapY(pt.y)
          if (pIdx == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        canvas.drawPath(path, linePaint)
      }
      var lastLabel = Float.POSITIVE_INFINITY
      bold.sorted().forEach { cm ->
        val end = curves[cm - 1].last()
        val yy = mapY(end.y)
        val ly = min(yy, lastLabel - 14f)
        linePaint.color = ink
        linePaint.strokeWidth = 1f
        canvas.drawLine(x1, yy, x1 + 10f, ly, linePaint)
        textPaint.color = ink
        textPaint.textSize = 13f
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(cm.toString(), x1 + 13f, ly + 4f, textPaint)
        lastLabel = ly
      }
    }

    drawFamily(data.innerCurves, innerBold, innerColor, "#B9907B", "#D6C4B8")
    drawFamily(data.outerCurves, outerBold, outerColor, "#73A5A0", "#B5CDC9")

    fun highlightCurve(curve: List<ChartPoint>, color: Int) {
      val path = Path()
      curve.forEachIndexed { i, pt ->
        val px = mapX(pt.x)
        val py = mapY(pt.y)
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
      }
      linePaint.color = Color.WHITE
      linePaint.strokeWidth = 5.3f
      canvas.drawPath(path, linePaint)
      linePaint.color = color
      linePaint.strokeWidth = 3.5f
      canvas.drawPath(path, linePaint)
    }
    result.selectedInner?.let { highlightCurve(it, innerColor) }
    result.selectedOuter?.let { highlightCurve(it, outerColor) }

    val gx = mapX(result.x)
    val gy = mapY(result.y)
    val guideColor = Color.parseColor("#1F3E67")
    linePaint.color = Color.WHITE
    linePaint.strokeWidth = 4.7f
    canvas.drawLine(gx, y1, gx, gy, linePaint)
    canvas.drawLine(x0, gy, gx, gy, linePaint)

    linePaint.color = guideColor
    linePaint.strokeWidth = 2.8f
    linePaint.pathEffect = DashPathEffect(floatArrayOf(7f, 4f), 0f)
    canvas.drawLine(gx, y1, gx, gy, linePaint)
    canvas.drawLine(x0, gy, gx, gy, linePaint)
    linePaint.pathEffect = null

    fillPaint.color = guideColor
    val arrow =
      Path().apply {
        moveTo(x0, gy)
        lineTo(x0 + 9f, gy - 4f)
        lineTo(x0 + 9f, gy + 4f)
        close()
        moveTo(gx, y1)
        lineTo(gx - 4f, y1 - 9f)
        lineTo(gx + 4f, y1 - 9f)
        close()
      }
    canvas.drawPath(arrow, fillPaint)

    fillPaint.color = Color.WHITE
    canvas.drawCircle(gx, gy, 6.1f, fillPaint)
    linePaint.color = guideColor
    linePaint.strokeWidth = 3.2f
    canvas.drawCircle(gx, gy, 6.1f, linePaint)
    fillPaint.color = guideColor
    canvas.drawCircle(gx, gy, 2.2f, fillPaint)

    textPaint.color = Color.parseColor("#173844")
    textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    textPaint.textSize = 17f
    textPaint.textAlign = Paint.Align.CENTER
    canvas.drawText("A/C roll attitude (°)", (x0 + x1) / 2f, 629f, textPaint)
  }
}
