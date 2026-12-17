package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.preferences.UserSettings
import com.example.model.BespokeOrderInquiry
import com.example.model.DailyGoldRates
import com.example.model.GoldScanResult
import com.example.model.KaratPurity
import com.example.model.SavedQuote
import com.example.model.ThemePreference
import com.example.model.WeightUnit
import com.example.ui.theme.LocalGoldColors
import com.example.ui.theme.NumericTextStyle
import com.example.util.formatDateTime
import com.example.util.formatGrams
import com.example.util.formatPkr
import java.util.Locale

private const val ZAKAT_NISAB_TOLA = 7.5
private val ZAKAT_NISAB_GRAMS = ZAKAT_NISAB_TOLA * WeightUnit.TOLA.gramsPerUnit // ~87.479 g

@Composable
fun FacilitiesScreen(
    rates: DailyGoldRates?,
    userSettings: UserSettings,
    scanHistory: List<GoldScanResult>,
    savedQuotes: List<SavedQuote>,
    orderInquiries: List<BespokeOrderInquiry>,
    onToggleCustomRate: (Boolean, Double) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onShareDailyRates: () -> Unit,
    onDeleteScan: (Long) -> Unit,
    onClearScans: () -> Unit,
    onDeleteQuote: (Long) -> Unit,
    onDeleteOrderInquiry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("facilities_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Hashmat Zargari House",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Specific gravity purity tester, Zakat Nisab calculator, bespoke bridal bookings, counter rates & hallmark guarantee.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (isWide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ZargariHouseGuaranteeCard()
                            SpecificGravityTesterCard()
                            ShopControlsCard(
                                userSettings = userSettings,
                                onToggleCustomRate = onToggleCustomRate,
                                onSelectTheme = onSelectTheme,
                                onShareDailyRates = onShareDailyRates
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ZakatCalculatorCard(rates = rates)
                            HistoryAndQuotesCard(
                                scanHistory = scanHistory,
                                savedQuotes = savedQuotes,
                                orderInquiries = orderInquiries,
                                onDeleteScan = onDeleteScan,
                                onClearScans = onClearScans,
                                onDeleteQuote = onDeleteQuote,
                                onDeleteOrderInquiry = onDeleteOrderInquiry
                            )
                        }
                    }
                }
            } else {
                item { ZargariHouseGuaranteeCard() }
                item { SpecificGravityTesterCard() }
                item { ZakatCalculatorCard(rates = rates) }
                item {
                    ShopControlsCard(
                        userSettings = userSettings,
                        onToggleCustomRate = onToggleCustomRate,
                        onSelectTheme = onSelectTheme,
                        onShareDailyRates = onShareDailyRates
                    )
                }
                item {
                    HistoryAndQuotesCard(
                        scanHistory = scanHistory,
                        savedQuotes = savedQuotes,
                        orderInquiries = orderInquiries,
                        onDeleteScan = onDeleteScan,
                        onClearScans = onClearScans,
                        onDeleteQuote = onDeleteQuote,
                        onDeleteOrderInquiry = onDeleteOrderInquiry
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun SpecificGravityTesterCard() {
    val goldColors = LocalGoldColors.current
    var weightInAir by remember { mutableStateOf("11.66") }
    var weightInWater by remember { mutableStateOf("11.05") }

    val air = weightInAir.toDoubleOrNull() ?: 0.0
    val water = weightInWater.toDoubleOrNull() ?: 0.0
    val displaced = air - water
    val density = if (air > 0.0 && water > 0.0 && displaced > 0.01) air / displaced else null

    val verdict = when {
        density == null -> "Enter both weights to calculate specific gravity."
        density >= 19.05 -> "24K Pure Gold (999) • ${String.format(Locale.US, "%.2f", density)} g/cm3"
        density in 17.40..19.04 -> "22K Standard Gold (916) • ${String.format(Locale.US, "%.2f", density)} g/cm3"
        density in 16.65..17.39 -> "21K Pakistani Bridal Gold (875) • ${String.format(Locale.US, "%.2f", density)} g/cm3"
        density in 14.80..16.64 -> "18K Gold Alloy (750) • ${String.format(Locale.US, "%.2f", density)} g/cm3"
        density in 12.50..14.79 -> "14K / Low Karat Gold • ${String.format(Locale.US, "%.2f", density)} g/cm3"
        else -> "Likely Gold-Plated or Non-Gold Alloy • ${String.format(Locale.US, "%.2f", density)} g/cm3"
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("density_tester_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Science,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Archimedes Gold Purity Tester",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Text(
                text = "Physical water-displacement test to distinguish 24K (19.3 g/cm3) from 21K (17.1 g/cm3) and plated brass.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = weightInAir,
                    onValueChange = { weightInAir = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Dry Weight (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("density_air_input")
                )
                OutlinedTextField(
                    value = weightInWater,
                    onValueChange = { weightInWater = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Water Weight (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("density_water_input")
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = null,
                        tint = if (density != null && density >= 14.8) goldColors.bullish else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = verdict,
                        style = NumericTextStyle.copy(
                            fontSize = MaterialTheme.typography.labelLarge.fontSize,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.testTag("density_verdict_text")
                    )
                }
            }
        }
    }
}

@Composable
private fun ZakatCalculatorCard(rates: DailyGoldRates?) {
    val goldColors = LocalGoldColors.current
    var grams24k by remember { mutableStateOf("0") }
    var grams22k by remember { mutableStateOf("0") }
    var grams21k by remember { mutableStateOf("90") }
    var grams18k by remember { mutableStateOf("0") }

    val g24 = grams24k.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val g22 = grams22k.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val g21 = grams21k.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val g18 = grams18k.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val pure24kGrams = g24 +
        (g22 * KaratPurity.K22.purityRatio) +
        (g21 * KaratPurity.K21.purityRatio) +
        (g18 * KaratPurity.K18.purityRatio)

    val pureTolas = pure24kGrams / WeightUnit.TOLA.gramsPerUnit
    val isNisabMet = pure24kGrams >= ZAKAT_NISAB_GRAMS
    val rate24kGram = rates?.ratePerGram(KaratPurity.K24) ?: 0.0
    val totalValuePkr = pure24kGrams * rate24kGram
    val zakatDuePkr = if (isNisabMet) totalValuePkr * 0.025 else 0.0

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zakat_calculator_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AccountBalance,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Zakat on Gold (7.5 Tola Nisab)",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Text(
                text = "Enter owned gold weight in grams by karat. Converts to pure 24K equivalent and calculates 2.5% Zakat.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = grams24k,
                    onValueChange = { grams24k = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("24K (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = grams22k,
                    onValueChange = { grams22k = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("22K (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = grams21k,
                    onValueChange = { grams21k = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("21K (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = grams18k,
                    onValueChange = { grams18k = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("18K (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Pure 24K Equivalent: ${formatGrams(pure24kGrams)} (${String.format(Locale.US, "%.2f", pureTolas)} Tola)",
                        style = NumericTextStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize)
                    )
                    Text(
                        text = if (isNisabMet) "Nisab Reached (>= 7.5 Tola / 87.48g)" else "Below 7.5 Tola Nisab Threshold",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isNisabMet) goldColors.bullish else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Zakat Payable (2.5%):", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = formatPkr(zakatDuePkr),
                            style = NumericTextStyle.copy(
                                fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopControlsCard(
    userSettings: UserSettings,
    onToggleCustomRate: (Boolean, Double) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onShareDailyRates: () -> Unit
) {
    var customRateText by remember(userSettings.custom24kTolaPkr) {
        mutableStateOf(userSettings.custom24kTolaPkr.toInt().toString())
    }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Hashmat Zargari House Counter", style = MaterialTheme.typography.titleMedium)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Custom Counter 24K Rate", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "Override live market rate with Hashmat Zargari House local counter price per tola.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = userSettings.useCustomShopRate,
                    onCheckedChange = { enabled ->
                        val parsed = customRateText.toDoubleOrNull() ?: userSettings.custom24kTolaPkr
                        onToggleCustomRate(enabled, parsed)
                    },
                    modifier = Modifier.testTag("custom_rate_switch")
                )
            }

            if (userSettings.useCustomShopRate) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customRateText,
                        onValueChange = { customRateText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("24K Rate / Tola (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val parsed = customRateText.toDoubleOrNull() ?: userSettings.custom24kTolaPkr
                            onToggleCustomRate(true, parsed)
                        }
                    ) {
                        Text("Apply")
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Display Theme", style = MaterialTheme.typography.titleSmall)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemePreference.entries.forEach { pref ->
                    FilterChip(
                        selected = userSettings.themePreference == pref,
                        onClick = { onSelectTheme(pref) },
                        label = { Text(pref.label) },
                        modifier = Modifier.testTag("theme_chip_${pref.name.lowercase()}")
                    )
                }
            }

            OutlinedButton(
                onClick = onShareDailyRates,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("facilities_share_bulletin")
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Daily Pakistan Rate Bulletin")
            }
        }
    }
}

@Composable
private fun ZargariHouseGuaranteeCard() {
    val goldColors = LocalGoldColors.current
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = goldColors.bullish,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Zargari Hallmark & Exchange Promise", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = "• Certified 24K (999), 22K (916), 21K (875) & 18K (750) laser hallmarking.\n" +
                    "• 100% pure gold value exchange & lifetime ultrasonic polish care.\n" +
                    "• Bespoke bridal customization for Bangles, Haar, Rings & Jhumkas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HistoryAndQuotesCard(
    scanHistory: List<GoldScanResult>,
    savedQuotes: List<SavedQuote>,
    orderInquiries: List<BespokeOrderInquiry>,
    onDeleteScan: (Long) -> Unit,
    onClearScans: () -> Unit,
    onDeleteQuote: (Long) -> Unit,
    onDeleteOrderInquiry: (Long) -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Custom Design Bookings (${orderInquiries.size})", style = MaterialTheme.typography.titleMedium)
            if (orderInquiries.isEmpty()) {
                Text(
                    text = "No bespoke orders booked yet. Explore Bangles, Necklaces, Rings & Earrings in the Designs tab.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                orderInquiries.take(5).forEach { order ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${order.designName} (${order.karat.shortLabel})",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${order.customerName} • ${order.preferredCity.displayName} • ${formatPkr(order.estimatedTotalPkr)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onDeleteOrderInquiry(order.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete order booking",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved Quotes (${savedQuotes.size})", style = MaterialTheme.typography.titleMedium)
            }
            if (savedQuotes.isEmpty()) {
                Text(
                    text = "No saved customer estimates yet. Use the Calc tab to save itemized quotes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                savedQuotes.take(5).forEach { quote ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${quote.title} (${quote.karat.shortLabel})",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${formatGrams(quote.netGrams)} • ${formatPkr(quote.totalPkr)}",
                                style = NumericTextStyle.copy(fontSize = MaterialTheme.typography.bodySmall.fontSize),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onDeleteQuote(quote.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete saved quote",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Gold Scans (${scanHistory.size})", style = MaterialTheme.typography.titleMedium)
                if (scanHistory.isNotEmpty()) {
                    OutlinedButton(onClick = onClearScans) { Text("Clear") }
                }
            }
            if (scanHistory.isEmpty()) {
                Text(
                    text = "No scans recorded yet. Scan 24K or 21K gold in the Scanner tab.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                scanHistory.take(5).forEach { scan ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${scan.detectedKarat.shortLabel} • ${scan.confidencePercent}% Match",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "${scan.hallmarkHint} • ${formatDateTime(scan.timestampMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteScan(scan.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete scan record",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
