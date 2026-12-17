package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DailyGoldRates
import com.example.model.HistoricalRatePoint
import com.example.model.KaratPurity
import com.example.model.PakistanCity
import com.example.model.WeightUnit
import com.example.ui.components.GoldTrendChart
import com.example.ui.theme.LocalGoldColors
import com.example.ui.theme.NumericTextStyle
import com.example.util.formatDateTime
import com.example.util.formatPkr
import com.example.util.formatUsd
import com.example.viewmodel.RatesUiState
import java.util.Locale
import kotlin.math.abs

@Composable
fun RatesScreen(
    uiState: RatesUiState,
    onSelectUnit: (WeightUnit) -> Unit,
    onSelectCity: (PakistanCity) -> Unit,
    onSelectTrendDays: (Int) -> Unit,
    onOpenDesigns: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        is RatesUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Fetching live Pakistan Sarafa rates...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is RatesUiState.Ready -> {
            BoxWithConstraints(modifier = modifier.fillMaxSize()) {
                val isWide = maxWidth >= 700.dp

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("rates_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        HeroBullionCard(
                            rates = uiState.rates,
                            onOpenDesigns = onOpenDesigns,
                            onOpenScanner = onOpenScanner,
                            onOpenCalculator = onOpenCalculator
                        )
                    }

                    item {
                        WeightUnitSelectorRow(
                            selectedUnit = uiState.selectedUnit,
                            onSelectUnit = onSelectUnit
                        )
                    }

                    item {
                        KaratMatrixGrid(
                            rates = uiState.rates,
                            selectedUnit = uiState.selectedUnit,
                            isWide = isWide
                        )
                    }

                    if (isWide) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                TrendSectionCard(
                                    trendDays = uiState.trendDays,
                                    trendPoints = uiState.trendPoints,
                                    onSelectTrendDays = onSelectTrendDays,
                                    modifier = Modifier.weight(1.2f)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    SpotParityCard(rates = uiState.rates)
                                    CitySarafaBoard(
                                        rates = uiState.rates,
                                        selectedCity = uiState.rates.city,
                                        onSelectCity = onSelectCity
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            TrendSectionCard(
                                trendDays = uiState.trendDays,
                                trendPoints = uiState.trendPoints,
                                onSelectTrendDays = onSelectTrendDays
                            )
                        }
                        item {
                            CitySarafaBoard(
                                rates = uiState.rates,
                                selectedCity = uiState.rates.city,
                                onSelectCity = onSelectCity
                            )
                        }
                        item {
                            SpotParityCard(rates = uiState.rates)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}

@Composable
private fun HeroBullionCard(
    rates: DailyGoldRates,
    onOpenDesigns: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenCalculator: () -> Unit
) {
    val goldColors = LocalGoldColors.current
    val rate24k = rates.ratePerTola(KaratPurity.K24)
    val rate21k = rates.ratePerTola(KaratPurity.K21)
    val isUp = rates.dailyChange24kPkr >= 0.0

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_bullion_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_gold_bullion_hero),
                contentDescription = stringResource(id = R.string.cd_hero_bullion),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .clip(MaterialTheme.shapes.extraLarge)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC120E09),
                                Color(0xE8120E09),
                                Color(0xF5100D08)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0x33E6B84C),
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, Color(0x88E6B84C))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = Color(0xFFFFE08D),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = rates.city.marketName,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFE08D)
                            )
                        }
                    }

                    if (abs(rates.dailyChange24kPkr) > 0.5) {
                        val badgeColor = if (isUp) goldColors.bullish else goldColors.bearish
                        Surface(
                            color = badgeColor.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isUp) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                    contentDescription = null,
                                    tint = badgeColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                val sign = if (isUp) "+" else "-"
                                Text(
                                    text = "$sign${formatPkr(abs(rates.dailyChange24kPkr))}",
                                    style = NumericTextStyle.copy(
                                        fontSize = MaterialTheme.typography.labelSmall.fontSize,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = badgeColor
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "24K PURE GOLD • PER TOLA (PKR)",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFD6C7AA)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatPkr(rate24k),
                    style = NumericTextStyle.copy(
                        fontSize = MaterialTheme.typography.displaySmall.fontSize,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFFFFE08D),
                    modifier = Modifier.testTag("hero_24k_tola_price")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0x28FFFFFF),
                    border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "21K BRIDAL GOLD • PER TOLA",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE0D5C0)
                            )
                            Text(
                                text = formatPkr(rate21k),
                                style = NumericTextStyle.copy(
                                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                modifier = Modifier.testTag("hero_21k_tola_price")
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Per 10g (24K)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFCBBBA0)
                            )
                            Text(
                                text = formatPkr(rates.ratePer10Grams(KaratPurity.K24)),
                                style = NumericTextStyle.copy(
                                    fontSize = MaterialTheme.typography.titleSmall.fontSize,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = Color(0xFFFFE08D)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenDesigns,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFE6B84C),
                            contentColor = Color(0xFF241900)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_designs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Diamond,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Designs", maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = onOpenScanner,
                        border = BorderStroke(1.dp, Color(0x99FFE08D)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFE08D)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_scan_gold_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Scan 24K", maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = onOpenCalculator,
                        border = BorderStroke(1.dp, Color(0x99FFE08D)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFE08D)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_calculator_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Calc", maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${rates.sourceLabel} • ${formatDateTime(rates.updatedAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFB8AA90)
                )
            }
        }
    }
}

@Composable
private fun WeightUnitSelectorRow(
    selectedUnit: WeightUnit,
    onSelectUnit: (WeightUnit) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WeightUnit.entries.forEach { unit ->
            val selected = unit == selectedUnit
            FilterChip(
                selected = selected,
                onClick = { onSelectUnit(unit) },
                label = { Text(unit.label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("unit_chip_${unit.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun KaratMatrixGrid(
    rates: DailyGoldRates,
    selectedUnit: WeightUnit,
    isWide: Boolean
) {
    val karats = KaratPurity.entries
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Pakistan Gold Rates • ${selectedUnit.shortLabel}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                karats.forEach { karat ->
                    KaratRateCard(
                        karat = karat,
                        rates = rates,
                        selectedUnit = selectedUnit,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            val rows = karats.chunked(2)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { karat ->
                        KaratRateCard(
                            karat = karat,
                            rates = rates,
                            selectedUnit = selectedUnit,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KaratRateCard(
    karat: KaratPurity,
    rates: DailyGoldRates,
    selectedUnit: WeightUnit,
    modifier: Modifier = Modifier
) {
    val goldColors = LocalGoldColors.current
    val accent = when (karat) {
        KaratPurity.K24 -> goldColors.karat24
        KaratPurity.K22 -> goldColors.karat22
        KaratPurity.K21 -> goldColors.karat21
        KaratPurity.K18 -> goldColors.karat18
    }
    val mainPrice = rates.rateFor(karat, selectedUnit)
    val perGram = rates.ratePerGram(karat)

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier.testTag("karat_card_${karat.karat}k")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = karat.shortLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "${String.format(Locale.US, "%.1f", karat.purityRatio * 100)}%",
                    style = NumericTextStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = formatPkr(mainPrice),
                style = NumericTextStyle.copy(
                    fontSize = MaterialTheme.typography.titleLarge.fontSize,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "1g: ${formatPkr(perGram)}",
                style = NumericTextStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Stamp ${karat.hallmarkStamp}",
                style = MaterialTheme.typography.labelSmall,
                color = accent.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun TrendSectionCard(
    trendDays: Int,
    trendPoints: List<HistoricalRatePoint>,
    onSelectTrendDays: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "24K Per Tola Trend",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "PKR Market Trajectory",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(7, 30).forEach { days ->
                        FilterChip(
                            selected = trendDays == days,
                            onClick = { onSelectTrendDays(days) },
                            label = { Text("${days}D") },
                            modifier = Modifier.testTag("trend_${days}d_chip")
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            GoldTrendChart(points = trendPoints)
        }
    }
}

@Composable
private fun CitySarafaBoard(
    rates: DailyGoldRates,
    selectedCity: PakistanCity,
    onSelectCity: (PakistanCity) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationCity,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pakistan City Sarafa Rates (24K / Tola)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            PakistanCity.entries.forEachIndexed { idx, city ->
                val isSelected = city == selectedCity
                val cityRates = rates.copy(city = city)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else Color.Transparent
                        )
                        .clickable { onSelectCity(city) }
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                        .testTag("city_row_${city.name.lowercase()}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = city.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = city.marketName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = formatPkr(cityRates.ratePerTola(KaratPurity.K24)),
                            style = NumericTextStyle.copy(
                                fontSize = MaterialTheme.typography.titleSmall.fontSize,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "21K: ${formatPkr(cityRates.ratePerTola(KaratPurity.K21))}",
                            style = NumericTextStyle.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (idx < PakistanCity.entries.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun SpotParityCard(rates: DailyGoldRates) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Public,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Global Bullion & PKR Parity",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Intl Spot (XAU/USD)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatUsd(rates.xauUsdPerOunce)} / oz",
                        style = NumericTextStyle.copy(
                            fontSize = MaterialTheme.typography.titleMedium.fontSize,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CurrencyExchange,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "USD / PKR Interbank",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Rs. ${String.format(Locale.US, "%.2f", rates.usdToPkr)}",
                        style = NumericTextStyle.copy(
                            fontSize = MaterialTheme.typography.titleMedium.fontSize,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Piece / Pasa Gold (999.9)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatPkr(rates.ratePerTola(KaratPurity.K24))} / Tola",
                        style = NumericTextStyle.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Rawa Gold (995)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatPkr(rates.rawa24kPerTola())} / Tola",
                        style = NumericTextStyle.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
            Text(
                text = "1 Tola = 11.6638 grams = 12 Masha = 96 Ratti. Pakistani Sarafa rates factor local physical bullion parity.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
