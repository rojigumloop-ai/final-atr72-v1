package com.example.fuelguide.probe

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor

class ProbeValidationException(message: String) : IllegalArgumentException(message)

object ProbeTraceCalculator {
  const val TOLERANCE_KG = 50.0
  const val MIN_NOMINAL_KG = 150
  const val MAX_NOMINAL_KG = 2550
  const val STEP_KG = 150

  private val qtyRegex = Regex("^\\d+(?:[.,]\\d{1,2})?$")

  // Digitized printed LOSS OF curves from ATR-A-28-42-XX-07003-421A-A (Sheet 1 & 2)
  val traceRows: Map<Int, List<Int>> =
    linkedMapOf(
      150 to listOf(0),
      300 to listOf(115, 41, 0),
      450 to listOf(263, 196, 131, 0),
      600 to listOf(401, 352, 263, 109, 0),
      750 to listOf(541, 492, 405, 229, 0),
      900 to listOf(683, 629, 534, 348, 66, 0),
      1050 to listOf(826, 761, 671, 486, 170, 0),
      1200 to listOf(974, 904, 807, 610, 271, 0),
      1350 to listOf(1115, 1037, 953, 749, 369, 0),
      1500 to listOf(1259, 1170, 1092, 902, 467, 0),
      1650 to listOf(1399, 1304, 1230, 1046, 568, 79),
      1800 to listOf(1543, 1443, 1372, 1175, 668, 184),
      1950 to listOf(1683, 1575, 1511, 1303, 783, 288),
      2100 to listOf(1828, 1699, 1653, 1452, 878, 377),
      2250 to listOf(1966, 1822, 1806, 1602, 981, 459),
      2400 to listOf(2086, 1898, 1933, 1733, 1059, 572),
      2550 to listOf(2193, 1984, 2044, 1846, 1150, 660),
    )

  val nominalRows: List<Int> = traceRows.keys.toList()

  // Each index is a printed LOSS OF column, from left to right.
  val series: List<ProbeSeriesInfo> =
    listOf(
      ProbeSeriesInfo(
        number = 1,
        lhParts = listOf("15QT", "7QT", "501VC", "501QT"),
        rhParts = listOf("16QT", "8QT", "600VC", "600QT"),
      ),
      ProbeSeriesInfo(
        number = 6,
        lhParts = listOf("29QT", "27QT", "551VC"),
        rhParts = listOf("28QT", "26QT", "650VC"),
      ),
      ProbeSeriesInfo(
        number = 2,
        lhParts = listOf("17QT", "9QT", "503VC"),
        rhParts = listOf("18QT", "10QT", "602VC"),
      ),
      ProbeSeriesInfo(
        number = 4,
        lhParts = listOf("19QT", "11QT", "507VC"),
        rhParts = listOf("20QT", "12QT", "606VC"),
      ),
      ProbeSeriesInfo(
        number = 5,
        lhParts = listOf("21QT", "13QT", "511VC"),
        rhParts = listOf("22QT", "14QT", "610VC"),
      ),
      ProbeSeriesInfo(
        number = 3,
        lhParts = listOf("151QT", "153QT", "505VC"),
        rhParts = listOf("152QT", "154QT", "604VC"),
      ),
    )

  fun probeLabel(column: Int, tank: TankSide): ProbeLabel {
    val probe = series[column]
    val parts = probe.partsFor(tank)
    return ProbeLabel(name = "Probe ${probe.number}", fin = "${tank.code}-${parts[0]}")
  }

  private fun parseQty(text: String, field: String): Double {
    val raw = text.trim()
    if (!qtyRegex.matches(raw)) {
      throw ProbeValidationException(
        "Enter $field in kg, without thousands separators (up to two decimal places)."
      )
    }
    val parsed = raw.replace(',', '.').toDoubleOrNull()
    if (parsed == null || !parsed.isFinite()) {
      throw ProbeValidationException(
        "Enter $field in kg, without thousands separators (up to two decimal places)."
      )
    }
    return parsed
  }

  private fun buildProbeMatch(col: Int, mass: Double, tank: TankSide): ProbeMatch {
    val parts = series[col].partsFor(tank)
    val label = probeLabel(col, tank)
    return ProbeMatch(
      col = col,
      mass = mass,
      probeName = label.name,
      fin = label.fin,
      harness = parts[1],
      connector = parts[2],
      fuse = parts.getOrNull(3),
    )
  }

  private fun matchPoints(row: List<Double>, minimum: Double, tank: TankSide): List<ProbeMatch> =
    row.mapIndexedNotNull { col, mass ->
      if (abs(mass - minimum) <= TOLERANCE_KG) {
        buildProbeMatch(col, mass, tank)
      } else {
        null
      }
    }

  private fun findNearestMatch(row: List<Double>, minimum: Double, tank: TankSide): ProbeMatch? {
    val bestCol = row.indices.minByOrNull { col -> abs(row[col] - minimum) } ?: return null
    return buildProbeMatch(bestCol, row[bestCol], tank)
  }

  fun calculate(realInput: String, minimumInput: String, tank: TankSide): ProbeTraceResult {
    val real = parseQty(realInput, "the real quantity")
    val minimum = parseQty(minimumInput, "the minimum indicated quantity")
    if (real < MIN_NOMINAL_KG.toDouble() || real > MAX_NOMINAL_KG.toDouble()) {
      throw ProbeValidationException(
        "Real quantity must be between 150 and 2,550 kg, the printed nominal range."
      )
    }
    if (minimum >= real) {
      throw ProbeValidationException(
        "Use the lowest indication during the fluctuation. It must be below the real quantity."
      )
    }

    val lo = floor(real / STEP_KG).toInt() * STEP_KG
    val hi = ceil(real / STEP_KG).toInt() * STEP_KG
    val printed = lo == hi
    val loRow = traceRows[lo] ?: error("Missing row for $lo")
    val hiRow = traceRows[hi] ?: error("Missing row for $hi")

    val curve =
      if (printed) {
        loRow.map { it.toDouble() }
      } else {
        loRow.mapIndexed { i, mass -> mass + (hiRow[i] - mass) * (real - lo) / (hi - lo) }
      }

    val matches = if (printed) matchPoints(curve, minimum, tank) else emptyList()
    val nearestMatch = if (matches.isEmpty()) findNearestMatch(curve, minimum, tank) else null
    return ProbeTraceResult(
      real = real,
      minimum = minimum,
      tank = tank,
      lo = lo,
      hi = hi,
      curve = curve,
      printed = printed,
      matches = matches,
      nearestMatch = nearestMatch,
    )
  }

  fun outcome(result: ProbeTraceResult): String =
    when {
      !result.printed -> "Between printed curves"
      result.matches.isEmpty() -> "No matching printed point"
      result.matches.size == 1 -> "Possible assembly"
      else -> "${result.matches.size} possible assemblies"
    }

  fun reason(result: ProbeTraceResult): String =
    when {
      !result.printed -> {
        val nearestNote =
          result.nearestMatch?.let {
            " Closest to the drawn line is ${it.probeName} (${it.fin}) at ≈ ${formatNumber(it.mass)} kg."
          }.orEmpty()
        "The nominal quantity lies between ${formatNumber(result.lo.toDouble())} and ${formatNumber(result.hi.toDouble())} kg. " +
          "The dashed curve is interpolated.$nearestNote Confirm against printed points or ATR maintenance data."
      }
      result.matches.isEmpty() -> {
        val nearestNote =
          result.nearestMatch?.let {
            " Closest to the drawn line is ${it.probeName} (${it.fin}) at ≈ ${formatNumber(it.mass)} kg."
          }.orEmpty()
        "No printed point on this nominal curve is within ±50 kg of the minimum indication.$nearestNote"
      }
      else ->
        "All printed points within ±50 kg are shown. The chart identifies a possible assembly. Further fault isolation distinguishes its components."
    }

  fun formatNumber(value: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.US)
    nf.maximumFractionDigits = 2
    return nf.format(value)
  }

  fun formatFilenameToken(value: Double): String {
    val rounded = kotlin.math.round(value * 100.0) / 100.0
    return if (rounded % 1.0 == 0.0) {
      rounded.toInt().toString()
    } else {
      rounded.toString()
    }
  }
}
