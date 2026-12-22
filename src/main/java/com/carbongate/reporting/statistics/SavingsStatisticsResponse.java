package com.carbongate.reporting.statistics;

import com.carbongate.calculation.engine.ProductCategory;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Aggregated comparison between actual embedded emissions and marked-up EU defaults. */
public record SavingsStatisticsResponse(
        Integer year,
        boolean verifiedOnly,
        int batchCount,
        int verifiedBatchCount,
        BigDecimal totalQuantityTonnes,
        BigDecimal totalActualEmbeddedTco2e,
        BigDecimal totalDefaultEmbeddedTco2e,
        BigDecimal totalCertificatesSaved,
        BigDecimal averageSavingPercent,
        BigDecimal certificatePriceEur,
        BigDecimal totalEstimatedSavingEur,
        BigDecimal totalCarbonPricePaidEur,
        List<InstallationSavings> byInstallation,
        List<CnCodeSavings> byCnCode) {

    public record InstallationSavings(
            UUID installationId,
            String installationName,
            int batchCount,
            BigDecimal totalQuantityTonnes,
            BigDecimal actualEmbeddedTco2e,
            BigDecimal defaultEmbeddedTco2e,
            BigDecimal certificatesSaved,
            BigDecimal savingPercent,
            BigDecimal weightedEmissionIntensity) {
    }

    public record CnCodeSavings(
            String cnCode,
            ProductCategory category,
            int batchCount,
            BigDecimal totalQuantityTonnes,
            BigDecimal actualEmbeddedTco2e,
            BigDecimal defaultEmbeddedTco2e,
            BigDecimal certificatesSaved,
            BigDecimal savingPercent) {
    }
}
