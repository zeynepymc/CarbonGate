package com.carbongate.verification.repository;

import com.carbongate.verification.domain.VerificationRequest;
import com.carbongate.verification.domain.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.UUID;

public interface VerificationRequestRepository extends JpaRepository<VerificationRequest, UUID> {

    boolean existsByCalculationIdAndStatusIn(UUID calculationId, Collection<VerificationStatus> statuses);
}
