package com.example.abbreviations.data

import android.content.Context
import org.json.JSONArray
import java.io.BufferedReader

/**
 * Memuat data singkatan dari assets/abbreviations.json dan menyediakan
 * pencarian instan dengan peringkat relevansi.
 */
object AbbrevRepository {

    private const val ASSET_FILE = "abbreviations.json"

    @Volatile
    private var cachedEntries: List<AbbrevEntry>? = null

    fun loadEntries(context: Context): List<AbbrevEntry> {
        cachedEntries?.let { return it }
        val jsonText = context.assets.open(ASSET_FILE).bufferedReader().use(BufferedReader::readText)
        val parsed = parseAbbreviationsJson(jsonText)
        cachedEntries = parsed
        return parsed
    }

    fun parseAbbreviationsJson(jsonText: String): List<AbbrevEntry> {
        val jsonArray = JSONArray(jsonText)
        val grouped = LinkedHashMap<String, MutableList<String>>()
        for (index in 0 until jsonArray.length()) {
            val obj = jsonArray.optJSONObject(index) ?: continue
            val abbr = obj.optString("a", "").trim()
            val def = obj.optString("d", "").trim()
            if (abbr.isEmpty() || def.isEmpty()) continue
            val defs = grouped.getOrPut(abbr) { mutableListOf() }
            if (!defs.contains(def)) {
                defs.add(def)
            }
        }
        return grouped.entries.map { (abbr, defs) ->
            AbbrevEntry(abbr = abbr, defs = defs.toList())
        }
    }
}

/**
 * Menyaring dan mengurutkan entri singkatan berdasarkan relevansi:
 * 1. Sama persis (case-insensitive)
 * 2. Sama persis tanpa tanda baca/spasi (searchKey)
 * 3. Diawali kata kunci (singkatan atau searchKey)
 * 4. Mengandung kata kunci pada singkatan atau searchKey
 * 5. Mengandung kata kunci pada definisi
 */
fun searchEntries(
    entries: List<AbbrevEntry>,
    query: String,
): List<AbbrevEntry> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return entries

    val lowerQuery = trimmed.lowercase()
    val cleanQuery = lowerQuery.filter { it.isLetterOrDigit() }

    return entries
        .mapNotNull { entry ->
            val lowerAbbr = entry.abbr.lowercase()
            val tier = when {
                lowerAbbr == lowerQuery -> 0
                cleanQuery.isNotEmpty() && entry.searchKey == cleanQuery -> 1
                lowerAbbr.startsWith(lowerQuery) ||
                    (cleanQuery.isNotEmpty() && entry.searchKey.startsWith(cleanQuery)) -> 2
                lowerAbbr.contains(lowerQuery) ||
                    (cleanQuery.isNotEmpty() && entry.searchKey.contains(cleanQuery)) -> 3
                entry.defs.any { it.contains(trimmed, ignoreCase = true) } -> 4
                else -> null
            } ?: return@mapNotNull null

            tier to entry
        }
        .sortedBy { it.first }
        .map { it.second }
}
