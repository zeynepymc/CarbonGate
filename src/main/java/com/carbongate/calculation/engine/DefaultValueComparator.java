package com.carbongate.calculation.engine;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Compares actual embedded emissions with the EU default value plus the year's mark-up and
 * estimates how many CBAM certificates (1 certificate = 1 tCO2e) the actual figure saves.
 */
public final class DefaultValueComparator {

    public enum Basis { ACTUAL, DEFAULT }

    /**
     * @param actualSpecific        CBAM-relevant actual specific emissions, tCO2e/t
     * @param defaultSpecific       CBAM-relevant EU default value, tCO2e/t
     * @param markupRate            mark-up for the year as a fraction (e.g. 0.10 for 10%)
     * @param quantityTonnes        quantity of goods
     * @param certificatePriceEur   optional certificate price in EUR/tCO2e (null = not estimated)
     */
    public SavingsResult compare(BigDecimal actualSpecific,
                                 BigDecimal defaultSpecific,
                                 BigDecimal markupRate,
                                 BigDecimal quantityTonnes,
                                 BigDecimal certificatePriceEur) {
        Checks.nonNegative(actualSpecific, "actualSpecific");
        Checks.nonNegative(defaultSpecific, "defaultSpecific");
        Checks.nonNegative(markupRate, "markupRate");
        Checks.positive(quantityTonnes, "quantityTonnes");

        BigDecimal markedUpDefault = defaultSpecific.multiply(BigDecimal.ONE.add(markupRate), Checks.MC);
        BigDecimal actualEmbedded = actualSpecific.multiply(quantityTonnes, Checks.MC);
        BigDecimal defaultEmbedded = markedUpDefault.multiply(quantityTonnes, Checks.MC);

        // An importer may always fall back on default values, so savings are never negative.
        BigDecimal difference = defaultEmbedded.subtract(actualEmbedded);
        Basis basis = difference.signum() > 0 ? Basis.ACTUAL : Basis.DEFAULT;
        BigDecimal saved = difference.max(BigDecimal.ZERO);
        BigDecimal savedPercent = defaultEmbedded.signum() == 0
                ? BigDecimal.ZERO
                : saved.multiply(BigDecimal.valueOf(100)).divide(defaultEmbedded, Checks.MC);
        BigDecimal savedEur = certificatePriceEur == null
                ? null
                : saved.multiply(certificatePriceEur, Checks.MC).setScale(2, RoundingMode.HALF_UP);

        return new SavingsResult(
                EmissionCalculator.specific(markedUpDefault),
                EmissionCalculator.total(actualEmbedded),
                EmissionCalculator.total(defaultEmbedded),
                EmissionCalculator.total(saved),
                savedPercent.setScale(2, RoundingMode.HALF_UP),
                savedEur,
                basis);
    }

    /**
     * @param markedUpDefaultSpecific default value incl. mark-up, tCO2e/t
     * @param actualEmbedded          actual embedded emissions, tCO2e
     * @param defaultEmbedded         embedded emissions under marked-up defaults, tCO2e
     * @param certificatesSaved       certificates saved by using actual data (tCO2e)
     * @param savedPercent            saving relative to the default case, %
     * @param estimatedSavingEur      certificatesSaved × price, or null when no price given
     * @param recommendedBasis        which figure the importer should declare
     */
    public record SavingsResult(
            BigDecimal markedUpDefaultSpecific,
            BigDecimal actualEmbedded,
            BigDecimal defaultEmbedded,
            BigDecimal certificatesSaved,
            BigDecimal savedPercent,
            BigDecimal estimatedSavingEur,
            Basis recommendedBasis) {
    }
}
