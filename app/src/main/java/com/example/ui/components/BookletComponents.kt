package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PageColorFilter
import com.example.model.AtaChapter
import com.example.viewmodel.BookletViewModel
import kotlin.math.abs

fun pageColorFilterMatrix(filter: PageColorFilter): ColorFilter? {
  return when (filter) {
    PageColorFilter.NORMAL -> null
    PageColorFilter.WARM ->
      ColorFilter.colorMatrix(
        ColorMatrix(
          floatArrayOf(
            0.98f, 0f, 0f, 0f, 0f,
            0f, 0.93f, 0f, 0f, 0f,
            0f, 0f, 0.82f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
          )
        )
      )
    PageColorFilter.DARK_INVERT ->
      ColorFilter.colorMatrix(
        ColorMatrix(
          floatArrayOf(
            -0.88f, 0f, 0f, 0f, 232f,
            0f, -0.88f, 0f, 0f, 236f,
            0f, 0f, -0.84f, 0f, 242f,
            0f, 0f, 0f, 1f, 0f,
          )
        )
      )
  }
}

@Composable
fun PdfPageThumbnail(
  pageIndex: Int,
  viewModel: BookletViewModel,
  modifier: Modifier = Modifier,
  colorFilter: ColorFilter? = null,
) {
  var bitmap by remember(pageIndex) { mutableStateOf<Bitmap?>(viewModel.getCachedThumbnail(pageIndex)) }

  LaunchedEffect(pageIndex) {
    if (bitmap == null) {
      bitmap = viewModel.renderThumbnail(pageIndex)
    }
  }

  Box(
    modifier =
      modifier
        .aspectRatio(0.707f)
        .clip(RoundedCornerShape(10.dp))
        .background(Color.White)
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
    contentAlignment = Alignment.Center,
  ) {
    val bmp = bitmap
    AnimatedVisibility(visible = bmp != null, enter = fadeIn()) {
      if (bmp != null) {
        Image(
          bitmap = bmp.asImageBitmap(),
          contentDescription = "Pratinjau halaman ${pageIndex + 1}",
          contentScale = ContentScale.Crop,
          colorFilter = colorFilter,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
    if (bmp == null) {
      CircularProgressIndicator(
        modifier = Modifier.size(22.dp),
        strokeWidth = 2.dp,
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
      )
    }
  }
}

@Composable
fun PdfPageCard(
  pageIndex: Int,
  totalPages: Int,
  targetWidthPx: Int,
  colorFilter: ColorFilter?,
  viewModel: BookletViewModel,
  externalScale: Float,
  resetTrigger: Int,
  onScaleChanged: (Float) -> Unit,
  onTapPage: () -> Unit,
  modifier: Modifier = Modifier,
  badgeText: String = "${pageIndex + 1}",
) {
  var bitmap by
    remember(pageIndex, targetWidthPx) {
      mutableStateOf<Bitmap?>(viewModel.getCachedPage(pageIndex, targetWidthPx))
    }

  LaunchedEffect(pageIndex, targetWidthPx) {
    if (bitmap == null) {
      bitmap = viewModel.renderPage(pageIndex, targetWidthPx)
    }
  }

  var localScale by remember(pageIndex, resetTrigger) { mutableFloatStateOf(1f) }
  var offset by remember(pageIndex, resetTrigger) { mutableStateOf(Offset.Zero) }
  var containerSize by remember { mutableStateOf(IntSize.Zero) }

  LaunchedEffect(externalScale) {
    if (abs(externalScale - localScale) > 0.05f) {
      localScale = externalScale
      if (localScale <= 1.01f) {
        offset = Offset.Zero
      }
    }
  }

  val aspectRatio by
    remember(bitmap) {
      derivedStateOf {
        val bmp = bitmap
        if (bmp != null && bmp.height > 0) {
          bmp.width.toFloat() / bmp.height.toFloat()
        } else {
          0.707f
        }
      }
    }

  Surface(
    shape = RoundedCornerShape(8.dp),
    shadowElevation = 4.dp,
    color = Color.White,
    modifier =
      modifier
        .aspectRatio(aspectRatio)
        .clip(RoundedCornerShape(8.dp))
        .onSizeChanged { containerSize = it }
        .pointerInput(pageIndex, resetTrigger) {
          detectTapGestures(
            onTap = { onTapPage() },
            onDoubleTap = {
              val nextScale = if (localScale > 1.2f) 1f else 2.2f
              localScale = nextScale
              if (nextScale <= 1.01f) {
                offset = Offset.Zero
              }
              onScaleChanged(nextScale)
            },
          )
        }
        .pointerInput(pageIndex, resetTrigger) {
          awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            do {
              val event = awaitPointerEvent()
              val pressedCount = event.changes.count { it.pressed }
              if (pressedCount >= 2) {
                val zoomChange = event.calculateZoom()
                val panChange = event.calculatePan()
                val newScale = (localScale * zoomChange).coerceIn(1f, 3.5f)
                localScale = newScale
                onScaleChanged(newScale)
                if (newScale > 1.01f) {
                  val maxX = (containerSize.width * (newScale - 1f)) / 2f
                  val maxY = (containerSize.height * (newScale - 1f)) / 2f
                  val newOffset = offset + panChange
                  offset =
                    Offset(
                      x = newOffset.x.coerceIn(-maxX, maxX),
                      y = newOffset.y.coerceIn(-maxY, maxY),
                    )
                } else {
                  offset = Offset.Zero
                }
                event.changes.forEach { if (it.positionChanged()) it.consume() }
              } else if (localScale > 1.02f && pressedCount == 1) {
                val panChange = event.calculatePan()
                val maxX = (containerSize.width * (localScale - 1f)) / 2f
                val maxY = (containerSize.height * (localScale - 1f)) / 2f
                val newOffset = offset + panChange
                offset =
                  Offset(
                    x = newOffset.x.coerceIn(-maxX, maxX),
                    y = newOffset.y.coerceIn(-maxY, maxY),
                  )
                event.changes.forEach { if (it.positionChanged()) it.consume() }
              }
            } while (event.changes.any { it.pressed })
          }
        },
  ) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      val bmp = bitmap
      if (bmp != null) {
        Image(
          bitmap = bmp.asImageBitmap(),
          contentDescription = "Halaman ${pageIndex + 1} dari $totalPages",
          contentScale = ContentScale.Fit,
          colorFilter = colorFilter,
          modifier =
            Modifier.fillMaxSize().graphicsLayer {
              scaleX = localScale
              scaleY = localScale
              translationX = offset.x
              translationY = offset.y
            },
        )
      } else {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          CircularProgressIndicator(strokeWidth = 2.5.dp, modifier = Modifier.size(32.dp))
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Memuat hal. ${pageIndex + 1}…",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF556070),
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color.Black.copy(alpha = 0.55f),
        modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
      ) {
        Text(
          text = badgeText,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JumpToPageDialog(
  currentPage: Int,
  totalPages: Int,
  onDismiss: () -> Unit,
  onJumpToPage: (Int) -> Unit,
) {
  var input by remember(currentPage) { mutableStateOf(currentPage.toString()) }
  val parsed = input.toIntOrNull()
  val isValid = parsed != null && parsed in 1..totalPages

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(R.string.jump_to_page),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = input,
          onValueChange = { raw ->
            if (raw.length <= 4 && raw.all { it.isDigit() }) {
              input = raw
            }
          },
          label = { Text(stringResource(R.string.enter_page_number, totalPages)) },
          singleLine = true,
          isError = input.isNotEmpty() && !isValid,
          keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
          keyboardActions =
            KeyboardActions(
              onGo = {
                if (isValid && parsed != null) {
                  onJumpToPage(parsed)
                }
              }
            ),
          modifier = Modifier.fillMaxWidth().testTag("jump_page_input"),
        )
        Text(
          text = "Pintasan cepat:",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          val quickStops =
            listOf(
              "Sampul (1)" to 1,
              "Daftar Isi (2)" to 2,
              "Panel Kokpit (157)" to 157,
              "Singkatan (182)" to 182,
            )
          quickStops.forEach { (label, page) ->
            AssistChip(
              onClick = { onJumpToPage(page.coerceIn(1, totalPages)) },
              label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
              modifier = Modifier.testTag("quick_jump_$page"),
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { if (isValid && parsed != null) onJumpToPage(parsed) },
        enabled = isValid,
        modifier = Modifier.testTag("jump_page_confirm_button"),
      ) {
        Text(stringResource(R.string.go))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("jump_page_cancel_button")) {
        Text(stringResource(R.string.cancel))
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterListSheet(
  chapters: List<AtaChapter>,
  currentPage: Int,
  bookmarkedPages: Set<Int>,
  onDismiss: () -> Unit,
  onSelectChapter: (AtaChapter) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.MenuBook,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "Daftar Isi Booklet",
            style = MaterialTheme.typography.titleLarge,
          )
          Text(
            text = "Pilih bab ATA untuk langsung berpindah halaman",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().height(440.dp).testTag("sheet_chapters_list"),
      ) {
        items(chapters, key = { it.id }) { chapter ->
          val isActive = currentPage in chapter.startPage..chapter.endPage
          val bookmarkCount = bookmarkedPages.count { it in chapter.startPage..chapter.endPage }

          Surface(
            shape = MaterialTheme.shapes.medium,
            color =
              if (isActive) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            modifier =
              Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable { onSelectChapter(chapter) }
                .minimumInteractiveComponentSize()
                .testTag("sheet_chapter_${chapter.id}"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color =
                  if (isActive) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
              ) {
                Text(
                  text = chapter.code,
                  style = MaterialTheme.typography.labelMedium,
                  color =
                    if (isActive) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = chapter.title,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = chapter.subtitleId,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text =
                    if (chapter.startPage == chapter.endPage) "Hal. ${chapter.startPage}"
                    else "Hal. ${chapter.startPage}–${chapter.endPage}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (bookmarkCount > 0) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Rounded.Bookmark,
                      contentDescription = "Ditandai",
                      tint = MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.size(14.dp),
                    )
                    Text(
                      text = "$bookmarkCount",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.secondary,
                    )
                  }
                } else if (isActive) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Sedang dibaca",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
