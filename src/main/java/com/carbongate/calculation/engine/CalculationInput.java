package com.carbongate.calculation.engine;

import java.math.BigDecimal;
import java.util.List;

/**
 * Everything the engine needs to calculate the embedded emissions of one production batch.
 *
 * <p>Source streams and electricity are assumed to be already attributed to the production
 * process that made this batch (i.e. for the batch's reporting period).
 *
 * @param category          CBAM goods category of the product
 * @param producedTonnes    activity level: tonnes of good produced
 * @param sourceStreams     fuel, process and mass-balance streams
 * @param electricity       electricity consumption (may be null = none)
 * @param precursors        relevant precursors consumed (may be null/empty)
 */
public record CalculationInput(
        ProductCategory category,
        BigDecimal producedTonnes,
        List<SourceStream> sourceStreams,
        ElectricityInput electricity,
        List<PrecursorInput> precursors) {

    public CalculationInput {
        Checks.notNull(category, "category");
        Checks.positive(producedTonnes, "producedTonnes");
        sourceStreams = sourceStreams == null ? List.of() : List.copyOf(sourceStreams);
        electricity = electricity == null ? ElectricityInput.NONE : electricity;
        precursors = precursors == null ? List.of() : List.copyOf(precursors);
    }
}
