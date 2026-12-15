package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PageColorFilter
import com.example.data.PdfDocumentRepository
import com.example.data.ReadingMode
import com.example.data.ReadingPreferencesRepository
import com.example.model.AtaChapter
import com.example.model.AtrBookletCatalog
import com.example.model.ChapterCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookletUiState(
  val isLoading: Boolean = true,
  val errorMessage: String? = null,
  val totalPages: Int = 185,
  val currentPage: Int = 1,
  val lastSavedPage: Int = 1,
  val bookmarkedPages: Set<Int> = emptySet(),
  val readingMode: ReadingMode = ReadingMode.VERTICAL_SCROLL,
  val colorFilter: PageColorFilter = PageColorFilter.NORMAL,
  val searchQuery: String = "",
  val selectedCategory: ChapterCategory = ChapterCategory.ALL,
  val showReaderControls: Boolean = true,
  val chapters: List<AtaChapter> = AtrBookletCatalog.chapters,
) {
  val filteredChapters: List<AtaChapter>
    get() {
      val query = searchQuery.trim().lowercase()
      return chapters.filter { chapter ->
        val matchesCategory =
          selectedCategory == ChapterCategory.ALL || chapter.category == selectedCategory
        val matchesQuery =
          query.isEmpty() ||
            chapter.code.lowercase().contains(query) ||
            chapter.title.lowercase().contains(query) ||
            chapter.subtitleId.lowercase().contains(query) ||
            chapter.keywords.any { it.lowercase().contains(query) } ||
            query.toIntOrNull()?.let { p -> p in chapter.startPage..chapter.endPage } == true
        matchesCategory && matchesQuery
      }
    }

  val activeChapter: AtaChapter
    get() = AtrBookletCatalog.findChapterForPage(currentPage)

  val lastSavedChapter: AtaChapter
    get() = AtrBookletCatalog.findChapterForPage(lastSavedPage)
}

class BookletViewModel(application: Application) : AndroidViewModel(application) {

  private val pdfRepository = PdfDocumentRepository(application.applicationContext)
  private val prefsRepository = ReadingPreferencesRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(BookletUiState())
  val uiState: StateFlow<BookletUiState> = _uiState.asStateFlow()

  private var savePageJob: Job? = null

  init {
    observePreferences()
    loadDocument()
  }

  private fun observePreferences() {
    viewModelScope.launch {
      combine(
          prefsRepository.lastPageFlow,
          prefsRepository.bookmarksFlow,
          prefsRepository.readingModeFlow,
          prefsRepository.colorFilterFlow,
        ) { lastPage, bookmarks, mode, filter ->
          Quadruple(lastPage, bookmarks, mode, filter)
        }
        .collect { (lastPage, bookmarks, mode, filter) ->
          _uiState.update { state ->
            val clampedLast = lastPage.coerceIn(1, state.totalPages.coerceAtLeast(1))
            state.copy(
              lastSavedPage = clampedLast,
              bookmarkedPages = bookmarks,
              readingMode = mode,
              colorFilter = filter,
            )
          }
        }
    }
  }

  fun loadDocument() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      try {
        val count = pdfRepository.ensureLoaded()
        _uiState.update { state ->
          state.copy(
            isLoading = false,
            totalPages = count,
            lastSavedPage = state.lastSavedPage.coerceIn(1, count),
            currentPage = state.currentPage.coerceIn(1, count),
          )
        }
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isLoading = false,
            errorMessage = e.localizedMessage ?: "Gagal memuat file PDF ATR 600.",
          )
        }
      } catch (e: LinkageError) {
        _uiState.update {
          it.copy(
            isLoading = false,
            errorMessage = null,
          )
        }
      }
    }
  }

  fun setCurrentPage(pageOneBased: Int) {
    val total = _uiState.value.totalPages.coerceAtLeast(1)
    val clamped = pageOneBased.coerceIn(1, total)
    if (_uiState.value.currentPage != clamped) {
      _uiState.update { it.copy(currentPage = clamped) }
    }
    savePageJob?.cancel()
    savePageJob =
      viewModelScope.launch {
        delay(250)
        prefsRepository.saveLastPage(clamped)
      }
  }

  fun toggleBookmark(pageOneBased: Int) {
    viewModelScope.launch { prefsRepository.toggleBookmark(pageOneBased) }
  }

  fun cycleReadingMode() {
    val next =
      when (_uiState.value.readingMode) {
        ReadingMode.VERTICAL_SCROLL -> ReadingMode.HORIZONTAL_PAGER
        ReadingMode.HORIZONTAL_PAGER -> ReadingMode.VERTICAL_SCROLL
      }
    viewModelScope.launch { prefsRepository.setReadingMode(next) }
  }

  fun setColorFilter(filter: PageColorFilter) {
    viewModelScope.launch { prefsRepository.setColorFilter(filter) }
  }

  fun cycleColorFilter() {
    val entries = PageColorFilter.entries
    val nextIndex = (entries.indexOf(_uiState.value.colorFilter) + 1) % entries.size
    setColorFilter(entries[nextIndex])
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun selectCategory(category: ChapterCategory) {
    _uiState.update { it.copy(selectedCategory = category) }
  }

  fun toggleReaderControls() {
    _uiState.update { it.copy(showReaderControls = !it.showReaderControls) }
  }

  fun setReaderControlsVisible(visible: Boolean) {
    _uiState.update { it.copy(showReaderControls = visible) }
  }

  fun getCachedPage(pageIndex: Int, targetWidthPx: Int): Bitmap? {
    return pdfRepository.getCachedPage(pageIndex, targetWidthPx)
  }

  suspend fun renderPage(pageIndex: Int, targetWidthPx: Int): Bitmap? {
    return pdfRepository.renderPage(pageIndex, targetWidthPx)
  }

  fun getCachedThumbnail(pageIndex: Int): Bitmap? {
    return pdfRepository.getCachedThumbnail(pageIndex)
  }

  suspend fun renderThumbnail(pageIndex: Int): Bitmap? {
    return pdfRepository.renderThumbnail(pageIndex)
  }

  override fun onCleared() {
    super.onCleared()
    pdfRepository.close()
  }

  private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
