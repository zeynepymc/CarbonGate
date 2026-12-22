package com.carbongate.registry.domain;

import com.carbongate.calculation.engine.ProductCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A CBAM good identified by its 8-digit Combined Nomenclature (CN) code. Reference data. */
@Entity
@Table(name = "product")
public class Product {

    @Id
    @Column(name = "cn_code", length = 8)
    private String cnCode;

    @Column(nullable = false, length = 300)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_category", nullable = false, length = 30)
    private ProductCategory category;

    protected Product() {
    }

    public String getCnCode() { return cnCode; }
    public String getDescription() { return description; }
    public ProductCategory getCategory() { return category; }
}
