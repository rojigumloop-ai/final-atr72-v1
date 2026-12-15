package com.example.fuelguide

import com.example.R

import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fuelguide.fuel.DensityUnit
import com.example.fuelguide.fuel.FuelCalculator
import com.example.fuelguide.fuel.FuelViewModel
import com.example.fuelguide.fuel.ReadingMode
import com.example.fuelguide.ui.EnlargedChartDialog
import com.example.fuelguide.ui.NomogramChartCanvas
import com.example.fuelguide.ui.WingReferenceCard
import com.example.fuelguide.ui.theme.AviationAmber
import com.example.fuelguide.ui.theme.LocalAtrColors
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun FuelNomogramScreen(
  viewModel: FuelViewModel,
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
  var chartPanelTopPx by remember { mutableStateOf(0) }
  var sourceExpanded by remember { mutableStateOf(false) }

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
    if (uiState.scrollRequestId > 0 && chartPanelTopPx > 0) {
      scrollState.animateScrollTo(chartPanelTopPx)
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
                modifier = Modifier.minimumInteractiveComponentSize().testTag("manual_check_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                  contentDescription = "Back to tool list",
                  tint = Color(0xFFD7E5DF),
                )
              }
            }
            Canvas(modifier = Modifier.size(width = 38.dp, height = 24.dp)) {
              val sx = size.width / 38f
              val sy = size.height / 24f
              val curve1 =
                Path().apply {
                  moveTo(2f * sx, 17f * sy)
                  quadraticTo(14f * sx, 5f * sy, 36f * sx, 3f * sy)
                }
              val curve2 =
                Path().apply {
                  moveTo(2f * sx, 22f * sy)
                  quadraticTo(17f * sx, 10f * sy, 36f * sx, 9f * sy)
                }
              val accent =
                Path().apply {
                  moveTo(17f * sx, 22f * sy)
                  lineTo(17f * sx, 11f * sy)
                  lineTo(4f * sx, 11f * sy)
                }
              drawPath(
                curve1,
                Color(0xFFD6E7E0),
                style = Stroke(width = 2f * sx, cap = StrokeCap.Round),
              )
              drawPath(
                curve2,
                Color(0xFFD6E7E0),
                style = Stroke(width = 2f * sx, cap = StrokeCap.Round),
              )
              drawPath(
                accent,
                Color(0xFFFFA964),
                style = Stroke(width = 2f * sx, cap = StrokeCap.Round),
              )
            }
            Text(
              text = "ATR 72",
              color = Color(0xFFC5DFD6),
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.8.sp,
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
          text = "Fuel Quantity Manual Check",
          color = Color.White,
          fontSize = 34.sp,
          lineHeight = 36.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = (-1.2).sp,
        )
        Spacer(modifier = Modifier.height(9.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
          Text(
            text = "use MMI (master magnetic indicator)",
            color = Color(0xFFD3E1DD),
            fontSize = 14.sp,
          )
          Box(modifier = Modifier.size(3.dp).clip(CircleShape).background(Color(0xFFA3BFB4)))
          Text(
            text = "Per tank",
            color = Color(0xFFD3E1DD),
            fontSize = 14.sp,
          )
        }
      }
      Spacer(modifier = Modifier.fillMaxWidth().height(4.dp).background(AviationAmber))
    }

    // Main Content Column
    Column(
      modifier =
        Modifier.widthIn(max = 700.dp)
          .fillMaxWidth()
          .navigationBarsPadding()
          .padding(horizontal = 14.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      WingReferenceCard()

      // Measurements Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.cardBorder),
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Measurements",
              fontSize = 21.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = (-0.6).sp,
              color = colors.inkPrimary,
            )
            TextButton(
              onClick = {
                focusManager.clearFocus()
                viewModel.loadExample()
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("load_example_button"),
            ) {
              Text(
                text = "Load PDF example",
                color = colors.tealAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          Text(
            text = "Reading method",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.inkPrimary,
          )
          Spacer(modifier = Modifier.height(7.dp))

          // 3-Segment Reading Method Bar
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.segmentTrackBg)
                .border(1.dp, colors.segmentTrackBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            ReadingMode.entries.forEach { mode ->
              val selected = uiState.mode == mode
              Box(
                modifier =
                  Modifier.weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (selected) colors.segmentSelectedBg else Color.Transparent)
                    .clickable { viewModel.selectMode(mode) }
                    .padding(vertical = 12.dp, horizontal = 4.dp)
                    .testTag("mode_${mode.key}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = mode.label,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (selected) Color.White else colors.segmentUnselectedInk,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          // MMI + Roll Fields
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            if (uiState.mode != ReadingMode.INNER) {
              NumericMeasurementField(
                label = "Outer MMI",
                value = uiState.outerText,
                onValueChange = viewModel::updateOuter,
                placeholder = "1–19",
                unit = "cm",
                helper = "1 to 19 cm",
                testTag = "outer_input",
                modifier = Modifier.weight(1f),
              )
            }
            if (uiState.mode != ReadingMode.OUTER) {
              NumericMeasurementField(
                label = "Inner MMI",
                value = uiState.innerText,
                onValueChange = viewModel::updateInner,
                placeholder = "1–29",
                unit = "cm",
                helper = "1 to 29 cm",
                testTag = "inner_input",
                modifier = Modifier.weight(1f),
              )
            }
            if (uiState.mode != ReadingMode.PAIR) {
              NumericMeasurementField(
                label = "A/C roll attitude",
                value = uiState.rollText,
                onValueChange = viewModel::updateRoll,
                placeholder = "−2 … +2",
                unit = "°",
                helper = "−2° to +2°",
                testTag = "roll_input",
                modifier = Modifier.weight(1f),
                trailingAccessory = {
                  Box(
                    modifier =
                      Modifier.size(width = 34.dp, height = 40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { viewModel.toggleRollSign() }
                        .testTag("roll_sign_button"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = "±",
                      fontSize = 19.sp,
                      color = colors.tealAccent,
                      fontWeight = FontWeight.Medium,
                    )
                  }
                },
              )
            }
          }

          Spacer(modifier = Modifier.height(17.dp))

          // Fuel Density Input + Unit Selector
          var unitMenuOpen by remember { mutableStateOf(false) }
          NumericMeasurementField(
            label = "Fuel density",
            value = uiState.densityText,
            onValueChange = viewModel::updateDensity,
            placeholder = "Measured density",
            unit = "",
            helper = "Enter the density at the measurement temperature for a result in kg.",
            testTag = "density_input",
            imeAction = ImeAction.Done,
            onDone = {
              focusManager.clearFocus()
              viewModel.readChart()
            },
            modifier = Modifier.fillMaxWidth(),
            trailingAccessory = {
              Box {
                Row(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .clickable { unitMenuOpen = true }
                      .padding(horizontal = 8.dp, vertical = 6.dp)
                      .testTag("density_unit_button"),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Box(
                    modifier = Modifier.width(1.dp).height(24.dp).background(colors.cardBorder)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = uiState.densityUnit.label,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.inkPrimary,
                  )
                  Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = "Select density unit",
                    tint = colors.inkPrimary,
                    modifier = Modifier.size(18.dp),
                  )
                }
                DropdownMenu(
                  expanded = unitMenuOpen,
                  onDismissRequest = { unitMenuOpen = false },
                ) {
                  DensityUnit.entries.forEach { unit ->
                    DropdownMenuItem(
                      text = { Text(unit.label) },
                      onClick = {
                        unitMenuOpen = false
                        viewModel.selectUnit(unit)
                      },
                    )
                  }
                }
              }
            },
          )

          uiState.errorMessage?.let { err ->
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .height(IntrinsicSize.Min)
                  .clip(RoundedCornerShape(6.dp))
                  .background(colors.errorBg)
                  .testTag("error_banner"),
            ) {
              Spacer(modifier = Modifier.width(3.dp).fillMaxHeight().background(colors.errorStripe))
              Text(
                text = err,
                color = colors.errorText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              )
            }
          }

          Spacer(modifier = Modifier.height(17.dp))
          Button(
            onClick = {
              focusManager.clearFocus()
              viewModel.readChart()
            },
            shape = RoundedCornerShape(8.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = colors.tealAccent,
                contentColor = if (colors.isDark) Color(0xFF052421) else Color.White,
              ),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("read_chart_button"),
          ) {
            Text(text = "Read chart", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.width(10.dp))
            Text(text = "→", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
          }
        }
      }

      // Result + Chart Card
      Card(
        modifier =
          Modifier.fillMaxWidth().onGloballyPositioned { coords ->
            chartPanelTopPx = coords.positionInParent().y.toInt()
          },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.cardBg),
        border = BorderStroke(1.dp, colors.cardBorder),
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          uiState.result?.let { res ->
            Text(
              text = "Result per tank",
              fontSize = 21.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = (-0.6).sp,
              color = colors.inkPrimary,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .height(IntrinsicSize.Min)
                  .clip(RoundedCornerShape(10.dp))
                  .background(colors.mintSurface)
                  .padding(horizontal = 12.dp, vertical = 15.dp),
            ) {
              Column(modifier = Modifier.weight(1.08f)) {
                Text(text = "Fuel mass", fontSize = 12.sp, color = colors.inkSecondary)
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                  text = res.kg?.let { "≈ ${FuelCalculator.formatNumber(it)} kg" } ?: "— kg",
                  fontSize = 26.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.mintResultInk,
                  letterSpacing = (-0.8).sp,
                  modifier = Modifier.testTag("mass_result_text"),
                )
              }
              Box(
                modifier = Modifier.width(1.dp).fillMaxHeight().background(colors.mintDivider)
              )
              Column(modifier = Modifier.weight(1f).padding(start = 15.dp)) {
                Text(text = "Volume", fontSize = 12.sp, color = colors.inkSecondary)
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                  text = "≈ ${FuelCalculator.formatNumber(res.liters)} L",
                  fontSize = 26.sp,
                  fontWeight = FontWeight.Bold,
                  color = colors.mintResultInk,
                  letterSpacing = (-0.8).sp,
                  modifier = Modifier.testTag("volume_result_text"),
                )
              }
            }
            Spacer(modifier = Modifier.height(9.dp))
            Text(
              text = FuelCalculator.formatInputLine(res),
              fontSize = 13.sp,
              color = colors.inkPrimary,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text =
                res.density?.let {
                  "Density ${FuelCalculator.formatNumber(it, 6)} kg/L · Mass = volume × density."
                } ?: "Enter fuel density to calculate mass in kg.",
              fontSize = 13.sp,
              color = colors.inkSecondary,
            )
            Spacer(modifier = Modifier.height(17.dp))
            HorizontalDivider(color = colors.dividerColor)
            Spacer(modifier = Modifier.height(10.dp))
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "MMI chart",
              fontSize = 21.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = (-0.6).sp,
              color = colors.inkPrimary,
            )
            TextButton(
              onClick = viewModel::openExpandedChart,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("expand_chart_button"),
            ) {
              Text(
                text = "Enlarge ⤢",
                color = colors.tealAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }

          Row(
            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            LegendSwatch(label = "Inner MMI", color = colors.orangeAccent, dashed = false)
            LegendSwatch(label = "Outer MMI", color = colors.tealAccent, dashed = false)
            if (uiState.result != null) {
              LegendSwatch(label = "Reading line", color = colors.guideBlue, dashed = true)
            }
          }

          uiState.chartData?.let { data ->
            NomogramChartCanvas(
              chartData = data,
              result = uiState.result,
              modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            )
          }

          if (uiState.result != null) {
            Spacer(modifier = Modifier.height(12.dp))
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
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("create_png_button"),
            ) {
              Text(
                text = "Create result image (PNG)",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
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
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(
              onClick = {
                val fileName = uiState.reportFilename ?: "ATR72-fuel.png"
                try {
                  createDocumentLauncher.launch(fileName)
                } catch (_: ActivityNotFoundException) {
                  Toast.makeText(context, exportPickerUnavailable, Toast.LENGTH_LONG).show()
                }
              },
              contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("download_png_button"),
            ) {
              Text(
                text = "Download PNG",
                color = colors.tealAccent,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
              )
            }
            Image(
              bitmap = bitmap.asImageBitmap(),
              contentDescription = "Fuel quantity result and MMI chart with reading lines",
              contentScale = ContentScale.FillWidth,
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .border(1.dp, colors.cardBorder, RoundedCornerShape(8.dp)),
            )
          }
        }
      }

      // Expandable Source & Instructions
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp)) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(8.dp))
              .clickable { sourceExpanded = !sourceExpanded }
              .padding(vertical = 9.dp)
              .testTag("source_instructions_toggle"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Chart source and instructions",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.inkPrimary,
          )
          Icon(
            imageVector =
              if (sourceExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = colors.inkPrimary,
          )
        }
        AnimatedVisibility(visible = sourceExpanded) {
          Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text(
              text = "ref MP ATR-A-12-11-28-A-FB429-00TTQ-A-003-01",
              fontSize = 14.sp,
              lineHeight = 21.sp,
              color = colors.inkSecondary,
            )
            Text(
              text =
                "For one MMI and a known roll angle, trace up from the roll axis to the selected MMI curve, then left to read the volume in liters. For two MMIs, the intersection of their curves gives the volume and the roll angle.",
              fontSize = 14.sp,
              lineHeight = 21.sp,
              color = colors.inkSecondary,
            )
            Text(
              text =
                "The curves and scales were digitized from the PDF. Readings between whole centimeters use linear interpolation between adjacent curves. The labeled volume scale covers 0–3,000 L. The gray area lies above this scale.",
              fontSize = 14.sp,
              lineHeight = 21.sp,
              color = colors.inkSecondary,
            )
            Text(
              text =
                "The PDF example uses outer MMI and roll when the inner MMI reads 0 or 30 cm. Use the roll sign convention in the applicable procedure.",
              fontSize = 14.sp,
              lineHeight = 21.sp,
              color = colors.inkSecondary,
            )
            Text(
              text =
                "Mass (kg) = volume (L) × density (kg/L). The final readings are rounded to the nearest liter and kilogram.",
              fontSize = 14.sp,
              lineHeight = 21.sp,
              color = colors.inkSecondary,
            )
          }
        }
      }

      Text(
        text =
          "Training aid. For work on the aircraft, verify the result against the applicable ATR maintenance data.",
        fontSize = 12.sp,
        lineHeight = 18.sp,
        color = colors.inkSecondary,
        modifier = Modifier.padding(horizontal = 5.dp),
      )
      Spacer(modifier = Modifier.height(10.dp))
    }
  }

  val chartData = uiState.chartData
  if (uiState.isChartExpanded && chartData != null) {
    EnlargedChartDialog(
      chartData = chartData,
      result = uiState.result,
      zoomLevel = uiState.zoomLevel,
      onZoomIn = viewModel::zoomIn,
      onZoomOut = viewModel::zoomOut,
      onDismiss = viewModel::closeExpandedChart,
    )
  }
}

@Composable
private fun NumericMeasurementField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  unit: String,
  helper: String,
  testTag: String,
  modifier: Modifier = Modifier,
  imeAction: ImeAction = ImeAction.Next,
  onDone: () -> Unit = {},
  trailingAccessory: (@Composable () -> Unit)? = null,
) {
  val colors = LocalAtrColors.current
  Column(modifier = modifier) {
    Text(
      text = label,
      fontSize = 14.sp,
      fontWeight = FontWeight.SemiBold,
      color = colors.inkPrimary,
    )
    Spacer(modifier = Modifier.height(7.dp))
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .height(48.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(colors.fieldBg)
          .border(1.dp, colors.fieldBorder, RoundedCornerShape(8.dp))
          .padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
        if (value.isEmpty()) {
          Text(
            text = placeholder,
            fontSize = 17.sp,
            color = colors.fieldPlaceholder,
            maxLines = 1,
          )
        }
        BasicTextField(
          value = value,
          onValueChange = onValueChange,
          singleLine = true,
          textStyle = TextStyle(fontSize = 17.sp, color = colors.fieldText),
          cursorBrush = SolidColor(colors.tealAccent),
          keyboardOptions =
            KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = imeAction),
          keyboardActions = KeyboardActions(onDone = { onDone() }),
          modifier = Modifier.fillMaxWidth().testTag(testTag),
        )
      }
      if (trailingAccessory != null) {
        trailingAccessory()
      }
      if (unit.isNotEmpty()) {
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = unit, fontSize = 14.sp, color = colors.inkSecondary)
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = helper,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      color = colors.inkSecondary,
    )
  }
}

@Composable
private fun LegendSwatch(label: String, color: Color, dashed: Boolean) {
  val colors = LocalAtrColors.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Canvas(modifier = Modifier.size(width = 16.dp, height = 4.dp)) {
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
    Text(text = label, fontSize = 12.sp, color = colors.inkSecondary)
  }
}
