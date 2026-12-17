package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GoldDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.data.repository.GoldRateRepository
import com.example.data.scanner.GoldScanRepository
import com.example.data.scanner.LocalOpticalGoldScanner
import com.example.model.BespokeOrderInquiry
import com.example.model.CalculatorPrefill
import com.example.model.DailyGoldRates
import com.example.model.GoldDesignItem
import com.example.model.GoldScanResult
import com.example.model.HistoricalRatePoint
import com.example.model.PakistanCity
import com.example.model.SavedQuote
import com.example.model.ThemePreference
import com.example.model.WeightUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "GoldViewModel"

sealed interface RatesUiState {
    data object Loading : RatesUiState
    data class Ready(
        val rates: DailyGoldRates,
        val selectedUnit: WeightUnit,
        val trendDays: Int,
        val trendPoints: List<HistoricalRatePoint>,
        val isRefreshing: Boolean = false
    ) : RatesUiState
}

sealed interface ScannerUiState {
    data object Idle : ScannerUiState
    data object Analyzing : ScannerUiState
    data class Result(val scan: GoldScanResult) : ScannerUiState
    data class Error(val message: String) : ScannerUiState
}

class GoldViewModel(application: Application) : AndroidViewModel(application) {

    private val database = GoldDatabase.getInstance(application)
    private val rateRepository = GoldRateRepository(database.goldDao())
    private val preferencesRepository = UserPreferencesRepository(application)
    private val scannerRepository: GoldScanRepository = LocalOpticalGoldScanner()

    val userSettings: StateFlow<UserSettings> = preferencesRepository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettings()
    )

    val scanHistory: StateFlow<List<GoldScanResult>> = rateRepository.observeScanHistory().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val savedQuotes: StateFlow<List<SavedQuote>> = rateRepository.observeSavedQuotes().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val wishlistIds: StateFlow<Set<String>> = rateRepository.observeWishlistIds().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptySet()
    )

    val orderInquiries: StateFlow<List<BespokeOrderInquiry>> = rateRepository.observeOrderInquiries().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _calculatorPrefill = MutableStateFlow<CalculatorPrefill?>(null)
    val calculatorPrefill: StateFlow<CalculatorPrefill?> = _calculatorPrefill.asStateFlow()

    private val _fetchedRates = MutableStateFlow<DailyGoldRates?>(null)
    private val _selectedUnit = MutableStateFlow(WeightUnit.TOLA)
    private val _trendDays = MutableStateFlow(7)
    private val _isRefreshing = MutableStateFlow(false)

    val ratesUiState: StateFlow<RatesUiState> = combine(
        _fetchedRates,
        userSettings,
        _selectedUnit,
        _trendDays,
        _isRefreshing
    ) { fetched, settings, unit, days, refreshing ->
        if (fetched == null) {
            RatesUiState.Loading
        } else {
            val effectiveRates = if (settings.useCustomShopRate && settings.custom24kTolaPkr > 0.0) {
                fetched.copy(
                    rate24kPerTolaPkr = settings.custom24kTolaPkr,
                    sourceLabel = "Hashmat Zargari House Shop Rate",
                    isCustomShopRate = true,
                    city = settings.selectedCity
                )
            } else {
                fetched.copy(
                    isCustomShopRate = false,
                    city = settings.selectedCity
                )
            }
            val trend = rateRepository.buildTrendPoints(
                current24kTola = effectiveRates.ratePerTola(com.example.model.KaratPurity.K24),
                dailyDelta = effectiveRates.dailyChange24kPkr,
                days = days
            )
            RatesUiState.Ready(
                rates = effectiveRates,
                selectedUnit = unit,
                trendDays = days,
                trendPoints = trend,
                isRefreshing = refreshing
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RatesUiState.Loading
    )

    private val _scannerState = MutableStateFlow<ScannerUiState>(ScannerUiState.Idle)
    val scannerState: StateFlow<ScannerUiState> = _scannerState.asStateFlow()

    init {
        refreshRates()
    }

    fun refreshRates() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val city = userSettings.value.selectedCity
                val latest = rateRepository.fetchDailyGoldRates(city)
                _fetchedRates.value = latest
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to refresh rates", e)
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun selectCity(city: PakistanCity) {
        viewModelScope.launch {
            preferencesRepository.setSelectedCity(city)
        }
    }

    fun selectWeightUnit(unit: WeightUnit) {
        _selectedUnit.value = unit
    }

    fun selectTrendDays(days: Int) {
        _trendDays.value = days
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch {
            preferencesRepository.setThemePreference(preference)
        }
    }

    fun setCustomShopRate(enabled: Boolean, rate24kTola: Double) {
        viewModelScope.launch {
            preferencesRepository.setCustomShopRate(enabled, rate24kTola)
        }
    }

    fun scanBitmap(bitmap: Bitmap, targetMode: String, imageUriString: String? = null) {
        viewModelScope.launch {
            _scannerState.value = ScannerUiState.Analyzing
            try {
                val result = scannerRepository.analyzeGoldBitmap(
                    bitmap = bitmap,
                    targetMode = targetMode,
                    imageUriString = imageUriString
                )
                val savedId = if (result.isGoldDetected) {
                    rateRepository.saveScanResult(result)
                } else 0L
                _scannerState.value = ScannerUiState.Result(result.copy(id = savedId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gold scan failed", e)
                _scannerState.value = ScannerUiState.Error(
                    e.localizedMessage ?: "Unable to analyze the selected image."
                )
            }
        }
    }

    fun scanImageUri(context: Context, uri: Uri, targetMode: String) {
        viewModelScope.launch {
            _scannerState.value = ScannerUiState.Analyzing
            try {
                val bitmap = decodeDownsampledBitmap(context, uri)
                    ?: throw IllegalStateException("Could not decode image from gallery.")
                val result = scannerRepository.analyzeGoldBitmap(
                    bitmap = bitmap,
                    targetMode = targetMode,
                    imageUriString = uri.toString()
                )
                val savedId = if (result.isGoldDetected) {
                    rateRepository.saveScanResult(result)
                } else 0L
                _scannerState.value = ScannerUiState.Result(result.copy(id = savedId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gallery gold scan failed", e)
                _scannerState.value = ScannerUiState.Error(
                    e.localizedMessage ?: "Unable to analyze selected photo."
                )
            }
        }
    }

    fun clearScannerResult() {
        _scannerState.value = ScannerUiState.Idle
    }

    fun deleteScan(id: Long) {
        viewModelScope.launch {
            rateRepository.deleteScan(id)
        }
    }

    fun clearAllScans() {
        viewModelScope.launch {
            rateRepository.clearScans()
        }
    }

    fun saveQuote(quote: SavedQuote) {
        viewModelScope.launch {
            rateRepository.saveQuote(quote)
        }
    }

    fun deleteQuote(id: Long) {
        viewModelScope.launch {
            rateRepository.deleteQuote(id)
        }
    }

    fun toggleWishlist(designId: String) {
        viewModelScope.launch {
            val currentlySaved = wishlistIds.value.contains(designId)
            rateRepository.toggleWishlist(designId, currentlySaved)
        }
    }

    fun loadDesignIntoCalculator(design: GoldDesignItem) {
        _calculatorPrefill.value = CalculatorPrefill(
            title = design.name,
            karat = design.karat,
            weightGrams = design.weightGrams,
            wastagePercent = design.wastagePercent,
            makingPerGramPkr = design.makingPerGramPkr
        )
    }

    fun submitOrderInquiry(inquiry: BespokeOrderInquiry) {
        viewModelScope.launch {
            rateRepository.saveOrderInquiry(inquiry)
        }
    }

    fun deleteOrderInquiry(id: Long) {
        viewModelScope.launch {
            rateRepository.deleteOrderInquiry(id)
        }
    }

    private suspend fun decodeDownsampledBitmap(context: Context, uri: Uri): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.isMutableRequired = false
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        val maxDim = maxOf(info.size.width, info.size.height)
                        if (maxDim > 1024) {
                            val ratio = 1024f / maxDim.toFloat()
                            decoder.setTargetSize(
                                (info.size.width * ratio).toInt().coerceAtLeast(1),
                                (info.size.height * ratio).toInt().coerceAtLeast(1)
                            )
                        }
                    }
                } else {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Bitmap decode error", e)
                null
            }
        }
}
