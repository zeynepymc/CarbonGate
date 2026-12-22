package com.carbongate.registry.api.dto;

import com.carbongate.calculation.engine.ProductCategory;
import com.carbongate.registry.domain.ProductionProcess;
import com.carbongate.registry.domain.ProductionRoute;

import java.time.Instant;
import java.util.UUID;

public record ProcessResponse(
        UUID id,
        UUID installationId,
        String name,
        ProductionRoute route,
        ProductCategory category,
        Instant createdAt) {

    public static ProcessResponse from(ProductionProcess p) {
        return new ProcessResponse(
                p.getId(),
                p.getInstallation().getId(),
                p.getName(),
                p.getRoute(),
                p.getCategory(),
                p.getCreatedAt());
    }
}
