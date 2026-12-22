package com.carbongate.calculation.engine;

import java.math.BigDecimal;

import static com.carbongate.calculation.engine.Checks.fraction;
import static com.carbongate.calculation.engine.Checks.nonNegative;
import static com.carbongate.calculation.engine.Checks.notBlank;

/**
 * Mass-balance stream, typical for steelmaking (electrodes, charge carbon, scrap, slag, steel):
 * <pre>Em = ± AD × C × 44/12</pre>
 * Carbon entering the process is counted positive, carbon leaving in products or slag negative.
 *
 * @param name          stream name
 * @param activityData  material quantity, in tonnes
 * @param carbonContent tonnes of carbon per tonne of material (0..1)
 * @param direction     INPUT or OUTPUT
 */
public record MassBalanceStream(
        String name,
        BigDecimal activityData,
        BigDecimal carbonContent,
        Direction direction) implements SourceStream {

    /** Molar-mass ratio CO2 / C. */
    public static final BigDecimal CO2_PER_C = new BigDecimal("44").divide(new BigDecimal("12"), Checks.MC);

    public enum Direction { INPUT, OUTPUT }

    public MassBalanceStream {
        notBlank(name, "name");
        nonNegative(activityData, "activityData");
        fraction(carbonContent, "carbonContent");
        if (direction == null) {
            throw new IllegalArgumentException("direction must not be null");
        }
    }

    @Override
    public BigDecimal emissions() {
        BigDecimal em = activityData.multiply(carbonContent, Checks.MC).multiply(CO2_PER_C, Checks.MC);
        return direction == Direction.INPUT ? em : em.negate();
    }
}
