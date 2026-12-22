package com.carbongate.calculation.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BatchCalculationRepository extends JpaRepository<BatchCalculation, UUID> {

    Optional<BatchCalculation> findTopByBatchIdOrderByVersionNumberDesc(UUID batchId);

    Optional<BatchCalculation> findByIdAndCompanyId(UUID id, UUID companyId);

    @Query("""
            SELECT c FROM BatchCalculation c
            JOIN FETCH c.batch b
            WHERE b.installation.id = :installationId
              AND c.versionNumber = (
                  SELECT MAX(c2.versionNumber) FROM BatchCalculation c2 WHERE c2.batch.id = b.id
              )
            """)
    List<BatchCalculation> findLatestPerBatchForInstallation(@Param("installationId") UUID installationId);

    @Query("""
            SELECT c FROM BatchCalculation c
            JOIN FETCH c.batch b
            JOIN FETCH b.installation i
            JOIN FETCH b.product p
            WHERE c.companyId = :companyId
              AND c.versionNumber = (
                  SELECT MAX(c2.versionNumber) FROM BatchCalculation c2 WHERE c2.batch.id = b.id
              )
            ORDER BY b.periodEnd DESC
            """)
    List<BatchCalculation> findLatestPerBatchForCompany(@Param("companyId") UUID companyId);
}
