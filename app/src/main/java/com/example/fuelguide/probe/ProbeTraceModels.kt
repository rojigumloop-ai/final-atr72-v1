package com.example.fuelguide.probe

enum class TankSide(val code: String, val label: String, val fullName: String) {
  LH("LH", "Left", "Left tank"),
  RH("RH", "Right", "Right tank"),
}

data class ProbeSeriesInfo(
  val number: Int,
  val lhParts: List<String>,
  val rhParts: List<String>,
) {
  fun partsFor(tank: TankSide): List<String> = if (tank == TankSide.LH) lhParts else rhParts
}

data class ProbeLabel(val name: String, val fin: String)

data class ProbeMatch(
  val col: Int,
  val mass: Double,
  val probeName: String,
  val fin: String,
  val harness: String,
  val connector: String,
  val fuse: String?,
)

data class ProbeTraceResult(
  val real: Double,
  val minimum: Double,
  val tank: TankSide,
  val lo: Int,
  val hi: Int,
  val curve: List<Double>,
  val printed: Boolean,
  val matches: List<ProbeMatch>,
  val nearestMatch: ProbeMatch? = null,
)
