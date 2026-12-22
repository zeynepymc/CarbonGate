package com.carbongate.registry.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record BatchRequest(
        @NotNull UUID installationId,
        @NotNull UUID processId,
        @NotBlank @Pattern(regexp = "^[0-9]{8}$", message = "must be an 8-digit CN code") String cnCode,
        @Size(max = 100) String batchReference,
        @NotNull @DecimalMin(value = "0.001", message = "must be positive") BigDecimal quantityTonnes,
        @NotNull LocalDate periodStart,
        @NotNull LocalDate periodEnd) {
}
