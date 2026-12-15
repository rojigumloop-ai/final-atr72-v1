package com.example.fuelguide.probe

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import kotlin.math.abs

object ProbeReportRenderer {
  private const val SCALE = 2f
  private const val REPORT_W = 780f

  fun renderReportBitmap(result: ProbeTraceResult): Bitmap {
    var y = 228f
    if (result.matches.isNotEmpty()) {
      y += result.matches.size * 60f
    } else {
      y += 30f
      if (!result.printed) {
        y += 22f
      }
      if (result.nearestMatch != null) {
        y += 56f
      }
    }
    y += 525f
    val reportH = y + 94f

    val bitmap =
      Bitmap.createBitmap(
        (REPORT_W * SCALE).toInt(),
        (reportH * SCALE).toInt(),
        Bitmap.Config.ARGB_8888,
      )
    val canvas = Canvas(bitmap)
    canvas.scale(SCALE, SCALE)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    canvas.drawRect(0f, 0f, REPORT_W, reportH, bgPaint)

    val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#112F3C") }
    canvas.drawRect(0f, 0f, REPORT_W, 115f, headerPaint)

    val textPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        color = Color.parseColor("#BCDAD0")
        textSize = 18f
      }
    canvas.drawText("ATR 72  /  FUEL INDICATION", 28f, 39f, textPaint)

    textPaint.color = Color.WHITE
    textPaint.textSize = 43f
    textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    canvas.drawText("Fuel Probe Trace", 26f, 88f, textPaint)

    val ink = Color.parseColor("#153540")
    val teal = Color.parseColor("#00756A")
    val orange = Color.parseColor("#A4511E")

    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.color = ink
    textPaint.textSize = 22f
    canvas.drawText(
      "${result.tank.fullName}  ·  Real ${ProbeTraceCalculator.formatNumber(result.real)} kg  ·  Minimum ${ProbeTraceCalculator.formatNumber(result.minimum)} kg",
      30f,
      153f,
      textPaint,
    )

    textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    textPaint.color = teal
    textPaint.textSize = 27f
    canvas.drawText(ProbeTraceCalculator.outcome(result), 30f, 194f, textPaint)

    var curY = 228f
    if (result.matches.isNotEmpty()) {
      for (match in result.matches) {
        val fuseSuffix = match.fuse?.let { "   /   Fuse $it" } ?: ""
        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.color = ink
        textPaint.textSize = 19f
        canvas.drawText(
          "${match.probeName} ${match.fin}   /   Harness ${match.harness}   /   Connector ${match.connector}$fuseSuffix",
          30f,
          curY,
          textPaint,
        )
        curY += 24f
        textPaint.color = Color.parseColor("#536A69")
        textPaint.textSize = 16f
        val diff = abs(result.minimum - match.mass)
        canvas.drawText(
          "Chart point ≈ ${ProbeTraceCalculator.formatNumber(match.mass)} kg   ·   Difference ${ProbeTraceCalculator.formatNumber(diff)} kg",
          30f,
          curY,
          textPaint,
        )
        curY += 36f
      }
    } else {
      textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
      textPaint.color = ink
      textPaint.textSize = 19f
      val message =
        if (result.printed) {
          "No point is within ±50 kg of the indicated minimum."
        } else {
          "Dashed curve is an estimate between ${ProbeTraceCalculator.formatNumber(result.lo.toDouble())} and ${ProbeTraceCalculator.formatNumber(result.hi.toDouble())} kg."
        }
      canvas.drawText(message, 30f, curY, textPaint)
      curY += 30f
      if (!result.printed) {
        textPaint.textSize = 17f
        canvas.drawText("Component identification requires a printed point.", 30f, curY, textPaint)
        curY += 22f
      }
      result.nearestMatch?.let { nearest ->
        val fuseSuffix = nearest.fuse?.let { "   /   Fuse $it" } ?: ""
        textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textPaint.color = orange
        textPaint.textSize = 18f
        canvas.drawText(
          "Closest to drawn line: ${nearest.probeName} ${nearest.fin}   /   Harness ${nearest.harness}   /   Connector ${nearest.connector}$fuseSuffix",
          30f,
          curY,
          textPaint,
        )
        curY += 23f
        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.color = Color.parseColor("#536A69")
        textPaint.textSize = 16f
        val diff = abs(result.minimum - nearest.mass)
        canvas.drawText(
          "Curve point ≈ ${ProbeTraceCalculator.formatNumber(nearest.mass)} kg   ·   Difference ${ProbeTraceCalculator.formatNumber(diff)} kg",
          30f,
          curY,
          textPaint,
        )
        curY += 33f
      }
    }

    canvas.save()
    canvas.translate(16f, curY)
    canvas.scale(1.13f, 1.13f)
    drawLossOfPlotOnCanvas(canvas, result, result.tank)
    canvas.restore()

    curY += 525f
    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    linePaint.color = teal
    linePaint.strokeWidth = 3f
    linePaint.pathEffect = null
    canvas.drawLine(32f, curY, 67f, curY, linePaint)

    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.color = ink
    textPaint.textSize = 15f
    canvas.drawText("Nominal curve", 75f, curY + 5f, textPaint)

    linePaint.color = orange
    linePaint.strokeWidth = 2.5f
    linePaint.pathEffect = DashPathEffect(floatArrayOf(7f, 4f), 0f)
    canvas.drawLine(230f, curY, 265f, curY, linePaint)
    linePaint.pathEffect = null

    canvas.drawText("Minimum indication", 273f, curY + 5f, textPaint)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink }
    canvas.drawCircle(474f, curY, 3f, fillPaint)
    canvas.drawText("Printed point", 487f, curY + 5f, textPaint)

    textPaint.textSize = 16f
    canvas.drawText("ATR-A-28-42-XX-07003-421A-A   ·   Sheet 1, 043DW-A-004-01", 30f, curY + 43f, textPaint)
    textPaint.textSize = 15f
    textPaint.color = Color.parseColor("#526966")
    canvas.drawText("Confirm suspected faults against the applicable ATR maintenance data.", 30f, curY + 68f, textPaint)

    return bitmap
  }

  private fun drawLossOfPlotOnCanvas(canvas: Canvas, result: ProbeTraceResult?, tank: TankSide) {
    val teal = Color.parseColor("#00756A")
    val orange = Color.parseColor("#A4511E")
    val ink = Color.parseColor("#153540")

    fun xAt(i: Int): Float = 65f + 93f * i
    fun yAt(kg: Double): Float = 353f - 313f * kg.toFloat() / 2550f

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    canvas.drawRect(0f, 0f, 672f, 445f, fillPaint)

    val textPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ink
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textSize = 16f
      }
    canvas.drawText("Fuel quantity (kg)", 8f, 23f, textPaint)

    textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
    textPaint.textAlign = Paint.Align.RIGHT
    canvas.drawText("${tank.code} tank", 630f, 23f, textPaint)

    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }

    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.textSize = 16f
    textPaint.color = Color.parseColor("#465E64")
    for (kg in 0..2550 step 150) {
      val py = yAt(kg.toDouble())
      linePaint.color = Color.parseColor("#DCE4E0")
      linePaint.strokeWidth = 1f
      canvas.drawLine(xAt(0), py, xAt(6), py, linePaint)
      if (kg % 300 == 0 || kg == 2550) {
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(ProbeTraceCalculator.formatNumber(kg.toDouble()), xAt(0) - 7f, py + 5f, textPaint)
      }
    }

    for (i in 0..6) {
      val px = xAt(i)
      linePaint.color = Color.parseColor("#C7D3CE")
      linePaint.strokeWidth = 1f
      canvas.drawLine(px, yAt(2550.0), px, yAt(0.0), linePaint)
      textPaint.textAlign = Paint.Align.CENTER
      if (i == 0) {
        textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textPaint.color = ink
        textPaint.textSize = 16f
        canvas.drawText("Real", px, 379f, textPaint)
      } else {
        val label = ProbeTraceCalculator.probeLabel(i - 1, tank)
        val isMatch =
          result?.matches?.any { it.col == i - 1 } == true ||
            result?.nearestMatch?.col == i - 1
        textPaint.color = if (isMatch) orange else ink
        textPaint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textPaint.textSize = 16f
        canvas.drawText(label.name, px, 379f, textPaint)
        textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        textPaint.textSize = 15f
        canvas.drawText(label.fin, px, 398f, textPaint)
      }
    }

    textPaint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    textPaint.textSize = 17f
    textPaint.color = Color.parseColor("#536A69")
    textPaint.textAlign = Paint.Align.CENTER
    canvas.drawText("Loss-of series by probe", 350f, 431f, textPaint)

    linePaint.strokeJoin = Paint.Join.ROUND
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    for (nominal in ProbeTraceCalculator.nominalRows) {
      val row = ProbeTraceCalculator.traceRows[nominal] ?: continue
      val path = Path().apply {
        moveTo(xAt(0), yAt(nominal.toDouble()))
        row.forEachIndexed { idx, mass -> lineTo(xAt(idx + 1), yAt(mass.toDouble())) }
      }
      linePaint.color = Color.parseColor("#B3C6BE")
      linePaint.strokeWidth = 1.4f
      canvas.drawPath(path, linePaint)

      dotPaint.color = Color.parseColor("#304347")
      row.forEachIndexed { idx, mass ->
        canvas.drawCircle(xAt(idx + 1), yAt(mass.toDouble()), 2.25f, dotPaint)
      }
    }

    if (result != null) {
      val curvePath = Path().apply {
        moveTo(xAt(0), yAt(result.real))
        result.curve.forEachIndexed { idx, mass -> lineTo(xAt(idx + 1), yAt(mass)) }
      }
      val curveDash = if (result.printed) null else DashPathEffect(floatArrayOf(9f, 5f), 0f)
      linePaint.pathEffect = curveDash
      linePaint.color = Color.WHITE
      linePaint.strokeWidth = 6f
      canvas.drawPath(curvePath, linePaint)

      linePaint.color = teal
      linePaint.strokeWidth = 3.5f
      canvas.drawPath(curvePath, linePaint)
      linePaint.pathEffect = null

      dotPaint.color = teal
      canvas.drawCircle(xAt(0), yAt(result.real), 5f, dotPaint)
      linePaint.color = Color.WHITE
      linePaint.strokeWidth = 1.4f
      canvas.drawCircle(xAt(0), yAt(result.real), 5f, linePaint)

      if (result.printed) {
        dotPaint.color = Color.parseColor("#243C40")
        result.curve.forEachIndexed { idx, mass ->
          canvas.drawCircle(xAt(idx + 1), yAt(mass), 3f, dotPaint)
        }
      }

      val yMin = yAt(result.minimum)
      linePaint.color = Color.WHITE
      linePaint.strokeWidth = 4f
      linePaint.pathEffect = null
      canvas.drawLine(xAt(0), yMin, xAt(6), yMin, linePaint)

      linePaint.color = orange
      linePaint.strokeWidth = 2.2f
      linePaint.pathEffect = DashPathEffect(floatArrayOf(8f, 5f), 0f)
      canvas.drawLine(xAt(0), yMin, xAt(6), yMin, linePaint)
      linePaint.pathEffect = null

      val markers = result.matches.ifEmpty { listOfNotNull(result.nearestMatch) }
      for (m in markers) {
        val mx = xAt(m.col + 1)
        val my = yAt(m.mass)
        linePaint.color = orange
        linePaint.strokeWidth = 2f
        linePaint.pathEffect = DashPathEffect(floatArrayOf(5f, 5f), 0f)
        canvas.drawLine(mx, my, mx, yAt(0.0), linePaint)
        linePaint.pathEffect = null

        dotPaint.color = Color.WHITE
        canvas.drawCircle(mx, my, 7f, dotPaint)
        linePaint.color = orange
        linePaint.strokeWidth = 3f
        canvas.drawCircle(mx, my, 7f, linePaint)
        dotPaint.color = ink
        canvas.drawCircle(mx, my, 2.6f, dotPaint)

        dotPaint.color = orange
        canvas.drawCircle(mx, yMin, 2.1f, dotPaint)
      }
    }
  }
}
