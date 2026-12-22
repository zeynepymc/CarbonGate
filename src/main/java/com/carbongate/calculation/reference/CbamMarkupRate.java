package com.carbongate.calculation.reference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Annual mark-up percentage added to default emission values in the definitive CBAM period. */
@Entity
@Table(name = "markup_rate")
public class CbamMarkupRate {

    @Id
    @Column(name = "applies_from_year")
    private Integer appliesFromYear;

    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal rate;

    @Column(name = "table_version", nullable = false, length = 40)
    private String tableVersion;

    protected CbamMarkupRate() {
    }

    public Integer getAppliesFromYear() {
        return appliesFromYear;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public String getTableVersion() {
        return tableVersion;
    }
}
