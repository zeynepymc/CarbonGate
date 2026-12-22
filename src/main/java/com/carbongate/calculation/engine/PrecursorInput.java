package com.carbongate.calculation.engine;

import java.math.BigDecimal;

/**
 * A relevant precursor consumed by the process (e.g. pig iron or DRI for steel,
 * unwrought aluminium for aluminium products).
 *
 * @param name             precursor name
 * @param quantityTonnes   quantity consumed, in tonnes
 * @param specificDirect   specific direct embedded emissions of the precursor, tCO2e/t
 * @param specificIndirect specific indirect embedded emissions of the precursor, tCO2e/t
 */
public record PrecursorInput(
        String name,
        BigDecimal quantityTonnes,
        BigDecimal specificDirect,
        BigDecimal specificIndirect) {

    public PrecursorInput {
        Checks.notBlank(name, "name");
        Checks.nonNegative(quantityTonnes, "quantityTonnes");
        Checks.nonNegative(specificDirect, "specificDirect");
        specificIndirect = specificIndirect == null ? BigDecimal.ZERO : specificIndirect;
        Checks.nonNegative(specificIndirect, "specificIndirect");
    }

    public BigDecimal directEmissions() {
        return quantityTonnes.multiply(specificDirect, Checks.MC);
    }

    public BigDecimal indirectEmissions() {
        return quantityTonnes.multiply(specificIndirect, Checks.MC);
    }
}
