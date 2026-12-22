package com.carbongate.registry.api.dto;

import com.carbongate.registry.domain.Installation;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record InstallationDetailResponse(
        UUID id,
        String name,
        String countryCode,
        String city,
        String address,
        String unlocode,
        String mainActivity,
        BigDecimal capacityTonnesPerYear,
        Instant createdAt,
        Instant updatedAt,
        List<ProcessResponse> processes,
        BigDecimal emissionIntensityTco2ePerTonne) {

    public static InstallationDetailResponse from(Installation i, List<ProcessResponse> processes,
                                                    BigDecimal emissionIntensityTco2ePerTonne) {
        return new InstallationDetailResponse(
                i.getId(),
                i.getName(),
                i.getCountryCode(),
                i.getCity(),
                i.getAddress(),
                i.getUnlocode(),
                i.getMainActivity(),
                i.getCapacityTonnesPerYear(),
                i.getCreatedAt(),
                i.getUpdatedAt(),
                processes,
                emissionIntensityTco2ePerTonne);
    }
}
