package com.example.cdl.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.cdl.ui.screens.CatalogScreen
import com.example.cdl.ui.screens.DetailScreen
import com.example.cdl.ui.screens.DispatchCheckerScreen
import com.example.cdl.ui.screens.GuideScreen
import com.example.cdl.ui.theme.LocalCdlSemanticColors

@Composable
fun CdlApp(
  onExitCdl: () -> Unit = {},
  viewModel: CdlViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val semantic = LocalCdlSemanticColors.current

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 840.dp
    val isMediumOrExpanded = maxWidth >= 600.dp

    val showingFullDetail =
      !isExpanded && uiState.activeTab == MainTab.CATALOG && uiState.selectedItem != null
    val showingChapterList =
      uiState.activeTab == MainTab.CATALOG && uiState.openedChapter != null && !showingFullDetail

    BackHandler(enabled = showingFullDetail) {
      viewModel.closeItemDetail()
    }
    BackHandler(enabled = showingChapterList) {
      viewModel.closeChapter()
    }

    if (isMediumOrExpanded) {
      Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
      ) {
        Row(
          modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
          CdlNavigationRail(
            activeTab = uiState.activeTab,
            checkedCount = uiState.checkedItemIds.size,
            onSelectTab = viewModel::selectTab,
          )
          VerticalDivider(color = semantic.subtleBorder)

          Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            when (uiState.activeTab) {
              MainTab.CATALOG -> {
                if (isExpanded) {
                  Row(modifier = Modifier.fillMaxSize()) {
                    CatalogScreen(
                      searchQuery = uiState.searchQuery,
                      openedChapter = uiState.openedChapter,
                      chapterItems = uiState.chapterItems,
                      searchResults = uiState.searchResults,
                      allItems = uiState.allItems,
                      chapterItemCounts = uiState.chapterItemCounts,
                      checkedItemIds = uiState.checkedItemIds,
                      selectedItemId = uiState.selectedItemId,
                      onSearchQueryChange = viewModel::updateSearchQuery,
                      onOpenChapter = viewModel::openChapter,
                      onCloseChapter = viewModel::closeChapter,
                      onOpenItem = viewModel::openItemDetail,
                      onToggleCheckItem = viewModel::toggleCheckedItem,
                      onExitCdl = onExitCdl,
                      modifier = Modifier.weight(0.48f).fillMaxHeight(),
                    )
                    VerticalDivider(color = semantic.subtleBorder)
                    Box(modifier = Modifier.weight(0.52f).fillMaxHeight()) {
                      val detailItem = uiState.selectedItem
                      if (detailItem != null) {
                        DetailScreen(
                          item = detailItem,
                          isChecked = detailItem.id in uiState.checkedItemIds,
                          showBackButton = false,
                          onBack = viewModel::closeItemDetail,
                          onToggleCheck = { viewModel.toggleCheckedItem(detailItem.id) },
                        )
                      } else {
                        EmptyDetailPlaceholder()
                      }
                    }
                  }
                } else {
                  Box(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
                    val detailItem = uiState.selectedItem
                    if (detailItem != null) {
                      DetailScreen(
                        item = detailItem,
                        isChecked = detailItem.id in uiState.checkedItemIds,
                        showBackButton = true,
                        onBack = viewModel::closeItemDetail,
                        onToggleCheck = { viewModel.toggleCheckedItem(detailItem.id) },
                      )
                    } else {
                      CatalogScreen(
                        searchQuery = uiState.searchQuery,
                        openedChapter = uiState.openedChapter,
                        chapterItems = uiState.chapterItems,
                        searchResults = uiState.searchResults,
                        allItems = uiState.allItems,
                        chapterItemCounts = uiState.chapterItemCounts,
                        checkedItemIds = uiState.checkedItemIds,
                        selectedItemId = null,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onOpenChapter = viewModel::openChapter,
                        onCloseChapter = viewModel::closeChapter,
                        onOpenItem = viewModel::openItemDetail,
                        onToggleCheckItem = viewModel::toggleCheckedItem,
                        onExitCdl = onExitCdl,
                      )
                    }
                  }
                }
              }
              MainTab.CHECKER -> {
                DispatchCheckerScreen(
                  evaluation = uiState.dispatchEvaluation,
                  onBrowseCatalog = { viewModel.selectTab(MainTab.CATALOG) },
                  onOpenItemDetail = { id ->
                    viewModel.openItemDetail(id)
                    viewModel.selectTab(MainTab.CATALOG)
                  },
                  onRemoveItem = viewModel::toggleCheckedItem,
                  onResetAll = viewModel::clearCheckedItems,
                  modifier = Modifier.widthIn(max = 680.dp).fillMaxHeight(),
                )
              }
              MainTab.GUIDE -> {
                GuideScreen(
                  sections = uiState.guideSections,
                  modifier = Modifier.widthIn(max = 680.dp).fillMaxHeight(),
                )
              }
            }
          }
        }
      }
    } else {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          if (!showingFullDetail) {
            Column {
              HorizontalDivider(color = semantic.subtleBorder)
              CdlNavigationBar(
                activeTab = uiState.activeTab,
                checkedCount = uiState.checkedItemIds.size,
                onSelectTab = viewModel::selectTab,
              )
            }
          }
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          if (showingFullDetail) {
            val detailItem = uiState.selectedItem!!
            DetailScreen(
              item = detailItem,
              isChecked = detailItem.id in uiState.checkedItemIds,
              showBackButton = true,
              onBack = viewModel::closeItemDetail,
              onToggleCheck = { viewModel.toggleCheckedItem(detailItem.id) },
            )
          } else {
            AnimatedContent(
              targetState = uiState.activeTab,
              transitionSpec = {
                fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(150))
              },
              label = "tab_transition",
            ) { tab ->
              when (tab) {
                MainTab.CATALOG ->
                  CatalogScreen(
                    searchQuery = uiState.searchQuery,
                    openedChapter = uiState.openedChapter,
                    chapterItems = uiState.chapterItems,
                    searchResults = uiState.searchResults,
                    allItems = uiState.allItems,
                    chapterItemCounts = uiState.chapterItemCounts,
                    checkedItemIds = uiState.checkedItemIds,
                    selectedItemId = null,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onOpenChapter = viewModel::openChapter,
                    onCloseChapter = viewModel::closeChapter,
                    onOpenItem = viewModel::openItemDetail,
                    onToggleCheckItem = viewModel::toggleCheckedItem,
                    onExitCdl = onExitCdl,
                  )
                MainTab.CHECKER ->
                  DispatchCheckerScreen(
                    evaluation = uiState.dispatchEvaluation,
                    onBrowseCatalog = { viewModel.selectTab(MainTab.CATALOG) },
                    onOpenItemDetail = { id ->
                      viewModel.openItemDetail(id)
                      viewModel.selectTab(MainTab.CATALOG)
                    },
                    onRemoveItem = viewModel::toggleCheckedItem,
                    onResetAll = viewModel::clearCheckedItems,
                  )
                MainTab.GUIDE -> GuideScreen(sections = uiState.guideSections)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CdlNavigationBar(
  activeTab: MainTab,
  checkedCount: Int,
  onSelectTab: (MainTab) -> Unit,
) {
  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface,
    windowInsets = WindowInsets.navigationBars,
    tonalElevation = 0.dp,
  ) {
    val navColors =
      NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
      )

    NavigationBarItem(
      selected = activeTab == MainTab.CATALOG,
      onClick = { onSelectTab(MainTab.CATALOG) },
      icon = {
        Icon(
          imageVector =
            if (activeTab == MainTab.CATALOG) Icons.AutoMirrored.Filled.ListAlt
            else Icons.AutoMirrored.Outlined.ListAlt,
          contentDescription = stringResource(R.string.nav_catalog),
        )
      },
      label = { Text(stringResource(R.string.nav_catalog)) },
      colors = navColors,
      modifier = Modifier.testTag("nav_tab_catalog"),
    )

    NavigationBarItem(
      selected = activeTab == MainTab.CHECKER,
      onClick = { onSelectTab(MainTab.CHECKER) },
      icon = {
        BadgedBox(
          badge = {
            if (checkedCount > 0) {
              Badge(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
              ) {
                Text(checkedCount.toString())
              }
            }
          }
        ) {
          Icon(
            imageVector =
              if (activeTab == MainTab.CHECKER) Icons.Filled.Checklist
              else Icons.Outlined.Checklist,
            contentDescription = stringResource(R.string.nav_checker),
          )
        }
      },
      label = { Text(stringResource(R.string.nav_checker)) },
      colors = navColors,
      modifier = Modifier.testTag("nav_tab_checker"),
    )

    NavigationBarItem(
      selected = activeTab == MainTab.GUIDE,
      onClick = { onSelectTab(MainTab.GUIDE) },
      icon = {
        Icon(
          imageVector =
            if (activeTab == MainTab.GUIDE) Icons.Filled.MenuBook
            else Icons.Outlined.MenuBook,
          contentDescription = stringResource(R.string.nav_guide),
        )
      },
      label = { Text(stringResource(R.string.nav_guide)) },
      colors = navColors,
      modifier = Modifier.testTag("nav_tab_guide"),
    )
  }
}

@Composable
private fun CdlNavigationRail(
  activeTab: MainTab,
  checkedCount: Int,
  onSelectTab: (MainTab) -> Unit,
) {
  NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
    val railColors =
      NavigationRailItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
      )

    Spacer(modifier = Modifier.weight(0.15f))

    NavigationRailItem(
      selected = activeTab == MainTab.CATALOG,
      onClick = { onSelectTab(MainTab.CATALOG) },
      icon = {
        Icon(
          imageVector =
            if (activeTab == MainTab.CATALOG) Icons.AutoMirrored.Filled.ListAlt
            else Icons.AutoMirrored.Outlined.ListAlt,
          contentDescription = stringResource(R.string.nav_catalog),
        )
      },
      label = { Text(stringResource(R.string.nav_catalog)) },
      colors = railColors,
      modifier = Modifier.testTag("rail_tab_catalog"),
    )

    NavigationRailItem(
      selected = activeTab == MainTab.CHECKER,
      onClick = { onSelectTab(MainTab.CHECKER) },
      icon = {
        BadgedBox(
          badge = {
            if (checkedCount > 0) {
              Badge(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
              ) {
                Text(checkedCount.toString())
              }
            }
          }
        ) {
          Icon(
            imageVector =
              if (activeTab == MainTab.CHECKER) Icons.Filled.Checklist
              else Icons.Outlined.Checklist,
            contentDescription = stringResource(R.string.nav_checker),
          )
        }
      },
      label = { Text(stringResource(R.string.nav_checker)) },
      colors = railColors,
      modifier = Modifier.testTag("rail_tab_checker"),
    )

    NavigationRailItem(
      selected = activeTab == MainTab.GUIDE,
      onClick = { onSelectTab(MainTab.GUIDE) },
      icon = {
        Icon(
          imageVector =
            if (activeTab == MainTab.GUIDE) Icons.Filled.MenuBook
            else Icons.Outlined.MenuBook,
          contentDescription = stringResource(R.string.nav_guide),
        )
      },
      label = { Text(stringResource(R.string.nav_guide)) },
      colors = railColors,
      modifier = Modifier.testTag("rail_tab_guide"),
    )

    Spacer(modifier = Modifier.weight(1f))
  }
}

@Composable
private fun EmptyDetailPlaceholder() {
  val semantic = LocalCdlSemanticColors.current
  Box(
    modifier = Modifier.fillMaxSize().padding(32.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = semantic.cardSurface,
      border = BorderStroke(1.dp, semantic.subtleBorder),
    ) {
      Column(
        modifier = Modifier.padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.Flight,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(36.dp),
        )
        Text(
          text = stringResource(R.string.detail_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(R.string.detail_empty_pane),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}
