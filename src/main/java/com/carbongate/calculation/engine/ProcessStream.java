package com.carbongate.calculation.engine;

import java.math.BigDecimal;

import static com.carbongate.calculation.engine.Checks.fraction;
import static com.carbongate.calculation.engine.Checks.nonNegative;
import static com.carbongate.calculation.engine.Checks.notBlank;

/**
 * Process emissions (e.g. carbonate decomposition), standard method:
 * <pre>Em = AD × EF × CF</pre>
 *
 * @param name             stream name
 * @param activityData     input material, in tonnes
 * @param emissionFactor   tCO2 per tonne of material
 * @param conversionFactor 0..1 (1 = full conversion)
 */
public record ProcessStream(
        String name,
        BigDecimal activityData,
        BigDecimal emissionFactor,
        BigDecimal conversionFactor) implements SourceStream {

    public ProcessStream {
        notBlank(name, "name");
        nonNegative(activityData, "activityData");
        nonNegative(emissionFactor, "emissionFactor");
        fraction(conversionFactor, "conversionFactor");
    }

    public static ProcessStream of(String name, BigDecimal activityData, BigDecimal ef) {
        return new ProcessStream(name, activityData, ef, BigDecimal.ONE);
    }

    @Override
    public BigDecimal emissions() {
        return activityData.multiply(emissionFactor, Checks.MC).multiply(conversionFactor, Checks.MC);
    }
}
