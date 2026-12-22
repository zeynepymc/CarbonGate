package com.carbongate.reporting.declaration;

import com.carbongate.calculation.engine.ProductCategory;
import com.carbongate.reporting.carbonprice.CarbonPriceDtos.CarbonPriceResponse;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Annual CBAM declaration export summarizing verified snapshots and carbon-price deductions. */
public record CbamDeclarationReport(
        int declarationYear,
        UUID companyId,
        Instant generatedAt,
        int verifiedGoodsCount,
        BigDecimal totalQuantityTonnes,
        BigDecimal totalEmbeddedEmissionsTco2e,
        BigDecimal totalCarbonPricePaidEur,
        BigDecimal certificatePriceEur,
        BigDecimal carbonPriceDeductionTco2e,
        BigDecimal netCbamCertificatesRequired,
        List<CnCodeSummary> goodsByCnCode,
        List<VerifiedGoodItem> items,
        List<CarbonPriceResponse> carbonPrices) {

    public record CnCodeSummary(
            String cnCode,
            ProductCategory category,
            int snapshotCount,
            BigDecimal totalQuantityTonnes,
            BigDecimal weightedSpecificDirect,
            BigDecimal weightedSpecificIndirect,
            BigDecimal weightedSpecificCbamRelevant,
            BigDecimal totalEmbeddedEmissionsTco2e) {
    }

    public record VerifiedGoodItem(
            UUID snapshotId,
            UUID batchId,
            UUID installationId,
            String cnCode,
            ProductCategory category,
            BigDecimal quantityTonnes,
            LocalDate periodStart,
            LocalDate periodEnd,
            BigDecimal specificDirect,
            BigDecimal specificIndirect,
            BigDecimal specificCbamRelevant,
            BigDecimal embeddedCbamRelevant,
            String verifierName,
            String accreditationId,
            String contentHash,
            Instant lockedAt) {
    }
}
