package com.carbongate.calculation.engine;

import java.math.BigDecimal;
import java.util.List;

/**
 * Result of an embedded-emissions calculation for one batch.
 * Totals are in tCO2e, specific values in tCO2e per tonne of product.
 */
public record EmissionResult(
        ProductCategory category,
        BigDecimal producedTonnes,
        BigDecimal directEmissions,
        BigDecimal indirectEmissions,
        BigDecimal precursorDirectEmissions,
        BigDecimal precursorIndirectEmissions,
        BigDecimal specificDirect,
        BigDecimal specificIndirect,
        BigDecimal specificTotal,
        BigDecimal specificCbamRelevant,
        BigDecimal embeddedCbamRelevant,
        List<StreamEmission> streams) {

    /** Emissions of one source stream, for the breakdown view. */
    public record StreamEmission(String name, String type, BigDecimal emissions) {
    }
}
