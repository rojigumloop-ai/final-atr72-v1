package com.example.fuelguide.fuel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class FuelUiState(
  val chartData: ChartData? = null,
  val mode: ReadingMode = ReadingMode.OUTER,
  val outerText: String = "",
  val innerText: String = "",
  val rollText: String = "",
  val densityText: String = "",
  val densityUnit: DensityUnit = DensityUnit.KG_PER_L,
  val errorMessage: String? = null,
  val result: FuelResult? = null,
  val reportBitmap: Bitmap? = null,
  val reportFilename: String? = null,
  val isGeneratingPng: Boolean = false,
  val exportStatus: String = "",
  val isChartExpanded: Boolean = false,
  val zoomLevel: Int = 1,
  val scrollRequestId: Int = 0,
)

class FuelViewModel(application: Application) : AndroidViewModel(application) {
  private val _uiState = MutableStateFlow(FuelUiState())
  val uiState: StateFlow<FuelUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      val data = withContext(Dispatchers.IO) { FuelCalculator.loadChartData(application.assets) }
      _uiState.update { it.copy(chartData = data) }
    }
  }

  fun selectMode(mode: ReadingMode) {
    _uiState.update {
      it.copy(
        mode = mode,
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
  }

  fun updateOuter(value: String) {
    _uiState.update {
      it.copy(
        outerText = value,
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
  }

  fun updateInner(value: String) {
    _uiState.update {
      it.copy(
        innerText = value,
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
  }

  fun updateRoll(value: String) {
    _uiState.update {
      it.copy(
        rollText = value,
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
  }

  fun toggleRollSign() {
    _uiState.update { state ->
      val trimmed = state.rollText.trim()
      val toggled =
        if (trimmed.startsWith("-")) trimmed.drop(1) else "-" + trimmed.removePrefix("+")
      state.copy(
        rollText = toggled,
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
  }

  fun updateDensity(value: String) {
    _uiState.update {
      it.copy(
        densityText = value,
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
  }

  fun selectUnit(unit: DensityUnit) {
    _uiState.update {
      it.copy(
        densityUnit = unit,
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
  }

  fun loadExample() {
    _uiState.update {
      it.copy(
        mode = ReadingMode.OUTER,
        outerText = "14",
        rollText = "0",
        innerText = "",
        densityText = "",
        densityUnit = DensityUnit.KG_PER_L,
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
    readChart()
  }

  fun readChart() {
    val state = _uiState.value
    val data = state.chartData ?: return
    try {
      val result =
        FuelCalculator.calculate(
          data = data,
          mode = state.mode,
          outerRaw = state.outerText,
          innerRaw = state.innerText,
          rollRaw = state.rollText,
          densityRaw = state.densityText,
          densityUnit = state.densityUnit,
        )
      _uiState.update {
        it.copy(
          result = result,
          errorMessage = null,
          reportBitmap = null,
          reportFilename = null,
          exportStatus = "",
          scrollRequestId = it.scrollRequestId + 1,
        )
      }
    } catch (e: FuelValidationException) {
      _uiState.update {
        it.copy(
          result = null,
          errorMessage = e.message,
          reportBitmap = null,
          reportFilename = null,
          exportStatus = "",
        )
      }
    }
  }

  fun openExpandedChart() {
    _uiState.update { it.copy(isChartExpanded = true, zoomLevel = 1) }
  }

  fun closeExpandedChart() {
    _uiState.update { it.copy(isChartExpanded = false) }
  }

  fun zoomIn() {
    _uiState.update { it.copy(zoomLevel = (it.zoomLevel + 1).coerceAtMost(3)) }
  }

  fun zoomOut() {
    _uiState.update { it.copy(zoomLevel = (it.zoomLevel - 1).coerceAtLeast(0)) }
  }

  fun createReportImage() {
    val state = _uiState.value
    val data = state.chartData ?: return
    val currentResult = state.result ?: return
    if (state.isGeneratingPng) return
    _uiState.update { it.copy(isGeneratingPng = true, exportStatus = "") }
    viewModelScope.launch {
      try {
        val bitmap =
          withContext(Dispatchers.Default) {
            FuelReportRenderer.renderReportBitmap(data, currentResult)
          }
        val latest = _uiState.value
        if (latest.result !== currentResult) {
          bitmap.recycle()
          _uiState.update { it.copy(isGeneratingPng = false) }
          return@launch
        }
        val name =
          "ATR72-${currentResult.mode.key}-${kotlin.math.round(currentResult.liters).toInt()}L.png"
        _uiState.update {
          it.copy(
            isGeneratingPng = false,
            reportBitmap = bitmap,
            reportFilename = name,
            exportStatus = "Preview ready. Tap Download PNG to save the image to your device.",
          )
        }
      } catch (_: Throwable) {
        _uiState.update {
          it.copy(
            isGeneratingPng = false,
            exportStatus = "Could not create the chart image. Try exporting again.",
          )
        }
      }
    }
  }

  fun setExportStatus(message: String) {
    _uiState.update { it.copy(exportStatus = message) }
  }
}
