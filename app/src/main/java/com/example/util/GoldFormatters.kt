package com.example.util

import com.example.model.DailyGoldRates
import com.example.model.KaratPurity
import com.example.model.WeightUnit
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val pkrNumberFormat: NumberFormat by lazy {
    NumberFormat.getNumberInstance(Locale("en", "US")).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }
}

private val decimalFormat: NumberFormat by lazy {
    NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 2
    }
}

fun formatPkr(amount: Double): String {
    val rounded = amount.roundToLong()
    return "Rs. ${pkrNumberFormat.format(rounded)}"
}

fun formatPkrCompact(amount: Double): String {
    val rounded = amount.roundToLong()
    return if (rounded >= 100000) {
        String.format(Locale.US, "Rs. %.1fk", rounded / 1000.0)
    } else {
        "Rs. ${pkrNumberFormat.format(rounded)}"
    }
}

fun formatUsd(amount: Double): String = "$${decimalFormat.format(amount)}"

fun formatGrams(grams: Double): String = "${decimalFormat.format(grams)} g"

fun formatTolaDecimal(grams: Double): String {
    val tolas = grams / WeightUnit.TOLA.gramsPerUnit
    return String.format(Locale.US, "%.3f Tola", tolas)
}

fun gramsToTolaMashaRattiText(grams: Double): String {
    if (grams <= 0.0) return "0 Tola • 0 Masha • 0 Ratti"
    val totalRatti = (grams / WeightUnit.RATTI.gramsPerUnit).roundToInt().coerceAtLeast(0)
    val tola = totalRatti / 96
    val remAfterTola = totalRatti % 96
    val masha = remAfterTola / 8
    val ratti = remAfterTola % 8
    return "$tola Tola • $masha Masha • $ratti Ratti"
}

fun tolaMashaRattiToGrams(tola: Double, masha: Double, ratti: Double): Double {
    val totalGrams = (tola * WeightUnit.TOLA.gramsPerUnit) +
        (masha * WeightUnit.MASHA.gramsPerUnit) +
        (ratti * WeightUnit.RATTI.gramsPerUnit)
    return (totalGrams * 1000.0).roundToLong() / 1000.0
}

fun splitGramsToTolaMashaRatti(grams: Double): Triple<Int, Int, Int> {
    if (grams <= 0.0) return Triple(0, 0, 0)
    val totalRatti = (grams / WeightUnit.RATTI.gramsPerUnit).roundToInt().coerceAtLeast(0)
    val tola = floor(totalRatti / 96.0).toInt()
    val rem = totalRatti % 96
    val masha = rem / 8
    val ratti = rem % 8
    return Triple(tola, masha, ratti)
}

fun formatDateTime(millis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
    return sdf.format(Date(millis))
}

fun formatShortTime(millis: Long): String {
    val sdf = SimpleDateFormat("hh:mm a", Locale.US)
    return sdf.format(Date(millis))
}

fun buildDailyRateShareText(rates: DailyGoldRates): String {
    return buildString {
        appendLine("HASHMAT ZARGARI HOUSE - Daily Pakistan Gold Rates")
        appendLine("Market: ${rates.city.marketName}")
        appendLine("Updated: ${formatDateTime(rates.updatedAtMillis)}")
        appendLine("--------------------------------")
        appendLine("24K Pure Gold: ${formatPkr(rates.ratePerTola(KaratPurity.K24))} / Tola | ${formatPkr(rates.ratePer10Grams(KaratPurity.K24))} / 10g")
        appendLine("22K Gold: ${formatPkr(rates.ratePerTola(KaratPurity.K22))} / Tola | ${formatPkr(rates.ratePer10Grams(KaratPurity.K22))} / 10g")
        appendLine("21K Bridal Gold: ${formatPkr(rates.ratePerTola(KaratPurity.K21))} / Tola | ${formatPkr(rates.ratePer10Grams(KaratPurity.K21))} / 10g")
        appendLine("18K Gold: ${formatPkr(rates.ratePerTola(KaratPurity.K18))} / Tola | ${formatPkr(rates.ratePer10Grams(KaratPurity.K18))} / 10g")
        appendLine("--------------------------------")
        append("Spot XAU: ${formatUsd(rates.xauUsdPerOunce)}/oz | USD/PKR: ${String.format(Locale.US, "%.2f", rates.usdToPkr)}")
    }
}
