package com.carbongate.registry.api.dto;

import com.carbongate.calculation.engine.ProductCategory;
import com.carbongate.registry.domain.BatchStatus;
import com.carbongate.registry.domain.ProductionBatch;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record BatchResponse(
        UUID id,
        UUID installationId,
        UUID processId,
        String cnCode,
        String productDescription,
        ProductCategory category,
        String batchReference,
        BigDecimal quantityTonnes,
        LocalDate periodStart,
        LocalDate periodEnd,
        BatchStatus status,
        Instant createdAt,
        Instant updatedAt) {

    public static BatchResponse from(ProductionBatch b) {
        return new BatchResponse(
                b.getId(),
                b.getInstallation().getId(),
                b.getProcess().getId(),
                b.getProduct().getCnCode(),
                b.getProduct().getDescription(),
                b.getProduct().getCategory(),
                b.getBatchReference(),
                b.getQuantityTonnes(),
                b.getPeriodStart(),
                b.getPeriodEnd(),
                b.getStatus(),
                b.getCreatedAt(),
                b.getUpdatedAt());
    }
}
