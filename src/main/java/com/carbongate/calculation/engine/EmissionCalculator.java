package com.carbongate.calculation.engine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Calculates specific embedded emissions of a good following the CBAM method
 * (Implementing Regulation (EU) 2023/1773, Annex III):
 *
 * <pre>
 *   AttrEm_dir   = Σ source-stream emissions
 *   AttrEm_indir = electricity consumed × emission factor
 *   SEE_dir      = (AttrEm_dir   + Σ M_i × SEE_dir,i)   / AL
 *   SEE_indir    = (AttrEm_indir + Σ M_i × SEE_indir,i) / AL
 * </pre>
 *
 * where AL is the activity level (tonnes produced) and i runs over relevant precursors.
 *
 * <p>Pure Java, no framework dependency, so it can be unit-tested in isolation and reused by
 * the asynchronous calculation workers.
 */
public final class EmissionCalculator {

    /** Scale for totals (tCO2e). */
    public static final int TOTAL_SCALE = 3;
    /** Scale for specific values (tCO2e/t). */
    public static final int SPECIFIC_SCALE = 4;

    public EmissionResult calculate(CalculationInput input) {
        BigDecimal direct = BigDecimal.ZERO;
        for (SourceStream s : input.sourceStreams()) {
            direct = direct.add(s.emissions(), Checks.MC);
        }
        if (direct.signum() < 0) {
            throw new IllegalArgumentException(
                    "Attributed direct emissions are negative (" + direct.toPlainString()
                            + " tCO2e); check mass-balance outputs");
        }
        BigDecimal indirect = input.electricity().emissions();

        BigDecimal precursorDirect = BigDecimal.ZERO;
        BigDecimal precursorIndirect = BigDecimal.ZERO;
        for (PrecursorInput p : input.precursors()) {
            precursorDirect = precursorDirect.add(p.directEmissions(), Checks.MC);
            precursorIndirect = precursorIndirect.add(p.indirectEmissions(), Checks.MC);
        }

        BigDecimal al = input.producedTonnes();
        BigDecimal seeDirect = direct.add(precursorDirect).divide(al, Checks.MC);
        BigDecimal seeIndirect = indirect.add(precursorIndirect).divide(al, Checks.MC);
        BigDecimal seeTotal = seeDirect.add(seeIndirect);
        BigDecimal seeRelevant = input.category().cbamRelevant(seeDirect, seeIndirect);
        BigDecimal embeddedRelevant = seeRelevant.multiply(al, Checks.MC);

        List<EmissionResult.StreamEmission> breakdown = input.sourceStreams().stream()
                .map(s -> new EmissionResult.StreamEmission(
                        s.name(), typeOf(s), total(s.emissions())))
                .toList();

        return new EmissionResult(
                input.category(),
                al,
                total(direct),
                total(indirect),
                total(precursorDirect),
                total(precursorIndirect),
                specific(seeDirect),
                specific(seeIndirect),
                specific(seeTotal),
                specific(seeRelevant),
                total(embeddedRelevant),
                breakdown);
    }

    private static String typeOf(SourceStream s) {
        return switch (s) {
            case CombustionStream c -> "COMBUSTION";
            case ProcessStream p -> "PROCESS";
            case MassBalanceStream m -> "MASS_BALANCE";
        };
    }

    static BigDecimal total(BigDecimal v) {
        return v.setScale(TOTAL_SCALE, RoundingMode.HALF_UP);
    }

    static BigDecimal specific(BigDecimal v) {
        return v.setScale(SPECIFIC_SCALE, RoundingMode.HALF_UP);
    }
}
