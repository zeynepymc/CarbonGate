package com.carbongate.registry.domain;

import com.carbongate.calculation.engine.ProductCategory;

/** Production routes supported by the data model; each belongs to one goods category. */
public enum ProductionRoute {

    EAF(ProductCategory.IRON_AND_STEEL),
    DRI_EAF(ProductCategory.IRON_AND_STEEL),
    BF_BOF(ProductCategory.IRON_AND_STEEL),
    PRIMARY_ALUMINIUM_ELECTROLYSIS(ProductCategory.ALUMINIUM),
    SECONDARY_ALUMINIUM_REMELTING(ProductCategory.ALUMINIUM),
    CLINKER_KILN(ProductCategory.CEMENT),
    CEMENT_GRINDING(ProductCategory.CEMENT),
    AMMONIA_SYNTHESIS(ProductCategory.FERTILISERS),
    UREA_SYNTHESIS(ProductCategory.FERTILISERS),
    NITRIC_ACID(ProductCategory.FERTILISERS);

    private final ProductCategory category;

    ProductionRoute(ProductCategory category) {
        this.category = category;
    }

    public ProductCategory category() {
        return category;
    }
}
