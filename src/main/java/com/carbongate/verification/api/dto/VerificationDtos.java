package com.carbongate.verification.api.dto;

import com.carbongate.verification.domain.EmissionSnapshot;
import com.carbongate.verification.domain.VerificationRequest;
import com.carbongate.verification.domain.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class VerificationDtos {

    private VerificationDtos() {
    }

    public enum Decision {
        APPROVE,
        REJECT
    }

    public record CreateVerificationRequest(
            @NotNull UUID calculationId,
            UUID verifierCompanyId,
            @Size(max = 1000) String notes) {
    }

    public record VerificationDecisionRequest(
            @NotNull Decision decision,
            @Size(max = 1000) String comment,
            @NotBlank @Size(max = 200) String verifierName,
            @Size(max = 100) String accreditationId) {
    }

    public record VerificationResponse(
            UUID id,
            UUID calculationId,
            UUID batchId,
            UUID producerCompanyId,
            UUID verifierCompanyId,
            VerificationStatus status,
            String producerNotes,
            String verifierComment,
            String verifierName,
            String accreditationId,
            Instant requestedAt,
            Instant decidedAt,
            UUID snapshotId,
            String snapshotContentHash) {

        public static VerificationResponse from(VerificationRequest vr, EmissionSnapshot snapshot) {
            return new VerificationResponse(
                    vr.getId(),
                    vr.getCalculation().getId(),
                    vr.getCalculation().getBatch().getId(),
                    vr.getProducerCompanyId(),
                    vr.getVerifierCompanyId(),
                    vr.getStatus(),
                    vr.getProducerNotes(),
                    vr.getVerifierComment(),
                    vr.getVerifierName(),
                    vr.getAccreditationId(),
                    vr.getRequestedAt(),
                    vr.getDecidedAt(),
                    snapshot == null ? null : snapshot.getId(),
                    snapshot == null ? null : snapshot.getContentHash());
        }
    }
}
