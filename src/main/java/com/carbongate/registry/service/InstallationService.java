package com.carbongate.registry.service;

import com.carbongate.calculation.engine.EmissionCalculator;
import com.carbongate.calculation.persistence.BatchCalculation;
import com.carbongate.calculation.persistence.BatchCalculationRepository;
import com.carbongate.common.error.NotFoundException;
import com.carbongate.common.tenant.TenantContext;
import com.carbongate.common.web.PageResponse;
import com.carbongate.registry.api.dto.InstallationDetailResponse;
import com.carbongate.registry.api.dto.InstallationRequest;
import com.carbongate.registry.api.dto.InstallationResponse;
import com.carbongate.registry.api.dto.ProcessRequest;
import com.carbongate.registry.api.dto.ProcessResponse;
import com.carbongate.registry.domain.Installation;
import com.carbongate.registry.domain.ProductionProcess;
import com.carbongate.registry.repository.InstallationRepository;
import com.carbongate.registry.repository.ProductionProcessRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class InstallationService {

    private final TenantContext tenant;
    private final InstallationRepository installations;
    private final ProductionProcessRepository processes;
    private final BatchCalculationRepository calculations;

    public InstallationService(TenantContext tenant,
                               InstallationRepository installations,
                               ProductionProcessRepository processes,
                               BatchCalculationRepository calculations) {
        this.tenant = tenant;
        this.installations = installations;
        this.processes = processes;
        this.calculations = calculations;
    }

    public InstallationResponse create(InstallationRequest req) {
        Installation entity = new Installation(tenant.currentCompanyId());
        applyFields(entity, req);
        return InstallationResponse.from(installations.save(entity));
    }

    @Transactional(readOnly = true)
    public PageResponse<InstallationResponse> list(Pageable pageable) {
        UUID companyId = tenant.currentCompanyId();
        return PageResponse.of(installations.findAllByCompanyId(companyId, pageable), InstallationResponse::from);
    }

    @Transactional(readOnly = true)
    public InstallationDetailResponse getDetail(UUID id) {
        Installation entity = loadOwned(id);
        List<ProcessResponse> processList = processes
                .findAllByInstallationIdOrderByCreatedAtAsc(entity.getId())
                .stream()
                .map(ProcessResponse::from)
                .toList();
        BigDecimal intensity = computeWeightedIntensity(entity.getId());
        return InstallationDetailResponse.from(entity, processList, intensity);
    }

    private BigDecimal computeWeightedIntensity(UUID installationId) {
        List<BatchCalculation> latest = calculations.findLatestPerBatchForInstallation(installationId);
        if (latest.isEmpty()) {
            return null;
        }
        BigDecimal totalEmbedded = BigDecimal.ZERO;
        BigDecimal totalQuantity = BigDecimal.ZERO;
        for (BatchCalculation calc : latest) {
            totalEmbedded = totalEmbedded.add(calc.getEmbeddedCbamRelevant());
            totalQuantity = totalQuantity.add(calc.getBatch().getQuantityTonnes());
        }
        if (totalQuantity.signum() == 0) {
            return null;
        }
        return totalEmbedded.divide(totalQuantity, EmissionCalculator.SPECIFIC_SCALE, RoundingMode.HALF_UP);
    }

    public InstallationResponse update(UUID id, InstallationRequest req) {
        Installation entity = loadOwned(id);
        applyFields(entity, req);
        return InstallationResponse.from(installations.save(entity));
    }

    public ProcessResponse addProcess(UUID installationId, ProcessRequest req) {
        Installation entity = loadOwned(installationId);
        ProductionProcess created = new ProductionProcess(entity, req.name().trim(), req.route());
        return ProcessResponse.from(processes.save(created));
    }

    @Transactional(readOnly = true)
    public List<ProcessResponse> listProcesses(UUID installationId) {
        Installation entity = loadOwned(installationId);
        return processes
                .findAllByInstallationIdOrderByCreatedAtAsc(entity.getId())
                .stream()
                .map(ProcessResponse::from)
                .toList();
    }

    private Installation loadOwned(UUID id) {
        return installations.findByIdAndCompanyId(id, tenant.currentCompanyId())
                .orElseThrow(() -> new NotFoundException("Installation", id));
    }

    private static void applyFields(Installation target, InstallationRequest req) {
        String country = req.countryCode().trim().toUpperCase(Locale.ROOT);
        String locode = req.unlocode() == null ? null : req.unlocode().trim().toUpperCase(Locale.ROOT);
        target.update(
                req.name().trim(),
                country,
                req.city(),
                req.address(),
                locode,
                req.mainActivity(),
                req.capacityTonnesPerYear());
    }
}
