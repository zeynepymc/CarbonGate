package com.carbongate.calculation.reference;

import com.carbongate.registry.domain.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Versioned EU CBAM default emission factor per CN code and origin country. */
@Entity
@Table(name = "default_value")
public class CbamDefaultValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cn_code", nullable = false)
    private Product product;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "direct_see", nullable = false, precision = 10, scale = 4)
    private BigDecimal directSee;

    @Column(name = "indirect_see", nullable = false, precision = 10, scale = 4)
    private BigDecimal indirectSee;

    @Column(name = "valid_from_year", nullable = false)
    private int validFromYear;

    @Column(name = "valid_to_year")
    private Integer validToYear;

    @Column(name = "table_version", nullable = false, length = 40)
    private String tableVersion;

    @Column(length = 300)
    private String source;

    protected CbamDefaultValue() {
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public BigDecimal getDirectSee() {
        return directSee;
    }

    public BigDecimal getIndirectSee() {
        return indirectSee;
    }

    public int getValidFromYear() {
        return validFromYear;
    }

    public Integer getValidToYear() {
        return validToYear;
    }

    public String getTableVersion() {
        return tableVersion;
    }

    public String getSource() {
        return source;
    }
}
