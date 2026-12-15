package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "atr_booklet_prefs")

enum class ReadingMode {
  VERTICAL_SCROLL,
  HORIZONTAL_PAGER,
}

enum class PageColorFilter {
  NORMAL,
  WARM,
  DARK_INVERT,
}

class ReadingPreferencesRepository(private val context: Context) {

  private object Keys {
    val LAST_PAGE = intPreferencesKey("last_page")
    val BOOKMARKS = stringSetPreferencesKey("bookmarked_pages")
    val READING_MODE = stringPreferencesKey("reading_mode")
    val COLOR_FILTER = stringPreferencesKey("color_filter")
  }

  val lastPageFlow: Flow<Int> =
    context.dataStore.data.map { prefs -> (prefs[Keys.LAST_PAGE] ?: 1).coerceAtLeast(1) }

  val bookmarksFlow: Flow<Set<Int>> =
    context.dataStore.data.map { prefs ->
      (prefs[Keys.BOOKMARKS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSortedSet()
    }

  val readingModeFlow: Flow<ReadingMode> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.READING_MODE]
      ReadingMode.entries.firstOrNull { it.name == raw } ?: ReadingMode.VERTICAL_SCROLL
    }

  val colorFilterFlow: Flow<PageColorFilter> =
    context.dataStore.data.map { prefs ->
      val raw = prefs[Keys.COLOR_FILTER]
      PageColorFilter.entries.firstOrNull { it.name == raw } ?: PageColorFilter.NORMAL
    }

  suspend fun saveLastPage(page: Int) {
    context.dataStore.edit { prefs -> prefs[Keys.LAST_PAGE] = page.coerceAtLeast(1) }
  }

  suspend fun toggleBookmark(page: Int) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.BOOKMARKS]?.toMutableSet() ?: mutableSetOf()
      val key = page.toString()
      if (current.contains(key)) {
        current.remove(key)
      } else {
        current.add(key)
      }
      prefs[Keys.BOOKMARKS] = current
    }
  }

  suspend fun setReadingMode(mode: ReadingMode) {
    context.dataStore.edit { prefs -> prefs[Keys.READING_MODE] = mode.name }
  }

  suspend fun setColorFilter(filter: PageColorFilter) {
    context.dataStore.edit { prefs -> prefs[Keys.COLOR_FILTER] = filter.name }
  }
}
