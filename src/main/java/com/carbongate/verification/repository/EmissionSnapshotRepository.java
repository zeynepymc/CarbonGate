package com.carbongate.verification.repository;

import com.carbongate.verification.domain.EmissionSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmissionSnapshotRepository extends JpaRepository<EmissionSnapshot, UUID> {

    Optional<EmissionSnapshot> findByVerificationId(UUID verificationId);

    Optional<EmissionSnapshot> findByBatchId(UUID batchId);

    List<EmissionSnapshot> findAllByProducerCompanyIdAndPeriodEndBetweenOrderByPeriodStartAsc(
            UUID producerCompanyId, LocalDate start, LocalDate end);
}
