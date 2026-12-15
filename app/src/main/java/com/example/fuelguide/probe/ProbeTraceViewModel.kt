package com.example.fuelguide.probe

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ProbeTraceUiState(
  val tank: TankSide = TankSide.LH,
  val realText: String = "",
  val minimumText: String = "",
  val errorMessage: String? = null,
  val result: ProbeTraceResult? = null,
  val reportBitmap: Bitmap? = null,
  val reportFilename: String? = null,
  val isGeneratingPng: Boolean = false,
  val exportStatus: String = "",
  val isChartExpanded: Boolean = false,
  val zoomLevel: Int = 1,
  val scrollRequestId: Int = 0,
)

class ProbeTraceViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(ProbeTraceUiState())
  val uiState: StateFlow<ProbeTraceUiState> = _uiState.asStateFlow()

  fun selectTank(tank: TankSide) {
    val hadResult = _uiState.value.result != null
    _uiState.update {
      it.copy(
        tank = tank,
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
    if (hadResult) {
      traceOnChart(scroll = false)
    }
  }

  fun updateReal(value: String) {
    _uiState.update {
      it.copy(
        realText = value,
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
  }

  fun updateMinimum(value: String) {
    _uiState.update {
      it.copy(
        minimumText = value,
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
        tank = TankSide.LH,
        realText = "1800",
        minimumText = "1350",
        errorMessage = null,
        result = null,
        reportBitmap = null,
        reportFilename = null,
        exportStatus = "",
      )
    }
    traceOnChart(scroll = true)
  }

  fun traceOnChart(scroll: Boolean = true) {
    val state = _uiState.value
    try {
      val result =
        ProbeTraceCalculator.calculate(
          realInput = state.realText,
          minimumInput = state.minimumText,
          tank = state.tank,
        )
      _uiState.update {
        it.copy(
          result = result,
          errorMessage = null,
          reportBitmap = null,
          reportFilename = null,
          exportStatus = "",
          scrollRequestId = if (scroll) it.scrollRequestId + 1 else it.scrollRequestId,
        )
      }
    } catch (e: ProbeValidationException) {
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
    val currentResult = state.result ?: return
    if (state.isGeneratingPng) return
    _uiState.update { it.copy(isGeneratingPng = true, exportStatus = "") }
    viewModelScope.launch {
      try {
        val bitmap =
          withContext(Dispatchers.Default) { ProbeReportRenderer.renderReportBitmap(currentResult) }
        val latest = _uiState.value
        if (latest.result !== currentResult) {
          bitmap.recycle()
          _uiState.update { it.copy(isGeneratingPng = false) }
          return@launch
        }
        val realToken = ProbeTraceCalculator.formatFilenameToken(currentResult.real)
        val minToken = ProbeTraceCalculator.formatFilenameToken(currentResult.minimum)
        val name = "ATR72-${currentResult.tank.code}-$realToken-${minToken}kg.png"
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
            exportStatus = "Could not create the image. Try again.",
          )
        }
      }
    }
  }

  fun setExportStatus(message: String) {
    _uiState.update { it.copy(exportStatus = message) }
  }
}
