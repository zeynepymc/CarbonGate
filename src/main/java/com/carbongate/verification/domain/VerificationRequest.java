package com.carbongate.verification.domain;

import com.carbongate.calculation.persistence.BatchCalculation;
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

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "verification_request")
public class VerificationRequest extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "calculation_id", nullable = false, updatable = false)
    private BatchCalculation calculation;

    @Column(name = "producer_company_id", nullable = false, updatable = false)
    private UUID producerCompanyId;

    @Column(name = "verifier_company_id")
    private UUID verifierCompanyId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VerificationStatus status = VerificationStatus.PENDING;

    @Column(name = "producer_notes", length = 1000)
    private String producerNotes;

    @Column(name = "verifier_comment", length = 1000)
    private String verifierComment;

    @Column(name = "verifier_name", length = 200)
    private String verifierName;

    @Column(name = "accreditation_id", length = 100)
    private String accreditationId;

    @Column(name = "requested_at", nullable = false, updatable = false)
    private Instant requestedAt;

    @Column(name = "decided_at")
    private Instant decidedAt;

    protected VerificationRequest() {
    }

    public VerificationRequest(BatchCalculation calculation,
                               UUID producerCompanyId,
                               UUID verifierCompanyId,
                               String producerNotes) {
        this.calculation = calculation;
        this.producerCompanyId = producerCompanyId;
        this.verifierCompanyId = verifierCompanyId;
        this.producerNotes = producerNotes;
        this.status = VerificationStatus.PENDING;
        this.requestedAt = Instant.now();
    }

    public void approve(UUID verifierCompanyId, String verifierName, String accreditationId, String comment) {
        ensurePending();
        this.verifierCompanyId = verifierCompanyId;
        this.verifierName = verifierName;
        this.accreditationId = accreditationId;
        this.verifierComment = comment;
        this.status = VerificationStatus.APPROVED;
        this.decidedAt = Instant.now();
    }

    public void reject(UUID verifierCompanyId, String verifierName, String accreditationId, String comment) {
        ensurePending();
        this.verifierCompanyId = verifierCompanyId;
        this.verifierName = verifierName;
        this.accreditationId = accreditationId;
        this.verifierComment = comment;
        this.status = VerificationStatus.REJECTED;
        this.decidedAt = Instant.now();
    }

    private void ensurePending() {
        if (this.status != VerificationStatus.PENDING) {
            throw new ConflictException("Verification is already finalized");
        }
    }

    public BatchCalculation getCalculation() { return calculation; }
    public UUID getProducerCompanyId() { return producerCompanyId; }
    public UUID getVerifierCompanyId() { return verifierCompanyId; }
    public VerificationStatus getStatus() { return status; }
    public String getProducerNotes() { return producerNotes; }
    public String getVerifierComment() { return verifierComment; }
    public String getVerifierName() { return verifierName; }
    public String getAccreditationId() { return accreditationId; }
    public Instant getRequestedAt() { return requestedAt; }
    public Instant getDecidedAt() { return decidedAt; }
}
