package com.carbongate.registry.domain;

import com.carbongate.common.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

/** A producer's plant (e.g. an EAF steel mill in Türkiye). */
@Entity
@Table(name = "installation")
public class Installation extends AuditableEntity {

    @Column(name = "company_id", nullable = false, updatable = false)
    private UUID companyId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(length = 100)
    private String city;

    @Column(length = 300)
    private String address;

    @Column(length = 5)
    private String unlocode;

    @Column(name = "main_activity", length = 200)
    private String mainActivity;

    @Column(name = "capacity_tonnes_per_year", precision = 14, scale = 3)
    private BigDecimal capacityTonnesPerYear;

    protected Installation() {
    }

    public Installation(UUID companyId) {
        this.companyId = companyId;
    }

    public void update(String name, String countryCode, String city, String address,
                       String unlocode, String mainActivity, BigDecimal capacityTonnesPerYear) {
        this.name = name;
        this.countryCode = countryCode;
        this.city = city;
        this.address = address;
        this.unlocode = unlocode;
        this.mainActivity = mainActivity;
        this.capacityTonnesPerYear = capacityTonnesPerYear;
    }

    public UUID getCompanyId() { return companyId; }
    public String getName() { return name; }
    public String getCountryCode() { return countryCode; }
    public String getCity() { return city; }
    public String getAddress() { return address; }
    public String getUnlocode() { return unlocode; }
    public String getMainActivity() { return mainActivity; }
    public BigDecimal getCapacityTonnesPerYear() { return capacityTonnesPerYear; }
}
