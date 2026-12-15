package com.example.mfccode

import android.content.Context
import java.io.BufferedReader
import org.json.JSONObject

data class MfcCodeItem(
  val id: String,
  val pdfPage: Int,
  val manualPage: String,
  val system: String,
  val systemKey: String,
  val applicability: String?,
  val code: String,
  val wording: String,
  val details: String,
  val alerts: List<String>,
)

data class MfcChapterSummary(
  val system: String,
  val systemKey: String,
  val itemCount: Int,
  val manualPageRange: String,
  val alertCount: Int,
)

data class MfcDocumentData(
  val documentTitle: String,
  val items: List<MfcCodeItem>,
)

object MfcCodeRepository {
  private const val ASSET_FILE = "mfc_codes.json"

  @Volatile private var cachedDocument: MfcDocumentData? = null

  fun loadDocument(context: Context): MfcDocumentData {
    cachedDocument?.let { return it }
    val jsonText = context.assets.open(ASSET_FILE).bufferedReader().use(BufferedReader::readText)
    val parsed = parseJson(jsonText)
    cachedDocument = parsed
    return parsed
  }

  fun parseJson(jsonText: String): MfcDocumentData {
    val root = JSONObject(jsonText)
    val title = root.optString("document_title", "AIRBUS ATR 42 / ATR 72 - MFC Line Maintenance")
    val array = root.getJSONArray("items")
    val items = ArrayList<MfcCodeItem>(array.length())

    for (i in 0 until array.length()) {
      val obj = array.optJSONObject(i) ?: continue
      val pdfPage = obj.optInt("pdf_page", 0)
      val manualPage = obj.optString("manual_page", "").trim()
      val system = obj.optString("system", "").trim()
      val systemKey = normalizeSystemKey(system)
      val applicability =
        if (obj.isNull("applicability")) {
          null
        } else {
          obj.optString("applicability", "").trim().takeIf { it.isNotEmpty() }
        }
      val code = obj.optString("code", "").trim()
      val wording = obj.optString("wording", "").trim()
      val details = obj.optString("details", "").trim()

      val alertsArray = obj.optJSONArray("alerts")
      val alerts =
        if (alertsArray == null) {
          emptyList()
        } else {
          buildList(alertsArray.length()) {
            for (j in 0 until alertsArray.length()) {
              val alertText = alertsArray.optString(j, "").trim()
              if (alertText.isNotEmpty()) add(alertText)
            }
          }
        }

      items.add(
        MfcCodeItem(
          id = "${systemKey}_${code}",
          pdfPage = pdfPage,
          manualPage = manualPage,
          system = system,
          systemKey = systemKey,
          applicability = applicability,
          code = code,
          wording = wording,
          details = details,
          alerts = alerts,
        )
      )
    }

    return MfcDocumentData(
      documentTitle = title,
      items = items,
    )
  }
}

fun normalizeSystemKey(system: String): String =
  system
    .uppercase()
    .replace("&", "")
    .replace(Regex("[^A-Z0-9]+"), "_")
    .trim('_')

fun extractMfcChapters(items: List<MfcCodeItem>): List<MfcChapterSummary> {
  val grouped = LinkedHashMap<String, MutableList<MfcCodeItem>>()
  for (item in items) {
    grouped.getOrPut(item.system) { mutableListOf() }.add(item)
  }
  return grouped.entries.map { (system, groupItems) ->
    val firstPage = groupItems.first().manualPage
    val lastPage = groupItems.last().manualPage
    val pageRange =
      if (firstPage == lastPage) {
        firstPage
      } else {
        "$firstPage – $lastPage"
      }
    MfcChapterSummary(
      system = system,
      systemKey = normalizeSystemKey(system),
      itemCount = groupItems.size,
      manualPageRange = pageRange,
      alertCount = groupItems.count { it.alerts.isNotEmpty() },
    )
  }
}

fun filterMfcItems(
  items: List<MfcCodeItem>,
  systemFilter: String? = null,
  query: String = "",
): List<MfcCodeItem> {
  val base =
    if (systemFilter.isNullOrBlank()) {
      items
    } else {
      items.filter { it.system == systemFilter }
    }

  val trimmed = query.trim()
  if (trimmed.isEmpty()) return base

  val tokens =
    trimmed
      .lowercase()
      .split(Regex("\\s+"))
      .filter { it.isNotEmpty() }

  return base.filter { item ->
    val searchable =
      buildString {
        append(item.code)
        append(' ')
        append("code ").append(item.code)
        append(' ')
        append(item.system)
        append(' ')
        append(item.manualPage)
        append(' ')
        append(item.wording)
        append(' ')
        append(item.details)
        if (!item.applicability.isNullOrBlank()) {
          append(' ')
          append(item.applicability)
        }
        if (item.alerts.isNotEmpty()) {
          append(' ')
          append(item.alerts.joinToString(" "))
        }
      }.lowercase()

    tokens.all { token -> searchable.contains(token) }
  }
}
