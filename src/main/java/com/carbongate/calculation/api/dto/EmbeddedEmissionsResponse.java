package com.carbongate.calculation.api.dto;

import com.carbongate.calculation.engine.DefaultValueComparator;
import com.carbongate.calculation.engine.EmissionResult;
import com.carbongate.calculation.engine.ProductCategory;
import com.carbongate.calculation.persistence.BatchCalculation;
import com.carbongate.registry.domain.BatchStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record EmbeddedEmissionsResponse(
        UUID calculationId,
        UUID batchId,
        int versionNumber,
        BatchStatus batchStatus,
        ProductCategory category,
        String cnCode,
        BigDecimal quantityTonnes,
        BigDecimal directEmissions,
        BigDecimal indirectEmissions,
        BigDecimal precursorDirectEmissions,
        BigDecimal precursorIndirectEmissions,
        BigDecimal specificDirect,
        BigDecimal specificIndirect,
        BigDecimal specificTotal,
        BigDecimal specificCbamRelevant,
        BigDecimal embeddedCbamRelevant,
        List<EmissionResult.StreamEmission> streams,
        DefaultComparisonView defaultComparison,
        Instant calculatedAt) {

    public record DefaultComparisonView(
            BigDecimal defaultDirectSee,
            BigDecimal defaultIndirectSee,
            BigDecimal defaultCbamRelevantSee,
            BigDecimal markupRate,
            BigDecimal markedUpDefaultSee,
            BigDecimal certificatesSaved,
            BigDecimal savedPercent,
            BigDecimal certificatePriceEur,
            BigDecimal estimatedSavingEur,
            DefaultValueComparator.Basis recommendedBasis,
            String tableVersion) {
    }

    public static EmbeddedEmissionsResponse from(BatchCalculation calc,
                                                 List<EmissionResult.StreamEmission> streams) {
        DefaultComparisonView comparison = calc.getMarkedUpDefaultSee() == null
                ? null
                : new DefaultComparisonView(
                        calc.getDefaultDirectSee(),
                        calc.getDefaultIndirectSee(),
                        calc.getDefaultCbamRelevantSee(),
                        calc.getMarkupRate(),
                        calc.getMarkedUpDefaultSee(),
                        calc.getCertificatesSaved(),
                        calc.getSavedPercent(),
                        calc.getCertificatePriceEur(),
                        calc.getEstimatedSavingEur(),
                        calc.getRecommendedBasis(),
                        calc.getDefaultTableVersion());

        return new EmbeddedEmissionsResponse(
                calc.getId(),
                calc.getBatch().getId(),
                calc.getVersionNumber(),
                calc.getBatch().getStatus(),
                calc.getBatch().getProduct().getCategory(),
                calc.getBatch().getProduct().getCnCode(),
                calc.getBatch().getQuantityTonnes(),
                calc.getDirectEmissions(),
                calc.getIndirectEmissions(),
                calc.getPrecursorDirectEmissions(),
                calc.getPrecursorIndirectEmissions(),
                calc.getSpecificDirect(),
                calc.getSpecificIndirect(),
                calc.getSpecificTotal(),
                calc.getSpecificCbamRelevant(),
                calc.getEmbeddedCbamRelevant(),
                streams,
                comparison,
                calc.getCalculatedAt());
    }
}
