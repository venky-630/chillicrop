package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ImageUtils
import com.example.data.ai.ChilliAiAnalyzer
import com.example.data.local.AppDatabase
import com.example.data.local.ScanRepository
import com.example.data.model.PlantDiagnosis
import com.example.data.model.SavedScanRecord
import com.example.data.weather.FarmLocation
import com.example.data.weather.FieldWeatherReport
import com.example.data.weather.PresetChilliLocations
import com.example.data.weather.WeatherRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "ChilliGuardVM"

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data class Analyzing(
        val previewBitmap: Bitmap?,
        val statusMessage: String = "Inspecting chilli leaf & plant condition…"
    ) : ScanUiState
    data class Success(
        val diagnosis: PlantDiagnosis,
        val previewBitmap: Bitmap? = null
    ) : ScanUiState
    data class Error(
        val message: String,
        val lastUri: Uri? = null,
        val previewBitmap: Bitmap? = null
    ) : ScanUiState
}

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val report: FieldWeatherReport) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

enum class AppTab {
    SCAN,
    WEATHER,
    HISTORY
}

class ChilliGuardViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val aiAnalyzer = ChilliAiAnalyzer()
    private val weatherRepository = WeatherRepository()
    private val scanRepository = ScanRepository(AppDatabase.getInstance(application).scanDao())

    private val _selectedTab = MutableStateFlow(AppTab.SCAN)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _scanState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanState: StateFlow<ScanUiState> = _scanState.asStateFlow()

    private val _weatherState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _selectedLocation = MutableStateFlow(PresetChilliLocations.all.first())
    val selectedLocation: StateFlow<FarmLocation> = _selectedLocation.asStateFlow()

    val scanHistory: StateFlow<List<SavedScanRecord>> = scanRepository.allScans
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var lastScannedUri: Uri? = null
    private var lastScannedBitmap: Bitmap? = null

    init {
        refreshWeather(_selectedLocation.value)
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun resetScan() {
        _scanState.value = ScanUiState.Idle
    }

    fun analyzePlantFromUri(uri: Uri) {
        lastScannedUri = uri
        viewModelScope.launch {
            _scanState.value = ScanUiState.Analyzing(
                previewBitmap = null,
                statusMessage = "Preparing plant photo…"
            )
            try {
                val context = getApplication<Application>()
                val bitmap = ImageUtils.decodeScaledBitmap(context, uri, maxDimension = 1024)
                lastScannedBitmap = bitmap

                _scanState.value = ScanUiState.Analyzing(
                    previewBitmap = bitmap,
                    statusMessage = "Checking for disease & plant health…"
                )

                val weatherContext = (_weatherState.value as? WeatherUiState.Success)
                    ?.report?.toAiContextString()

                val rawDiagnosis = aiAnalyzer.analyzePlant(
                    bitmap = bitmap,
                    weatherContext = weatherContext,
                    onStatusProgress = { progressMsg ->
                        _scanState.value = ScanUiState.Analyzing(
                            previewBitmap = bitmap,
                            statusMessage = progressMsg
                        )
                    }
                )

                val savedPath = runCatching {
                    ImageUtils.saveBitmapToInternalStorage(context, bitmap)
                }.getOrNull()

                val finalDiagnosis = rawDiagnosis.copy(
                    imagePath = savedPath,
                    timestampMs = System.currentTimeMillis()
                )

                if (finalDiagnosis.isChilliPlant) {
                    runCatching { scanRepository.saveScan(finalDiagnosis) }
                        .onFailure { err -> Log.e(TAG, "Failed to save scan locally", err) }
                }

                _scanState.value = ScanUiState.Success(
                    diagnosis = finalDiagnosis,
                    previewBitmap = bitmap
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI diagnosis timed out", e)
                _scanState.value = ScanUiState.Error(
                    message = "Analysis timed out. Please check your internet connection and tap Retry.",
                    lastUri = uri,
                    previewBitmap = lastScannedBitmap
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Plant analysis failed", e)
                _scanState.value = ScanUiState.Error(
                    message = e.localizedMessage
                        ?: "Could not analyze the plant photo. Please try a clear, well-lit leaf photo.",
                    lastUri = uri,
                    previewBitmap = lastScannedBitmap
                )
            }
        }
    }

    fun retryLastScan() {
        val uri = lastScannedUri ?: return
        analyzePlantFromUri(uri)
    }

    fun selectLocationAndFetchWeather(location: FarmLocation) {
        _selectedLocation.value = location
        refreshWeather(location)
    }

    fun refreshWeather(location: FarmLocation = _selectedLocation.value) {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState.Loading
            try {
                val report = weatherRepository.fetchWeather(location)
                _weatherState.value = WeatherUiState.Success(report)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Weather fetch failed", e)
                _weatherState.value = WeatherUiState.Error(
                    e.localizedMessage ?: "Unable to fetch live weather. Check network and retry."
                )
            }
        }
    }

    fun deleteScanRecord(record: SavedScanRecord) {
        viewModelScope.launch {
            runCatching { scanRepository.deleteScan(record) }
                .onFailure { err -> Log.e(TAG, "Failed to delete scan", err) }
        }
    }
}
