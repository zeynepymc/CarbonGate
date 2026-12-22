package com.carbongate.reporting.statistics;

import com.carbongate.calculation.engine.EmissionCalculator;
import com.carbongate.calculation.persistence.BatchCalculation;
import com.carbongate.calculation.persistence.BatchCalculationRepository;
import com.carbongate.common.error.BusinessRuleException;
import com.carbongate.common.tenant.TenantContext;
import com.carbongate.registry.domain.BatchStatus;
import com.carbongate.reporting.carbonprice.CarbonPriceRecord;
import com.carbongate.reporting.carbonprice.CarbonPriceRepository;
import com.carbongate.reporting.statistics.SavingsStatisticsResponse.CnCodeSavings;
import com.carbongate.reporting.statistics.SavingsStatisticsResponse.InstallationSavings;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SavingsStatisticsService {

    private final TenantContext tenant;
    private final BatchCalculationRepository calculations;
    private final CarbonPriceRepository carbonPrices;

    public SavingsStatisticsService(TenantContext tenant,
                                    BatchCalculationRepository calculations,
                                    CarbonPriceRepository carbonPrices) {
        this.tenant = tenant;
        this.calculations = calculations;
        this.carbonPrices = carbonPrices;
    }

    public SavingsStatisticsResponse summarize(Integer year, boolean verifiedOnly, BigDecimal certificatePriceEur) {
        if (certificatePriceEur != null && certificatePriceEur.signum() <= 0) {
            throw new BusinessRuleException("certificatePriceEur must be positive");
        }
        UUID companyId = tenant.currentCompanyId();

        List<BatchCalculation> filtered = calculations.findLatestPerBatchForCompany(companyId).stream()
                .filter(c -> year == null || c.getBatch().getPeriodEnd().getYear() == year)
                .filter(c -> !verifiedOnly || c.getBatch().getStatus() == BatchStatus.VERIFIED)
                .toList();

        int verifiedCount = 0;
        BigDecimal totalQty = BigDecimal.ZERO;
        BigDecimal totalActual = BigDecimal.ZERO;
        BigDecimal totalDefault = BigDecimal.ZERO;
        BigDecimal totalSaved = BigDecimal.ZERO;
        BigDecimal sumEstimatedEur = BigDecimal.ZERO;
        boolean anyPricePresent = false;

        for (BatchCalculation c : filtered) {
            if (c.getBatch().getStatus() == BatchStatus.VERIFIED) {
                verifiedCount++;
            }
            BigDecimal qty = c.getBatch().getQuantityTonnes();
            BigDecimal actual = actualEmbedded(c, qty);
            BigDecimal def = defaultEmbedded(c, qty, actual);
            BigDecimal saved = c.getCertificatesSaved() == null ? BigDecimal.ZERO : c.getCertificatesSaved();

            totalQty = totalQty.add(qty);
            totalActual = totalActual.add(actual);
            totalDefault = totalDefault.add(def);
            totalSaved = totalSaved.add(saved);

            if (c.getEstimatedSavingEur() != null) {
                sumEstimatedEur = sumEstimatedEur.add(c.getEstimatedSavingEur());
                anyPricePresent = true;
            }
        }

        totalQty = scaleTotal(totalQty);
        totalActual = scaleTotal(totalActual);
        totalDefault = scaleTotal(totalDefault);
        totalSaved = scaleTotal(totalSaved);

        BigDecimal totalEstimatedEur;
        if (certificatePriceEur != null) {
            totalEstimatedEur = totalSaved.multiply(certificatePriceEur).setScale(2, RoundingMode.HALF_UP);
        } else if (anyPricePresent) {
            totalEstimatedEur = sumEstimatedEur.setScale(2, RoundingMode.HALF_UP);
        } else {
            totalEstimatedEur = null;
        }

        List<CarbonPriceRecord> cpRecords = year == null
                ? carbonPrices.findAllByCompanyId(companyId)
                : carbonPrices.findAllByCompanyIdAndReportingYearOrderByCreatedAtAsc(companyId, year);
        BigDecimal totalCarbonPriceEur = cpRecords.stream()
                .map(CarbonPriceRecord::getEffectiveAmountPaidEur)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return new SavingsStatisticsResponse(
                year,
                verifiedOnly,
                filtered.size(),
                verifiedCount,
                totalQty,
                totalActual,
                totalDefault,
                totalSaved,
                savingPercent(totalSaved, totalDefault),
                certificatePriceEur == null ? null : certificatePriceEur.setScale(2, RoundingMode.HALF_UP),
                totalEstimatedEur,
                totalCarbonPriceEur,
                aggregateByInstallation(filtered),
                aggregateByCnCode(filtered));
    }

    private List<InstallationSavings> aggregateByInstallation(List<BatchCalculation> items) {
        Map<UUID, List<BatchCalculation>> grouped = items.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getBatch().getInstallation().getId(),
                        LinkedHashMap::new,
                        Collectors.toList()));

        return grouped.entrySet().stream()
                .map(e -> buildInstallationSavings(e.getKey(), e.getValue()))
                .sorted(Comparator.comparing(InstallationSavings::installationName))
                .toList();
    }

    private static InstallationSavings buildInstallationSavings(UUID id, List<BatchCalculation> group) {
        String name = group.get(0).getBatch().getInstallation().getName();
        BigDecimal qty = BigDecimal.ZERO;
        BigDecimal actual = BigDecimal.ZERO;
        BigDecimal def = BigDecimal.ZERO;
        BigDecimal saved = BigDecimal.ZERO;
        for (BatchCalculation c : group) {
            BigDecimal q = c.getBatch().getQuantityTonnes();
            BigDecimal a = actualEmbedded(c, q);
            qty = qty.add(q);
            actual = actual.add(a);
            def = def.add(defaultEmbedded(c, q, a));
            saved = saved.add(c.getCertificatesSaved() == null ? BigDecimal.ZERO : c.getCertificatesSaved());
        }
        BigDecimal scaledQty = scaleTotal(qty);
        BigDecimal scaledActual = scaleTotal(actual);
        BigDecimal scaledDef = scaleTotal(def);
        BigDecimal scaledSaved = scaleTotal(saved);
        BigDecimal intensity = scaledQty.signum() == 0
                ? BigDecimal.ZERO.setScale(EmissionCalculator.SPECIFIC_SCALE, RoundingMode.HALF_UP)
                : scaledActual.divide(scaledQty, EmissionCalculator.SPECIFIC_SCALE, RoundingMode.HALF_UP);

        return new InstallationSavings(
                id,
                name,
                group.size(),
                scaledQty,
                scaledActual,
                scaledDef,
                scaledSaved,
                savingPercent(scaledSaved, scaledDef),
                intensity);
    }

    private List<CnCodeSavings> aggregateByCnCode(List<BatchCalculation> items) {
        Map<String, List<BatchCalculation>> grouped = items.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getBatch().getProduct().getCnCode(),
                        TreeMap::new,
                        Collectors.toList()));

        return grouped.entrySet().stream()
                .map(e -> buildCnCodeSavings(e.getKey(), e.getValue()))
                .toList();
    }

    private static CnCodeSavings buildCnCodeSavings(String cnCode, List<BatchCalculation> group) {
        BigDecimal qty = BigDecimal.ZERO;
        BigDecimal actual = BigDecimal.ZERO;
        BigDecimal def = BigDecimal.ZERO;
        BigDecimal saved = BigDecimal.ZERO;
        for (BatchCalculation c : group) {
            BigDecimal q = c.getBatch().getQuantityTonnes();
            BigDecimal a = actualEmbedded(c, q);
            qty = qty.add(q);
            actual = actual.add(a);
            def = def.add(defaultEmbedded(c, q, a));
            saved = saved.add(c.getCertificatesSaved() == null ? BigDecimal.ZERO : c.getCertificatesSaved());
        }
        BigDecimal scaledDef = scaleTotal(def);
        BigDecimal scaledSaved = scaleTotal(saved);

        return new CnCodeSavings(
                cnCode,
                group.get(0).getBatch().getProduct().getCategory(),
                group.size(),
                scaleTotal(qty),
                scaleTotal(actual),
                scaledDef,
                scaledSaved,
                savingPercent(scaledSaved, scaledDef));
    }

    private static BigDecimal actualEmbedded(BatchCalculation c, BigDecimal qty) {
        return scaleTotal(c.getSpecificCbamRelevant().multiply(qty));
    }

    private static BigDecimal defaultEmbedded(BatchCalculation c, BigDecimal qty, BigDecimal actualFallback) {
        if (c.getMarkedUpDefaultSee() == null) {
            return actualFallback;
        }
        return scaleTotal(c.getMarkedUpDefaultSee().multiply(qty));
    }

    private static BigDecimal scaleTotal(BigDecimal value) {
        return value.setScale(EmissionCalculator.TOTAL_SCALE, RoundingMode.HALF_UP);
    }

    private static BigDecimal savingPercent(BigDecimal saved, BigDecimal defaultTotal) {
        if (defaultTotal.signum() == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return saved.multiply(BigDecimal.valueOf(100))
                .divide(defaultTotal, 2, RoundingMode.HALF_UP);
    }
}
