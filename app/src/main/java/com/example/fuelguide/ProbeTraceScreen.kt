package com.example.fuelguide

import com.example.R

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fuelguide.probe.ProbeMatch
import com.example.fuelguide.probe.ProbeTraceCalculator
import com.example.fuelguide.probe.ProbeTraceViewModel
import com.example.fuelguide.probe.TankSide
import com.example.fuelguide.ui.EnlargedLossOfChartDialog
import com.example.fuelguide.ui.LossOfChartCanvas
import com.example.fuelguide.ui.ProbeFinsContent
import com.example.fuelguide.ui.ProbeGuideContent
import com.example.fuelguide.ui.theme.AviationAmber
import com.example.fuelguide.ui.theme.LocalAtrColors
import java.io.IOException
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class ProbeTab(val key: String, val label: String) {
  TRACE("trace", "Trace"),
  FINS("fins", "Probe FINs"),
  GUIDE("guide", "Guide"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProbeTraceScreen(
  viewModel: ProbeTraceViewModel,
  isDarkTheme: Boolean,
  onToggleDarkTheme: () -> Unit,
  onBack: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val colors = LocalAtrColors.current
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val coroutineScope = rememberCoroutineScope()
  val scrollState = rememberScrollState()
  var resultCardTopPx by remember { mutableStateOf(0) }
  var guideExpanded by remember { mutableStateOf(false) }
  var activeTab by rememberSaveable { mutableStateOf(ProbeTab.TRACE) }

  BackHandler(enabled = activeTab != ProbeTab.TRACE) {
    activeTab = ProbeTab.TRACE
  }

  val exportPickerUnavailable = stringResource(R.string.export_picker_unavailable)
  val exportRetry = stringResource(R.string.export_retry)
  val exportFailed = stringResource(R.string.export_failed)
  val exportSaved = stringResource(R.string.export_saved)

  val createDocumentLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
      if (uri == null) return@rememberLauncherForActivityResult
      val bitmap = uiState.reportBitmap
      if (bitmap == null) {
        Toast.makeText(context, exportRetry, Toast.LENGTH_LONG).show()
        return@rememberLauncherForActivityResult
      }
      coroutineScope.launch {
        val saved =
          withContext(Dispatchers.IO) {
            try {
              context.contentResolver.openOutputStream(uri, "wt")?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
              } ?: false
            } catch (_: IOException) {
              false
            } catch (_: SecurityException) {
              false
            }
          }
        val msg = if (saved) exportSaved else exportFailed
        viewModel.setExportStatus(msg)
        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
      }
    }

  LaunchedEffect(uiState.scrollRequestId) {
    if (uiState.scrollRequestId > 0 && resultCardTopPx > 0) {
      scrollState.animateScrollTo(resultCardTopPx)
    }
  }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .background(colors.screenBg)
        .imePadding()
        .verticalScroll(scrollState),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Masthead
    Column(modifier = Modifier.fillMaxWidth().background(colors.mastheadBg)) {
      Column(
        modifier =
          Modifier.widthIn(max = 700.dp)
            .fillMaxWidth()
            .align(Alignment.CenterHorizontally)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 22.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (onBack != null) {
              IconButton(
                onClick = onBack,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("probe_trace_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                  contentDescription = "Back to tool list",
                  tint = Color(0xFFD7E5DF),
                )
              }
            }
            Canvas(modifier = Modifier.size(width = 36.dp, height = 24.dp)) {
              val sx = size.width / 48f
              val sy = size.height / 28f
              val trace1 =
                Path().apply {
                  moveTo(2f * sx, 3f * sy)
                  lineTo(15f * sx, 9f * sy)
                  lineTo(27f * sx, 11f * sy)
                  lineTo(44f * sx, 22f * sy)
                }
              val trace2 =
                Path().apply {
                  moveTo(2f * sx, 13f * sy)
                  lineTo(15f * sx, 19f * sy)
                  lineTo(27f * sx, 21f * sy)
                  lineTo(41f * sx, 26f * sy)
                }
              val drop =
                Path().apply {
                  moveTo(2f * sx, 11f * sy)
                  lineTo(27f * sx, 11f * sy)
                  lineTo(27f * sx, 25f * sy)
                }
              drawPath(
                trace1,
                Color(0xFFAFD6C9),
                style = Stroke(width = 2.5f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round),
              )
              drawPath(
                trace2,
                Color(0xFFAFD6C9),
                style = Stroke(width = 2.5f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round),
              )
              drawPath(
                drop,
                Color(0xFFF1A269),
                style = Stroke(width = 2.5f * sx, cap = StrokeCap.Round, join = StrokeJoin.Round),
              )
              drawCircle(color = Color(0xFFF1A269), radius = 3.4f * sx, center = Offset(27f * sx, 11f * sy))
            }
            Text(
              text =
                buildAnnotatedString {
                  withStyle(SpanStyle(color = Color(0xFFC5E0D6), fontWeight = FontWeight.Bold)) {
                    append("ATR 72")
                  }
                  withStyle(SpanStyle(color = Color(0xFF799997))) { append(" / ") }
                  withStyle(SpanStyle(color = Color(0xFFC5E0D6), fontWeight = FontWeight.Bold)) {
                    append("FUEL INDICATION")
                  }
                },
              fontSize = 11.sp,
              letterSpacing = 1.6.sp,
            )
          }

          IconButton(
            onClick = onToggleDarkTheme,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("dark_mode_toggle"),
          ) {
            Icon(
              imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
              contentDescription = if (isDarkTheme) "Switch to light theme" else "Switch to dark hangar theme",
              tint = Color(0xFFD7E5DF),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Fuel Probe Trace",
          color = Color.White,
          fontSize = 34.sp,
          lineHeight = 36.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = (-1.2).sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Trace a fluctuating fuel indication to a probe and harness.",
          color = Color(0xFFD7E5DF),
          fontSize = 15.sp,
        )
      }
      Spacer(modifier = Modifier.fillMaxWidth().height(4.dp).background(AviationAmber))
    }

    // Main Content Column
    Column(
      modifier =
        Modifier.widthIn(max = 700.dp)
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 14.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Navigation Menu: Trace / Probe FINs / Guide
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.segmentTrackBg)
            .border(1.dp, colors.segmentTrackBorder, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        ProbeTab.entries.forEach { tab ->
          val selected = activeTab == tab
          Box(
            modifier =
              Modifier.weight(1f)
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .background(if (selected) colors.segmentSelectedBg else Color.Transparent)
                .clickable {
                  if (activeTab != tab) {
                    focusManager.clearFocus()
                    activeTab = tab
                    coroutineScope.launch { scrollState.scrollTo(0) }
                  }
                }
                .padding(vertical = 10.dp, horizontal = 6.dp)
                .testTag("probe_tab_${tab.key}"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = tab.label,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = if (selected) Color.White else colors.segmentUnselectedInk,
              textAlign = TextAlign.Center,
              maxLines = 1,
            )
          }
        }
      }

      when (activeTab) {
        ProbeTab.TRACE -> {
          // Tank Readings Card
          Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.cardBorder),
      ) {
        Column(modifier = Modifier.padding(19.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Tank readings",
              fontSize = 21.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = (-0.5).sp,
              color = colors.inkPrimary,
            )
            TextButton(
              onClick = {
                focusManager.clearFocus()
                viewModel.loadExample()
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("probe_load_example_button"),
            ) {
              Text(
                text = "Load PDF example",
                color = colors.tealAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Tank",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = colors.inkPrimary,
          )
          Spacer(modifier = Modifier.height(6.dp))

          // LH / RH Tank Switch
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.segmentTrackBg)
                .border(1.dp, colors.segmentTrackBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            TankSide.entries.forEach { side ->
              val selected = uiState.tank == side
              Box(
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (selected) colors.segmentSelectedBg else Color.Transparent)
                    .clickable { viewModel.selectTank(side) }
                    .padding(vertical = 10.dp, horizontal = 6.dp)
                    .testTag("tank_${side.code}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text =
                    buildAnnotatedString {
                      withStyle(SpanStyle(fontSize = 15.sp, fontWeight = FontWeight.Bold)) {
                        append(side.label)
                      }
                      withStyle(SpanStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold)) {
                        append(" ${side.code}")
                      }
                    },
                  color = if (selected) Color.White else colors.segmentUnselectedInk,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Real + Minimum Inputs
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            ProbeQuantityField(
              label = "Real quantity",
              value = uiState.realText,
              onValueChange = viewModel::updateReal,
              placeholder = "e.g. 1800",
              helper = "Accurately known tank quantity",
              testTag = "probe_real_input",
              imeAction = ImeAction.Next,
              modifier = Modifier.weight(1f),
            )
            ProbeQuantityField(
              label = "Fluctuation minimum",
              value = uiState.minimumText,
              onValueChange = viewModel::updateMinimum,
              placeholder = "e.g. 1350",
              helper = "Lowest indicated quantity",
              testTag = "probe_minimum_input",
              imeAction = ImeAction.Done,
              onDone = {
                focusManager.clearFocus()
                viewModel.traceOnChart(scroll = true)
              },
              modifier = Modifier.weight(1f),
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text =
              "Manual magnetic indicators are too imprecise for this chart. Enter the minimum indication itself, not the size of the drop.",
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = colors.inkSecondary,
          )

          uiState.errorMessage?.let { err ->
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .height(IntrinsicSize.Min)
                  .clip(RoundedCornerShape(6.dp))
                  .background(colors.errorBg)
                  .testTag("probe_error_banner"),
            ) {
              Spacer(modifier = Modifier.width(3.dp).fillMaxHeight().background(colors.errorStripe))
              Text(
                text = err,
                color = colors.errorText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))
          Button(
            onClick = {
              focusManager.clearFocus()
              viewModel.traceOnChart(scroll = true)
            },
            shape = RoundedCornerShape(8.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = colors.tealAccent,
                contentColor = if (colors.isDark) Color(0xFF052421) else Color.White,
              ),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("probe_trace_button"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(text = "Trace on chart", fontSize = 15.sp, fontWeight = FontWeight.Bold)
              Text(text = "→", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      // Result Card (shown only after a trace result exists)
      uiState.result?.let { res ->
        Card(
          modifier =
            Modifier.fillMaxWidth().onGloballyPositioned { coords ->
              resultCardTopPx = coords.positionInParent().y.toInt()
            },
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = colors.cardBg),
          border = BorderStroke(1.dp, colors.cardBorder),
        ) {
          Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Spacer(modifier = Modifier.width(4.dp).fillMaxHeight().background(colors.tealAccent))
            Column(modifier = Modifier.padding(19.dp).weight(1f)) {
              Text(
                text =
                  "${res.tank.code} tank  ·  ${ProbeTraceCalculator.formatNumber(res.real)} kg real  /  ${ProbeTraceCalculator.formatNumber(res.minimum)} kg minimum",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colors.tealAccent,
                modifier = Modifier.testTag("probe_readings_kicker"),
              )
              Spacer(modifier = Modifier.height(7.dp))
              Text(
                text = ProbeTraceCalculator.outcome(res),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                color = colors.inkPrimary,
                modifier = Modifier.testTag("probe_result_title"),
              )

              if (res.matches.isNotEmpty()) {
                res.matches.forEach { match ->
                  Spacer(modifier = Modifier.height(14.dp))
                  HorizontalDivider(color = colors.cardBorder)
                  Spacer(modifier = Modifier.height(10.dp))
                  ProbeMatchSection(match = match, minimum = res.minimum, isNearestFallback = false)
                }
              } else {
                res.nearestMatch?.let { nearest ->
                  Spacer(modifier = Modifier.height(14.dp))
                  HorizontalDivider(color = colors.cardBorder)
                  Spacer(modifier = Modifier.height(10.dp))
                  ProbeMatchSection(match = nearest, minimum = res.minimum, isNearestFallback = true)
                }
              }

              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = ProbeTraceCalculator.reason(res),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.inkSecondary,
                modifier = Modifier.testTag("probe_explanation"),
              )
            }
          }
        }
      }

      // Loss-of Chart Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.cardBorder),
      ) {
        Column(modifier = Modifier.padding(19.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Loss-of chart",
              fontSize = 21.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = (-0.5).sp,
              color = colors.inkPrimary,
            )
            TextButton(
              onClick = viewModel::openExpandedChart,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("probe_enlarge_chart_button"),
            ) {
              Text(
                text = "Enlarge chart",
                color = colors.tealAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))
          LossOfChartCanvas(
            result = uiState.result,
            tank = uiState.tank,
            modifier = Modifier.fillMaxWidth().aspectRatio(672f / 445f),
          )

          Spacer(modifier = Modifier.height(10.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            ProbeLegendLine(label = "Nominal curve", color = colors.tealAccent, dashed = false)
            ProbeLegendLine(label = "Minimum indication", color = colors.orangeAccent, dashed = true)
            ProbeLegendDot(label = "Printed point", color = colors.chartNominalDot)
          }

          if (uiState.result != null) {
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedButton(
              onClick = viewModel::createReportImage,
              enabled = !uiState.isGeneratingPng,
              shape = RoundedCornerShape(8.dp),
              colors =
                ButtonDefaults.outlinedButtonColors(
                  containerColor = colors.secondaryBtnBg,
                  contentColor = colors.secondaryBtnInk,
                ),
              border = BorderStroke(1.dp, colors.secondaryBtnBorder),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("probe_save_png_button"),
            ) {
              Text(
                text = "Save result and chart (PNG)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          if (uiState.exportStatus.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = uiState.exportStatus,
              fontSize = 13.sp,
              color = colors.tealAccent,
            )
          }

          uiState.reportBitmap?.let { bitmap ->
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
              onClick = {
                val fileName = uiState.reportFilename ?: "ATR72-probe-trace.png"
                try {
                  createDocumentLauncher.launch(fileName)
                } catch (_: ActivityNotFoundException) {
                  Toast.makeText(context, exportPickerUnavailable, Toast.LENGTH_LONG).show()
                }
              },
              contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("probe_download_png_button"),
            ) {
              Text(
                text = "Download PNG",
                color = colors.tealAccent,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
              )
            }
            Image(
              bitmap = bitmap.asImageBitmap(),
              contentDescription = "Fuel probe trace result and loss-of chart",
              contentScale = ContentScale.FillWidth,
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .border(1.dp, colors.cardBorder, RoundedCornerShape(8.dp)),
            )
          }
        }
      }

      // Expandable How To Read The Chart Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.cardBorder),
      ) {
        Column(modifier = Modifier.padding(horizontal = 19.dp, vertical = 12.dp)) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable { guideExpanded = !guideExpanded }
                .padding(vertical = 6.dp)
                .testTag("probe_guide_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "How to read the chart",
              fontSize = 15.sp,
              fontWeight = FontWeight.SemiBold,
              color = colors.inkPrimary,
            )
            Icon(
              imageVector = if (guideExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
              contentDescription = null,
              tint = colors.inkPrimary,
            )
          }
          AnimatedVisibility(visible = guideExpanded) {
            Column(
              modifier = Modifier.padding(top = 6.dp, bottom = 6.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text =
                  "Follow the real quantity curve from the left. At the minimum indicated quantity, read the marked loss-of columns. Each column represents one probe, its harness and connector. The first column also includes a fuse.",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.inkSecondary,
              )
              Text(
                text =
                  "On a printed nominal curve, all black points within ±50 kg of the minimum are candidates. Printed nominal values run from 150 to 2,550 kg in steps of 150 kg. Between curves, a dashed estimate is shown only across the shared plotted range.",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.inkSecondary,
              )
              Text(
                text =
                  "Source: ATR-A-28-42-XX-07003-421A-A, Issue 006. Sheet 1: ICN-ATR-A-284200-A-FB429-043DW-A-004-01. Sheet 2: ICN-ATR-A-284200-A-FB429-06CZA-A-003-01. Marker heights are digitized to the nearest kg.",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = colors.inkSecondary,
              )
            }
          }
        }
      }
        }
        ProbeTab.FINS -> {
          ProbeFinsContent(
            tank = uiState.tank,
            result = uiState.result,
            onSelectTank = viewModel::selectTank,
          )
        }
        ProbeTab.GUIDE -> {
          ProbeGuideContent()
        }
      }

      Text(
        text = "Chart-reading aid. Confirm a suspected fault against the applicable ATR maintenance data.",
        fontSize = 12.sp,
        lineHeight = 18.sp,
        color = colors.inkSecondary,
        modifier = Modifier.padding(horizontal = 5.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))
    }
  }

  if (uiState.isChartExpanded) {
    EnlargedLossOfChartDialog(
      result = uiState.result,
      tank = uiState.tank,
      zoomLevel = uiState.zoomLevel,
      onZoomIn = viewModel::zoomIn,
      onZoomOut = viewModel::zoomOut,
      onDismiss = viewModel::closeExpandedChart,
    )
  }
}

@Composable
private fun ProbeMatchSection(
  match: ProbeMatch,
  minimum: Double,
  isNearestFallback: Boolean = false,
) {
  val colors = LocalAtrColors.current
  val diff = abs(minimum - match.mass)
  Column {
    if (isNearestFallback) {
      Text(
        text = "Closest to drawn line: ${match.probeName}",
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = colors.orangeAccent,
        modifier = Modifier.testTag("probe_nearest_title"),
      )
      Spacer(modifier = Modifier.height(4.dp))
    }
    Text(
      text =
        if (isNearestFallback) {
          "Curve point ≈ ${ProbeTraceCalculator.formatNumber(match.mass)} kg · Difference ${ProbeTraceCalculator.formatNumber(diff)} kg"
        } else {
          "Printed point ≈ ${ProbeTraceCalculator.formatNumber(match.mass)} kg · Difference ${ProbeTraceCalculator.formatNumber(diff)} kg"
        },
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold,
      color = colors.inkSecondary,
    )
    Spacer(modifier = Modifier.height(8.dp))
    val fields = buildList {
      add(match.probeName to match.fin)
      add("Harness" to match.harness)
      add("Connector" to match.connector)
      match.fuse?.let { add("Fuse" to it) }
    }
    val rows = fields.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      rows.forEach { rowFields ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          rowFields.forEach { (label, value) ->
            Column(modifier = Modifier.weight(1f)) {
              Text(text = label, fontSize = 12.sp, color = colors.inkSecondary)
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = value,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = if (isNearestFallback) colors.orangeAccent else colors.mintResultInk,
              )
            }
          }
          repeat(3 - rowFields.size) { Spacer(modifier = Modifier.weight(1f)) }
        }
      }
    }
  }
}

@Composable
private fun ProbeQuantityField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  helper: String,
  testTag: String,
  modifier: Modifier = Modifier,
  imeAction: ImeAction = ImeAction.Next,
  onDone: () -> Unit = {},
) {
  val colors = LocalAtrColors.current
  Column(modifier = modifier) {
    Text(
      text = label,
      fontSize = 14.sp,
      fontWeight = FontWeight.Bold,
      color = colors.inkPrimary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .height(49.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(colors.fieldBg)
          .border(1.dp, colors.fieldBorder, RoundedCornerShape(8.dp))
          .padding(horizontal = 11.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
        if (value.isEmpty()) {
          Text(
            text = placeholder,
            fontSize = 18.sp,
            color = colors.fieldPlaceholder,
            maxLines = 1,
          )
        }
        BasicTextField(
          value = value,
          onValueChange = onValueChange,
          singleLine = true,
          textStyle = TextStyle(fontSize = 19.sp, color = colors.fieldText),
          cursorBrush = SolidColor(colors.tealAccent),
          keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
          keyboardActions = KeyboardActions(onDone = { onDone() }),
          modifier = Modifier.fillMaxWidth().testTag(testTag),
        )
      }
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = "kg",
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = colors.inkSecondary,
      )
    }
    Spacer(modifier = Modifier.height(5.dp))
    Text(
      text = helper,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      color = colors.inkSecondary,
    )
  }
}

@Composable
private fun ProbeLegendLine(label: String, color: Color, dashed: Boolean) {
  val colors = LocalAtrColors.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Canvas(modifier = Modifier.size(width = 15.dp, height = 4.dp)) {
      drawLine(
        color = color,
        start = Offset(0f, size.height / 2f),
        end = Offset(size.width, size.height / 2f),
        strokeWidth = if (dashed) 2.dp.toPx() else 3.dp.toPx(),
        pathEffect =
          if (dashed) PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()), 0f)
          else null,
      )
    }
    Text(text = label, fontSize = 11.sp, color = colors.inkSecondary)
  }
}

@Composable
private fun ProbeLegendDot(label: String, color: Color) {
  val colors = LocalAtrColors.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Canvas(modifier = Modifier.size(6.dp)) {
      drawCircle(color = color, radius = size.minDimension / 2f)
    }
    Text(text = label, fontSize = 11.sp, color = colors.inkSecondary)
  }
}
