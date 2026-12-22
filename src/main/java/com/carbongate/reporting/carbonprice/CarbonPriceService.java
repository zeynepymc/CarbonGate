package com.carbongate.reporting.carbonprice;

import com.carbongate.common.error.NotFoundException;
import com.carbongate.common.tenant.TenantContext;
import com.carbongate.registry.domain.Installation;
import com.carbongate.registry.repository.InstallationRepository;
import com.carbongate.reporting.carbonprice.CarbonPriceDtos.CarbonPriceResponse;
import com.carbongate.reporting.carbonprice.CarbonPriceDtos.CreateCarbonPriceRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CarbonPriceService {

    private final TenantContext tenant;
    private final InstallationRepository installations;
    private final CarbonPriceRepository carbonPrices;

    public CarbonPriceService(TenantContext tenant,
                              InstallationRepository installations,
                              CarbonPriceRepository carbonPrices) {
        this.tenant = tenant;
        this.installations = installations;
        this.carbonPrices = carbonPrices;
    }

    public CarbonPriceResponse record(UUID installationId, CreateCarbonPriceRequest req) {
        UUID companyId = tenant.currentCompanyId();
        Installation installation = installations.findByIdAndCompanyId(installationId, companyId)
                .orElseThrow(() -> new NotFoundException("Installation", installationId));
        String evidence = req.evidenceReference() == null || req.evidenceReference().isBlank()
                ? null
                : req.evidenceReference().trim();

        CarbonPriceRecord entity = CarbonPriceRecord.create(
                companyId,
                installation,
                req.instrumentName().trim(),
                req.reportingYear(),
                req.coveredEmissionsTco2e(),
                req.pricePerTco2eEur(),
                req.rebateEur(),
                evidence);
        return CarbonPriceResponse.from(carbonPrices.save(entity));
    }

    @Transactional(readOnly = true)
    public List<CarbonPriceResponse> listForInstallation(UUID installationId, Integer year) {
        UUID companyId = tenant.currentCompanyId();
        installations.findByIdAndCompanyId(installationId, companyId)
                .orElseThrow(() -> new NotFoundException("Installation", installationId));

        List<CarbonPriceRecord> entries = year == null
                ? carbonPrices.findAllByInstallationIdAndCompanyIdOrderByReportingYearDescCreatedAtDesc(
                        installationId, companyId)
                : carbonPrices.findAllByInstallationIdAndCompanyIdAndReportingYearOrderByCreatedAtDesc(
                        installationId, companyId, year);
        return entries.stream().map(CarbonPriceResponse::from).toList();
    }
}
