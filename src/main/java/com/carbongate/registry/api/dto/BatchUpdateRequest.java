package com.carbongate.registry.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BatchUpdateRequest(
        @Size(max = 100) String batchReference,
        @NotNull @DecimalMin(value = "0.001", message = "must be positive") BigDecimal quantityTonnes,
        @NotNull LocalDate periodStart,
        @NotNull LocalDate periodEnd) {
}
