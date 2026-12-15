package com.example.fuelguide.fuel

import android.content.res.AssetManager
import java.io.InputStream
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow

class FuelValidationException(message: String) : IllegalArgumentException(message)

object FuelCalculator {
  private const val NEAR = 0.00002
  private val numberRegex = Regex("^[+-]?(?:\\d+(?:[.,]\\d+)?|[.,]\\d+)$")

  fun loadChartData(assets: AssetManager): ChartData =
    assets.open("chart_data.json").use(::parseChartData)

  fun parseChartData(inputStream: InputStream): ChartData {
    val text = inputStream.bufferedReader().use { it.readText() }
    val xTicks = parseDoubleArray(extractArraySection(text, "\"x\""))
    val yTicks = parseDoubleArray(extractArraySection(text, "\"y\""))
    val innerCurves = parseCurveArray(extractArraySection(text, "\"inner\""))
    val outerCurves = parseCurveArray(extractArraySection(text, "\"outer\""))
    return ChartData(xTicks, yTicks, innerCurves, outerCurves)
  }

  private fun extractArraySection(json: String, key: String): String {
    val keyIdx = json.indexOf(key)
    require(keyIdx >= 0) { "Missing key $key in chart_data.json" }
    val start = json.indexOf('[', keyIdx)
    var depth = 0
    for (i in start until json.length) {
      when (json[i]) {
        '[' -> depth++
        ']' -> {
          depth--
          if (depth == 0) return json.substring(start, i + 1)
        }
      }
    }
    error("Unclosed array for $key")
  }

  private fun parseDoubleArray(section: String): List<Double> =
    Regex("-?\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?")
      .findAll(section)
      .map { it.value.toDouble() }
      .toList()

  private fun parseCurveArray(section: String): List<List<ChartPoint>> {
    val curves = mutableListOf<List<ChartPoint>>()
    var i = 1
    while (i < section.length - 1) {
      if (section[i] == '[') {
        val start = i
        var depth = 0
        while (i < section.length) {
          if (section[i] == '[') depth++
          else if (section[i] == ']') {
            depth--
            if (depth == 0) break
          }
          i++
        }
        val nums = parseDoubleArray(section.substring(start, i + 1))
        val pts = ArrayList<ChartPoint>(nums.size / 2)
        for (k in nums.indices step 2) {
          pts.add(ChartPoint(nums[k], nums[k + 1]))
        }
        curves.add(pts)
      }
      i++
    }
    return curves
  }

  fun parseNumber(raw: String?, label: String): Double {
    val s = raw?.trim().orEmpty()
    if (!numberRegex.matches(s)) {
      throw FuelValidationException(
        "Enter a number for $label. Use a period or comma as the decimal separator."
      )
    }
    val n = s.replace(',', '.').toDoubleOrNull()
    if (n == null || !n.isFinite()) {
      throw FuelValidationException("Check $label.")
    }
    return n
  }

  fun at(points: List<ChartPoint>, x: Double): Double? {
    val last = points.lastIndex
    if (x < points[0].x - NEAR || x > points[last].x + NEAR) return null
    if (x <= points[0].x) return points[0].y
    if (x >= points[last].x) return points[last].y
    var a = 0
    var b = last
    while (b - a > 1) {
      val mid = (a + b) ushr 1
      if (points[mid].x <= x) a = mid else b = mid
    }
    val pa = points[a]
    val pb = points[b]
    return pa.y + (pb.y - pa.y) * (x - pa.x) / (pb.x - pa.x)
  }

  fun curve(data: ChartData, isInner: Boolean, cm: Double): List<ChartPoint> {
    val curves = if (isInner) data.innerCurves else data.outerCurves
    val label = if (isInner) "Inner" else "Outer"
    if (cm < 1.0 || cm > curves.size.toDouble()) {
      throw FuelValidationException("$label MMI is outside the chart range of 1–${curves.size} cm.")
    }
    val lowerIndex = floor(cm).toInt() - 1
    val upperIndex = ceil(cm).toInt() - 1
    val a = curves[lowerIndex]
    val b = curves[upperIndex]
    if (a === b) return a
    val lo = maxOf(a.first().x, b.first().x)
    val hi = minOf(a.last().x, b.last().x)
    val fraction = cm % 1.0
    val xs = (a.map { it.x } + b.map { it.x })
      .filter { it in lo..hi }
      .distinct()
      .sorted()
    return xs.map { x ->
      val ya = at(a, x)!!
      val yb = at(b, x)!!
      ChartPoint(x, ya + fraction * (yb - ya))
    }
  }

  private fun intersection(a: List<ChartPoint>, b: List<ChartPoint>): Double {
    val left = maxOf(a.first().x, b.first().x)
    val right = minOf(a.last().x, b.last().x)
    fun gap(x: Double): Double = at(a, x)!! - at(b, x)!!
    val first = gap(left)
    val last = gap(right)
    if (abs(first) < NEAR) return left
    if (abs(last) < NEAR) return right
    if (first * last > 0) {
      throw FuelValidationException(
        "The two MMI curves do not intersect on this chart. Check the inner and outer readings."
      )
    }
    var lo = left
    var hi = right
    repeat(48) {
      val mid = (lo + hi) / 2.0
      if (gap(mid) * first > 0) lo = mid else hi = mid
    }
    return (lo + hi) / 2.0
  }

  fun calculate(
    data: ChartData,
    mode: ReadingMode,
    outerRaw: String,
    innerRaw: String,
    rollRaw: String,
    densityRaw: String,
    densityUnit: DensityUnit,
  ): FuelResult {
    val rollTicks = data.xTicks.mapIndexed { i, x -> ChartPoint(i / 2.0 - 2.0, x) }
    val inverseRoll = rollTicks.map { ChartPoint(it.y, it.x) }
    val literTicks = data.yTicks.mapIndexed { i, y -> ChartPoint(y, i * 125.0) }.reversed()

    var outerCm: Double? = null
    var innerCm: Double? = null
    var selectedOuter: List<ChartPoint>? = null
    var selectedInner: List<ChartPoint>? = null

    if (mode == ReadingMode.INNER || mode == ReadingMode.PAIR) {
      innerCm = parseNumber(innerRaw, "inner MMI")
      selectedInner = curve(data, isInner = true, cm = innerCm)
    }
    if (mode == ReadingMode.OUTER || mode == ReadingMode.PAIR) {
      outerCm = parseNumber(outerRaw, "outer MMI")
      selectedOuter = curve(data, isInner = false, cm = outerCm)
    }

    val x: Double =
      if (mode == ReadingMode.PAIR) {
        intersection(selectedInner!!, selectedOuter!!)
      } else {
        val roll = parseNumber(rollRaw, "roll attitude")
        if (roll < -2.0 || roll > 2.0) {
          throw FuelValidationException("Roll is outside the chart range of −2° to +2°.")
        }
        at(rollTicks, roll)!!
      }

    val targetCurve = selectedInner ?: selectedOuter!!
    val y =
      at(targetCurve, x)
        ?: throw FuelValidationException(
          "The MMI curve ends before this roll angle. The source chart does not give a volume here."
        )
    val liters =
      at(literTicks, y)
        ?: throw FuelValidationException(
          "The point is outside the labeled volume scale (0–3,000 L). This chart cannot provide a volume or mass here."
        )

    var density: Double? = null
    if (densityRaw.trim().isNotEmpty()) {
      var d = parseNumber(densityRaw, "fuel density")
      if (densityUnit == DensityUnit.KG_PER_M3) d /= 1000.0
      if (d <= 0.0) throw FuelValidationException("Fuel density must be greater than zero.")
      if (d >= 2.0) {
        throw FuelValidationException(
          "Check the density unit. For example, 800 kg/m³ equals 0.800 kg/L."
        )
      }
      density = d
    }

    val rollOut = at(inverseRoll, x) ?: 0.0
    val kg = density?.let { liters * it }
    return FuelResult(
      mode = mode,
      outerCm = outerCm,
      innerCm = innerCm,
      selectedInner = selectedInner,
      selectedOuter = selectedOuter,
      x = x,
      y = y,
      roll = rollOut,
      liters = liters,
      density = density,
      kg = kg,
    )
  }

  fun formatNumber(value: Double, maxFractionDigits: Int = 0): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    nf.maximumFractionDigits = maxFractionDigits
    return nf.format(value)
  }

  fun formatSigned(value: Double, maxFractionDigits: Int = 2): String {
    val threshold = 0.5 * 10.0.pow(-maxFractionDigits)
    val clean = if (abs(value) < threshold) 0.0 else value
    val prefix = if (value > threshold) "+" else ""
    return prefix + formatNumber(clean, maxFractionDigits)
  }

  fun formatInputLine(result: FuelResult): String {
    val parts = buildList {
      result.outerCm?.let { add("Outer ${formatNumber(it, 5)} cm") }
      result.innerCm?.let { add("Inner ${formatNumber(it, 5)} cm") }
      val rollLabel = if (result.mode == ReadingMode.PAIR) "Calculated roll " else "Roll "
      add("$rollLabel${formatSigned(result.roll, 3)}°")
    }
    return parts.joinToString("   ·   ")
  }
}
