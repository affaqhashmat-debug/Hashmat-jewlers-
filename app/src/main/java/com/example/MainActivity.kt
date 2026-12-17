package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppDestination
import com.example.model.PakistanCity
import com.example.model.ThemePreference
import com.example.ui.components.HashmatBrandHeader
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.DesignsScreen
import com.example.ui.screens.FacilitiesScreen
import com.example.ui.screens.RatesScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.theme.HashmatJewelersTheme
import com.example.util.buildDailyRateShareText
import com.example.viewmodel.GoldViewModel
import com.example.viewmodel.RatesUiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GoldViewModel = viewModel()
            val settings by viewModel.userSettings.collectAsStateWithLifecycle()

            val useDarkTheme = when (settings.themePreference) {
                ThemePreference.DARK -> true
                ThemePreference.LIGHT -> false
                ThemePreference.SYSTEM -> isSystemInDarkTheme()
            }

            HashmatJewelersTheme(darkTheme = useDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HashmatJewelersApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun HashmatJewelersApp(viewModel: GoldViewModel) {
    val context = LocalContext.current
    val ratesUiState by viewModel.ratesUiState.collectAsStateWithLifecycle()
    val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()
    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()
    val scanHistory by viewModel.scanHistory.collectAsStateWithLifecycle()
    val savedQuotes by viewModel.savedQuotes.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val orderInquiries by viewModel.orderInquiries.collectAsStateWithLifecycle()
    val calculatorPrefill by viewModel.calculatorPrefill.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.RATES) }
    var showCityPicker by remember { mutableStateOf(false) }

    // BackHandler returns secondary tabs cleanly to Home Rates
    BackHandler(enabled = currentDestination != AppDestination.RATES) {
        currentDestination = AppDestination.RATES
    }

    val currentRates = (ratesUiState as? RatesUiState.Ready)?.rates
    val isRefreshing = (ratesUiState as? RatesUiState.Ready)?.isRefreshing ?: false

    fun shareDailyRates() {
        val rates = currentRates ?: return
        val shareText = buildDailyRateShareText(rates)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share Hashmat Zargari House Gold Rates"))
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 640.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.testTag("bottom_nav_bar")
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("nav_${dest.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0))
                            .testTag("nav_rail")
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDestination = dest },
                                icon = {
                                    Icon(
                                        imageVector = destinationIcon(dest, selected),
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag("rail_${dest.name.lowercase()}")
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    HashmatBrandHeader(
                        selectedCity = userSettings.selectedCity,
                        isLive = currentRates?.isLive ?: false,
                        isCustomRate = currentRates?.isCustomShopRate ?: false,
                        isRefreshing = isRefreshing,
                        onCityClick = { showCityPicker = true },
                        onRefreshClick = { viewModel.refreshRates() },
                        onShareClick = { shareDailyRates() }
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        Crossfade(
                            targetState = currentDestination,
                            label = "main_tab_crossfade"
                        ) { destination ->
                            when (destination) {
                                AppDestination.RATES -> RatesScreen(
                                    uiState = ratesUiState,
                                    onSelectUnit = viewModel::selectWeightUnit,
                                    onSelectCity = viewModel::selectCity,
                                    onSelectTrendDays = viewModel::selectTrendDays,
                                    onOpenDesigns = { currentDestination = AppDestination.DESIGNS },
                                    onOpenScanner = { currentDestination = AppDestination.SCANNER },
                                    onOpenCalculator = { currentDestination = AppDestination.CALCULATOR }
                                )

                                AppDestination.DESIGNS -> DesignsScreen(
                                    rates = currentRates,
                                    wishlistIds = wishlistIds,
                                    selectedCity = userSettings.selectedCity,
                                    onToggleWishlist = viewModel::toggleWishlist,
                                    onEstimateInCalculator = { design ->
                                        viewModel.loadDesignIntoCalculator(design)
                                        currentDestination = AppDestination.CALCULATOR
                                    },
                                    onSubmitOrderInquiry = viewModel::submitOrderInquiry
                                )

                                AppDestination.SCANNER -> ScannerScreen(
                                    scannerState = scannerState,
                                    rates = currentRates,
                                    onScanBitmap = { bmp, mode -> viewModel.scanBitmap(bmp, mode) },
                                    onPickImageUri = { uri, mode -> viewModel.scanImageUri(context, uri, mode) },
                                    onClearResult = viewModel::clearScannerResult,
                                    onOpenDensityTester = { currentDestination = AppDestination.FACILITIES }
                                )

                                AppDestination.CALCULATOR -> CalculatorScreen(
                                    rates = currentRates,
                                    prefill = calculatorPrefill,
                                    onSaveQuote = viewModel::saveQuote
                                )

                                AppDestination.FACILITIES -> FacilitiesScreen(
                                    rates = currentRates,
                                    userSettings = userSettings,
                                    scanHistory = scanHistory,
                                    savedQuotes = savedQuotes,
                                    orderInquiries = orderInquiries,
                                    onToggleCustomRate = viewModel::setCustomShopRate,
                                    onSelectTheme = viewModel::setThemePreference,
                                    onShareDailyRates = { shareDailyRates() },
                                    onDeleteScan = viewModel::deleteScan,
                                    onClearScans = viewModel::clearAllScans,
                                    onDeleteQuote = viewModel::deleteQuote,
                                    onDeleteOrderInquiry = viewModel::deleteOrderInquiry
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            title = { Text("Select Pakistan Sarafa City") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    PakistanCity.entries.forEach { city ->
                        val isSelected = city == userSettings.selectedCity
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectCity(city)
                                    showCityPicker = false
                                }
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = city.marketName,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            if (isSelected) {
                                Text(
                                    text = "Active",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityPicker = false }) {
                    Text("Close")
                }
            }
        )
    }
}

private fun destinationIcon(destination: AppDestination, selected: Boolean) = when (destination) {
    AppDestination.RATES -> if (selected) Icons.Filled.CurrencyRupee else Icons.Outlined.CurrencyRupee
    AppDestination.DESIGNS -> if (selected) Icons.Filled.Diamond else Icons.Outlined.Diamond
    AppDestination.SCANNER -> if (selected) Icons.Filled.CameraAlt else Icons.Outlined.CameraAlt
    AppDestination.CALCULATOR -> if (selected) Icons.Filled.Calculate else Icons.Outlined.Calculate
    AppDestination.FACILITIES -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
}
