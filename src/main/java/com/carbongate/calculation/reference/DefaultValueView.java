package com.carbongate.calculation.reference;

import com.carbongate.calculation.engine.ProductCategory;

import java.math.BigDecimal;

/** API payload returning the EU default emission value together with the year's mark-up. */
public record DefaultValueView(
        String cnCode,
        String productDescription,
        ProductCategory category,
        String countryCode,
        int year,
        BigDecimal directSee,
        BigDecimal indirectSee,
        BigDecimal cbamRelevantSee,
        BigDecimal markupRate,
        BigDecimal markedUpDirectSee,
        BigDecimal markedUpIndirectSee,
        BigDecimal markedUpCbamRelevantSee,
        String tableVersion,
        String source) {
}
