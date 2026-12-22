package com.carbongate.reporting.carbonprice;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class CarbonPriceDtos {

    private CarbonPriceDtos() {
    }

    public record CreateCarbonPriceRequest(
            @NotBlank @Size(max = 150) String instrumentName,
            @NotNull @Min(2023) @Max(2100) Integer reportingYear,
            @NotNull @DecimalMin(value = "0.001", message = "must be positive") BigDecimal coveredEmissionsTco2e,
            @NotNull @DecimalMin(value = "0.00", message = "must not be negative") BigDecimal pricePerTco2eEur,
            @DecimalMin(value = "0.00", message = "must not be negative") BigDecimal rebateEur,
            @Size(max = 200) String evidenceReference) {
    }

    public record CarbonPriceResponse(
            UUID id,
            UUID installationId,
            String instrumentName,
            String countryCode,
            int reportingYear,
            BigDecimal coveredEmissionsTco2e,
            BigDecimal pricePerTco2eEur,
            BigDecimal rebateEur,
            BigDecimal effectiveAmountPaidEur,
            String evidenceReference,
            Instant createdAt) {

        public static CarbonPriceResponse from(CarbonPriceRecord r) {
            return new CarbonPriceResponse(
                    r.getId(),
                    r.getInstallation().getId(),
                    r.getInstrumentName(),
                    r.getCountryCode(),
                    r.getReportingYear(),
                    r.getCoveredEmissionsTco2e(),
                    r.getPricePerTco2eEur(),
                    r.getRebateEur(),
                    r.getEffectiveAmountPaidEur(),
                    r.getEvidenceReference(),
                    r.getCreatedAt());
        }
    }
}
