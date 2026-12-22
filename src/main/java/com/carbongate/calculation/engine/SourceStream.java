package com.carbongate.calculation.engine;

import java.math.BigDecimal;

/**
 * A source stream of an installation's production process, following the CBAM
 * calculation-based monitoring approaches (standard method and mass balance).
 */
public sealed interface SourceStream permits CombustionStream, ProcessStream, MassBalanceStream {

    /** Human readable name, e.g. "Natural gas" or "Graphite electrodes". */
    String name();

    /** Emissions of this stream in tCO2e (may be negative for mass-balance outputs). */
    BigDecimal emissions();
}
