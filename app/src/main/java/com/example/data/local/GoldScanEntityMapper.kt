package com.example.data.local

import com.example.model.GoldScanResult
import com.example.model.KaratPurity

object GoldScanEntityMapper {
    fun toEntity(result: GoldScanResult): ScanHistoryEntity = ScanHistoryEntity(
        detectedKarat = result.detectedKarat.karat,
        confidencePercent = result.confidencePercent,
        goldCoveragePercent = result.goldCoveragePercent,
        warmthHueDegrees = result.warmthHueDegrees,
        lusterScore = result.lusterScore,
        hallmarkHint = result.hallmarkHint,
        analysisSummary = result.analysisSummary,
        isGoldDetected = result.isGoldDetected,
        targetFilter = result.targetFilter,
        imageUriString = result.imageUriString,
        timestampMillis = result.timestampMillis
    )

    fun fromEntity(entity: ScanHistoryEntity): GoldScanResult = GoldScanResult(
        id = entity.id,
        detectedKarat = KaratPurity.entries.firstOrNull { it.karat == entity.detectedKarat } ?: KaratPurity.K21,
        confidencePercent = entity.confidencePercent,
        goldCoveragePercent = entity.goldCoveragePercent,
        warmthHueDegrees = entity.warmthHueDegrees,
        lusterScore = entity.lusterScore,
        hallmarkHint = entity.hallmarkHint,
        analysisSummary = entity.analysisSummary,
        isGoldDetected = entity.isGoldDetected,
        targetFilter = entity.targetFilter,
        imageUriString = entity.imageUriString,
        timestampMillis = entity.timestampMillis
    )
}
