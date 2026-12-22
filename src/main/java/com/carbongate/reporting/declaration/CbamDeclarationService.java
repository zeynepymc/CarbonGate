package com.carbongate.reporting.declaration;

import com.carbongate.calculation.engine.EmissionCalculator;
import com.carbongate.common.error.BusinessRuleException;
import com.carbongate.common.tenant.TenantContext;
import com.carbongate.reporting.carbonprice.CarbonPriceDtos.CarbonPriceResponse;
import com.carbongate.reporting.carbonprice.CarbonPriceRecord;
import com.carbongate.reporting.carbonprice.CarbonPriceRepository;
import com.carbongate.reporting.declaration.CbamDeclarationReport.CnCodeSummary;
import com.carbongate.reporting.declaration.CbamDeclarationReport.VerifiedGoodItem;
import com.carbongate.verification.domain.EmissionSnapshot;
import com.carbongate.verification.repository.EmissionSnapshotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CbamDeclarationService {

    private final TenantContext tenant;
    private final EmissionSnapshotRepository snapshots;
    private final CarbonPriceRepository carbonPrices;

    public CbamDeclarationService(TenantContext tenant,
                                  EmissionSnapshotRepository snapshots,
                                  CarbonPriceRepository carbonPrices) {
        this.tenant = tenant;
        this.snapshots = snapshots;
        this.carbonPrices = carbonPrices;
    }

    public CbamDeclarationReport generate(int year, BigDecimal certificatePriceEur) {
        if (year < 2023 || year > 2100) {
            throw new BusinessRuleException("year must be between 2023 and 2100");
        }
        if (certificatePriceEur != null && certificatePriceEur.signum() <= 0) {
            throw new BusinessRuleException("certificatePriceEur must be positive");
        }

        UUID companyId = tenant.currentCompanyId();
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);

        List<EmissionSnapshot> verifiedSnapshots = snapshots
                .findAllByProducerCompanyIdAndPeriodEndBetweenOrderByPeriodStartAsc(companyId, start, end);
        List<CarbonPriceRecord> cpRecords = carbonPrices
                .findAllByCompanyIdAndReportingYearOrderByCreatedAtAsc(companyId, year);

        BigDecimal totalQuantity = BigDecimal.ZERO;
        BigDecimal totalEmbedded = BigDecimal.ZERO;
        for (EmissionSnapshot s : verifiedSnapshots) {
            totalQuantity = totalQuantity.add(s.getQuantityTonnes());
            totalEmbedded = totalEmbedded.add(s.getEmbeddedCbamRelevant());
        }
        totalQuantity = scaleTotal(totalQuantity);
        totalEmbedded = scaleTotal(totalEmbedded);

        BigDecimal totalCarbonPrice = cpRecords.stream()
                .map(CarbonPriceRecord::getEffectiveAmountPaidEur)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal deduction = null;
        BigDecimal netCertificates = totalEmbedded;
        if (certificatePriceEur != null) {
            deduction = totalCarbonPrice.divide(certificatePriceEur, EmissionCalculator.TOTAL_SCALE, RoundingMode.HALF_UP);
            netCertificates = totalEmbedded.subtract(deduction).max(BigDecimal.ZERO);
        }

        List<CnCodeSummary> goodsByCnCode = summarizeByCnCode(verifiedSnapshots);
        List<VerifiedGoodItem> items = verifiedSnapshots.stream().map(this::toItem).toList();
        List<CarbonPriceResponse> cpViews = cpRecords.stream().map(CarbonPriceResponse::from).toList();

        return new CbamDeclarationReport(
                year,
                companyId,
                Instant.now(),
                verifiedSnapshots.size(),
                totalQuantity,
                totalEmbedded,
                totalCarbonPrice,
                certificatePriceEur == null ? null : certificatePriceEur.setScale(2, RoundingMode.HALF_UP),
                deduction,
                scaleTotal(netCertificates),
                goodsByCnCode,
                items,
                cpViews);
    }

    private List<CnCodeSummary> summarizeByCnCode(List<EmissionSnapshot> verifiedSnapshots) {
        Map<String, List<EmissionSnapshot>> grouped = verifiedSnapshots.stream()
                .collect(Collectors.groupingBy(
                        EmissionSnapshot::getCnCode,
                        TreeMap::new,
                        Collectors.toList()));

        return grouped.entrySet().stream()
                .map(e -> buildGroupSummary(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(CnCodeSummary::cnCode))
                .toList();
    }

    private static CnCodeSummary buildGroupSummary(String cnCode, List<EmissionSnapshot> group) {
        BigDecimal qtySum = BigDecimal.ZERO;
        BigDecimal directWeightedSum = BigDecimal.ZERO;
        BigDecimal indirectWeightedSum = BigDecimal.ZERO;
        BigDecimal relevantWeightedSum = BigDecimal.ZERO;
        BigDecimal embeddedSum = BigDecimal.ZERO;

        for (EmissionSnapshot s : group) {
            BigDecimal q = s.getQuantityTonnes();
            qtySum = qtySum.add(q);
            directWeightedSum = directWeightedSum.add(s.getSpecificDirect().multiply(q));
            indirectWeightedSum = indirectWeightedSum.add(s.getSpecificIndirect().multiply(q));
            relevantWeightedSum = relevantWeightedSum.add(s.getSpecificCbamRelevant().multiply(q));
            embeddedSum = embeddedSum.add(s.getEmbeddedCbamRelevant());
        }

        return new CnCodeSummary(
                cnCode,
                group.get(0).getProductCategory(),
                group.size(),
                scaleTotal(qtySum),
                weightedAverage(directWeightedSum, qtySum),
                weightedAverage(indirectWeightedSum, qtySum),
                weightedAverage(relevantWeightedSum, qtySum),
                scaleTotal(embeddedSum));
    }

    private VerifiedGoodItem toItem(EmissionSnapshot s) {
        return new VerifiedGoodItem(
                s.getId(),
                s.getBatchId(),
                s.getInstallationId(),
                s.getCnCode(),
                s.getProductCategory(),
                s.getQuantityTonnes(),
                s.getPeriodStart(),
                s.getPeriodEnd(),
                s.getSpecificDirect(),
                s.getSpecificIndirect(),
                s.getSpecificCbamRelevant(),
                s.getEmbeddedCbamRelevant(),
                s.getVerifierName(),
                s.getAccreditationId(),
                s.getContentHash(),
                s.getLockedAt());
    }

    private static BigDecimal scaleTotal(BigDecimal value) {
        return value.setScale(EmissionCalculator.TOTAL_SCALE, RoundingMode.HALF_UP);
    }

    private static BigDecimal weightedAverage(BigDecimal numerator, BigDecimal denominator) {
        if (denominator.signum() == 0) {
            return BigDecimal.ZERO.setScale(EmissionCalculator.SPECIFIC_SCALE, RoundingMode.HALF_UP);
        }
        return numerator.divide(denominator, EmissionCalculator.SPECIFIC_SCALE, RoundingMode.HALF_UP);
    }
}
