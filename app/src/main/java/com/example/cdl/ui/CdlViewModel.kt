package com.example.cdl.ui

import androidx.lifecycle.ViewModel
import com.example.cdl.data.AtaChapter
import com.example.cdl.data.CdlItem
import com.example.cdl.data.CdlRepository
import com.example.cdl.data.DispatchEvaluation
import com.example.cdl.data.GeneralGuideSection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class MainTab {
  CATALOG,
  CHECKER,
  GUIDE,
}

data class CdlUiState(
  val activeTab: MainTab = MainTab.CATALOG,
  val searchQuery: String = "",
  val openedChapter: AtaChapter? = null,
  val selectedItemId: String? = null,
  val checkedItemIds: Set<String> = emptySet(),
  val allItems: List<CdlItem> = CdlRepository.items,
  val searchResults: List<CdlItem> = emptyList(),
  val guideSections: List<GeneralGuideSection> = CdlRepository.generalSections,
  val dispatchEvaluation: DispatchEvaluation = CdlRepository.evaluateDispatch(emptySet()),
) {
  val selectedItem: CdlItem?
    get() = selectedItemId?.let { CdlRepository.getItem(it) }

  val chapterItems: List<CdlItem>
    get() = openedChapter?.let { chapter -> allItems.filter { it.chapter == chapter } } ?: emptyList()

  val chapterItemCounts: Map<AtaChapter, Int>
    get() = allItems.groupingBy { it.chapter }.eachCount()
}

class CdlViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(CdlUiState())
  val uiState: StateFlow<CdlUiState> = _uiState.asStateFlow()

  fun selectTab(tab: MainTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { state ->
      val trimmed = query.trim().lowercase()
      val results =
        if (trimmed.isEmpty()) {
          emptyList()
        } else {
          state.allItems.filter { item ->
            item.id.lowercase().contains(trimmed) ||
              item.title.lowercase().contains(trimmed) ||
              item.chapter.title.lowercase().contains(trimmed) ||
              item.chapter.code.contains(trimmed) ||
              item.summaryCondition.lowercase().contains(trimmed) ||
              item.conditions.any { it.lowercase().contains(trimmed) } ||
              item.effectivity.lowercase().contains(trimmed)
          }
        }
      state.copy(searchQuery = query, searchResults = results)
    }
  }

  fun openChapter(chapter: AtaChapter) {
    _uiState.update { it.copy(openedChapter = chapter, selectedItemId = null) }
  }

  fun closeChapter() {
    _uiState.update { it.copy(openedChapter = null, selectedItemId = null) }
  }

  fun openItemDetail(itemId: String) {
    val item = CdlRepository.getItem(itemId)
    _uiState.update {
      it.copy(
        openedChapter = item?.chapter ?: it.openedChapter,
        selectedItemId = itemId,
      )
    }
  }

  fun closeItemDetail() {
    _uiState.update { it.copy(selectedItemId = null) }
  }

  fun toggleCheckedItem(itemId: String) {
    _uiState.update { state ->
      val updatedSet =
        if (itemId in state.checkedItemIds) {
          state.checkedItemIds - itemId
        } else {
          state.checkedItemIds + itemId
        }
      state.copy(
        checkedItemIds = updatedSet,
        dispatchEvaluation = CdlRepository.evaluateDispatch(updatedSet),
      )
    }
  }

  fun clearCheckedItems() {
    _uiState.update { state ->
      state.copy(
        checkedItemIds = emptySet(),
        dispatchEvaluation = CdlRepository.evaluateDispatch(emptySet()),
      )
    }
  }
}
