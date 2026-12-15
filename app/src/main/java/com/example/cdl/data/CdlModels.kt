package com.example.cdl.data

enum class AtaChapter(val code: String, val title: String, val shortLabel: String) {
  ATA_23("23", "COMMUNICATIONS", "23 Comm"),
  ATA_27("27", "FLIGHT CONTROLS", "27 Flt Ctrl"),
  ATA_32("32", "LANDING GEAR", "32 Gear"),
  ATA_34("34", "NAVIGATION", "34 Nav"),
  ATA_52("52", "DOORS", "52 Doors"),
  ATA_53("53", "FUSELAGE", "53 Fuselage"),
  ATA_55("55", "STABILIZER", "55 Stab"),
  ATA_61("61", "PROPELLER", "61 Prop"),
  ATA_79("79", "OIL", "79 Oil"),
}

data class CdlItem(
  val id: String,
  val chapter: AtaChapter,
  val title: String,
  val revisionTag: String? = null,
  val approvalDate: String,
  val effectivity: String,
  val approvalStatus: String = "APPROVED",
  val ni: String,
  val nr: String,
  val placardRequired: Boolean,
  val maintenanceRequired: Boolean,
  val summaryCondition: String,
  val conditions: List<String> = emptyList(),
  val notes: List<String> = emptyList(),
  val maxSpeedKt: Int? = null,
  val noIcing: Boolean = false,
  val noRain: Boolean = false,
  val gearDownOnly: Boolean = false,
  val operationalReminder: String? = null,
)

data class GeneralGuideSection(
  val code: String,
  val title: String,
  val effectiveDate: String,
  val points: List<String>,
)

enum class DispatchStatus {
  IDLE,
  ALLOWED,
  PROHIBITED,
}

data class DispatchEvaluation(
  val status: DispatchStatus,
  val selectedItems: List<CdlItem>,
  val countedTotalItems: Int,
  val maxTotalOk: Boolean,
  val maxPerAtaOk: Boolean,
  val violatingChapters: List<AtaChapter>,
  val staticDischargerExemptUsed: Boolean,
  val mainGearCombinedUsed: Boolean,
  val navCombinedRuleUsed: Boolean,
  val maxSpeedKt: Int?,
  val noIcing: Boolean,
  val noRain: Boolean,
  val gearDownOnly: Boolean,
  val placardItems: List<CdlItem>,
  val operationalReminders: List<Pair<String, String>>,
)
