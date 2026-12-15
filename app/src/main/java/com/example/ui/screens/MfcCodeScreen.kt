package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SensorDoor
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.mfccode.MfcChapterSummary
import com.example.mfccode.MfcCodeItem
import com.example.mfccode.MfcCodeRepository
import com.example.mfccode.MfcDocumentData
import com.example.mfccode.extractMfcChapters
import com.example.mfccode.filterMfcItems
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MfcCodeScreen(
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  val document by
    produceState<MfcDocumentData?>(initialValue = null, context) {
      value =
        withContext(Dispatchers.IO) {
          MfcCodeRepository.loadDocument(context)
        }
    }

  var selectedChapter by rememberSaveable { mutableStateOf<String?>(null) }
  var globalSearchQuery by rememberSaveable { mutableStateOf("") }
  var chapterSearchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCodeFilter by rememberSaveable { mutableStateOf<String?>(null) }

  BackHandler(enabled = selectedChapter != null) {
    selectedChapter = null
    chapterSearchQuery = ""
    selectedCodeFilter = null
  }

  val chapters =
    remember(document) {
      val loaded = document ?: return@remember emptyList()
      extractMfcChapters(loaded.items)
    }

  val activeChapterSummary =
    remember(chapters, selectedChapter) {
      chapters.firstOrNull { it.system == selectedChapter }
    }

  val chapterAllItems =
    remember(document, selectedChapter) {
      val loaded = document ?: return@remember emptyList()
      val target = selectedChapter ?: return@remember emptyList()
      loaded.items.filter { it.system == target }
    }

  val chapterFilteredItems =
    remember(chapterAllItems, chapterSearchQuery, selectedCodeFilter) {
      val searched = filterMfcItems(items = chapterAllItems, query = chapterSearchQuery)
      if (selectedCodeFilter.isNullOrBlank()) {
        searched
      } else {
        searched.filter { it.code == selectedCodeFilter }
      }
    }

  val globalFilteredItems =
    remember(document, globalSearchQuery) {
      val loaded = document ?: return@remember emptyList()
      if (globalSearchQuery.isBlank()) {
        emptyList()
      } else {
        filterMfcItems(items = loaded.items, query = globalSearchQuery)
      }
    }

  val copyItem: (MfcCodeItem) -> Unit = { item ->
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    val formatted =
      buildString {
        append("${item.system} — Code ${item.code}\n")
        append(item.wording)
        if (item.details.isNotBlank()) {
          append("\nDetails: ${item.details}")
        }
        if (item.alerts.isNotEmpty()) {
          append("\nAlerts: ${item.alerts.joinToString(", ")}")
        }
      }
    clipboard?.setPrimaryClip(ClipData.newPlainText(item.id, formatted))
    val msg = context.getString(R.string.mfc_code_copied_item, item.system, item.code)
    coroutineScope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(msg)
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground,
          ),
        navigationIcon = {
          IconButton(
            onClick = {
              if (selectedChapter != null) {
                selectedChapter = null
                chapterSearchQuery = ""
                selectedCodeFilter = null
              } else {
                onBack()
              }
            },
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .testTag(
                  if (selectedChapter != null) "mfc_detail_back_button" else "mfc_back_button",
                ),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        },
        title = {
          Column {
            if (selectedChapter != null && activeChapterSummary != null) {
              Text(
                text = activeChapterSummary.system,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text =
                  stringResource(
                    R.string.mfc_code_detail_subtitle,
                    activeChapterSummary.itemCount,
                  ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            } else {
              Text(
                text = stringResource(R.string.mfc_code_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = stringResource(R.string.mfc_code_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      val loadedDoc = document
      if (loadedDoc == null) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      } else if (selectedChapter == null) {
        MfcChapterMenuContent(
          chapters = chapters,
          searchQuery = globalSearchQuery,
          onSearchQueryChange = { globalSearchQuery = it },
          globalSearchResults = globalFilteredItems,
          onOpenChapter = { chapter ->
            selectedChapter = chapter.system
            chapterSearchQuery = ""
            selectedCodeFilter = null
          },
          onCopyItem = copyItem,
        )
      } else {
        MfcChapterDetailContent(
          chapterName = selectedChapter!!,
          allChapterItems = chapterAllItems,
          filteredItems = chapterFilteredItems,
          searchQuery = chapterSearchQuery,
          onSearchQueryChange = { chapterSearchQuery = it },
          selectedCodeFilter = selectedCodeFilter,
          onSelectCodeFilter = { code ->
            selectedCodeFilter = if (selectedCodeFilter == code) null else code
          },
          onResetFilters = {
            chapterSearchQuery = ""
            selectedCodeFilter = null
          },
          onCopyItem = copyItem,
        )
      }
    }
  }
}

@Composable
private fun MfcChapterMenuContent(
  chapters: List<MfcChapterSummary>,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  globalSearchResults: List<MfcCodeItem>,
  onOpenChapter: (MfcChapterSummary) -> Unit,
  onCopyItem: (MfcCodeItem) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = Modifier.fillMaxWidth().testTag("mfc_search_input"),
        placeholder = {
          Text(
            text = stringResource(R.string.mfc_code_search_all_hint),
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchQueryChange("") },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("mfc_clear_search"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_clear_search),
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
      )

      Spacer(modifier = Modifier.height(10.dp))

      if (searchQuery.isBlank()) {
        Text(
          text = stringResource(R.string.mfc_code_chapters_heading, chapters.size),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.testTag("mfc_chapters_heading"),
        )
      } else {
        Text(
          text = stringResource(R.string.mfc_code_result_count, globalSearchResults.size),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.testTag("mfc_global_result_count"),
        )
      }
    }

    if (searchQuery.isBlank()) {
      val chapterListState = rememberLazyListState()
      LazyColumn(
        state = chapterListState,
        modifier = Modifier.fillMaxSize().testTag("mfc_chapter_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(
          items = chapters,
          key = { it.systemKey },
        ) { chapter ->
          MfcChapterMenuCard(
            chapter = chapter,
            onClick = { onOpenChapter(chapter) },
          )
        }

        item(key = "mfc_menu_footer") {
          Text(
            text = stringResource(R.string.mfc_code_footer_reference),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
          )
        }
      }
    } else if (globalSearchResults.isEmpty()) {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        MfcEmptyState(onReset = { onSearchQueryChange("") })
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("mfc_global_search_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(
          items = globalSearchResults,
          key = { it.id },
        ) { item ->
          MfcCodeItemCard(
            item = item,
            showChapterBadge = true,
            onCopy = { onCopyItem(item) },
          )
        }
      }
    }
  }
}

@Composable
private fun MfcChapterMenuCard(
  chapter: MfcChapterSummary,
  onClick: () -> Unit,
) {
  val icon = chapterIconFor(chapter.systemKey)
  ElevatedCard(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .testTag("mfc_chapter_card_${chapter.systemKey}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(46.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = chapter.system,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text =
              stringResource(
                R.string.mfc_code_chapter_meta,
                chapter.itemCount,
              ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (chapter.alertCount > 0) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f),
            ) {
              Text(
                text = stringResource(R.string.mfc_code_chapter_alerts_badge, chapter.alertCount),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.width(10.dp))

      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
        modifier = Modifier.size(34.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun MfcChapterDetailContent(
  chapterName: String,
  allChapterItems: List<MfcCodeItem>,
  filteredItems: List<MfcCodeItem>,
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit,
  selectedCodeFilter: String?,
  onSelectCodeFilter: (String) -> Unit,
  onResetFilters: () -> Unit,
  onCopyItem: (MfcCodeItem) -> Unit,
) {
  val hasFilter = searchQuery.isNotBlank() || !selectedCodeFilter.isNullOrBlank()

  Column(
    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = Modifier.fillMaxWidth().testTag("mfc_chapter_search_input"),
        placeholder = {
          Text(
            text = stringResource(R.string.mfc_code_search_chapter_hint, chapterName),
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchQueryChange("") },
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("mfc_chapter_clear_search"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.cd_clear_search),
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Quick Code Filter Row
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth().testTag("mfc_code_chip_row"),
      ) {
        item(key = "ALL_CODES") {
          FilterChip(
            selected = selectedCodeFilter == null,
            onClick = {
              if (selectedCodeFilter != null) onSelectCodeFilter(selectedCodeFilter)
            },
            label = { Text(stringResource(R.string.mfc_code_filter_all, allChapterItems.size)) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
              ),
            modifier = Modifier.testTag("mfc_code_chip_ALL"),
          )
        }

        items(allChapterItems, key = { it.code }) { item ->
          FilterChip(
            selected = selectedCodeFilter == item.code,
            onClick = { onSelectCodeFilter(item.code) },
            label = { Text(item.code, fontFamily = FontFamily.Monospace) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
              ),
            modifier = Modifier.testTag("mfc_code_chip_${item.code}"),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            stringResource(
              R.string.mfc_code_chapter_result_count,
              filteredItems.size,
              allChapterItems.size,
            ),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.testTag("mfc_chapter_result_count"),
        )

        if (hasFilter) {
          TextButton(
            onClick = onResetFilters,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.testTag("mfc_chapter_reset_filters"),
          ) {
            Text(
              text = stringResource(R.string.mfc_code_reset_filters),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }

    if (filteredItems.isEmpty()) {
      Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        MfcEmptyState(onReset = onResetFilters)
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("mfc_chapter_items_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(
          items = filteredItems,
          key = { it.id },
        ) { item ->
          MfcCodeItemCard(
            item = item,
            showChapterBadge = false,
            onCopy = { onCopyItem(item) },
          )
        }

        item(key = "mfc_detail_footer") {
          Text(
            text = stringResource(R.string.mfc_code_footer_reference),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MfcCodeItemCard(
  item: MfcCodeItem,
  showChapterBadge: Boolean,
  onCopy: () -> Unit,
) {
  ElevatedCard(
    onClick = onCopy,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth().testTag("mfc_item_card_${item.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FlowRow(
          modifier = Modifier.weight(1f),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = stringResource(R.string.mfc_code_badge_label, item.code),
              style = MaterialTheme.typography.labelLarge,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            )
          }

          if (showChapterBadge) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Text(
                text = item.system,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }

          if (!item.applicability.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.tertiaryContainer,
            ) {
              Text(
                text = item.applicability,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              )
            }
          }
        }

        IconButton(
          onClick = onCopy,
          modifier =
            Modifier.minimumInteractiveComponentSize().testTag("mfc_copy_${item.id}"),
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = stringResource(R.string.mfc_code_copy_cd, item.code),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      Text(
        text = item.wording,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (item.alerts.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
          Text(
            text = stringResource(R.string.mfc_code_alerts_label),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            item.alerts.forEach { alert ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.errorContainer,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(14.dp),
                  )
                  Text(
                    text = alert,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                  )
                }
              }
            }
          }
        }
      }

      if (item.details.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(R.string.mfc_code_details_label),
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = item.details,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

private fun chapterIconFor(systemKey: String): ImageVector =
  when (systemKey) {
    "WOW_L_G" -> Icons.Rounded.FlightLand
    "DOORS" -> Icons.Rounded.SensorDoor
    "BOOTS" -> Icons.Rounded.AcUnit
    "NAVIGATION" -> Icons.Rounded.Explore
    "BRAKE" -> Icons.Rounded.Build
    "FLT_CONTROL" -> Icons.Rounded.Tune
    "MFC" -> Icons.Rounded.DeveloperBoard
    else -> Icons.Rounded.Memory
  }

@Composable
private fun MfcEmptyState(
  onReset: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("mfc_empty_state"),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = Icons.Rounded.SearchOff,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(40.dp),
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = stringResource(R.string.mfc_code_no_results_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.mfc_code_no_results_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(14.dp))
      OutlinedButton(
        onClick = onReset,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text(stringResource(R.string.mfc_code_reset_filters))
      }
    }
  }
}
