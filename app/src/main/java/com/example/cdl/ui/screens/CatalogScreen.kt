package com.example.cdl.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.cdl.data.AtaChapter
import com.example.cdl.data.CdlItem
import com.example.cdl.ui.components.AtaCodeBadge
import com.example.cdl.ui.components.EmptyStateCard
import com.example.cdl.ui.components.StatusPill
import com.example.cdl.ui.theme.LocalCdlSemanticColors

private const val COL_CHAPTER_ATA_WEIGHT = 0.16f
private const val COL_CHAPTER_TITLE_WEIGHT = 0.48f
private const val COL_CHAPTER_ITEMS_WEIGHT = 0.16f
private const val COL_CHAPTER_STATUS_WEIGHT = 0.20f

private const val COL_ITEM_CODE_WEIGHT = 0.17f
private const val COL_ITEM_DESIGNATION_WEIGHT = 0.46f
private const val COL_ITEM_NINR_WEIGHT = 0.17f
private const val COL_ITEM_CHECK_WEIGHT = 0.20f

@Composable
fun CatalogScreen(
  searchQuery: String,
  openedChapter: AtaChapter?,
  chapterItems: List<CdlItem>,
  searchResults: List<CdlItem>,
  allItems: List<CdlItem>,
  chapterItemCounts: Map<AtaChapter, Int>,
  checkedItemIds: Set<String>,
  selectedItemId: String?,
  onSearchQueryChange: (String) -> Unit,
  onOpenChapter: (AtaChapter) -> Unit,
  onCloseChapter: () -> Unit,
  onOpenItem: (String) -> Unit,
  onToggleCheckItem: (String) -> Unit,
  onExitCdl: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  AnimatedContent(
    targetState = openedChapter,
    transitionSpec = {
      fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
    },
    label = "catalog_chapter_transition",
    modifier = modifier.fillMaxSize(),
  ) { chapter ->
    if (chapter == null) {
      AtaChapterDirectoryView(
        searchQuery = searchQuery,
        searchResults = searchResults,
        allItems = allItems,
        chapterItemCounts = chapterItemCounts,
        checkedItemIds = checkedItemIds,
        selectedItemId = selectedItemId,
        onSearchQueryChange = onSearchQueryChange,
        onOpenChapter = onOpenChapter,
        onOpenItem = onOpenItem,
        onToggleCheckItem = onToggleCheckItem,
        onExitCdl = onExitCdl,
      )
    } else {
      ChapterItemsView(
        chapter = chapter,
        items = chapterItems,
        checkedItemIds = checkedItemIds,
        selectedItemId = selectedItemId,
        onBack = onCloseChapter,
        onOpenItem = onOpenItem,
        onToggleCheckItem = onToggleCheckItem,
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AtaChapterDirectoryView(
  searchQuery: String,
  searchResults: List<CdlItem>,
  allItems: List<CdlItem>,
  chapterItemCounts: Map<AtaChapter, Int>,
  checkedItemIds: Set<String>,
  selectedItemId: String?,
  onSearchQueryChange: (String) -> Unit,
  onOpenChapter: (AtaChapter) -> Unit,
  onOpenItem: (String) -> Unit,
  onToggleCheckItem: (String) -> Unit,
  onExitCdl: (() -> Unit)? = null,
) {
  val semantic = LocalCdlSemanticColors.current

  Column(modifier = Modifier.fillMaxSize()) {
    // Minimalist Header + Search
    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        if (onExitCdl != null) {
          IconButton(
            onClick = onExitCdl,
            modifier =
              Modifier.minimumInteractiveComponentSize()
                .padding(end = 4.dp)
                .testTag("cdl_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.cdl_app_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = stringResource(R.string.app_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = Modifier.fillMaxWidth().testTag("search_input"),
        placeholder = {
          Text(
            text = stringResource(R.string.search_placeholder),
            style = MaterialTheme.typography.bodyMedium,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchQueryChange("") },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_search_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(R.string.cd_clear_search),
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedContainerColor = semantic.cardSurface,
            unfocusedContainerColor = semantic.cardSurface,
            focusedBorderColor = MaterialTheme.colorScheme.secondary,
            unfocusedBorderColor = semantic.subtleBorder,
          ),
      )
    }

    if (searchQuery.isNotBlank()) {
      // Search Results Table Mode
      if (searchResults.isEmpty()) {
        Column(modifier = Modifier.padding(14.dp)) {
          EmptyStateCard(
            icon = Icons.Outlined.SearchOff,
            title = stringResource(R.string.empty_search_title),
            subtitle = stringResource(R.string.empty_search_subtitle),
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 24.dp),
        ) {
          item(key = "search_results_count") {
            Text(
              text = stringResource(R.string.search_results_count, searchResults.size),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(bottom = 8.dp),
            )
          }

          stickyHeader(key = "cdl_search_table_header") {
            CdlItemsTableHeader()
          }

          itemsIndexed(searchResults, key = { _, item -> item.id }) { index, item ->
            CdlItemTableRow(
              item = item,
              isEven = index % 2 == 0,
              isLast = index == searchResults.lastIndex,
              isChecked = item.id in checkedItemIds,
              isSelectedForPane = item.id == selectedItemId,
              onClick = { onOpenItem(item.id) },
              onToggleCheck = { onToggleCheckItem(item.id) },
            )
          }
        }
      }
    } else {
      // Default Mode: ATA Chapters Table
      val checkedByChapter =
        allItems.filter { it.id in checkedItemIds }.groupingBy { it.chapter }.eachCount()
      val chapters = AtaChapter.entries

      LazyColumn(
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 24.dp),
      ) {
        item(key = "ata_chapters_section") {
          Text(
            text = stringResource(R.string.section_ata_chapters),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp),
          )
        }

        stickyHeader(key = "cdl_chapter_table_header") {
          CdlChapterTableHeader()
        }

        itemsIndexed(chapters, key = { _, chapter -> chapter.code }) { index, chapter ->
          val itemCount = chapterItemCounts[chapter] ?: 0
          val checkedCount = checkedByChapter[chapter] ?: 0
          CdlChapterTableRow(
            chapter = chapter,
            itemCount = itemCount,
            checkedCount = checkedCount,
            isEven = index % 2 == 0,
            isLast = index == chapters.lastIndex,
            onClick = { onOpenChapter(chapter) },
          )
        }
      }
    }
  }
}

@Composable
private fun CdlChapterTableHeader() {
  val headerColor = MaterialTheme.colorScheme.primary
  val headerContentColor = MaterialTheme.colorScheme.onPrimary
  val dividerColor = headerContentColor.copy(alpha = 0.25f)

  Surface(
    shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
    color = headerColor,
    shadowElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("cdl_chapter_table_header"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CdlHeaderCell(
        text = stringResource(R.string.cdl_col_ata),
        contentColor = headerContentColor,
        modifier = Modifier.weight(COL_CHAPTER_ATA_WEIGHT),
      )
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(dividerColor))
      CdlHeaderCell(
        text = stringResource(R.string.cdl_col_chapter),
        contentColor = headerContentColor,
        modifier = Modifier.weight(COL_CHAPTER_TITLE_WEIGHT),
      )
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(dividerColor))
      CdlHeaderCell(
        text = stringResource(R.string.cdl_col_items),
        contentColor = headerContentColor,
        modifier = Modifier.weight(COL_CHAPTER_ITEMS_WEIGHT),
      )
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(dividerColor))
      CdlHeaderCell(
        text = stringResource(R.string.cdl_col_status),
        contentColor = headerContentColor,
        modifier = Modifier.weight(COL_CHAPTER_STATUS_WEIGHT),
      )
    }
  }
}

@Composable
private fun CdlChapterTableRow(
  chapter: AtaChapter,
  itemCount: Int,
  checkedCount: Int,
  isEven: Boolean,
  isLast: Boolean,
  onClick: () -> Unit,
) {
  val semantic = LocalCdlSemanticColors.current
  val rowBackground =
    if (isEven) semantic.cardSurface
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
  val gridBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
  val rowShape =
    if (isLast) RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp) else RectangleShape

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(rowShape)
        .background(rowBackground)
        .clickable(onClick = onClick)
        .testTag("ata_chapter_card_${chapter.code}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // ATA
      Box(
        modifier =
          Modifier.weight(COL_CHAPTER_ATA_WEIGHT)
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = chapter.code,
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.secondary,
          textDecoration = TextDecoration.Underline,
          maxLines = 1,
          softWrap = false,
          textAlign = TextAlign.Center,
        )
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // CHAPTER
      Box(
        modifier =
          Modifier.weight(COL_CHAPTER_TITLE_WEIGHT)
            .defaultMinSize(minHeight = 48.dp)
            .fillMaxHeight()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        Text(
          text = chapter.title,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.5.sp,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // ITEMS
      Box(
        modifier =
          Modifier.weight(COL_CHAPTER_ITEMS_WEIGHT)
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = itemCount.toString(),
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.5.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          softWrap = false,
          textAlign = TextAlign.Center,
        )
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // STATUS
      Box(
        modifier =
          Modifier.weight(COL_CHAPTER_STATUS_WEIGHT)
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
      ) {
        if (checkedCount > 0) {
          StatusPill(
            text = stringResource(R.string.cdl_status_selected_short, checkedCount),
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        } else {
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))
    }

    HorizontalDivider(thickness = 1.dp, color = gridBorderColor)
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChapterItemsView(
  chapter: AtaChapter,
  items: List<CdlItem>,
  checkedItemIds: Set<String>,
  selectedItemId: String?,
  onBack: () -> Unit,
  onOpenItem: (String) -> Unit,
  onToggleCheckItem: (String) -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize()) {
    // Top Back Bar for ATA Chapter
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("chapter_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
          contentDescription = stringResource(R.string.cd_back),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          AtaCodeBadge(code = "ATA ${chapter.code}", highlighted = true)
          Text(
            text = chapter.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = stringResource(R.string.chapter_item_count, items.size),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    LazyColumn(
      contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 24.dp),
    ) {
      stickyHeader(key = "cdl_items_table_header") {
        CdlItemsTableHeader()
      }

      itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
        CdlItemTableRow(
          item = item,
          isEven = index % 2 == 0,
          isLast = index == items.lastIndex,
          isChecked = item.id in checkedItemIds,
          isSelectedForPane = item.id == selectedItemId,
          onClick = { onOpenItem(item.id) },
          onToggleCheck = { onToggleCheckItem(item.id) },
        )
      }
    }
  }
}

@Composable
private fun CdlItemsTableHeader() {
  val headerColor = MaterialTheme.colorScheme.primary
  val headerContentColor = MaterialTheme.colorScheme.onPrimary
  val dividerColor = headerContentColor.copy(alpha = 0.25f)

  Surface(
    shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
    color = headerColor,
    shadowElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("cdl_items_table_header"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CdlHeaderCell(
        text = stringResource(R.string.cdl_col_code),
        contentColor = headerContentColor,
        modifier = Modifier.weight(COL_ITEM_CODE_WEIGHT),
      )
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(dividerColor))
      CdlHeaderCell(
        text = stringResource(R.string.cdl_col_designation),
        contentColor = headerContentColor,
        modifier = Modifier.weight(COL_ITEM_DESIGNATION_WEIGHT),
      )
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(dividerColor))
      CdlHeaderCell(
        text = stringResource(R.string.cdl_col_ninr),
        contentColor = headerContentColor,
        modifier = Modifier.weight(COL_ITEM_NINR_WEIGHT),
      )
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(dividerColor))
      CdlHeaderCell(
        text = stringResource(R.string.cdl_col_check),
        contentColor = headerContentColor,
        modifier = Modifier.weight(COL_ITEM_CHECK_WEIGHT),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CdlItemTableRow(
  item: CdlItem,
  isEven: Boolean,
  isLast: Boolean,
  isChecked: Boolean,
  isSelectedForPane: Boolean,
  onClick: () -> Unit,
  onToggleCheck: () -> Unit,
) {
  val semantic = LocalCdlSemanticColors.current
  val rowBackground =
    when {
      isSelectedForPane -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.38f)
      isEven -> semantic.cardSurface
      else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }
  val gridBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
  val rowShape =
    if (isLast) RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp) else RectangleShape

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(rowShape)
        .background(rowBackground)
        .clickable(onClick = onClick)
        .testTag("cdl_item_card_${item.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // CODE
      Box(
        modifier =
          Modifier.weight(COL_ITEM_CODE_WEIGHT)
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = item.id,
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          fontSize = 12.5.sp,
          color = MaterialTheme.colorScheme.secondary,
          textDecoration = TextDecoration.Underline,
          maxLines = 1,
          softWrap = false,
          textAlign = TextAlign.Center,
        )
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // DESIGNATION
      Column(
        modifier =
          Modifier.weight(COL_ITEM_DESIGNATION_WEIGHT)
            .defaultMinSize(minHeight = 48.dp)
            .fillMaxHeight()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = item.title,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.5.sp,
          lineHeight = 16.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        val previewLine =
          item.operationalReminder ?: item.summaryCondition.removeSuffix(":").trim()
        if (previewLine.isNotEmpty()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = previewLine,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (item.placardRequired || item.revisionTag != null || item.effectivity != "ALL") {
          Spacer(modifier = Modifier.height(4.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            if (item.placardRequired) {
              StatusPill(
                text = stringResource(R.string.badge_placard),
                containerColor = semantic.warnContainer,
                contentColor = semantic.warnContent,
              )
            }
            if (item.revisionTag != null) {
              StatusPill(
                text = item.revisionTag,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
            if (item.effectivity != "ALL") {
              StatusPill(
                text = stringResource(R.string.badge_msn, item.effectivity),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // NI/NR
      Column(
        modifier =
          Modifier.weight(COL_ITEM_NINR_WEIGHT)
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = "${item.ni}/${item.nr}",
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          softWrap = false,
          textAlign = TextAlign.Center,
        )
        if (item.maintenanceRequired) {
          Spacer(modifier = Modifier.height(3.dp))
          StatusPill(
            text = stringResource(R.string.cdl_maint_short),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // CHECK (48dp touch target)
      Box(
        modifier =
          Modifier.weight(COL_ITEM_CHECK_WEIGHT)
            .fillMaxHeight()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onToggleCheck)
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .testTag("toggle_check_${item.id}"),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color =
            if (isChecked) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(
              imageVector = if (isChecked) Icons.Outlined.Check else Icons.Outlined.Add,
              contentDescription = stringResource(R.string.cd_toggle_check),
              tint =
                if (isChecked) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text =
                if (isChecked) stringResource(R.string.action_added_check)
                else stringResource(R.string.action_add_check),
              style = MaterialTheme.typography.labelSmall,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.SemiBold,
              color =
                if (isChecked) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              softWrap = false,
            )
          }
        }
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))
    }

    HorizontalDivider(thickness = 1.dp, color = gridBorderColor)
  }
}

@Composable
private fun CdlHeaderCell(
  text: String,
  contentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.padding(horizontal = 4.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      fontSize = 11.sp,
      fontWeight = FontWeight.ExtraBold,
      letterSpacing = 0.4.sp,
      color = contentColor,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}
