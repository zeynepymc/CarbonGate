package com.carbongate.registry.repository;

import com.carbongate.registry.domain.ProductionProcess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductionProcessRepository extends JpaRepository<ProductionProcess, UUID> {

    Optional<ProductionProcess> findByIdAndInstallationId(UUID id, UUID installationId);

    List<ProductionProcess> findAllByInstallationIdOrderByCreatedAtAsc(UUID installationId);
}
