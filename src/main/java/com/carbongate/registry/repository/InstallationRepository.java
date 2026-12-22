package com.carbongate.registry.repository;

import com.carbongate.registry.domain.Installation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface InstallationRepository extends JpaRepository<Installation, UUID> {

    Optional<Installation> findByIdAndCompanyId(UUID id, UUID companyId);

    Page<Installation> findAllByCompanyId(UUID companyId, Pageable pageable);
}
