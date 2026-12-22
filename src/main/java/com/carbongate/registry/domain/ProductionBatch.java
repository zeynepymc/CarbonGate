package com.carbongate.registry.domain;

import com.carbongate.common.error.ConflictException;
import com.carbongate.common.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** A quantity of one CN-coded product made by one process during a period. */
@Entity
@Table(name = "production_batch")
public class ProductionBatch extends AuditableEntity {

    @Column(name = "company_id", nullable = false, updatable = false)
    private UUID companyId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "installation_id", nullable = false, updatable = false)
    private Installation installation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "process_id", nullable = false, updatable = false)
    private ProductionProcess process;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cn_code", nullable = false, updatable = false)
    private Product product;

    @Column(name = "batch_reference", length = 100)
    private String batchReference;

    @Column(name = "quantity_tonnes", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantityTonnes;

    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BatchStatus status = BatchStatus.DRAFT;

    protected ProductionBatch() {
    }

    public ProductionBatch(UUID companyId, Installation installation, ProductionProcess process, Product product,
                           String batchReference, BigDecimal quantityTonnes,
                           LocalDate periodStart, LocalDate periodEnd) {
        this.companyId = companyId;
        this.installation = installation;
        this.process = process;
        this.product = product;
        this.batchReference = batchReference;
        this.quantityTonnes = quantityTonnes;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
    }

    public UUID getCompanyId() { return companyId; }
    public Installation getInstallation() { return installation; }
    public ProductionProcess getProcess() { return process; }
    public Product getProduct() { return product; }
    public String getBatchReference() { return batchReference; }
    public BigDecimal getQuantityTonnes() { return quantityTonnes; }
    public LocalDate getPeriodStart() { return periodStart; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public BatchStatus getStatus() { return status; }

    public void markCalculated() {
        if (status.isLocked()) {
            throw new ConflictException("Batch is locked for verification");
        }
        this.status = BatchStatus.CALCULATED;
    }

    public void markUnderVerification() {
        if (status != BatchStatus.CALCULATED) {
            throw new ConflictException("Only calculated batches can be submitted for verification");
        }
        this.status = BatchStatus.UNDER_VERIFICATION;
    }

    public void markRejectedToCalculated() {
        this.status = BatchStatus.CALCULATED;
    }

    public void markVerified() {
        this.status = BatchStatus.VERIFIED;
    }

    public void updateMutableFields(String batchReference, BigDecimal quantityTonnes,
                                    LocalDate periodStart, LocalDate periodEnd) {
        if (status.isLocked()) {
            throw new ConflictException("Verified or pending-verification batch cannot be modified");
        }
        this.batchReference = batchReference;
        this.quantityTonnes = quantityTonnes;
        this.periodStart = periodStart;
        this.periodEnd = periodEnd;
    }
}
