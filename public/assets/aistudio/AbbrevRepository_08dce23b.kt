package com.example.data

import android.content.Context
import org.json.JSONArray
import java.io.BufferedReader

data class DictionaryData(
    val entries: List<AbbrevEntry>,
    val totalRawCount: Int
)

class AbbrevRepository {

    fun loadFromAssets(context: Context, assetFileName: String = DEFAULT_ASSET_FILE): DictionaryData {
        val jsonText = context.assets.open(assetFileName).bufferedReader().use(BufferedReader::readText)
        return parseJson(jsonText)
    }

    fun parseJson(jsonText: String): DictionaryData {
        val jsonArray = JSONArray(jsonText)
        val rawItems = ArrayList<AbbrevRaw>(jsonArray.length())
        for (index in 0 until jsonArray.length()) {
            val obj = jsonArray.optJSONObject(index) ?: continue
            val abbr = obj.optString("a", "").trim()
            val def = obj.optString("d", "").trim()
            if (abbr.isNotEmpty() && def.isNotEmpty()) {
                rawItems.add(AbbrevRaw(a = abbr, d = def))
            }
        }
        return groupEntries(rawItems)
    }

    fun groupEntries(rawItems: List<AbbrevRaw>): DictionaryData {
        val grouped = LinkedHashMap<String, MutableList<String>>()
        for (item in rawItems) {
            val abbr = item.a.trim()
            val def = item.d.trim()
            if (abbr.isEmpty() || def.isEmpty()) continue
            val list = grouped.getOrPut(abbr) { mutableListOf() }
            if (!list.contains(def)) {
                list.add(def)
            }
        }

        val entries = grouped.entries
            .map { (abbr, defs) -> AbbrevEntry(abbreviation = abbr, definitions = defs.toList()) }
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.abbreviation })

        return DictionaryData(
            entries = entries,
            totalRawCount = rawItems.size
        )
    }

    fun search(
        entries: List<AbbrevEntry>,
        query: String,
        filter: SearchFilter = SearchFilter.ALL,
        selectedLetter: Char? = null
    ): List<AbbrevSearchResult> {
        val normalizedQuery = query.trim()
        val baseFiltered = entries.asSequence()
            .filter { entry ->
                when (filter) {
                    SearchFilter.ALL -> true
                    SearchFilter.MULTI_MEANING -> entry.definitions.size > 1
                }
            }
            .filter { entry ->
                if (selectedLetter == null) {
                    true
                } else {
                    entry.abbreviation.firstOrNull()?.uppercaseChar() == selectedLetter.uppercaseChar()
                }
            }

        if (normalizedQuery.isEmpty()) {
            return baseFiltered
                .map { entry ->
                    AbbrevSearchResult(
                        entry = entry,
                        matchTier = MatchTier.NONE,
                        matchedDefinitionIndices = emptySet()
                    )
                }
                .toList()
        }

        return baseFiltered
            .mapNotNull { entry ->
                val abbr = entry.abbreviation
                val matchedDefIndices = entry.definitions.mapIndexedNotNull { index, def ->
                    if (def.contains(normalizedQuery, ignoreCase = true)) index else null
                }.toSet()

                val tier = when {
                    abbr.equals(normalizedQuery, ignoreCase = true) -> MatchTier.EXACT
                    abbr.startsWith(normalizedQuery, ignoreCase = true) -> MatchTier.PREFIX
                    abbr.contains(normalizedQuery, ignoreCase = true) -> MatchTier.CONTAINS_ABBREV
                    matchedDefIndices.isNotEmpty() -> MatchTier.CONTAINS_DEFINITION
                    else -> null
                } ?: return@mapNotNull null

                AbbrevSearchResult(
                    entry = entry,
                    matchTier = tier,
                    matchedDefinitionIndices = matchedDefIndices
                )
            }
            .sortedWith(
                compareBy<AbbrevSearchResult> { it.matchTier.rank }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.entry.abbreviation }
            )
            .toList()
    }

    companion object {
        const val DEFAULT_ASSET_FILE = "abbreviations.json"
    }
}
