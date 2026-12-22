package com.carbongate.registry.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record InstallationRequest(
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Pattern(regexp = "^[A-Za-z]{2}$", message = "must be a 2-letter ISO country code") String countryCode,
        @Size(max = 100) String city,
        @Size(max = 300) String address,
        @Pattern(regexp = "^[A-Za-z0-9]{5}$", message = "must be a 5-character UN/LOCODE") String unlocode,
        @Size(max = 200) String mainActivity,
        @DecimalMin(value = "0.001", message = "must be positive") BigDecimal capacityTonnesPerYear) {
}
