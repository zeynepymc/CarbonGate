package com.carbongate.calculation.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/** Input payload for running an embedded-emissions calculation on a production batch. */
public record BatchCalculationRequest(
        List<@Valid StreamInputDto> sourceStreams,
        @Valid ElectricityDto electricity,
        List<@Valid PrecursorDto> precursors,
        @DecimalMin(value = "0.01", message = "must be positive") BigDecimal certificatePriceEur) {

    public record StreamInputDto(
            @NotBlank String type,
            @NotBlank String name,
            @NotNull BigDecimal activityData,
            BigDecimal netCalorificValue,
            BigDecimal emissionFactor,
            BigDecimal oxidationFactor,
            BigDecimal biomassFraction,
            BigDecimal conversionFactor,
            BigDecimal carbonContent,
            String direction) {
    }

    public record ElectricityDto(
            @NotNull BigDecimal consumedMwh,
            @NotNull BigDecimal emissionFactor) {
    }

    public record PrecursorDto(
            @NotBlank String name,
            @NotNull BigDecimal quantityTonnes,
            @NotNull BigDecimal specificDirect,
            BigDecimal specificIndirect) {
    }
}
