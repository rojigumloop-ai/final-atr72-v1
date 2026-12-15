package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.circuitbreaker.CircuitBreakerEntry
import com.example.circuitbreaker.CircuitBreakerRepository
import com.example.circuitbreaker.CircuitBreakerSortMode
import com.example.circuitbreaker.extractCbAtaChapters
import com.example.circuitbreaker.extractVuPanels
import com.example.circuitbreaker.searchCircuitBreakers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val COL_PANEL_WEIGHT = 0.18f
private const val COL_DESIGNATION_WEIGHT = 0.45f
private const val COL_FIN_WEIGHT = 0.16f
private const val COL_LOCATION_WEIGHT = 0.21f

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CircuitBreakerScreen(
  onBack: () -> Unit,
) {
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  val allEntries by
    produceState<List<CircuitBreakerEntry>?>(initialValue = null, context) {
      value =
        withContext(Dispatchers.IO) {
          CircuitBreakerRepository.loadEntries(context)
        }
    }

  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedVu by rememberSaveable { mutableStateOf<String?>(null) }
  var selectedAta by rememberSaveable { mutableStateOf<String?>(null) }
  var sortModeName by rememberSaveable { mutableStateOf<String?>(null) }
  var showSortMenu by remember { mutableStateOf(false) }
  var showAtaMenu by remember { mutableStateOf(false) }
  var showPanelMap by rememberSaveable { mutableStateOf(false) }

  val sortMode =
    remember(sortModeName) {
      sortModeName?.let { name -> runCatching { CircuitBreakerSortMode.valueOf(name) }.getOrNull() }
    }

  val vuPanels =
    remember(allEntries) {
      val loaded = allEntries ?: return@remember emptyList()
      extractVuPanels(loaded)
    }

  val ataChapters =
    remember(allEntries) {
      val loaded = allEntries ?: return@remember emptyList()
      extractCbAtaChapters(loaded)
    }

  val filteredEntries =
    remember(allEntries, searchQuery, selectedVu, selectedAta, sortMode) {
      val loaded = allEntries ?: return@remember emptyList()
      searchCircuitBreakers(
        entries = loaded,
        query = searchQuery,
        selectedVu = selectedVu,
        selectedAta = selectedAta,
        sortMode = sortMode,
      )
    }

  val showGroupedByAta =
    sortMode == CircuitBreakerSortMode.ATA_CHAPTER || !selectedAta.isNullOrBlank()

  val ataGroupedEntries =
    remember(filteredEntries, showGroupedByAta) {
      if (!showGroupedByAta) return@remember emptyList()
      val groups = LinkedHashMap<Pair<String, String>, MutableList<CircuitBreakerEntry>>()
      for (entry in filteredEntries) {
        groups.getOrPut(entry.ataCode to entry.ataTitle) { mutableListOf() }.add(entry)
      }
      groups.entries.map { it.key to it.value.toList() }
    }

  val hasActiveFilter =
    searchQuery.isNotBlank() || !selectedVu.isNullOrBlank() || !selectedAta.isNullOrBlank()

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
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("cb_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
            )
          }
        },
        title = {
          Column {
            Text(
              text = stringResource(R.string.cb_title),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = stringResource(R.string.cb_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        actions = {
          IconButton(
            onClick = { showPanelMap = true },
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("cb_map_toggle_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Map,
              contentDescription = stringResource(R.string.cb_open_panel_map),
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        },
      )
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      val loadedEntries = allEntries
      if (loadedEntries == null) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator()
        }
      } else {
        Column(
          modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
          ) {
            OutlinedTextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              modifier = Modifier.fillMaxWidth().testTag("cb_search_input"),
              placeholder = {
                Text(
                  text = stringResource(R.string.cb_search_hint),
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
                    onClick = { searchQuery = "" },
                    modifier =
                      Modifier.minimumInteractiveComponentSize().testTag("cb_clear_search"),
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

            // Panel VU Filter Row
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth().testTag("cb_vu_filter_row"),
            ) {
              item(key = "ALL_VU") {
                FilterChip(
                  selected = selectedVu == null,
                  onClick = { selectedVu = null },
                  label = { Text(stringResource(R.string.cb_filter_all)) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                  modifier = Modifier.testTag("cb_vu_chip_ALL"),
                )
              }

              items(vuPanels, key = { it.vu }) { panel ->
                FilterChip(
                  selected = selectedVu == panel.vu,
                  onClick = { selectedVu = if (selectedVu == panel.vu) null else panel.vu },
                  label = {
                    Text(stringResource(R.string.cb_vu_chip_label, panel.vu, panel.count))
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                  modifier = Modifier.testTag("cb_vu_chip_${panel.vu}"),
                )
              }
            }

            // Sort & ATA Chapter Filter Row
            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val sortChipText =
                when (sortMode) {
                  null -> stringResource(R.string.cb_sort_default)
                  CircuitBreakerSortMode.ATA_CHAPTER ->
                    stringResource(R.string.cb_sort_chip_label, stringResource(R.string.cb_sort_ata))
                  CircuitBreakerSortMode.PANEL_VU ->
                    stringResource(R.string.cb_sort_chip_label, stringResource(R.string.cb_sort_vu))
                }

              Box {
                FilterChip(
                  selected = sortMode != null,
                  onClick = { showSortMenu = true },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.Sort,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                  },
                  trailingIcon = {
                    Icon(
                      imageVector = Icons.Rounded.ArrowDropDown,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                  },
                  label = {
                    Text(
                      text = sortChipText,
                      maxLines = 1,
                    )
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                  modifier = Modifier.testTag("cb_sort_button"),
                )

                DropdownMenu(
                  expanded = showSortMenu,
                  onDismissRequest = { showSortMenu = false },
                ) {
                  DropdownMenuItem(
                    text = { Text(stringResource(R.string.cb_sort_ata)) },
                    trailingIcon = {
                      if (sortMode == CircuitBreakerSortMode.ATA_CHAPTER) {
                        Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                      }
                    },
                    onClick = {
                      sortModeName =
                        if (sortMode == CircuitBreakerSortMode.ATA_CHAPTER) {
                          null
                        } else {
                          CircuitBreakerSortMode.ATA_CHAPTER.name
                        }
                      showSortMenu = false
                    },
                    modifier = Modifier.testTag("cb_sort_option_ata"),
                  )
                  DropdownMenuItem(
                    text = { Text(stringResource(R.string.cb_sort_vu)) },
                    trailingIcon = {
                      if (sortMode == CircuitBreakerSortMode.PANEL_VU) {
                        Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                      }
                    },
                    onClick = {
                      sortModeName =
                        if (sortMode == CircuitBreakerSortMode.PANEL_VU) {
                          null
                        } else {
                          CircuitBreakerSortMode.PANEL_VU.name
                        }
                      showSortMenu = false
                    },
                    modifier = Modifier.testTag("cb_sort_option_vu"),
                  )
                }
              }

              val ataLabel =
                if (selectedAta.isNullOrBlank()) {
                  stringResource(R.string.cb_ata_all)
                } else {
                  selectedAta!!
                }

              Box {
                FilterChip(
                  selected = !selectedAta.isNullOrBlank(),
                  onClick = { showAtaMenu = true },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Rounded.FilterList,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                  },
                  trailingIcon = {
                    Icon(
                      imageVector = Icons.Rounded.ArrowDropDown,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                  },
                  label = {
                    Text(
                      text = stringResource(R.string.cb_ata_filter_label, ataLabel),
                      maxLines = 1,
                    )
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                      selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                  modifier = Modifier.testTag("cb_ata_filter_button"),
                )

                DropdownMenu(
                  expanded = showAtaMenu,
                  onDismissRequest = { showAtaMenu = false },
                  modifier = Modifier.heightIn(max = 360.dp),
                ) {
                  DropdownMenuItem(
                    text = {
                      Text(stringResource(R.string.cb_ata_option_all, loadedEntries.size))
                    },
                    trailingIcon = {
                      if (selectedAta == null) {
                        Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                      }
                    },
                    onClick = {
                      selectedAta = null
                      showAtaMenu = false
                    },
                    modifier = Modifier.testTag("cb_ata_option_ALL"),
                  )
                  HorizontalDivider()
                  ataChapters.forEach { ata ->
                    DropdownMenuItem(
                      text = {
                        Text(
                          stringResource(
                            R.string.cb_ata_option_label,
                            ata.code,
                            ata.title,
                            ata.count,
                          )
                        )
                      },
                      trailingIcon = {
                        if (selectedAta == ata.code) {
                          Icon(imageVector = Icons.Rounded.Check, contentDescription = null)
                        }
                      },
                      onClick = {
                        selectedAta = ata.code
                        showAtaMenu = false
                      },
                      modifier = Modifier.testTag("cb_ata_option_${ata.code}"),
                    )
                  }
                }
              }
            }

            // Quick ATA Chapter Chips when sorted by ATA or filtered by ATA
            AnimatedVisibility(visible = showGroupedByAta) {
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).testTag("cb_ata_chip_row"),
              ) {
                item(key = "ALL_ATA") {
                  FilterChip(
                    selected = selectedAta == null,
                    onClick = { selectedAta = null },
                    label = { Text(stringResource(R.string.cb_filter_all)) },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                      ),
                    modifier = Modifier.testTag("cb_ata_chip_ALL"),
                  )
                }
                items(ataChapters, key = { it.code }) { ata ->
                  FilterChip(
                    selected = selectedAta == ata.code,
                    onClick = {
                      selectedAta = if (selectedAta == ata.code) null else ata.code
                    },
                    label = {
                      Text(stringResource(R.string.cb_ata_short, ata.code))
                    },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer,
                      ),
                    modifier = Modifier.testTag("cb_ata_chip_${ata.code}"),
                  )
                }
              }
            }

            // Status & Reset Row
            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text =
                  stringResource(
                    R.string.cb_result_count,
                    filteredEntries.size,
                    loadedEntries.size,
                  ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("cb_result_count"),
              )

              if (hasActiveFilter) {
                TextButton(
                  onClick = {
                    searchQuery = ""
                    selectedVu = null
                    selectedAta = null
                  },
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier.testTag("cb_reset_filters"),
                ) {
                  Text(
                    text = stringResource(R.string.cb_reset_filters),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }

          if (filteredEntries.isEmpty()) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
              CircuitBreakerEmptyState(
                onReset = {
                  searchQuery = ""
                  selectedVu = null
                  selectedAta = null
                },
              )
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize().testTag("cb_list"),
              contentPadding =
                PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 28.dp),
            ) {
              if (!hasActiveFilter && sortMode == null) {
                item(key = "panel_map_banner") {
                  PanelMapPreviewCard(
                    onOpenMap = { showPanelMap = true },
                  )
                  Spacer(modifier = Modifier.height(10.dp))
                }
              }

              stickyHeader(key = "cb_table_header") {
                CircuitBreakerTableHeader()
              }

              if (showGroupedByAta) {
                ataGroupedEntries.forEachIndexed { groupIdx, (ataPair, groupItems) ->
                  val (ataCode, ataTitle) = ataPair
                  val isLastGroup = groupIdx == ataGroupedEntries.lastIndex

                  item(key = "ata_group_$ataCode") {
                    CircuitBreakerAtaGroupRow(
                      ataCode = ataCode,
                      ataTitle = ataTitle,
                      count = groupItems.size,
                    )
                  }

                  itemsIndexed(
                    items = groupItems,
                    key = { index, item ->
                      "ata_${ataCode}_${index}_${item.vu}_${item.fin}_${item.position}"
                    },
                  ) { index, entry ->
                    val copiedText =
                      stringResource(
                        R.string.cb_copied_item,
                        entry.fin,
                        "${entry.vu}VU",
                        entry.position,
                      )
                    CircuitBreakerTableRow(
                      entry = entry,
                      isEven = index % 2 == 0,
                      isLast = isLastGroup && index == groupItems.lastIndex,
                      onCopy = {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        val formatted =
                          "${entry.acronym} • ${entry.vu}VU • FIN ${entry.fin} • Loc ${entry.position}"
                        clipboard?.setPrimaryClip(ClipData.newPlainText(entry.fin, formatted))
                        coroutineScope.launch {
                          snackbarHostState.currentSnackbarData?.dismiss()
                          snackbarHostState.showSnackbar(copiedText)
                        }
                      },
                    )
                  }
                }
              } else {
                itemsIndexed(
                  items = filteredEntries,
                  key = { index, item ->
                    "${sortMode?.name ?: "DEFAULT"}_${index}_${item.vu}_${item.fin}_${item.position}"
                  },
                ) { index, entry ->
                  val copiedText =
                    stringResource(
                      R.string.cb_copied_item,
                      entry.fin,
                      "${entry.vu}VU",
                      entry.position,
                    )
                  CircuitBreakerTableRow(
                    entry = entry,
                    isEven = index % 2 == 0,
                    isLast = index == filteredEntries.lastIndex,
                    onCopy = {
                      val clipboard = context.getSystemService(ClipboardManager::class.java)
                      val formatted =
                        "${entry.acronym} • ${entry.vu}VU • FIN ${entry.fin} • Loc ${entry.position}"
                      clipboard?.setPrimaryClip(ClipData.newPlainText(entry.fin, formatted))
                      coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(copiedText)
                      }
                    },
                  )
                }
              }

              item(key = "footer") {
                Text(
                  text = stringResource(R.string.cb_footer_reference),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
                )
              }
            }
          }
        }
      }
    }
  }

  if (showPanelMap) {
    PanelMapZoomDialog(
      onDismiss = { showPanelMap = false },
    )
  }
}

@Composable
private fun PanelMapPreviewCard(
  onOpenMap: () -> Unit,
) {
  ElevatedCard(
    onClick = onOpenMap,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    modifier = Modifier.fillMaxWidth().testTag("cb_panel_map_banner"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.circuit_breaker_panel_map),
          contentDescription = stringResource(R.string.cd_cb_panel_map),
          contentScale = ContentScale.Fit,
          modifier =
            Modifier.fillMaxWidth()
              .aspectRatio(793f / 484f)
              .padding(12.dp)
              .testTag("cb_panel_map_banner_image"),
        )

        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
          modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp).size(36.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.ZoomIn,
              contentDescription = stringResource(R.string.cb_open_panel_map),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = stringResource(R.string.cb_panel_map_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.cb_panel_map_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun CircuitBreakerTableHeader() {
  val headerColor = MaterialTheme.colorScheme.primary
  val headerContentColor = MaterialTheme.colorScheme.onPrimary
  val headerDividerColor = headerContentColor.copy(alpha = 0.25f)

  Surface(
    shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
    color = headerColor,
    shadowElevation = 2.dp,
    modifier = Modifier.fillMaxWidth().testTag("cb_table_header"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier.weight(COL_PANEL_WEIGHT).padding(horizontal = 4.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.cb_col_panel),
          style = MaterialTheme.typography.labelMedium,
          fontSize = 11.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.4.sp,
          color = headerContentColor,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(headerDividerColor))

      Box(
        modifier =
          Modifier.weight(COL_DESIGNATION_WEIGHT).padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.cb_col_designation),
          style = MaterialTheme.typography.labelMedium,
          fontSize = 11.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.4.sp,
          color = headerContentColor,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(headerDividerColor))

      Box(
        modifier = Modifier.weight(COL_FIN_WEIGHT).padding(horizontal = 4.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.cb_col_fin),
          style = MaterialTheme.typography.labelMedium,
          fontSize = 11.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.4.sp,
          color = headerContentColor,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(headerDividerColor))

      Box(
        modifier =
          Modifier.weight(COL_LOCATION_WEIGHT).padding(horizontal = 4.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = stringResource(R.string.cb_col_location),
          style = MaterialTheme.typography.labelMedium,
          fontSize = 11.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 0.4.sp,
          color = headerContentColor,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun CircuitBreakerAtaGroupRow(
  ataCode: String,
  ataTitle: String,
  count: Int,
) {
  val gridBorderColor = MaterialTheme.colorScheme.outlineVariant
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
        .testTag("cb_ata_group_$ataCode"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))
      Row(
        modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.cb_ata_group_header, ataCode, ataTitle),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.cb_section_count, count),
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
        )
      }
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))
    }
    HorizontalDivider(thickness = 1.dp, color = gridBorderColor)
  }
}

@Composable
private fun CircuitBreakerTableRow(
  entry: CircuitBreakerEntry,
  isEven: Boolean,
  isLast: Boolean,
  onCopy: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val rowBackground =
    if (isEven) {
      MaterialTheme.colorScheme.surface
    } else {
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
    }
  val gridBorderColor = MaterialTheme.colorScheme.outlineVariant
  val rowShape =
    if (isLast) {
      RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp)
    } else {
      RectangleShape
    }
  val copyCd = stringResource(R.string.cb_copy_cd, entry.fin)

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(rowShape)
        .background(rowBackground)
        .semantics { contentDescription = copyCd }
        .clickable(onClick = onCopy)
        .testTag("cb_card_${entry.vu}_${entry.fin}_${entry.position}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Left outer table border
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // PANEL
      Box(
        modifier =
          Modifier.weight(COL_PANEL_WEIGHT)
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "${entry.vu}VU",
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          softWrap = false,
          textAlign = TextAlign.Center,
        )
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // DESIGNATION
      Box(
        modifier =
          Modifier.weight(COL_DESIGNATION_WEIGHT)
            .defaultMinSize(minHeight = 48.dp)
            .fillMaxHeight()
            .padding(horizontal = 8.dp, vertical = 9.dp),
        contentAlignment = Alignment.CenterStart,
      ) {
        Text(
          text = entry.acronym,
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          fontSize = 12.5.sp,
          lineHeight = 16.sp,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // FIN
      Box(
        modifier =
          Modifier.weight(COL_FIN_WEIGHT)
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = entry.fin,
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          fontSize = 12.5.sp,
          color = MaterialTheme.colorScheme.primary,
          textDecoration = TextDecoration.Underline,
          maxLines = 1,
          softWrap = false,
          textAlign = TextAlign.Center,
        )
      }

      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))

      // LOCATION
      Box(
        modifier =
          Modifier.weight(COL_LOCATION_WEIGHT)
            .fillMaxHeight()
            .padding(horizontal = 4.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = entry.position,
          style = MaterialTheme.typography.bodySmall,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          softWrap = false,
          textAlign = TextAlign.Center,
        )
      }

      // Right outer table border
      Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(gridBorderColor))
    }

    HorizontalDivider(thickness = 1.dp, color = gridBorderColor)
  }
}

@Composable
private fun CircuitBreakerEmptyState(
  onReset: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("cb_empty_state"),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 24.dp, vertical = 36.dp),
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
        text = stringResource(R.string.cb_no_results_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.cb_no_results_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(16.dp))
      OutlinedButton(onClick = onReset) {
        Text(text = stringResource(R.string.cb_reset_filters))
      }
    }
  }
}

@Composable
private fun PanelMapZoomDialog(
  onDismiss: () -> Unit,
) {
  var scale by remember { mutableFloatStateOf(1f) }
  var offset by remember { mutableStateOf(Offset.Zero) }
  var containerSize by remember { mutableStateOf(IntSize.Zero) }

  fun clampOffset(candidate: Offset, targetScale: Float): Offset {
    if (targetScale <= 1f || containerSize == IntSize.Zero) return Offset.Zero
    val maxX = ((containerSize.width * (targetScale - 1f)) / 2f).coerceAtLeast(0f)
    val maxY = ((containerSize.height * (targetScale - 1f)) / 2f).coerceAtLeast(0f)
    return Offset(
      x = candidate.x.coerceIn(-maxX, maxX),
      y = candidate.y.coerceIn(-maxY, maxY),
    )
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxSize().padding(12.dp),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.cb_panel_map_title),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = stringResource(R.string.cb_panel_map_subtitle),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          IconButton(
            onClick = onDismiss,
            modifier =
              Modifier.minimumInteractiveComponentSize().testTag("cb_map_close_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cb_close_panel_map),
            )
          }
        }

        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .padding(horizontal = 12.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
              .onSizeChanged { containerSize = it }
              .pointerInput(Unit) {
                detectTapGestures(
                  onDoubleTap = {
                    val nextScale = if (scale > 1.25f) 1f else 2.5f
                    scale = nextScale
                    offset = clampOffset(offset, nextScale)
                  },
                )
              }
              .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                  val nextScale = (scale * zoom).coerceIn(1f, 5f)
                  val nextOffset =
                    if (nextScale > 1f) clampOffset(offset + pan, nextScale) else Offset.Zero
                  scale = nextScale
                  offset = nextOffset
                }
              },
          contentAlignment = Alignment.Center,
        ) {
          Image(
            painter = painterResource(id = R.drawable.circuit_breaker_panel_map),
            contentDescription = stringResource(R.string.cd_cb_panel_map),
            contentScale = ContentScale.Fit,
            modifier =
              Modifier.fillMaxWidth()
                .aspectRatio(793f / 484f)
                .graphicsLayer {
                  scaleX = scale
                  scaleY = scale
                  translationX = offset.x
                  translationY = offset.y
                }
                .testTag("cb_panel_map_image"),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilledTonalIconButton(
            onClick = {
              val nextScale = (scale - 0.5f).coerceIn(1f, 5f)
              scale = nextScale
              offset = clampOffset(offset, nextScale)
            },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Rounded.Remove,
              contentDescription = stringResource(R.string.cb_zoom_out),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "${(scale * 100).toInt()}%",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = FontFamily.Monospace,
          )
          Spacer(modifier = Modifier.width(10.dp))
          FilledTonalIconButton(
            onClick = {
              val nextScale = (scale + 0.5f).coerceIn(1f, 5f)
              scale = nextScale
              offset = clampOffset(offset, nextScale)
            },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = stringResource(R.string.cb_zoom_in),
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          FilledTonalIconButton(
            onClick = {
              scale = 1f
              offset = Offset.Zero
            },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.cd_zoom_reset),
            )
          }
        }
      }
    }
  }
}
