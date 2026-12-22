package com.carbongate.calculation.engine;

import java.math.BigDecimal;

import static com.carbongate.calculation.engine.Checks.fraction;
import static com.carbongate.calculation.engine.Checks.nonNegative;
import static com.carbongate.calculation.engine.Checks.notBlank;

/**
 * Fuel combustion, standard method:
 * <pre>Em = AD × NCV × EF × OF × (1 − biomassFraction)</pre>
 *
 * @param name             stream name
 * @param activityData     fuel consumed, in tonnes (or 1000 Nm³ for gases)
 * @param netCalorificValue NCV in GJ per unit of activity data
 * @param emissionFactor   tCO2 per GJ
 * @param oxidationFactor  0..1 (1 = complete oxidation)
 * @param biomassFraction  0..1 share of biomass carbon (zero-rated)
 */
public record CombustionStream(
        String name,
        BigDecimal activityData,
        BigDecimal netCalorificValue,
        BigDecimal emissionFactor,
        BigDecimal oxidationFactor,
        BigDecimal biomassFraction) implements SourceStream {

    public CombustionStream {
        notBlank(name, "name");
        nonNegative(activityData, "activityData");
        nonNegative(netCalorificValue, "netCalorificValue");
        nonNegative(emissionFactor, "emissionFactor");
        fraction(oxidationFactor, "oxidationFactor");
        biomassFraction = biomassFraction == null ? BigDecimal.ZERO : biomassFraction;
        fraction(biomassFraction, "biomassFraction");
    }

    /** Fossil fuel with complete oxidation. */
    public static CombustionStream of(String name, BigDecimal activityData, BigDecimal ncv, BigDecimal ef) {
        return new CombustionStream(name, activityData, ncv, ef, BigDecimal.ONE, BigDecimal.ZERO);
    }

    @Override
    public BigDecimal emissions() {
        return activityData
                .multiply(netCalorificValue, Checks.MC)
                .multiply(emissionFactor, Checks.MC)
                .multiply(oxidationFactor, Checks.MC)
                .multiply(BigDecimal.ONE.subtract(biomassFraction), Checks.MC);
    }
}
