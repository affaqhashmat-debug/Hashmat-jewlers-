package com.example.model

import kotlin.math.roundToLong

enum class KaratPurity(
    val karat: Int,
    val label: String,
    val shortLabel: String,
    val purityRatio: Double,
    val hallmarkStamp: String,
    val densityRangeText: String,
    val minDensity: Double,
    val maxDensity: Double,
    val summary: String
) {
    K24(
        karat = 24,
        label = "24 Karat (Pure Bullion)",
        shortLabel = "24K",
        purityRatio = 0.999,
        hallmarkStamp = "999 / 24K",
        densityRangeText = "19.10 - 19.32 g/cm3",
        minDensity = 18.80,
        maxDensity = 19.45,
        summary = "Purest bullion gold with deep rich yellow tone, soft malleability, ideal for biscuits, bars & investment."
    ),
    K22(
        karat = 22,
        label = "22 Karat (Standard Jewel)",
        shortLabel = "22K",
        purityRatio = 22.0 / 24.0,
        hallmarkStamp = "916 / 22K",
        densityRangeText = "17.45 - 17.90 g/cm3",
        minDensity = 17.35,
        maxDensity = 18.79,
        summary = "91.6% fine gold alloyed for strength; popular across traditional bridal bangles & heavy necklaces."
    ),
    K21(
        karat = 21,
        label = "21 Karat (Pakistani Bridal)",
        shortLabel = "21K",
        purityRatio = 21.0 / 24.0,
        hallmarkStamp = "875 / 21K",
        densityRangeText = "16.85 - 17.34 g/cm3",
        minDensity = 16.50,
        maxDensity = 17.34,
        summary = "87.5% gold standard favored in Pakistani & Arabic jewelry for warm luster and durable stone setting."
    ),
    K18(
        karat = 18,
        label = "18 Karat (Diamond Setting)",
        shortLabel = "18K",
        purityRatio = 18.0 / 24.0,
        hallmarkStamp = "750 / 18K",
        densityRangeText = "15.10 - 15.80 g/cm3",
        minDensity = 14.50,
        maxDensity = 16.49,
        summary = "75.0% gold mixed with harder metals; ideal for diamond rings, modern chains, and daily wear."
    )
}

enum class WeightUnit(
    val label: String,
    val shortLabel: String,
    val gramsPerUnit: Double
) {
    TOLA("Per Tola (11.664g)", "Tola", 11.6638038),
    TEN_GRAMS("Per 10 Grams", "10g", 10.0),
    GRAM("Per Gram", "1g", 1.0),
    MASHA("Per Masha", "Masha", 11.6638038 / 12.0),
    RATTI("Per Ratti", "Ratti", 11.6638038 / 96.0)
}

enum class PakistanCity(
    val displayName: String,
    val marketName: String,
    val spreadPkrPerTola: Double
) {
    KARACHI("Karachi", "Karachi Sarafa Market", 0.0),
    LAHORE("Lahore", "Lahore Rang Mahal", 350.0),
    ISLAMABAD("Islamabad", "Islamabad Bullion Hub", 400.0),
    RAWALPINDI("Rawalpindi", "Sarafa Bazaar Pindi", 300.0),
    MULTAN("Multan", "Multan Gold Market", 250.0),
    PESHAWAR("Peshawar", "Peshawar Ander Shehr", 450.0),
    FAISALABAD("Faisalabad", "Faisalabad Sarafa", 250.0),
    QUETTA("Quetta", "Quetta Bullion Center", 500.0)
}

data class DailyGoldRates(
    val rate24kPerTolaPkr: Double,
    val xauUsdPerOunce: Double,
    val usdToPkr: Double,
    val dailyChange24kPkr: Double,
    val dailyChangePercent: Double,
    val sourceLabel: String,
    val isLive: Boolean,
    val isCustomShopRate: Boolean = false,
    val city: PakistanCity = PakistanCity.KARACHI,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    private val base24kTolaWithCity: Double
        get() = rate24kPerTolaPkr + if (isCustomShopRate) 0.0 else city.spreadPkrPerTola

    fun rateFor(karat: KaratPurity, unit: WeightUnit): Double {
        val ratePerTola24k = base24kTolaWithCity
        val ratePerGram24k = ratePerTola24k / WeightUnit.TOLA.gramsPerUnit
        val purityAdjusted = if (karat == KaratPurity.K24) {
            ratePerGram24k
        } else {
            ratePerGram24k * karat.purityRatio
        }
        return (purityAdjusted * unit.gramsPerUnit).roundToLong().toDouble()
    }

    fun ratePerTola(karat: KaratPurity): Double = rateFor(karat, WeightUnit.TOLA)
    fun ratePer10Grams(karat: KaratPurity): Double = rateFor(karat, WeightUnit.TEN_GRAMS)
    fun ratePerGram(karat: KaratPurity): Double = rateFor(karat, WeightUnit.GRAM)

    fun rawa24kPerTola(): Double = (ratePerTola(KaratPurity.K24) * 0.995).roundToLong().toDouble()
}

data class HistoricalRatePoint(
    val dayLabel: String,
    val rate24kTolaPkr: Double
)

enum class JewelryCategory(val label: String) {
    ALL("All"),
    BANGLES("Bangles"),
    NECKLACE("Necklace"),
    RINGS("Rings"),
    EARRINGS("Earrings")
}

enum class JewelryCollection(val label: String, val tagline: String) {
    SHAHI_BRIDAL("Shahi Bridal", "Heirloom Pakistani wedding haar, polki & heavy sets"),
    ZARGARI_HERITAGE("Zargari Heritage", "Hand-carved kangan, jhumkas & traditional filigree"),
    RICH_IN_GOLD("Rich in Gold", "Warm 21K & 22K everyday bangles, baliyaan & chains"),
    NOOR_SOLITAIRE("Noor Solitaire", "Refined 18K & 21K engagement rings & tops")
}

data class GoldDesignItem(
    val id: String,
    val sku: String,
    val name: String,
    val traditionalTitle: String,
    val category: JewelryCategory,
    val collection: JewelryCollection,
    val karat: KaratPurity,
    val weightGrams: Double,
    val makingPerGramPkr: Double,
    val wastagePercent: Float,
    val craftDetails: String,
    val stoneAccent: String,
    val availableSizes: String,
    val isBridalFeatured: Boolean = false
) {
    fun calculatePricing(rates: DailyGoldRates): DesignPriceBreakdown {
        val ratePerGram = rates.ratePerGram(karat)
        val goldCost = weightGrams * ratePerGram
        val wastagePkr = goldCost * (wastagePercent / 100.0)
        val makingPkr = weightGrams * makingPerGramPkr
        val totalPkr = (goldCost + wastagePkr + makingPkr).roundToLong().toDouble()
        return DesignPriceBreakdown(
            goldCostPkr = goldCost,
            wastagePkr = wastagePkr,
            makingPkr = makingPkr,
            totalPkr = totalPkr
        )
    }
}

data class DesignPriceBreakdown(
    val goldCostPkr: Double,
    val wastagePkr: Double,
    val makingPkr: Double,
    val totalPkr: Double
)

data class CalculatorPrefill(
    val requestId: Long = System.currentTimeMillis(),
    val title: String,
    val karat: KaratPurity,
    val weightGrams: Double,
    val wastagePercent: Float,
    val makingPerGramPkr: Double
)

data class BespokeOrderInquiry(
    val id: Long = 0L,
    val designName: String,
    val sku: String,
    val karat: KaratPurity,
    val estimatedTotalPkr: Double,
    val customerName: String,
    val customerPhone: String,
    val preferredCity: PakistanCity,
    val sizeOrNotes: String,
    val visitType: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class GoldScanResult(
    val id: Long = 0L,
    val detectedKarat: KaratPurity,
    val confidencePercent: Int,
    val goldCoveragePercent: Int,
    val warmthHueDegrees: Float,
    val lusterScore: Int,
    val hallmarkHint: String,
    val analysisSummary: String,
    val isGoldDetected: Boolean,
    val targetFilter: String = "Auto (24K / 21K)",
    val imageUriString: String? = null,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class SavedQuote(
    val id: Long = 0L,
    val title: String,
    val karat: KaratPurity,
    val netGrams: Double,
    val grossGrams: Double,
    val makingChargesPkr: Double,
    val wastagePkr: Double,
    val goldCostPkr: Double,
    val totalPkr: Double,
    val createdAtMillis: Long = System.currentTimeMillis()
)

enum class AppDestination(val label: String) {
    RATES("Rates"),
    DESIGNS("Designs"),
    SCANNER("Scanner"),
    CALCULATOR("Calc"),
    FACILITIES("House")
}

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    DARK("Luxury Dark"),
    LIGHT("Ivory Light")
}
