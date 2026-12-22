package com.carbongate.calculation.engine;

import java.math.BigDecimal;

/**
 * Electricity consumed by the production process.
 *
 * @param consumedMwh    electricity consumption in MWh
 * @param emissionFactor tCO2 per MWh (grid factor or PPA-specific factor)
 */
public record ElectricityInput(BigDecimal consumedMwh, BigDecimal emissionFactor) {

    public static final ElectricityInput NONE = new ElectricityInput(BigDecimal.ZERO, BigDecimal.ZERO);

    public ElectricityInput {
        Checks.nonNegative(consumedMwh, "consumedMwh");
        Checks.nonNegative(emissionFactor, "emissionFactor");
    }

    public BigDecimal emissions() {
        return consumedMwh.multiply(emissionFactor, Checks.MC);
    }
}
