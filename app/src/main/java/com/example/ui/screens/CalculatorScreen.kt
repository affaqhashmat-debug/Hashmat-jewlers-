package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.CalculatorPrefill
import com.example.model.DailyGoldRates
import com.example.model.KaratPurity
import com.example.model.SavedQuote
import com.example.model.WeightUnit
import com.example.ui.components.KaratBadgeChip
import com.example.ui.theme.NumericTextStyle
import com.example.util.formatGrams
import com.example.util.formatPkr
import com.example.util.formatTolaDecimal
import com.example.util.gramsToTolaMashaRattiText
import com.example.util.splitGramsToTolaMashaRatti
import com.example.util.tolaMashaRattiToGrams
import java.util.Locale
import kotlin.math.roundToInt

private enum class MakingMode(val label: String) {
    PER_GRAM("Per Gram"),
    PER_TOLA("Per Tola"),
    FLAT("Flat PKR")
}

@Composable
fun CalculatorScreen(
    rates: DailyGoldRates?,
    prefill: CalculatorPrefill? = null,
    onSaveQuote: (SavedQuote) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedKarat by remember { mutableStateOf(KaratPurity.K21) }
    var quoteTitle by remember { mutableStateOf("21K Bridal Set Estimate") }

    var gramsText by remember { mutableStateOf("11.664") }
    var tolaText by remember { mutableStateOf("1") }
    var mashaText by remember { mutableStateOf("0") }
    var rattiText by remember { mutableStateOf("0") }

    var stoneDeductionText by remember { mutableStateOf("0") }
    var wastagePercent by remember { mutableFloatStateOf(4f) }
    var makingMode by remember { mutableStateOf(MakingMode.PER_GRAM) }
    var makingInputText by remember { mutableStateOf("1800") }
    var savedBannerVisible by remember { mutableStateOf(false) }

    LaunchedEffect(prefill?.requestId) {
        if (prefill != null) {
            selectedKarat = prefill.karat
            quoteTitle = prefill.title
            gramsText = String.format(Locale.US, "%.2f", prefill.weightGrams)
            val (t, m, r) = splitGramsToTolaMashaRatti(prefill.weightGrams)
            tolaText = t.toString()
            mashaText = m.toString()
            rattiText = r.toString()
            stoneDeductionText = "0"
            wastagePercent = prefill.wastagePercent
            makingMode = MakingMode.PER_GRAM
            makingInputText = prefill.makingPerGramPkr.toInt().toString()
            savedBannerVisible = false
        }
    }

    val grossGrams = gramsText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val stoneGrams = stoneDeductionText.toDoubleOrNull()?.coerceAtLeast(0.0)?.coerceAtMost(grossGrams) ?: 0.0
    val netGrams = (grossGrams - stoneGrams).coerceAtLeast(0.0)

    val ratePerGram = rates?.ratePerGram(selectedKarat) ?: 0.0
    val goldCostPkr = netGrams * ratePerGram
    val wastageGrams = netGrams * (wastagePercent / 100.0)
    val wastagePkr = wastageGrams * ratePerGram

    val makingAmountInput = makingInputText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val makingChargesPkr = when (makingMode) {
        MakingMode.PER_GRAM -> netGrams * makingAmountInput
        MakingMode.PER_TOLA -> (netGrams / WeightUnit.TOLA.gramsPerUnit) * makingAmountInput
        MakingMode.FLAT -> makingAmountInput
    }
    val grandTotalPkr = goldCostPkr + wastagePkr + makingChargesPkr

    fun syncFromGrams(newGramsStr: String) {
        gramsText = newGramsStr
        val g = newGramsStr.toDoubleOrNull() ?: 0.0
        val (t, m, r) = splitGramsToTolaMashaRatti(g)
        tolaText = t.toString()
        mashaText = m.toString()
        rattiText = r.toString()
        savedBannerVisible = false
    }

    fun syncFromTolaMashaRatti(tStr: String, mStr: String, rStr: String) {
        tolaText = tStr
        mashaText = mStr
        rattiText = rStr
        val t = tStr.toDoubleOrNull() ?: 0.0
        val m = mStr.toDoubleOrNull() ?: 0.0
        val r = rStr.toDoubleOrNull() ?: 0.0
        val totalG = tolaMashaRattiToGrams(t, m, r)
        gramsText = String.format(Locale.US, "%.3f", totalG)
        savedBannerVisible = false
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("calculator_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Gold & Mazdoori Calculator",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Convert Tola, Masha, Ratti & Grams with live Pakistan rates, stone deduction, wastage & making charges.",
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
                        CalculatorInputSection(
                            selectedKarat = selectedKarat,
                            onSelectKarat = {
                                selectedKarat = it
                                quoteTitle = "${it.shortLabel} Gold Estimate"
                                savedBannerVisible = false
                            },
                            rates = rates,
                            quoteTitle = quoteTitle,
                            onQuoteTitleChange = { quoteTitle = it },
                            gramsText = gramsText,
                            onGramsChange = ::syncFromGrams,
                            tolaText = tolaText,
                            mashaText = mashaText,
                            rattiText = rattiText,
                            onTolaChange = { syncFromTolaMashaRatti(it, mashaText, rattiText) },
                            onMashaChange = { syncFromTolaMashaRatti(tolaText, it, rattiText) },
                            onRattiChange = { syncFromTolaMashaRatti(tolaText, mashaText, it) },
                            stoneDeductionText = stoneDeductionText,
                            onStoneChange = {
                                stoneDeductionText = it
                                savedBannerVisible = false
                            },
                            wastagePercent = wastagePercent,
                            onWastageChange = {
                                wastagePercent = it
                                savedBannerVisible = false
                            },
                            makingMode = makingMode,
                            onMakingModeChange = {
                                makingMode = it
                                savedBannerVisible = false
                            },
                            makingInputText = makingInputText,
                            onMakingInputChange = {
                                makingInputText = it
                                savedBannerVisible = false
                            },
                            modifier = Modifier.weight(1.1f)
                        )

                        EstimateReceiptCard(
                            quoteTitle = quoteTitle,
                            selectedKarat = selectedKarat,
                            rates = rates,
                            grossGrams = grossGrams,
                            stoneGrams = stoneGrams,
                            netGrams = netGrams,
                            goldCostPkr = goldCostPkr,
                            wastagePercent = wastagePercent,
                            wastagePkr = wastagePkr,
                            makingChargesPkr = makingChargesPkr,
                            grandTotalPkr = grandTotalPkr,
                            savedBannerVisible = savedBannerVisible,
                            onSaveQuote = {
                                onSaveQuote(
                                    SavedQuote(
                                        title = quoteTitle.ifBlank { "${selectedKarat.shortLabel} Gold Estimate" },
                                        karat = selectedKarat,
                                        netGrams = netGrams,
                                        grossGrams = grossGrams,
                                        makingChargesPkr = makingChargesPkr,
                                        wastagePkr = wastagePkr,
                                        goldCostPkr = goldCostPkr,
                                        totalPkr = grandTotalPkr
                                    )
                                )
                                savedBannerVisible = true
                            },
                            onShareEstimate = {
                                val text = buildEstimateShareText(
                                    title = quoteTitle,
                                    karat = selectedKarat,
                                    netGrams = netGrams,
                                    goldCostPkr = goldCostPkr,
                                    wastagePkr = wastagePkr,
                                    makingChargesPkr = makingChargesPkr,
                                    grandTotalPkr = grandTotalPkr
                                )
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Hashmat Zargari House Estimate"))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                item {
                    CalculatorInputSection(
                        selectedKarat = selectedKarat,
                        onSelectKarat = {
                            selectedKarat = it
                            quoteTitle = "${it.shortLabel} Gold Estimate"
                            savedBannerVisible = false
                        },
                        rates = rates,
                        quoteTitle = quoteTitle,
                        onQuoteTitleChange = { quoteTitle = it },
                        gramsText = gramsText,
                        onGramsChange = ::syncFromGrams,
                        tolaText = tolaText,
                        mashaText = mashaText,
                        rattiText = rattiText,
                        onTolaChange = { syncFromTolaMashaRatti(it, mashaText, rattiText) },
                        onMashaChange = { syncFromTolaMashaRatti(tolaText, it, rattiText) },
                        onRattiChange = { syncFromTolaMashaRatti(tolaText, mashaText, it) },
                        stoneDeductionText = stoneDeductionText,
                        onStoneChange = {
                            stoneDeductionText = it
                            savedBannerVisible = false
                        },
                        wastagePercent = wastagePercent,
                        onWastageChange = {
                            wastagePercent = it
                            savedBannerVisible = false
                        },
                        makingMode = makingMode,
                        onMakingModeChange = {
                            makingMode = it
                            savedBannerVisible = false
                        },
                        makingInputText = makingInputText,
                        onMakingInputChange = {
                            makingInputText = it
                            savedBannerVisible = false
                        }
                    )
                }

                item {
                    EstimateReceiptCard(
                        quoteTitle = quoteTitle,
                        selectedKarat = selectedKarat,
                        rates = rates,
                        grossGrams = grossGrams,
                        stoneGrams = stoneGrams,
                        netGrams = netGrams,
                        goldCostPkr = goldCostPkr,
                        wastagePercent = wastagePercent,
                        wastagePkr = wastagePkr,
                        makingChargesPkr = makingChargesPkr,
                        grandTotalPkr = grandTotalPkr,
                        savedBannerVisible = savedBannerVisible,
                        onSaveQuote = {
                            onSaveQuote(
                                SavedQuote(
                                    title = quoteTitle.ifBlank { "${selectedKarat.shortLabel} Gold Estimate" },
                                    karat = selectedKarat,
                                    netGrams = netGrams,
                                    grossGrams = grossGrams,
                                    makingChargesPkr = makingChargesPkr,
                                    wastagePkr = wastagePkr,
                                    goldCostPkr = goldCostPkr,
                                    totalPkr = grandTotalPkr
                                )
                            )
                            savedBannerVisible = true
                        },
                        onShareEstimate = {
                            val text = buildEstimateShareText(
                                title = quoteTitle,
                                karat = selectedKarat,
                                netGrams = netGrams,
                                goldCostPkr = goldCostPkr,
                                wastagePkr = wastagePkr,
                                makingChargesPkr = makingChargesPkr,
                                grandTotalPkr = grandTotalPkr
                            )
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Hashmat Zargari House Estimate"))
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun CalculatorInputSection(
    selectedKarat: KaratPurity,
    onSelectKarat: (KaratPurity) -> Unit,
    rates: DailyGoldRates?,
    quoteTitle: String,
    onQuoteTitleChange: (String) -> Unit,
    gramsText: String,
    onGramsChange: (String) -> Unit,
    tolaText: String,
    mashaText: String,
    rattiText: String,
    onTolaChange: (String) -> Unit,
    onMashaChange: (String) -> Unit,
    onRattiChange: (String) -> Unit,
    stoneDeductionText: String,
    onStoneChange: (String) -> Unit,
    wastagePercent: Float,
    onWastageChange: (Float) -> Unit,
    makingMode: MakingMode,
    onMakingModeChange: (MakingMode) -> Unit,
    makingInputText: String,
    onMakingInputChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("1. Select Karat Purity", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KaratPurity.entries.forEach { karat ->
                    KaratBadgeChip(
                        karat = karat,
                        selected = karat == selectedKarat,
                        onClick = { onSelectKarat(karat) },
                        modifier = Modifier.testTag("calc_karat_${karat.karat}k")
                    )
                }
            }
            if (rates != null) {
                Text(
                    text = "Active ${selectedKarat.shortLabel} Rate: ${formatPkr(rates.ratePerTola(selectedKarat))}/Tola (${formatPkr(rates.ratePerGram(selectedKarat))}/g)",
                    style = NumericTextStyle.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = quoteTitle,
                onValueChange = onQuoteTitleChange,
                label = { Text("Item / Customer Label") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("2. Weight (Grams or Tola / Masha / Ratti)", style = MaterialTheme.typography.titleSmall)

            OutlinedTextField(
                value = gramsText,
                onValueChange = { onGramsChange(it.filter { ch -> ch.isDigit() || ch == '.' }) },
                label = { Text("Gross Weight (Grams)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_grams_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = tolaText,
                    onValueChange = { onTolaChange(it.filter { ch -> ch.isDigit() || ch == '.' }) },
                    label = { Text("Tola") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("calc_tola_input")
                )
                OutlinedTextField(
                    value = mashaText,
                    onValueChange = { onMashaChange(it.filter { ch -> ch.isDigit() || ch == '.' }) },
                    label = { Text("Masha") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = rattiText,
                    onValueChange = { onRattiChange(it.filter { ch -> ch.isDigit() || ch == '.' }) },
                    label = { Text("Ratti") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = stoneDeductionText,
                onValueChange = { onStoneChange(it.filter { ch -> ch.isDigit() || ch == '.' }) },
                label = { Text("Stone / Nagina Deduction (Grams)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("3. Wastage / Kaat", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${wastagePercent.roundToInt()}%",
                        style = NumericTextStyle.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = wastagePercent,
                    onValueChange = onWastageChange,
                    valueRange = 0f..15f,
                    steps = 14
                )
            }

            Text("4. Making Charges (Mazdoori)", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MakingMode.entries.forEach { mode ->
                    FilterChip(
                        selected = mode == makingMode,
                        onClick = { onMakingModeChange(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }
            OutlinedTextField(
                value = makingInputText,
                onValueChange = { onMakingInputChange(it.filter { ch -> ch.isDigit() || ch == '.' }) },
                label = { Text("Making Amount (PKR ${makingMode.label})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_making_input")
            )
        }
    }
}

@Composable
private fun EstimateReceiptCard(
    quoteTitle: String,
    selectedKarat: KaratPurity,
    rates: DailyGoldRates?,
    grossGrams: Double,
    stoneGrams: Double,
    netGrams: Double,
    goldCostPkr: Double,
    wastagePercent: Float,
    wastagePkr: Double,
    makingChargesPkr: Double,
    grandTotalPkr: Double,
    savedBannerVisible: Boolean,
    onSaveQuote: () -> Unit,
    onShareEstimate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("estimate_receipt_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "HASHMAT ZARGARI HOUSE ESTIMATE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = quoteTitle.ifBlank { "${selectedKarat.shortLabel} Gold Estimate" },
                        style = MaterialTheme.typography.titleMedium
                    )
                }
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
                        text = "Net Gold: ${formatGrams(netGrams)} (${formatTolaDecimal(netGrams)})",
                        style = NumericTextStyle.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = gramsToTolaMashaRattiText(netGrams),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (stoneGrams > 0.0) {
                        Text(
                            text = "Gross ${formatGrams(grossGrams)} - Stones ${formatGrams(stoneGrams)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            ReceiptLineItem("Purity Standard", selectedKarat.label)
            if (rates != null) {
                ReceiptLineItem("Rate (${selectedKarat.shortLabel}/g)", formatPkr(rates.ratePerGram(selectedKarat)))
            }
            ReceiptLineItem("Pure Gold Value", formatPkr(goldCostPkr))
            ReceiptLineItem("Wastage / Kaat (${wastagePercent.roundToInt()}%)", formatPkr(wastagePkr))
            ReceiptLineItem("Making (Mazdoori)", formatPkr(makingChargesPkr))

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ESTIMATED TOTAL",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = formatPkr(grandTotalPkr),
                    style = NumericTextStyle.copy(
                        fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("calc_total_pkr")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSaveQuote,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_quote_button")
                ) {
                    Icon(
                        imageVector = if (savedBannerVisible) Icons.Filled.Check else Icons.Filled.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (savedBannerVisible) "Saved" else "Save Quote")
                }
                OutlinedButton(
                    onClick = onShareEstimate,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("share_quote_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share")
                }
            }
        }
    }
}

@Composable
private fun ReceiptLineItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = NumericTextStyle.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun buildEstimateShareText(
    title: String,
    karat: KaratPurity,
    netGrams: Double,
    goldCostPkr: Double,
    wastagePkr: Double,
    makingChargesPkr: Double,
    grandTotalPkr: Double
): String {
    return buildString {
        appendLine("HASHMAT ZARGARI HOUSE - Gold Estimate")
        appendLine("Item: $title (${karat.shortLabel})")
        appendLine("Net Weight: ${formatGrams(netGrams)} (${gramsToTolaMashaRattiText(netGrams)})")
        appendLine("Gold Value: ${formatPkr(goldCostPkr)}")
        appendLine("Wastage / Kaat: ${formatPkr(wastagePkr)}")
        appendLine("Making (Mazdoori): ${formatPkr(makingChargesPkr)}")
        appendLine("--------------------------------")
        append("Total Payable: ${formatPkr(grandTotalPkr)}")
    }
}
