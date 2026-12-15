package com.example.fuelguide.fuel

enum class ReadingMode(val key: String, val label: String) {
  INNER("inner", "Inner + roll"),
  OUTER("outer", "Outer + roll"),
  PAIR("pair", "Outer + inner"),
}

enum class DensityUnit(val label: String) {
  KG_PER_L("kg/L"),
  KG_PER_M3("kg/m³"),
}

data class ChartPoint(val x: Double, val y: Double)

data class ChartData(
  val xTicks: List<Double>,
  val yTicks: List<Double>,
  val innerCurves: List<List<ChartPoint>>,
  val outerCurves: List<List<ChartPoint>>,
)

data class FuelResult(
  val mode: ReadingMode,
  val outerCm: Double?,
  val innerCm: Double?,
  val selectedInner: List<ChartPoint>?,
  val selectedOuter: List<ChartPoint>?,
  val x: Double,
  val y: Double,
  val roll: Double,
  val liters: Double,
  val density: Double?,
  val kg: Double?,
)
