package com.example.circuitbreaker

import android.content.Context
import java.io.BufferedReader
import org.json.JSONArray

data class CircuitBreakerEntry(
  val acronym: String,
  val vu: String,
  val fin: String,
  val position: String,
  val section: String,
  val ataCode: String = "",
  val ataTitle: String = "",
)

data class VuPanelInfo(
  val vu: String,
  val count: Int,
)

data class CbAtaChapterInfo(
  val code: String,
  val title: String,
  val count: Int,
)

enum class CircuitBreakerSortMode {
  ATA_CHAPTER,
  PANEL_VU,
}

object CircuitBreakerRepository {
  private const val ASSET_FILE = "circuit_breakers.json"

  @Volatile private var cachedEntries: List<CircuitBreakerEntry>? = null

  fun loadEntries(context: Context): List<CircuitBreakerEntry> {
    cachedEntries?.let { return it }
    val jsonText = context.assets.open(ASSET_FILE).bufferedReader().use(BufferedReader::readText)
    val parsed = parseJson(jsonText)
    cachedEntries = parsed
    return parsed
  }

  fun parseJson(jsonText: String): List<CircuitBreakerEntry> {
    val jsonArray = JSONArray(jsonText)
    val items = ArrayList<CircuitBreakerEntry>(jsonArray.length())
    for (i in 0 until jsonArray.length()) {
      val obj = jsonArray.optJSONObject(i) ?: continue
      val acronym = obj.optString("a", "").trim()
      val vu = obj.optString("vu", "").trim()
      val fin = obj.optString("fin", "").trim()
      val pos = obj.optString("pos", "").trim()
      val section = obj.optString("s", "").trim()
      if (acronym.isEmpty() && fin.isEmpty()) continue
      val (ataCode, ataTitle) = resolveAtaChapter(fin, acronym)
      items.add(
        CircuitBreakerEntry(
          acronym = acronym,
          vu = vu,
          fin = fin,
          position = pos,
          section = section,
          ataCode = ataCode,
          ataTitle = ataTitle,
        )
      )
    }
    return items
  }
}

fun resolveAtaChapter(fin: String, acronym: String): Pair<String, String> {
  val normalizedFin = fin.trim().uppercase()
  val normalizedAcronym = acronym.trim().uppercase()
  val letters = buildString {
    for (c in normalizedFin) {
      if (c in 'A'..'Z') append(c)
    }
  }
  val prefix2 = letters.take(2)

  // Specific circuit overrides
  when {
    normalizedFin == "15XA" -> return "23" to "Communications"
    normalizedFin == "2FN" -> return "70" to "Powerplant"
    normalizedFin == "22FN" -> return "34" to "Navigation"
    normalizedFin == "1RA" -> return "52" to "Doors"
    normalizedFin == "1MG" -> return "38" to "Water / Waste"
    normalizedFin == "150MC" -> return "25" to "Equipment / Furnishings"
    normalizedFin == "22KH" -> return "70" to "Powerplant"
    normalizedFin in setOf("1LN", "3MW", "1MW") -> return "23" to "Communications"
    prefix2 == "LE" && normalizedAcronym.contains("SVCE PLUG") ->
      return "24" to "Electrical Power"
    normalizedFin == "2LM" -> return "33" to "Lights"
  }

  return ATA_BY_FIN_PREFIX[prefix2] ?: ("99" to "Other")
}

private val ATA_BY_FIN_PREFIX: Map<String, Pair<String, String>> =
  mapOf(
    // ATA 21 Air Conditioning & Pressurization
    "HB" to ("21" to "Air Conditioning"),
    "HH" to ("21" to "Air Conditioning"),
    "HK" to ("21" to "Air Conditioning"),
    "HM" to ("21" to "Air Conditioning"),
    "HR" to ("21" to "Air Conditioning"),
    // ATA 22 Auto Flight
    "CA" to ("22" to "Auto Flight"),
    // ATA 23 Communications
    "RB" to ("23" to "Communications"),
    "RC" to ("23" to "Communications"),
    "RK" to ("23" to "Communications"),
    "RM" to ("23" to "Communications"),
    "RN" to ("23" to "Communications"),
    "RW" to ("23" to "Communications"),
    "RY" to ("23" to "Communications"),
    "WC" to ("23" to "Communications"),
    // ATA 24 Electrical Power
    "PA" to ("24" to "Electrical Power"),
    "PB" to ("24" to "Electrical Power"),
    "PD" to ("24" to "Electrical Power"),
    "PG" to ("24" to "Electrical Power"),
    "PN" to ("24" to "Electrical Power"),
    "PU" to ("24" to "Electrical Power"),
    "PV" to ("24" to "Electrical Power"),
    "PX" to ("24" to "Electrical Power"),
    "XA" to ("24" to "Electrical Power"),
    "XB" to ("24" to "Electrical Power"),
    "XD" to ("24" to "Electrical Power"),
    "XG" to ("24" to "Electrical Power"),
    "XN" to ("24" to "Electrical Power"),
    "XU" to ("24" to "Electrical Power"),
    "XV" to ("24" to "Electrical Power"),
    "XX" to ("24" to "Electrical Power"),
    // ATA 26 Fire Protection
    "KC" to ("26" to "Fire Protection"),
    "WA" to ("26" to "Fire Protection"),
    "WD" to ("26" to "Fire Protection"),
    "WE" to ("26" to "Fire Protection"),
    "WH" to ("26" to "Fire Protection"),
    // ATA 27 Flight Controls
    "CB" to ("27" to "Flight Controls"),
    "CE" to ("27" to "Flight Controls"),
    "CG" to ("27" to "Flight Controls"),
    "CT" to ("27" to "Flight Controls"),
    "CV" to ("27" to "Flight Controls"),
    "FU" to ("27" to "Flight Controls"),
    // ATA 28 Fuel
    "QA" to ("28" to "Fuel"),
    "QE" to ("28" to "Fuel"),
    "QG" to ("28" to "Fuel"),
    "QT" to ("28" to "Fuel"),
    "QU" to ("28" to "Fuel"),
    // ATA 29 Hydraulic Power
    "GE" to ("29" to "Hydraulic Power"),
    "GF" to ("29" to "Hydraulic Power"),
    "GX" to ("29" to "Hydraulic Power"),
    // ATA 30 Ice & Rain Protection
    "DA" to ("30" to "Ice & Rain Protection"),
    "DB" to ("30" to "Ice & Rain Protection"),
    "DD" to ("30" to "Ice & Rain Protection"),
    "DG" to ("30" to "Ice & Rain Protection"),
    "DH" to ("30" to "Ice & Rain Protection"),
    "DM" to ("30" to "Ice & Rain Protection"),
    // ATA 31 Indicating / Recording
    "FS" to ("31" to "Indicating / Recording"),
    "TU" to ("31" to "Indicating / Recording"),
    "TW" to ("31" to "Indicating / Recording"),
    "UA" to ("31" to "Indicating / Recording"),
    "WK" to ("31" to "Indicating / Recording"),
    // ATA 32 Landing Gear
    "GA" to ("32" to "Landing Gear"),
    "GB" to ("32" to "Landing Gear"),
    "GC" to ("32" to "Landing Gear"),
    "GG" to ("32" to "Landing Gear"),
    // ATA 33 Lights
    "LA" to ("33" to "Lights"),
    "LB" to ("33" to "Lights"),
    "LC" to ("33" to "Lights"),
    "LE" to ("33" to "Lights"),
    "LF" to ("33" to "Lights"),
    "LG" to ("33" to "Lights"),
    "LH" to ("33" to "Lights"),
    "LM" to ("33" to "Lights"),
    "LP" to ("33" to "Lights"),
    "LQ" to ("33" to "Lights"),
    "LR" to ("33" to "Lights"),
    "LT" to ("33" to "Lights"),
    "LU" to ("33" to "Lights"),
    "LV" to ("33" to "Lights"),
    "LW" to ("33" to "Lights"),
    "LX" to ("33" to "Lights"),
    "LY" to ("33" to "Lights"),
    "WJ" to ("33" to "Lights"),
    "WL" to ("33" to "Lights"),
    // ATA 34 Navigation
    "FL" to ("34" to "Navigation"),
    "FP" to ("34" to "Navigation"),
    "RS" to ("34" to "Navigation"),
    "SA" to ("34" to "Navigation"),
    "SD" to ("34" to "Navigation"),
    "SG" to ("34" to "Navigation"),
    "SH" to ("34" to "Navigation"),
    "SN" to ("34" to "Navigation"),
    "SQ" to ("34" to "Navigation"),
    "WZ" to ("34" to "Navigation"),
    // ATA 35 Oxygen
    "HT" to ("35" to "Oxygen"),
    // ATA 36 Pneumatic
    "HA" to ("36" to "Pneumatic"),
    "HF" to ("36" to "Pneumatic"),
    // ATA 42 Integrated Modular Avionics
    "TF" to ("42" to "Integrated Modular Avionics"),
    // ATA 52 Doors
    "MP" to ("52" to "Doors"),
    "MQ" to ("52" to "Doors"),
    "WS" to ("52" to "Doors"),
    // ATA 61 Propellers
    "KH" to ("61" to "Propellers"),
    "KY" to ("61" to "Propellers"),
    "KZ" to ("61" to "Propellers"),
    // ATA 70 Powerplant
    "ES" to ("70" to "Powerplant"),
    "JH" to ("70" to "Powerplant"),
    "KF" to ("70" to "Powerplant"),
    "KG" to ("70" to "Powerplant"),
    "KR" to ("70" to "Powerplant"),
    "KS" to ("70" to "Powerplant"),
  )

fun extractVuPanels(entries: List<CircuitBreakerEntry>): List<VuPanelInfo> {
  val counts = LinkedHashMap<String, Int>()
  for (entry in entries) {
    if (entry.vu.isBlank()) continue
    counts[entry.vu] = (counts[entry.vu] ?: 0) + 1
  }
  return counts.entries
    .sortedWith(compareBy({ it.key.toIntOrNull() ?: Int.MAX_VALUE }, { it.key }))
    .map { VuPanelInfo(vu = it.key, count = it.value) }
}

fun extractCbAtaChapters(entries: List<CircuitBreakerEntry>): List<CbAtaChapterInfo> {
  val counts = LinkedHashMap<String, Pair<String, Int>>()
  for (entry in entries) {
    if (entry.ataCode.isBlank()) continue
    val current = counts[entry.ataCode]
    counts[entry.ataCode] = entry.ataTitle to ((current?.second ?: 0) + 1)
  }
  return counts.entries
    .sortedWith(compareBy({ it.key.toIntOrNull() ?: Int.MAX_VALUE }, { it.key }))
    .map { (code, titleAndCount) ->
      CbAtaChapterInfo(code = code, title = titleAndCount.first, count = titleAndCount.second)
    }
}

fun extractSections(entries: List<CircuitBreakerEntry>): List<String> {
  return entries.map { it.section }.filter { it.isNotBlank() }.distinct()
}

fun searchCircuitBreakers(
  entries: List<CircuitBreakerEntry>,
  query: String,
  selectedVu: String? = null,
  selectedSection: String? = null,
  selectedAta: String? = null,
  sortMode: CircuitBreakerSortMode? = null,
): List<CircuitBreakerEntry> {
  val terms = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
  val filtered =
    entries.filter { entry ->
      val matchesVu = selectedVu.isNullOrBlank() || entry.vu == selectedVu
      val matchesSection = selectedSection.isNullOrBlank() || entry.section == selectedSection
      val matchesAta = selectedAta.isNullOrBlank() || entry.ataCode == selectedAta
      if (!matchesVu || !matchesSection || !matchesAta) return@filter false
      if (terms.isEmpty()) return@filter true
      val haystack =
        "${entry.acronym} ${entry.fin} ${entry.position} ${entry.vu} ata${entry.ataCode} ${entry.ataTitle}"
          .lowercase()
      terms.all { term -> haystack.contains(term) }
    }

  return when (sortMode) {
    null -> filtered
    CircuitBreakerSortMode.ATA_CHAPTER ->
      filtered.sortedWith(
        compareBy<CircuitBreakerEntry>(
          { it.ataCode.toIntOrNull() ?: Int.MAX_VALUE },
          { it.acronym.lowercase() },
          { it.vu.toIntOrNull() ?: Int.MAX_VALUE },
          { it.fin },
        )
      )
    CircuitBreakerSortMode.PANEL_VU ->
      filtered.sortedWith(
        compareBy<CircuitBreakerEntry>(
          { it.vu.toIntOrNull() ?: Int.MAX_VALUE },
          { it.position },
          { it.acronym.lowercase() },
        )
      )
  }
}
