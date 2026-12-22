package com.carbongate.calculation.reference;

import com.carbongate.calculation.engine.EmissionCalculator;
import com.carbongate.calculation.engine.ProductCategory;
import com.carbongate.common.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class CbamDefaultLookupService {

    private final CbamDefaultValueRepository defaultValueRepo;
    private final CbamMarkupRateRepository markupRateRepo;

    public CbamDefaultLookupService(CbamDefaultValueRepository defaultValueRepo,
                                    CbamMarkupRateRepository markupRateRepo) {
        this.defaultValueRepo = defaultValueRepo;
        this.markupRateRepo = markupRateRepo;
    }

    public DefaultValueView lookup(String cnCode, String country, int year) {
        String normalizedCn = cnCode.trim();
        String normalizedCountry = country.trim().toUpperCase(Locale.ROOT);

        CbamDefaultValue entry = defaultValueRepo
                .findEffectiveDefaults(normalizedCn, normalizedCountry, year)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NotFoundException(
                        "DefaultValue", normalizedCn + "/" + normalizedCountry + "/" + year));

        BigDecimal rate = markupRateRepo
                .findFirstByAppliesFromYearLessThanEqualOrderByAppliesFromYearDesc(year)
                .map(CbamMarkupRate::getRate)
                .orElse(BigDecimal.ZERO);

        ProductCategory category = entry.getProduct().getCategory();
        BigDecimal direct = scaleSee(entry.getDirectSee());
        BigDecimal indirect = scaleSee(entry.getIndirectSee());
        BigDecimal relevant = scaleSee(category.cbamRelevant(direct, indirect));
        BigDecimal factor = BigDecimal.ONE.add(rate);

        return new DefaultValueView(
                entry.getProduct().getCnCode(),
                entry.getProduct().getDescription(),
                category,
                entry.getCountryCode(),
                year,
                direct,
                indirect,
                relevant,
                rate.setScale(EmissionCalculator.SPECIFIC_SCALE, RoundingMode.HALF_UP),
                scaleSee(direct.multiply(factor)),
                scaleSee(indirect.multiply(factor)),
                scaleSee(relevant.multiply(factor)),
                entry.getTableVersion(),
                entry.getSource());
    }

    private static BigDecimal scaleSee(BigDecimal value) {
        return value.setScale(EmissionCalculator.SPECIFIC_SCALE, RoundingMode.HALF_UP);
    }
}
