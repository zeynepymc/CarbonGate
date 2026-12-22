package com.carbongate.calculation.persistence;

import com.carbongate.calculation.engine.DefaultValueComparator;
import com.carbongate.calculation.engine.EmissionResult;
import com.carbongate.calculation.reference.DefaultValueView;
import com.carbongate.common.persistence.AuditableEntity;
import com.carbongate.registry.domain.ProductionBatch;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Persisted versioned result of an embedded-emissions calculation for a production batch. */
@Entity
@Table(name = "batch_calculation")
public class BatchCalculation extends AuditableEntity {

    @Column(name = "company_id", nullable = false, updatable = false)
    private UUID companyId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batch_id", nullable = false, updatable = false)
    private ProductionBatch batch;

    @Column(name = "version_number", nullable = false, updatable = false)
    private int versionNumber;

    @Column(name = "direct_emissions", nullable = false, precision = 14, scale = 3)
    private BigDecimal directEmissions;

    @Column(name = "indirect_emissions", nullable = false, precision = 14, scale = 3)
    private BigDecimal indirectEmissions;

    @Column(name = "precursor_direct_emissions", nullable = false, precision = 14, scale = 3)
    private BigDecimal precursorDirectEmissions;

    @Column(name = "precursor_indirect_emissions", nullable = false, precision = 14, scale = 3)
    private BigDecimal precursorIndirectEmissions;

    @Column(name = "specific_direct", nullable = false, precision = 10, scale = 4)
    private BigDecimal specificDirect;

    @Column(name = "specific_indirect", nullable = false, precision = 10, scale = 4)
    private BigDecimal specificIndirect;

    @Column(name = "specific_total", nullable = false, precision = 10, scale = 4)
    private BigDecimal specificTotal;

    @Column(name = "specific_cbam_relevant", nullable = false, precision = 10, scale = 4)
    private BigDecimal specificCbamRelevant;

    @Column(name = "embedded_cbam_relevant", nullable = false, precision = 14, scale = 3)
    private BigDecimal embeddedCbamRelevant;

    @Column(name = "default_direct_see", precision = 10, scale = 4)
    private BigDecimal defaultDirectSee;

    @Column(name = "default_indirect_see", precision = 10, scale = 4)
    private BigDecimal defaultIndirectSee;

    @Column(name = "default_cbam_relevant_see", precision = 10, scale = 4)
    private BigDecimal defaultCbamRelevantSee;

    @Column(name = "markup_rate", precision = 5, scale = 4)
    private BigDecimal markupRate;

    @Column(name = "marked_up_default_see", precision = 10, scale = 4)
    private BigDecimal markedUpDefaultSee;

    @Column(name = "certificates_saved", precision = 14, scale = 3)
    private BigDecimal certificatesSaved;

    @Column(name = "saved_percent", precision = 6, scale = 2)
    private BigDecimal savedPercent;

    @Column(name = "certificate_price_eur", precision = 10, scale = 2)
    private BigDecimal certificatePriceEur;

    @Column(name = "estimated_saving_eur", precision = 14, scale = 2)
    private BigDecimal estimatedSavingEur;

    @Enumerated(EnumType.STRING)
    @Column(name = "recommended_basis", length = 20)
    private DefaultValueComparator.Basis recommendedBasis;

    @Column(name = "default_table_version", length = 40)
    private String defaultTableVersion;

    @Column(name = "streams_json", nullable = false, length = 8000)
    private String streamsJson;

    @Column(name = "calculated_at", nullable = false, updatable = false)
    private Instant calculatedAt;

    protected BatchCalculation() {
    }

    public static BatchCalculation record(UUID companyId,
                                          ProductionBatch batch,
                                          int versionNumber,
                                          EmissionResult result,
                                          DefaultValueView defaultValue,
                                          DefaultValueComparator.SavingsResult savings,
                                          BigDecimal certificatePriceEur,
                                          String streamsJson) {
        BatchCalculation c = new BatchCalculation();
        c.companyId = companyId;
        c.batch = batch;
        c.versionNumber = versionNumber;
        c.directEmissions = result.directEmissions();
        c.indirectEmissions = result.indirectEmissions();
        c.precursorDirectEmissions = result.precursorDirectEmissions();
        c.precursorIndirectEmissions = result.precursorIndirectEmissions();
        c.specificDirect = result.specificDirect();
        c.specificIndirect = result.specificIndirect();
        c.specificTotal = result.specificTotal();
        c.specificCbamRelevant = result.specificCbamRelevant();
        c.embeddedCbamRelevant = result.embeddedCbamRelevant();
        c.streamsJson = streamsJson;
        c.calculatedAt = Instant.now();

        if (defaultValue != null && savings != null) {
            c.defaultDirectSee = defaultValue.directSee();
            c.defaultIndirectSee = defaultValue.indirectSee();
            c.defaultCbamRelevantSee = defaultValue.cbamRelevantSee();
            c.markupRate = defaultValue.markupRate();
            c.markedUpDefaultSee = savings.markedUpDefaultSpecific();
            c.certificatesSaved = savings.certificatesSaved();
            c.savedPercent = savings.savedPercent();
            c.certificatePriceEur = certificatePriceEur;
            c.estimatedSavingEur = savings.estimatedSavingEur();
            c.recommendedBasis = savings.recommendedBasis();
            c.defaultTableVersion = defaultValue.tableVersion();
        }
        return c;
    }

    public UUID getCompanyId() { return companyId; }
    public ProductionBatch getBatch() { return batch; }
    public int getVersionNumber() { return versionNumber; }
    public BigDecimal getDirectEmissions() { return directEmissions; }
    public BigDecimal getIndirectEmissions() { return indirectEmissions; }
    public BigDecimal getPrecursorDirectEmissions() { return precursorDirectEmissions; }
    public BigDecimal getPrecursorIndirectEmissions() { return precursorIndirectEmissions; }
    public BigDecimal getSpecificDirect() { return specificDirect; }
    public BigDecimal getSpecificIndirect() { return specificIndirect; }
    public BigDecimal getSpecificTotal() { return specificTotal; }
    public BigDecimal getSpecificCbamRelevant() { return specificCbamRelevant; }
    public BigDecimal getEmbeddedCbamRelevant() { return embeddedCbamRelevant; }
    public BigDecimal getDefaultDirectSee() { return defaultDirectSee; }
    public BigDecimal getDefaultIndirectSee() { return defaultIndirectSee; }
    public BigDecimal getDefaultCbamRelevantSee() { return defaultCbamRelevantSee; }
    public BigDecimal getMarkupRate() { return markupRate; }
    public BigDecimal getMarkedUpDefaultSee() { return markedUpDefaultSee; }
    public BigDecimal getCertificatesSaved() { return certificatesSaved; }
    public BigDecimal getSavedPercent() { return savedPercent; }
    public BigDecimal getCertificatePriceEur() { return certificatePriceEur; }
    public BigDecimal getEstimatedSavingEur() { return estimatedSavingEur; }
    public DefaultValueComparator.Basis getRecommendedBasis() { return recommendedBasis; }
    public String getDefaultTableVersion() { return defaultTableVersion; }
    public String getStreamsJson() { return streamsJson; }
    public Instant getCalculatedAt() { return calculatedAt; }
}
