package com.example.alphacallup

import android.content.Context
import java.io.BufferedReader
import org.json.JSONArray

data class AlphaCallUpEntry(
  val source: String,
  val nomFdr: String,
  val alphaCallUp: String,
  val parameter1: String,
  val parameter2: String,
  val description: String,
  val ata: String,
)

object AlphaCallUpRepository {
  private const val ASSET_FILE = "alpha_call_up.json"

  @Volatile private var cachedEntries: List<AlphaCallUpEntry>? = null

  fun loadEntries(context: Context): List<AlphaCallUpEntry> {
    cachedEntries?.let { return it }
    val jsonText = context.assets.open(ASSET_FILE).bufferedReader().use(BufferedReader::readText)
    val parsed = parseJson(jsonText)
    cachedEntries = parsed
    return parsed
  }

  fun parseJson(jsonText: String): List<AlphaCallUpEntry> {
    val jsonArray = JSONArray(jsonText)
    val items = ArrayList<AlphaCallUpEntry>(jsonArray.length())
    for (i in 0 until jsonArray.length()) {
      val obj = jsonArray.optJSONObject(i) ?: continue
      val alphaCallUp = obj.optString("alphaCallUp", "").trim()
      if (alphaCallUp.isEmpty()) continue
      items.add(
        AlphaCallUpEntry(
          source = obj.optString("source", "").trim(),
          nomFdr = obj.optString("nomFdr", "").trim(),
          alphaCallUp = alphaCallUp,
          parameter1 = obj.optString("parameter1", "-").trim(),
          parameter2 = obj.optString("parameter2", "-").trim(),
          description = obj.optString("description", "").trim(),
          ata = obj.optString("ata", "").trim(),
        )
      )
    }
    return items
  }
}

fun extractAtaChapters(entries: List<AlphaCallUpEntry>): List<String> {
  return entries
    .map { it.ata }
    .filter { it.isNotBlank() }
    .distinct()
    .sortedWith(compareBy({ it.toIntOrNull() ?: Int.MAX_VALUE }, { it }))
}

fun searchAlphaCallUpEntries(
  entries: List<AlphaCallUpEntry>,
  query: String,
  selectedAta: String? = null,
): List<AlphaCallUpEntry> {
  val byAta =
    if (selectedAta.isNullOrBlank()) {
      entries
    } else {
      entries.filter { it.ata == selectedAta }
    }

  val trimmed = query.trim()
  if (trimmed.isEmpty()) return byAta

  val q = trimmed.lowercase()
  val exactOrPrefixAlpha = mutableListOf<AlphaCallUpEntry>()
  val containsAlpha = mutableListOf<AlphaCallUpEntry>()
  val otherFieldMatches = mutableListOf<AlphaCallUpEntry>()

  for (entry in byAta) {
    val alphaLower = entry.alphaCallUp.lowercase()
    when {
      alphaLower.startsWith(q) -> exactOrPrefixAlpha.add(entry)
      alphaLower.contains(q) -> containsAlpha.add(entry)
      entry.source.lowercase().contains(q) ||
        entry.nomFdr.lowercase().contains(q) ||
        entry.parameter1.lowercase().contains(q) ||
        entry.parameter2.lowercase().contains(q) ||
        entry.description.lowercase().contains(q) ||
        entry.ata.lowercase().contains(q) -> otherFieldMatches.add(entry)
    }
  }
  return exactOrPrefixAlpha + containsAlpha + otherFieldMatches
}
