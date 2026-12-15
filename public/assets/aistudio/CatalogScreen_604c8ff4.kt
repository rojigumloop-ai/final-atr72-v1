package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AtaChapter
import com.example.data.CdlItem
import com.example.ui.components.AtaCodeBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NiNrInlinePill
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalCdlSemanticColors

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
) {
  val semantic = LocalCdlSemanticColors.current

  Column(modifier = Modifier.fillMaxSize()) {
    // Minimalist Header + Search
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = stringResource(R.string.app_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(12.dp))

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
      // Search Results Mode
      if (searchResults.isEmpty()) {
        Column(modifier = Modifier.padding(16.dp)) {
          EmptyStateCard(
            icon = Icons.Outlined.SearchOff,
            title = stringResource(R.string.empty_search_title),
            subtitle = stringResource(R.string.empty_search_subtitle),
          )
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          item {
            Text(
              text = stringResource(R.string.search_results_count, searchResults.size),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(bottom = 2.dp),
            )
          }
          items(searchResults, key = { it.id }) { item ->
            CdlListItemCard(
              item = item,
              isChecked = item.id in checkedItemIds,
              isSelectedForPane = item.id == selectedItemId,
              onClick = { onOpenItem(item.id) },
              onToggleCheck = { onToggleCheckItem(item.id) },
            )
          }
        }
      }
    } else {
      // Default Mode: ATA Chapter List
      val checkedByChapter =
        allItems.filter { it.id in checkedItemIds }.groupingBy { it.chapter }.eachCount()

      LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item {
          Text(
            text = stringResource(R.string.section_ata_chapters),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 2.dp),
          )
        }
        items(AtaChapter.entries, key = { it.code }) { chapter ->
          val itemCount = chapterItemCounts[chapter] ?: 0
          val checkedCount = checkedByChapter[chapter] ?: 0
          AtaChapterCard(
            chapter = chapter,
            itemCount = itemCount,
            checkedCount = checkedCount,
            onClick = { onOpenChapter(chapter) },
          )
        }
      }
    }
  }
}

@Composable
private fun AtaChapterCard(
  chapter: AtaChapter,
  itemCount: Int,
  checkedCount: Int,
  onClick: () -> Unit,
) {
  val semantic = LocalCdlSemanticColors.current

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag("ata_chapter_card_${chapter.code}"),
    shape = RoundedCornerShape(14.dp),
    color = semantic.cardSurface,
    border = BorderStroke(1.dp, semantic.subtleBorder),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AtaCodeBadge(
        code = "ATA ${chapter.code}",
        highlighted = checkedCount > 0,
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = chapter.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(R.string.chapter_item_count, itemCount),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (checkedCount > 0) {
            Text(
              text = "· ${stringResource(R.string.chapter_checked_count, checkedCount)}",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }
      }
      Icon(
        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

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
      modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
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
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(items, key = { it.id }) { item ->
        CdlListItemCard(
          item = item,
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
private fun CdlListItemCard(
  item: CdlItem,
  isChecked: Boolean,
  isSelectedForPane: Boolean,
  onClick: () -> Unit,
  onToggleCheck: () -> Unit,
) {
  val semantic = LocalCdlSemanticColors.current
  val borderColor =
    if (isSelectedForPane) MaterialTheme.colorScheme.secondary
    else semantic.subtleBorder
  val borderWidth = if (isSelectedForPane) 1.5.dp else 1.dp

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag("cdl_item_card_${item.id}"),
    shape = RoundedCornerShape(14.dp),
    color = semantic.cardSurface,
    border = BorderStroke(borderWidth, borderColor),
  ) {
    Row(
      modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        // Top metadata row
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          AtaCodeBadge(code = item.id, highlighted = isChecked)
          NiNrInlinePill(ni = item.ni, nr = item.nr)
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
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
          text = item.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(4.dp))

        val previewLine =
          item.operationalReminder
            ?: item.summaryCondition.removeSuffix(":").trim()
        Text(
          text = previewLine,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        if (item.effectivity != "ALL") {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.badge_msn, item.effectivity),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      Spacer(modifier = Modifier.width(6.dp))

      // Quick Check Toggle (48dp touch target)
      Surface(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggleCheck)
            .testTag("toggle_check_${item.id}"),
        shape = RoundedCornerShape(10.dp),
        color =
          if (isChecked) MaterialTheme.colorScheme.secondaryContainer
          else MaterialTheme.colorScheme.surfaceVariant,
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            imageVector = if (isChecked) Icons.Outlined.Check else Icons.Outlined.Add,
            contentDescription = stringResource(R.string.cd_toggle_check),
            tint =
              if (isChecked) MaterialTheme.colorScheme.onSecondaryContainer
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text =
              if (isChecked) stringResource(R.string.action_added_check)
              else stringResource(R.string.action_add_check),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color =
              if (isChecked) MaterialTheme.colorScheme.onSecondaryContainer
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}
