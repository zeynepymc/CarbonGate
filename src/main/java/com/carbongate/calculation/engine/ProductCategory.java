package com.carbongate.calculation.engine;

import java.math.BigDecimal;

/**
 * CBAM goods categories covered by CarbonGate.
 *
 * <p>In the CBAM definitive period, indirect emissions (electricity) count toward the
 * certificate obligation only for cement and fertilisers (Regulation (EU) 2023/956, Annex II).
 * For iron &amp; steel and aluminium they are still calculated and reported, but the
 * CBAM-relevant embedded emissions are the direct ones only.
 */
public enum ProductCategory {

    IRON_AND_STEEL(false),
    ALUMINIUM(false),
    CEMENT(true),
    FERTILISERS(true);

    private final boolean indirectEmissionsInScope;

    ProductCategory(boolean indirectEmissionsInScope) {
        this.indirectEmissionsInScope = indirectEmissionsInScope;
    }

    public boolean indirectEmissionsInScope() {
        return indirectEmissionsInScope;
    }

    /** Returns the part of the (specific) embedded emissions that counts toward CBAM certificates. */
    public BigDecimal cbamRelevant(BigDecimal direct, BigDecimal indirect) {
        return indirectEmissionsInScope ? direct.add(indirect) : direct;
    }
}
