package com.example.fin

data class FinEntry(
  val fin: String,
  val designation: String,
  val isRevised: Boolean = false,
  val pdfPage: Int,
)

enum class FinFilter {
  ALL,
  REVISED,
}

fun searchFinEntries(
  entries: List<FinEntry>,
  query: String,
  filter: FinFilter = FinFilter.ALL,
): List<FinEntry> {
  val base =
    when (filter) {
      FinFilter.ALL -> entries
      FinFilter.REVISED -> entries.filter { it.isRevised }
    }
  val trimmed = query.trim()
  if (trimmed.isEmpty()) return base

  val normalizedQuery = trimmed.lowercase()
  val prefixMatches = mutableListOf<FinEntry>()
  val finContainsMatches = mutableListOf<FinEntry>()
  val designationMatches = mutableListOf<FinEntry>()

  for (entry in base) {
    val finLower = entry.fin.lowercase()
    val desLower = entry.designation.lowercase()
    when {
      finLower.startsWith(normalizedQuery) -> prefixMatches.add(entry)
      finLower.contains(normalizedQuery) -> finContainsMatches.add(entry)
      desLower.contains(normalizedQuery) -> designationMatches.add(entry)
    }
  }
  return prefixMatches + finContainsMatches + designationMatches
}

object FinCatalog {
  val entries: List<FinEntry> =
    listOf(
      // PDF Page 10 (ANNEX 1 Page 4)
      FinEntry("10WK1", "MULTIPURPOSE CONTROL & DISPLAY UNIT, MCDU 1", false, 10),
      FinEntry("10WK2", "MULTIPURPOSE CONTROL & DISPLAY UNIT, MCDU 2", false, 10),
      FinEntry("11RE", "HF ANTENNA", false, 10),
      FinEntry("13CA", "P/BSW TCS CAPT", false, 10),
      FinEntry("13RN", "P/BSW WHEEL STEERING", false, 10),
      FinEntry("14CA", "P/BSW TCS F/O", false, 10),
      FinEntry("14RN1", "PTT SWITCH-I/C, RT", false, 10),
      FinEntry("14RN2", "PTT SWITCH-I/C, RT", false, 10),
      FinEntry("155SN1", "GPS 1", false, 10),
      FinEntry("155SN2", "GPS 2", false, 10),
      FinEntry("15CV", "TRANSMITTER-FLAP POS, L", false, 10),
      FinEntry("16CV", "TRANSMITTER-FLAP POS, R", false, 10),
      FinEntry("18CA", "ACTUATOR-AP PITCH", false, 10),
      FinEntry("191TU", "MPC", true, 10),
      FinEntry("19CA", "ACTUATOR-AP YAW", false, 10),
      FinEntry("19FU", "SENSOR-ANGLE OF ATTACK, L", true, 10),
      FinEntry("1CG", "ACTUATOR-TRIM, AIL", false, 10),
      FinEntry("1FF1", "VALVE-FLUX, 1", false, 10),
      FinEntry("1FF2", "VALVE-FLUX, 2", false, 10),
      FinEntry("1FH", "HUD COMPUTER UNIT", true, 10),
      FinEntry("1FL1", "COMPUTER-AIR DATA, 1", false, 10),
      FinEntry("1FL2", "COMPUTER-AIR DATA, 2", false, 10),
      FinEntry("1FP1", "REFERENCE UNIT-ATTITUDE AND HEADING, AHRU 1", false, 10),
      FinEntry("1FP2", "REFERENCE UNIT-ATTITUDE AND HEADING, AHRU 2", false, 10),
      FinEntry("1FS", "CLOCK-CAPT", false, 10),
      FinEntry("1RB", "COMPUTER ACARS", false, 10),
      FinEntry("1RC1", "TRANSCEIVER-VHF, 1", false, 10),
      FinEntry("1RC2", "TRANSCEIVER-VHF, 2", false, 10),
      FinEntry("1RC3", "TRANSCEIVER-VHF, 3", false, 10),
      FinEntry("1RE1", "TRANSCEIVER-HF, 1", false, 10),
      FinEntry("1RE2", "TRANSCEIVER-HF, 2", false, 10),
      FinEntry("1RS1", "RECEIVER-VOR/ILS/MKR, 1", false, 10),
      FinEntry("1RS2", "RECEIVER-VOR/ILS/MKR, 2", false, 10),
      FinEntry("1SA1", "TRANSCEIVER-RADIO ALTIMETER 1", false, 10),
      FinEntry("1SA2", "TRANSCEIVER-RADIO ALTIMETER 2", false, 10),
      FinEntry("1SD1", "INTERROGATOR-DME, 1", false, 10),
      FinEntry("1SD2", "INTERROGATOR-DME, 2", false, 10),
      FinEntry("1SG", "TRANSMITTER RECEIVER TCAS", false, 10),
      FinEntry("1SH1", "TRANSPONDER-ATC, 1", false, 10),
      FinEntry("1SH2", "TRANSPONDER-ATC, 2", false, 10),
      FinEntry("1TF1A1", "CPM1", false, 10),
      FinEntry("1TF1B1", "IOM-S1", false, 10),
      FinEntry("1TF1F1", "IOM-AP1", false, 10),
      // PDF Page 11 (ANNEX 1 Page 5)
      FinEntry("1TF1G1", "IOM-DC1", false, 11),
      FinEntry("1TF1H1", "IOM-DC2", false, 11),
      FinEntry("1TF1S1", "SWM1", false, 11),
      FinEntry("1TF1SW1", "CPM LOAD", true, 11),
      FinEntry("1TF1SW3", "FWMCF LOAD", true, 11),
      FinEntry("1TF2A1", "CPM2", false, 11),
      FinEntry("1TF2B1", "IOM-S2", false, 11),
      FinEntry("1TF2F1", "IOM-AP2", false, 11),
      FinEntry("1TF2G1", "IOM-DC1", false, 11),
      FinEntry("1TF2H1", "IOM-DC2", false, 11),
      FinEntry("1TF2S1", "SWM2", false, 11),
      FinEntry("1TF2SW1", "CPM LOAD", true, 11),
      FinEntry("1TF2SW3", "FWMCF LOAD", true, 11),
      FinEntry("1TU", "FDAU/MPC", false, 11),
      FinEntry("1UA1", "MFC1", false, 11),
      FinEntry("1UA2", "MFC2", false, 11),
      FinEntry("1WK1", "INTEGRATED AVIONICS DISPLAY, PFD1", false, 11),
      FinEntry("1WK1CF", "COMPACT FLASH CARD", true, 11),
      FinEntry("1WK2", "INTEGRATED AVIONICS DISPLAY, PFD2", false, 11),
      FinEntry("1WK2CF", "COMPACT FLASH CARD", true, 11),
      FinEntry("200FN", "IESI", false, 11),
      FinEntry("201CG", "PITCH POWER TRIM BOX", false, 11),
      FinEntry("203CG", "YAW POWER TRIM BOX", false, 11),
      FinEntry("204QT", "FUEL CONTROL UNIT (FCU)", false, 11),
      FinEntry("20FU", "SENSOR-ANGLE OF ATTACK, R", true, 11),
      FinEntry("22CG", "ACTUATOR-ELEV TRIM,", false, 11),
      FinEntry("25WK1", "SVS COMPACT FLASH FILES", true, 11),
      FinEntry("25WK2", "ANA AND FMA COMPACT FLASH FILES", true, 11),
      FinEntry("25WK4", "ANA AND FMA COMPACT FLASH FILES", true, 11),
      FinEntry("25WK5", "SVS COMPACT FLASH FILES", true, 11),
      FinEntry("26FP", "INERTIAL REFERENCE UNIT", true, 11),
      FinEntry("28CG", "ACTUATOR-TRIM, RUDDER", false, 11),
      FinEntry("2FS", "CLOCK-F/O", false, 11),
      FinEntry("2SN1", "ANTENNA GPS 1", false, 11),
      FinEntry("2SN2", "ANTENNA GPS 2", false, 11),
      FinEntry("2SR", "ENHANCED VISION FIXED (OTF) UNIT", true, 11),
      FinEntry("2WK", "INTEGRATED AVIONICS DISPLAY, EWD", false, 11),
      FinEntry("30WKSW-DU2", "", true, 11),
      FinEntry("30WKSW-DU4", "", true, 11),
      FinEntry("3CA", "CTL PNL-AFCS", false, 11),
      FinEntry("3ER1", "TRANSMITTER-OIL TEMP, ENG1", false, 11),
      FinEntry("3ER2", "TRANSMITTER-OIL TEMP, ENG2", false, 11),
      FinEntry("3FH", "SKYLENS", true, 11),
      FinEntry("3WK1", "INTEGRATED AVIONICS DISPLAY, MFD1", false, 11),
      FinEntry("3WK2", "INTEGRATED AVIONICS DISPLAY, MFD2", false, 11),
      FinEntry("44KF1", "AFU ENG1", false, 11),
      FinEntry("44KF2", "AFU ENG2", false, 11),
      // PDF Page 12 (ANNEX 1 Page 6)
      FinEntry("48DA", "PROBE-PITOT, F/O", false, 12),
      FinEntry("4SA1", "ANTENNA-RA TRANSMISSION", false, 12),
      FinEntry("4SA2", "ANTENNA-RA TRANSMISSION", false, 12),
      FinEntry("4WK1", "INDEX CONTROL PANEL, ICP1", false, 12),
      FinEntry("4WK2", "INDEX CONTROL PANEL, ICP2", false, 12),
      FinEntry("5007CA", "CAPSTAN - AP ROLL", false, 12),
      FinEntry("5018CA", "CAPSTAN - AP PITCH", false, 12),
      FinEntry("5019CA", "CAPSTAN - AP YAW", false, 12),
      FinEntry("51HM", "AMBIANT PRESSURE UNIT", false, 12),
      FinEntry("55DA", "PROBE-PITOT, CAPT", false, 12),
      FinEntry("58CG", "RELAY", false, 12),
      FinEntry("5EM1", "SENSOR-FUEL TEMP, ENG1", false, 12),
      FinEntry("5EM2", "SENSOR-FUEL TEMP, ENG2", false, 12),
      FinEntry("5FH", "OPTICAL TRACKER FIXED (OTF) UNIT", true, 12),
      FinEntry("5FX1", "ANF1 DATABASE", true, 12),
      FinEntry("5FX2", "ANF2 DATABASE", true, 12),
      FinEntry("5RC1", "ANTENNA-VHF, 1", false, 12),
      FinEntry("5RC2", "ANTENNA-VHF, 2", false, 12),
      FinEntry("5RC3", "ANTENNA VHF3", false, 12),
      FinEntry("5SA1", "ANTENNA-RA RECEPTION", false, 12),
      FinEntry("5SA2", "ANTENNA-RA RECEPTION", false, 12),
      FinEntry("5SG", "ANTENNA TCAS", false, 12),
      FinEntry("5SH1", "ANTENNA-ATC, 1", true, 12),
      FinEntry("5SH2", "ANTENNA-ATC, 2", true, 12),
      FinEntry("5SH3", "ANTENNA-ATC 1 MODE S", true, 12),
      FinEntry("5SH4", "ANTENNA-ATC 2 MODE S", true, 12),
      FinEntry("5WK1", "MULTI-FUNCTION CONTROL PANEL", false, 12),
      FinEntry("5WK2", "MULTI-FUNCTION CONTROL PANEL", false, 12),
      FinEntry("60FP1", "AHRU REMOVABLE MEMORY MODULE", false, 12),
      FinEntry("60FP2", "AHRU REMOVABLE MEMORY MODULE", false, 12),
      FinEntry("6SG", "ANTENNA TCAS", false, 12),
      FinEntry("6WK1", "EFIS CONTROL PANEL LH SIDE", false, 12),
      FinEntry("6WK2", "EFIS CONTROL PANEL RH SIDE", false, 12),
      FinEntry("7CA", "ACTUATOR-AP ROLL", false, 12),
      FinEntry("7FH", "ENHANCED FLIGHT VISION SYSTEM (EFVS) CONTROL PANEL", true, 12),
      FinEntry("7RB", "ECU-3000", false, 12),
      FinEntry("7RE1", "COUPLER-ANTENNA, HF1", false, 12),
      FinEntry("7RE2", "COUPLER-ANTENNA, HF2", false, 12),
      FinEntry("7SQ", "ANTENNA RADAR", false, 12),
      FinEntry("8FL1", "PROBE-AIR TEMPERATURE, L", false, 12),
      FinEntry("8FL2", "PROBE-AIR TEMPERATURE, R", false, 12),
      FinEntry("9FH", "FIBBER TO COPPER (F2C) CONVECTOR", true, 12),
      FinEntry("EEC1", "ELECTRONIC ENGINE CONTROL", false, 12),
      FinEntry("EEC2", "ELECTRONIC ENGINE CONTROL", false, 12),
      FinEntry("ITT-SENSOR-1", "ITT-SENSOR-1", true, 12),
      FinEntry("ITT-SENSOR-2", "ITT-SENSOR-2", true, 12),
      // PDF Page 13 (ANNEX 1 Page 7)
      FinEntry("MAGVAR-DB-DU2", "FMS1 MAGNETIC VARIATION DATABASE", true, 13),
      FinEntry("MAGVAR-DB-DU4", "FMS2 MAGNETIC VARIATION DATABASE", true, 13),
      FinEntry("NAV-DB-DU2", "FMS1 NAV DATA BASE", true, 13),
      FinEntry("NAV-DB-DU4", "FMS2 NAV DATA BASE", true, 13),
      FinEntry("SVS-DB-DU1", "SVS DATABASES", true, 13),
      FinEntry("SVS-DB-DU5", "SVS DATABASES", true, 13),
      FinEntry("SVS-DB-HMD", "HUD DATABASE", true, 13),
    )

  val revisedCount: Int = entries.count { it.isRevised }
}
