package com.carbongate.registry.api.dto;

import com.carbongate.calculation.engine.ProductCategory;
import com.carbongate.registry.domain.Product;

public record ProductResponse(
        String cnCode,
        String description,
        ProductCategory category) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getCnCode(), p.getDescription(), p.getCategory());
    }
}
