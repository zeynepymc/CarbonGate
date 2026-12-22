package com.carbongate.reporting.carbonprice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CarbonPriceRepository extends JpaRepository<CarbonPriceRecord, UUID> {

    List<CarbonPriceRecord> findAllByInstallationIdAndCompanyIdOrderByReportingYearDescCreatedAtDesc(
            UUID installationId, UUID companyId);

    List<CarbonPriceRecord> findAllByInstallationIdAndCompanyIdAndReportingYearOrderByCreatedAtDesc(
            UUID installationId, UUID companyId, int reportingYear);

    List<CarbonPriceRecord> findAllByCompanyIdAndReportingYearOrderByCreatedAtAsc(
            UUID companyId, int reportingYear);

    List<CarbonPriceRecord> findAllByCompanyId(UUID companyId);
}
