package com.carbongate.registry.api.dto;

import com.carbongate.registry.domain.Installation;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InstallationResponse(
        UUID id,
        String name,
        String countryCode,
        String city,
        String address,
        String unlocode,
        String mainActivity,
        BigDecimal capacityTonnesPerYear,
        Instant createdAt,
        Instant updatedAt) {

    public static InstallationResponse from(Installation i) {
        return new InstallationResponse(
                i.getId(),
                i.getName(),
                i.getCountryCode(),
                i.getCity(),
                i.getAddress(),
                i.getUnlocode(),
                i.getMainActivity(),
                i.getCapacityTonnesPerYear(),
                i.getCreatedAt(),
                i.getUpdatedAt());
    }
}
