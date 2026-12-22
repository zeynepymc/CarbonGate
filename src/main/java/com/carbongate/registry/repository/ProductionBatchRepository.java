package com.carbongate.registry.repository;

import com.carbongate.registry.domain.ProductionBatch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProductionBatchRepository extends JpaRepository<ProductionBatch, UUID> {

    Optional<ProductionBatch> findByIdAndCompanyId(UUID id, UUID companyId);

    Page<ProductionBatch> findAllByCompanyId(UUID companyId, Pageable pageable);

    boolean existsByCompanyIdAndBatchReference(UUID companyId, String batchReference);
}
