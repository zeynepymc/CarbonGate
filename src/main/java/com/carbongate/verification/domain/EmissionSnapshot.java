package com.carbongate.verification.domain;

import com.carbongate.calculation.engine.ProductCategory;
import com.carbongate.calculation.persistence.BatchCalculation;
import com.carbongate.registry.domain.ProductionBatch;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.UUID;

/** Immutable, append-only verified emissions snapshot sealed with a SHA-256 content hash. */
@Entity
@Table(name = "emission_snapshot")
public class EmissionSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "verification_id", nullable = false, unique = true, updatable = false)
    private UUID verificationId;

    @Column(name = "calculation_id", nullable = false, unique = true, updatable = false)
    private UUID calculationId;

    @Column(name = "batch_id", nullable = false, updatable = false)
    private UUID batchId;

    @Column(name = "producer_company_id", nullable = false, updatable = false)
    private UUID producerCompanyId;

    @Column(name = "verifier_company_id", nullable = false, updatable = false)
    private UUID verifierCompanyId;

    @Column(name = "installation_id", nullable = false, updatable = false)
    private UUID installationId;

    @Column(name = "cn_code", nullable = false, length = 8, updatable = false)
    private String cnCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_category", nullable = false, length = 30, updatable = false)
    private ProductCategory productCategory;

    @Column(name = "quantity_tonnes", nullable = false, precision = 14, scale = 3, updatable = false)
    private BigDecimal quantityTonnes;

    @Column(name = "period_start", nullable = false, updatable = false)
    private LocalDate periodStart;

    @Column(name = "period_end", nullable = false, updatable = false)
    private LocalDate periodEnd;

    @Column(name = "specific_direct", nullable = false, precision = 10, scale = 4, updatable = false)
    private BigDecimal specificDirect;

    @Column(name = "specific_indirect", nullable = false, precision = 10, scale = 4, updatable = false)
    private BigDecimal specificIndirect;

    @Column(name = "specific_cbam_relevant", nullable = false, precision = 10, scale = 4, updatable = false)
    private BigDecimal specificCbamRelevant;

    @Column(name = "embedded_cbam_relevant", nullable = false, precision = 14, scale = 3, updatable = false)
    private BigDecimal embeddedCbamRelevant;

    @Column(name = "marked_up_default_see", precision = 10, scale = 4, updatable = false)
    private BigDecimal markedUpDefaultSee;

    @Column(name = "certificates_saved", precision = 14, scale = 3, updatable = false)
    private BigDecimal certificatesSaved;

    @Column(name = "default_table_version", length = 40, updatable = false)
    private String defaultTableVersion;

    @Column(name = "verifier_name", nullable = false, length = 200, updatable = false)
    private String verifierName;

    @Column(name = "accreditation_id", length = 100, updatable = false)
    private String accreditationId;

    @Column(name = "content_hash", nullable = false, length = 64, updatable = false)
    private String contentHash;

    @Column(name = "locked_at", nullable = false, updatable = false)
    private Instant lockedAt;

    protected EmissionSnapshot() {
    }

    public static EmissionSnapshot lockFrom(VerificationRequest vr,
                                            BatchCalculation calc,
                                            ProductionBatch batch) {
        EmissionSnapshot s = new EmissionSnapshot();
        s.verificationId = vr.getId();
        s.calculationId = calc.getId();
        s.batchId = batch.getId();
        s.producerCompanyId = vr.getProducerCompanyId();
        s.verifierCompanyId = vr.getVerifierCompanyId();
        s.installationId = batch.getInstallation().getId();
        s.cnCode = batch.getProduct().getCnCode();
        s.productCategory = batch.getProduct().getCategory();
        s.quantityTonnes = batch.getQuantityTonnes();
        s.periodStart = batch.getPeriodStart();
        s.periodEnd = batch.getPeriodEnd();
        s.specificDirect = calc.getSpecificDirect();
        s.specificIndirect = calc.getSpecificIndirect();
        s.specificCbamRelevant = calc.getSpecificCbamRelevant();
        s.embeddedCbamRelevant = calc.getEmbeddedCbamRelevant();
        s.markedUpDefaultSee = calc.getMarkedUpDefaultSee();
        s.certificatesSaved = calc.getCertificatesSaved();
        s.defaultTableVersion = calc.getDefaultTableVersion();
        s.verifierName = vr.getVerifierName();
        s.accreditationId = vr.getAccreditationId();
        s.lockedAt = Instant.now();
        s.contentHash = computeHash(s, calc.getStreamsJson());
        return s;
    }

    private static String computeHash(EmissionSnapshot s, String streamsJson) {
        String canonical = String.join("|",
                String.valueOf(s.verificationId),
                String.valueOf(s.calculationId),
                String.valueOf(s.batchId),
                String.valueOf(s.installationId),
                s.cnCode,
                s.productCategory.name(),
                s.quantityTonnes.toPlainString(),
                s.periodStart.toString(),
                s.periodEnd.toString(),
                s.specificDirect.toPlainString(),
                s.specificIndirect.toPlainString(),
                s.specificCbamRelevant.toPlainString(),
                s.embeddedCbamRelevant.toPlainString(),
                String.valueOf(s.verifierCompanyId),
                s.verifierName,
                streamsJson);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    public UUID getId() { return id; }
    public UUID getVerificationId() { return verificationId; }
    public UUID getCalculationId() { return calculationId; }
    public UUID getBatchId() { return batchId; }
    public UUID getProducerCompanyId() { return producerCompanyId; }
    public UUID getVerifierCompanyId() { return verifierCompanyId; }
    public UUID getInstallationId() { return installationId; }
    public String getCnCode() { return cnCode; }
    public ProductCategory getProductCategory() { return productCategory; }
    public BigDecimal getQuantityTonnes() { return quantityTonnes; }
    public LocalDate getPeriodStart() { return periodStart; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public BigDecimal getSpecificDirect() { return specificDirect; }
    public BigDecimal getSpecificIndirect() { return specificIndirect; }
    public BigDecimal getSpecificCbamRelevant() { return specificCbamRelevant; }
    public BigDecimal getEmbeddedCbamRelevant() { return embeddedCbamRelevant; }
    public BigDecimal getMarkedUpDefaultSee() { return markedUpDefaultSee; }
    public BigDecimal getCertificatesSaved() { return certificatesSaved; }
    public String getDefaultTableVersion() { return defaultTableVersion; }
    public String getVerifierName() { return verifierName; }
    public String getAccreditationId() { return accreditationId; }
    public String getContentHash() { return contentHash; }
    public Instant getLockedAt() { return lockedAt; }
}
