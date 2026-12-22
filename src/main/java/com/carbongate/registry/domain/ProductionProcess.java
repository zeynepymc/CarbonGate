package com.carbongate.registry.domain;

import com.carbongate.calculation.engine.ProductCategory;
import com.carbongate.common.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** A production process of an installation (e.g. electric arc furnace). */
@Entity
@Table(name = "production_process")
public class ProductionProcess extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "installation_id", nullable = false, updatable = false)
    private Installation installation;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "production_route", nullable = false, length = 40)
    private ProductionRoute route;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_category", nullable = false, length = 30)
    private ProductCategory category;

    protected ProductionProcess() {
    }

    public ProductionProcess(Installation installation, String name, ProductionRoute route) {
        this.installation = installation;
        this.name = name;
        this.route = route;
        this.category = route.category();
    }

    public Installation getInstallation() { return installation; }
    public String getName() { return name; }
    public ProductionRoute getRoute() { return route; }
    public ProductCategory getCategory() { return category; }
}
