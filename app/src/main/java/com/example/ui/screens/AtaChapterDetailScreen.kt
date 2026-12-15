package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PageColorFilter
import com.example.data.ReadingMode
import com.example.model.AtaChapter
import com.example.ui.components.PdfPageCard
import com.example.ui.components.PdfPageThumbnail
import com.example.ui.components.pageColorFilterMatrix
import com.example.viewmodel.BookletUiState
import com.example.viewmodel.BookletViewModel
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/**
 * Dedicated reader view scoped strictly to a single [AtaChapter].
 * Only pages within `chapter.startPage..chapter.endPage` are loaded and navigable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtaChapterDetailScreen(
  chapter: AtaChapter,
  uiState: BookletUiState,
  viewModel: BookletViewModel,
  onBack: () -> Unit,
) {
  val chapterPageCount = (chapter.endPage - chapter.startPage + 1).coerceAtLeast(1)
  var currentOffset by rememberSaveable(chapter.id) { mutableIntStateOf(0) }
  val safeOffset = currentOffset.coerceIn(0, chapterPageCount - 1)
  val localPage = safeOffset + 1
  val actualBookletPage = chapter.startPage + safeOffset

  val scope = rememberCoroutineScope()
  var showChapterGridSheet by remember { mutableStateOf(false) }
  var zoomScale by remember { mutableFloatStateOf(1f) }
  var zoomResetTrigger by remember { mutableIntStateOf(0) }
  var isProgrammaticJump by remember { mutableStateOf(false) }

  val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeOffset)
  val pagerState = rememberPagerState(initialPage = safeOffset, pageCount = { chapterPageCount })

  LaunchedEffect(uiState.readingMode, listState, pagerState, chapter.id) {
    if (uiState.readingMode == ReadingMode.VERTICAL_SCROLL) {
      snapshotFlow {
          if (isProgrammaticJump) {
            null
          } else {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) listState.firstVisibleItemIndex
            else {
              val viewportCenter =
                (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
              visibleItems
                .filter { it.index in 0 until chapterPageCount }
                .minByOrNull { abs((it.offset + it.size / 2) - viewportCenter) }
                ?.index ?: listState.firstVisibleItemIndex.coerceIn(0, chapterPageCount - 1)
            }
          }
        }
        .distinctUntilChanged()
        .collect { index ->
          if (index != null) {
            currentOffset = index.coerceIn(0, chapterPageCount - 1)
          }
        }
    } else {
      snapshotFlow { if (isProgrammaticJump) null else pagerState.currentPage }
        .distinctUntilChanged()
        .collect { index ->
          if (index != null) {
            zoomScale = 1f
            zoomResetTrigger++
            currentOffset = index.coerceIn(0, chapterPageCount - 1)
          }
        }
    }
  }

  var syncedReadingMode by remember(chapter.id) { mutableStateOf(uiState.readingMode) }
  LaunchedEffect(uiState.readingMode) {
    if (uiState.readingMode != syncedReadingMode) {
      syncedReadingMode = uiState.readingMode
      isProgrammaticJump = true
      try {
        if (uiState.readingMode == ReadingMode.VERTICAL_SCROLL) {
          listState.scrollToItem(safeOffset)
        } else {
          pagerState.scrollToPage(safeOffset)
        }
      } finally {
        isProgrammaticJump = false
      }
    }
  }

  fun jumpToChapterOffset(targetOffset: Int) {
    val clamped = targetOffset.coerceIn(0, chapterPageCount - 1)
    zoomScale = 1f
    zoomResetTrigger++
    currentOffset = clamped
    scope.launch {
      isProgrammaticJump = true
      try {
        if (uiState.readingMode == ReadingMode.VERTICAL_SCROLL) {
          listState.scrollToItem(clamped)
        } else {
          if (abs(pagerState.currentPage - clamped) <= 2) {
            pagerState.animateScrollToPage(clamped)
          } else {
            pagerState.scrollToPage(clamped)
          }
        }
      } finally {
        isProgrammaticJump = false
      }
    }
  }

  if (showChapterGridSheet) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { showChapterGridSheet = false },
      sheetState = sheetState,
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
          Text(
            text = "${chapter.code} • ${chapter.title}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Halaman khusus materi ${chapter.code} ($chapterPageCount halaman)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 96.dp),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth().height(360.dp).testTag("chapter_pages_grid"),
        ) {
          items(count = chapterPageCount, key = { it }) { offset ->
            val pdfIndex = (chapter.startPage - 1) + offset
            val isCurrent = offset == safeOffset
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier =
                Modifier.clip(RoundedCornerShape(10.dp))
                  .clickable {
                    showChapterGridSheet = false
                    jumpToChapterOffset(offset)
                  }
                  .padding(4.dp)
                  .testTag("chapter_grid_page_${offset + 1}"),
            ) {
              PdfPageThumbnail(
                pageIndex = pdfIndex,
                viewModel = viewModel,
                modifier =
                  Modifier.fillMaxWidth()
                    .then(
                      if (isCurrent)
                        Modifier.border(
                          width = 2.5.dp,
                          color = MaterialTheme.colorScheme.secondary,
                          shape = RoundedCornerShape(10.dp),
                        )
                      else Modifier
                    ),
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Hal. ${offset + 1}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                color =
                  if (isCurrent) MaterialTheme.colorScheme.secondary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }

  val readerBackdrop =
    when (uiState.colorFilter) {
      PageColorFilter.NORMAL -> Color(0xFFE7ECF2)
      PageColorFilter.WARM -> Color(0xFFE6DEC8)
      PageColorFilter.DARK_INVERT -> Color(0xFF0A0F17)
    }

  val colorFilter = remember(uiState.colorFilter) { pageColorFilterMatrix(uiState.colorFilter) }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(readerBackdrop)) {
    val density = LocalDensity.current
    val targetRenderWidthPx =
      remember(maxWidth, density) {
        with(density) { maxWidth.coerceAtMost(760.dp).toPx().toInt().coerceIn(720, 1600) }
      }

    if (uiState.readingMode == ReadingMode.VERTICAL_SCROLL) {
      LazyColumn(
        state = listState,
        contentPadding = PaddingValues(top = 92.dp, bottom = 152.dp, start = 10.dp, end = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().testTag("chapter_vertical_list"),
      ) {
        items(count = chapterPageCount, key = { chapter.startPage + it }) { localIndex ->
          val pdfPageIndex = (chapter.startPage - 1) + localIndex
          PdfPageCard(
            pageIndex = pdfPageIndex,
            totalPages = uiState.totalPages,
            targetWidthPx = targetRenderWidthPx,
            colorFilter = colorFilter,
            viewModel = viewModel,
            externalScale = zoomScale,
            resetTrigger = zoomResetTrigger,
            onScaleChanged = { zoomScale = it },
            onTapPage = { viewModel.toggleReaderControls() },
            badgeText = "${localIndex + 1} / $chapterPageCount",
            modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth(),
          )
        }

        item(key = "chapter_end_footer") {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            tonalElevation = 2.dp,
            modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth().padding(top = 4.dp),
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CheckCircleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
              )
              Text(
                text = "Akhir Materi ${chapter.code}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${chapter.title} (${chapterPageCount} halaman)",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
              OutlinedButton(
                onClick = onBack,
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Text("Kembali ke Daftar Bab ATA")
              }
            }
          }
        }
      }
    } else {
      HorizontalPager(
        state = pagerState,
        userScrollEnabled = zoomScale <= 1.02f,
        modifier = Modifier.fillMaxSize().testTag("chapter_horizontal_pager"),
      ) { localIndex ->
        val pdfPageIndex = (chapter.startPage - 1) + localIndex
        Box(
          modifier =
            Modifier.fillMaxSize()
              .padding(top = 80.dp, bottom = 132.dp, start = 8.dp, end = 8.dp),
          contentAlignment = Alignment.Center,
        ) {
          PdfPageCard(
            pageIndex = pdfPageIndex,
            totalPages = uiState.totalPages,
            targetWidthPx = targetRenderWidthPx,
            colorFilter = colorFilter,
            viewModel = viewModel,
            externalScale = zoomScale,
            resetTrigger = zoomResetTrigger,
            onScaleChanged = { zoomScale = it },
            onTapPage = { viewModel.toggleReaderControls() },
            badgeText = "${localIndex + 1} / $chapterPageCount",
            modifier = Modifier.widthIn(max = 820.dp).fillMaxWidth(),
          )
        }
      }
    }

    // Dedicated Chapter Header
    AnimatedVisibility(
      visible = uiState.showReaderControls,
      enter = slideInVertically { -it } + fadeIn(),
      exit = slideOutVertically { -it } + fadeOut(),
      modifier = Modifier.align(Alignment.TopCenter),
    ) {
      val isBookmarked = uiState.bookmarkedPages.contains(actualBookletPage)
      Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 3.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier =
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("chapter_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color =
              if (chapter.code.startsWith("ATA")) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.secondary,
          ) {
            Text(
              text = chapter.code,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = chapter.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Hal. $localPage / $chapterPageCount • Buku hal. $actualBookletPage",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          IconButton(
            onClick = { viewModel.toggleBookmark(actualBookletPage) },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("chapter_bookmark_button"),
          ) {
            Icon(
              imageVector =
                if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
              contentDescription = stringResource(R.string.cd_bookmark),
              tint =
                if (isBookmarked) MaterialTheme.colorScheme.secondary
                else MaterialTheme.colorScheme.onSurface,
            )
          }

          if (chapterPageCount > 1) {
            IconButton(
              onClick = { showChapterGridSheet = true },
              modifier =
                Modifier.minimumInteractiveComponentSize().testTag("chapter_pages_grid_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.GridView,
                contentDescription = "Lihat halaman bab ini",
              )
            }
          }
        }
      }
    }

    // Chapter-scoped Bottom Controls
    AnimatedVisibility(
      visible = uiState.showReaderControls,
      enter = slideInVertically { it } + fadeIn(),
      exit = slideOutVertically { it } + fadeOut(),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      ChapterBottomControls(
        localPage = localPage,
        chapterPageCount = chapterPageCount,
        readingMode = uiState.readingMode,
        colorFilter = uiState.colorFilter,
        zoomScale = zoomScale,
        onJumpToOffset = ::jumpToChapterOffset,
        onCycleReadingMode = { viewModel.cycleReadingMode() },
        onCycleColorFilter = { viewModel.cycleColorFilter() },
        onZoomChange = { newScale ->
          zoomScale = newScale.coerceIn(1f, 3.5f)
          if (zoomScale <= 1.01f) {
            zoomResetTrigger++
          }
        },
      )
    }
  }
}

@Composable
private fun ChapterBottomControls(
  localPage: Int,
  chapterPageCount: Int,
  readingMode: ReadingMode,
  colorFilter: PageColorFilter,
  zoomScale: Float,
  onJumpToOffset: (Int) -> Unit,
  onCycleReadingMode: () -> Unit,
  onCycleColorFilter: () -> Unit,
  onZoomChange: (Float) -> Unit,
) {
  var sliderPosition by remember(localPage) { mutableFloatStateOf(localPage.toFloat()) }
  var isDraggingSlider by remember { mutableStateOf(false) }

  Column(
    modifier =
      Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    AnimatedVisibility(visible = isDraggingSlider && chapterPageCount > 1) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 4.dp,
        modifier = Modifier.padding(bottom = 8.dp),
      ) {
        Text(
          text = "Halaman ${sliderPosition.roundToInt().coerceIn(1, chapterPageCount)} dari $chapterPageCount",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
      tonalElevation = 4.dp,
      shadowElevation = 6.dp,
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
        if (chapterPageCount > 1) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            IconButton(
              onClick = { onJumpToOffset(localPage - 2) },
              enabled = localPage > 1,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("chapter_prev_page"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ChevronLeft,
                contentDescription = stringResource(R.string.cd_prev_page),
              )
            }

            Slider(
              value = sliderPosition,
              onValueChange = {
                isDraggingSlider = true
                sliderPosition = it
              },
              onValueChangeFinished = {
                isDraggingSlider = false
                onJumpToOffset(sliderPosition.roundToInt() - 1)
              },
              valueRange = 1f..chapterPageCount.toFloat(),
              colors =
                SliderDefaults.colors(
                  thumbColor = MaterialTheme.colorScheme.secondary,
                  activeTrackColor = MaterialTheme.colorScheme.secondary,
                ),
              modifier = Modifier.weight(1f).testTag("chapter_page_slider"),
            )

            IconButton(
              onClick = { onJumpToOffset(localPage) },
              enabled = localPage < chapterPageCount,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("chapter_next_page"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = stringResource(R.string.cd_next_page),
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier =
              Modifier.clip(CircleShape)
                .clickable(onClick = onCycleReadingMode)
                .testTag("chapter_toggle_reading_mode"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector =
                  if (readingMode == ReadingMode.VERTICAL_SCROLL) Icons.Rounded.ViewAgenda
                  else Icons.Rounded.AutoStories,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  if (readingMode == ReadingMode.VERTICAL_SCROLL)
                    stringResource(R.string.reading_mode_scroll)
                  else stringResource(R.string.reading_mode_pager),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier =
              Modifier.clip(CircleShape)
                .clickable(onClick = onCycleColorFilter)
                .testTag("chapter_toggle_color_filter"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector =
                  when (colorFilter) {
                    PageColorFilter.NORMAL -> Icons.Rounded.LightMode
                    PageColorFilter.WARM -> Icons.Rounded.WbTwilight
                    PageColorFilter.DARK_INVERT -> Icons.Rounded.DarkMode
                  },
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.secondary,
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  when (colorFilter) {
                    PageColorFilter.NORMAL -> stringResource(R.string.filter_normal)
                    PageColorFilter.WARM -> stringResource(R.string.filter_warm)
                    PageColorFilter.DARK_INVERT -> stringResource(R.string.filter_dark)
                  },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Perkecil",
                modifier =
                  Modifier.clip(CircleShape)
                    .clickable { onZoomChange(zoomScale - 0.5f) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .size(16.dp),
              )
              Text(
                text = "${(zoomScale * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.clickable { onZoomChange(1f) }.padding(horizontal = 4.dp),
              )
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Perbesar",
                modifier =
                  Modifier.clip(CircleShape)
                    .clickable { onZoomChange(zoomScale + 0.5f) }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .size(16.dp),
              )
            }
          }
        }
      }
    }
  }
}
