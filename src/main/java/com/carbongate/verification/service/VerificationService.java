package com.carbongate.verification.service;

import com.carbongate.calculation.persistence.BatchCalculation;
import com.carbongate.calculation.persistence.BatchCalculationRepository;
import com.carbongate.common.error.BusinessRuleException;
import com.carbongate.common.error.ConflictException;
import com.carbongate.common.error.NotFoundException;
import com.carbongate.common.tenant.TenantContext;
import com.carbongate.registry.domain.ProductionBatch;
import com.carbongate.verification.api.dto.VerificationDtos.CreateVerificationRequest;
import com.carbongate.verification.api.dto.VerificationDtos.Decision;
import com.carbongate.verification.api.dto.VerificationDtos.VerificationDecisionRequest;
import com.carbongate.verification.api.dto.VerificationDtos.VerificationResponse;
import com.carbongate.verification.domain.EmissionSnapshot;
import com.carbongate.verification.domain.VerificationRequest;
import com.carbongate.verification.domain.VerificationStatus;
import com.carbongate.verification.repository.EmissionSnapshotRepository;
import com.carbongate.verification.repository.VerificationRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class VerificationService {

    private static final List<VerificationStatus> BLOCKING_STATUSES =
            List.of(VerificationStatus.PENDING, VerificationStatus.APPROVED);

    private final TenantContext tenant;
    private final BatchCalculationRepository calculations;
    private final VerificationRequestRepository verifications;
    private final EmissionSnapshotRepository snapshots;

    public VerificationService(TenantContext tenant,
                               BatchCalculationRepository calculations,
                               VerificationRequestRepository verifications,
                               EmissionSnapshotRepository snapshots) {
        this.tenant = tenant;
        this.calculations = calculations;
        this.verifications = verifications;
        this.snapshots = snapshots;
    }

    public VerificationResponse submit(CreateVerificationRequest req) {
        UUID producerCompanyId = tenant.currentCompanyId();
        BatchCalculation calc = calculations.findByIdAndCompanyId(req.calculationId(), producerCompanyId)
                .orElseThrow(() -> new NotFoundException("BatchCalculation", req.calculationId()));
        ProductionBatch batch = calc.getBatch();

        if (batch.getStatus().isLocked()
                || verifications.existsByCalculationIdAndStatusIn(calc.getId(), BLOCKING_STATUSES)) {
            throw new ConflictException("Calculation or batch is already under verification or verified");
        }

        batch.markUnderVerification();
        VerificationRequest saved = verifications.save(
                new VerificationRequest(calc, producerCompanyId, req.verifierCompanyId(), trimOrNull(req.notes())));
        return VerificationResponse.from(saved, null);
    }

    public VerificationResponse decide(UUID id, VerificationDecisionRequest req) {
        UUID callerCompanyId = tenant.currentCompanyId();
        VerificationRequest vr = verifications.findById(id)
                .orElseThrow(() -> new NotFoundException("VerificationRequest", id));

        if (vr.getProducerCompanyId().equals(callerCompanyId)) {
            throw new BusinessRuleException("Producer cannot verify its own calculation");
        }
        if (vr.getVerifierCompanyId() != null && !vr.getVerifierCompanyId().equals(callerCompanyId)) {
            throw new NotFoundException("VerificationRequest", id);
        }
        if (vr.getStatus() != VerificationStatus.PENDING) {
            throw new ConflictException("Verification is already finalized");
        }

        BatchCalculation calc = vr.getCalculation();
        ProductionBatch batch = calc.getBatch();
        String comment = trimOrNull(req.comment());
        String verifierName = req.verifierName().trim();
        String accreditationId = trimOrNull(req.accreditationId());

        if (req.decision() == Decision.REJECT) {
            if (comment == null) {
                throw new BusinessRuleException("Rejection reason is required");
            }
            vr.reject(callerCompanyId, verifierName, accreditationId, comment);
            batch.markRejectedToCalculated();
            return VerificationResponse.from(verifications.save(vr), null);
        }

        vr.approve(callerCompanyId, verifierName, accreditationId, comment);
        batch.markVerified();
        VerificationRequest saved = verifications.save(vr);
        EmissionSnapshot snapshot = snapshots.save(EmissionSnapshot.lockFrom(saved, calc, batch));
        return VerificationResponse.from(saved, snapshot);
    }

    @Transactional(readOnly = true)
    public VerificationResponse get(UUID id) {
        UUID callerCompanyId = tenant.currentCompanyId();
        VerificationRequest vr = verifications.findById(id)
                .orElseThrow(() -> new NotFoundException("VerificationRequest", id));

        boolean isProducer = vr.getProducerCompanyId().equals(callerCompanyId);
        boolean isAssignedVerifier = vr.getVerifierCompanyId() != null
                && vr.getVerifierCompanyId().equals(callerCompanyId);
        if (!isProducer && !isAssignedVerifier) {
            throw new NotFoundException("VerificationRequest", id);
        }

        EmissionSnapshot snapshot = snapshots.findByVerificationId(vr.getId()).orElse(null);
        return VerificationResponse.from(vr, snapshot);
    }

    private static String trimOrNull(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return raw.trim();
    }
}
