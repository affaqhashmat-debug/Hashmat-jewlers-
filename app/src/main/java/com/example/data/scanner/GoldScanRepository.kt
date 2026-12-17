package com.example.data.scanner

import android.graphics.Bitmap
import android.graphics.Color
import com.example.model.GoldScanResult
import com.example.model.KaratPurity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

interface GoldScanRepository {
    suspend fun analyzeGoldBitmap(
        bitmap: Bitmap,
        targetMode: String,
        imageUriString: String? = null
    ): GoldScanResult
}

/**
 * On-device optical gold hue & metallic luster analyzer.
 * Evaluates center-weighted pixel HSV profiles (gold saturation, yellow-to-copper hue warmth,
 * and specular highlight variance) to estimate 24K vs 22K vs 21K vs 18K tone.
 */
class LocalOpticalGoldScanner : GoldScanRepository {

    override suspend fun analyzeGoldBitmap(
        bitmap: Bitmap,
        targetMode: String,
        imageUriString: String?
    ): GoldScanResult = withContext(Dispatchers.Default) {
        val scaled = Bitmap.createScaledBitmap(bitmap, 160, 160, true)
        val hsv = FloatArray(3)

        var totalSampled = 0
        var goldLikePixels = 0
        var hueSum = 0.0
        var satSum = 0.0
        var valSum = 0.0
        var brightHighlights = 0
        val satValues = ArrayList<Float>(4096)

        // Focus slightly more on center 80% region where jewelry/bullion is framed
        for (y in 16 until 144 step 2) {
            for (x in 16 until 144 step 2) {
                val pixel = scaled.getPixel(x, y)
                Color.colorToHSV(pixel, hsv)
                val hue = hsv[0]
                val sat = hsv[1]
                val value = hsv[2]
                totalSampled++

                // Gold spectral range: warm amber-yellow to light brass (hue 20°..58°, non-black, non-gray)
                val isMetallicGoldTone = hue in 18f..60f && sat >= 0.18f && value >= 0.22f
                if (isMetallicGoldTone) {
                    goldLikePixels++
                    hueSum += hue
                    satSum += sat
                    valSum += value
                    satValues.add(sat)
                    if (value > 0.80f && sat < 0.45f) {
                        brightHighlights++
                    }
                }
            }
        }

        val coveragePercent = ((goldLikePixels.toDouble() / totalSampled.coerceAtLeast(1)) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)

        if (goldLikePixels < 45 || coveragePercent < 3) {
            return@withContext GoldScanResult(
                detectedKarat = KaratPurity.K21,
                confidencePercent = 32,
                goldCoveragePercent = coveragePercent,
                warmthHueDegrees = 0f,
                lusterScore = 20,
                hallmarkHint = "No clear gold surface detected",
                analysisSummary = "Minimal metallic gold tone detected in frame ($coveragePercent% coverage). Place the 24K or 21K piece under bright neutral lighting inside the reticle and avoid dark shadows.",
                isGoldDetected = false,
                targetFilter = targetMode,
                imageUriString = imageUriString
            )
        }

        val avgHue = (hueSum / goldLikePixels).toFloat()
        val avgSat = (satSum / goldLikePixels).toFloat()
        val avgVal = (valSum / goldLikePixels).toFloat()
        val highlightRatio = brightHighlights.toFloat() / goldLikePixels.toFloat()

        // Luster / metallic contrast score from saturation variance + specular highlights
        var varianceSum = 0.0
        for (s in satValues) {
            val diff = s - avgSat
            varianceSum += diff * diff
        }
        val satStdDev = sqrt(varianceSum / satValues.size.coerceAtLeast(1)).toFloat()
        val lusterScore = ((satStdDev * 160f) + (highlightRatio * 140f) + (avgVal * 45f))
            .roundToInt()
            .coerceIn(28, 98)

        // Optical Karat Classification:
        // 24K pure gold exhibits deeper saturation (avgSat > 0.56) and rich golden yellow hue (~38..48°).
        // 22K exhibits moderately rich saturation (0.46..0.58) with slight warm copper shift.
        // 21K Pakistani/Arabic jewelry typically shows warm satin yellow-amber (sat 0.36..0.50, hue 33..45°).
        // 18K shows paler yellow or rosier alloy shift (sat < 0.36 or hue < 32°).
        val purityIndex = (avgSat * 0.72f) +
            ((1f - (abs(avgHue - 43f) / 25f).coerceIn(0f, 1f)) * 0.28f)

        val detected = when {
            targetMode.contains("24K vs 21K", ignoreCase = true) -> {
                if (purityIndex >= 0.55f) KaratPurity.K24 else KaratPurity.K21
            }
            purityIndex >= 0.62f -> KaratPurity.K24
            purityIndex >= 0.51f -> KaratPurity.K22
            purityIndex >= 0.39f -> KaratPurity.K21
            else -> KaratPurity.K18
        }

        val confidence = when {
            coveragePercent >= 35 && lusterScore >= 55 -> (72 + (purityIndex * 20)).roundToInt()
            coveragePercent >= 18 -> (60 + (purityIndex * 18)).roundToInt()
            else -> (48 + (purityIndex * 15)).roundToInt()
        }.coerceIn(45, 91)

        val hallmarkHint = when (detected) {
            KaratPurity.K24 -> "Look for 999 / 999.9 / 24K / Suisse / ARY stamp"
            KaratPurity.K22 -> "Look for 916 / 22K / KDM hallmark inside band"
            KaratPurity.K21 -> "Look for 875 / 21K / Hashmat hallmark on clasp"
            KaratPurity.K18 -> "Look for 750 / 18K stamp near setting"
        }

        val summary = buildString {
            append("Optical spectrum indicates ${detected.shortLabel} (${detected.hallmarkStamp}) tone. ")
            append("Gold surface coverage: $coveragePercent%, warm hue: ${avgHue.roundToInt()}°, ")
            append("saturation: ${(avgSat * 100).roundToInt()}%, metallic luster: $lusterScore/100. ")
            if (detected == KaratPurity.K24) {
                append("Deep saturated yellow profile aligns with pure 24K bullion.")
            } else if (detected == KaratPurity.K21) {
                append("Balanced warm amber-gold alloy profile aligns with 21K Pakistani jewelry.")
            } else {
                append("Alloy tone matches ${detected.shortLabel} jewelry standards.")
            }
        }

        GoldScanResult(
            detectedKarat = detected,
            confidencePercent = confidence,
            goldCoveragePercent = coveragePercent,
            warmthHueDegrees = avgHue,
            lusterScore = lusterScore,
            hallmarkHint = hallmarkHint,
            analysisSummary = summary,
            isGoldDetected = true,
            targetFilter = targetMode,
            imageUriString = imageUriString
        )
    }
}
