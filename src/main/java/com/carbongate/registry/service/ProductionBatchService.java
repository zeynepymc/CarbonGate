package com.carbongate.registry.service;

import com.carbongate.common.error.BusinessRuleException;
import com.carbongate.common.error.ConflictException;
import com.carbongate.common.error.NotFoundException;
import com.carbongate.common.tenant.TenantContext;
import com.carbongate.common.web.PageResponse;
import com.carbongate.registry.api.dto.BatchRequest;
import com.carbongate.registry.api.dto.BatchResponse;
import com.carbongate.registry.api.dto.BatchUpdateRequest;
import com.carbongate.registry.domain.Installation;
import com.carbongate.registry.domain.Product;
import com.carbongate.registry.domain.ProductionBatch;
import com.carbongate.registry.domain.ProductionProcess;
import com.carbongate.registry.repository.InstallationRepository;
import com.carbongate.registry.repository.ProductRepository;
import com.carbongate.registry.repository.ProductionBatchRepository;
import com.carbongate.registry.repository.ProductionProcessRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class ProductionBatchService {

    private final TenantContext tenant;
    private final InstallationRepository installations;
    private final ProductionProcessRepository processes;
    private final ProductRepository products;
    private final ProductionBatchRepository batches;

    public ProductionBatchService(TenantContext tenant,
                                  InstallationRepository installations,
                                  ProductionProcessRepository processes,
                                  ProductRepository products,
                                  ProductionBatchRepository batches) {
        this.tenant = tenant;
        this.installations = installations;
        this.processes = processes;
        this.products = products;
        this.batches = batches;
    }

    public BatchResponse create(BatchRequest req) {
        if (req.periodEnd().isBefore(req.periodStart())) {
            throw new BusinessRuleException("periodEnd must not be before periodStart");
        }
        String reference = normalizeReference(req.batchReference());
        UUID companyId = tenant.currentCompanyId();

        Installation installation = installations.findByIdAndCompanyId(req.installationId(), companyId)
                .orElseThrow(() -> new NotFoundException("Installation", req.installationId()));
        ProductionProcess process = processes.findByIdAndInstallationId(req.processId(), installation.getId())
                .orElseThrow(() -> new NotFoundException("ProductionProcess", req.processId()));
        Product product = products.findById(req.cnCode())
                .orElseThrow(() -> new NotFoundException("Product", req.cnCode()));

        if (product.getCategory() != process.getCategory()) {
            throw new BusinessRuleException(
                    "Product category " + product.getCategory()
                            + " does not match process category " + process.getCategory());
        }
        if (reference != null && batches.existsByCompanyIdAndBatchReference(companyId, reference)) {
            throw new ConflictException("Batch reference '" + reference + "' already exists");
        }

        ProductionBatch batch = new ProductionBatch(
                companyId, installation, process, product,
                reference, req.quantityTonnes(), req.periodStart(), req.periodEnd());
        return BatchResponse.from(batches.save(batch));
    }

    public BatchResponse update(UUID id, BatchUpdateRequest req) {
        if (req.periodEnd().isBefore(req.periodStart())) {
            throw new BusinessRuleException("periodEnd must not be before periodStart");
        }
        UUID companyId = tenant.currentCompanyId();
        ProductionBatch batch = batches.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new NotFoundException("ProductionBatch", id));
        String reference = normalizeReference(req.batchReference());
        if (reference != null && !reference.equals(batch.getBatchReference())
                && batches.existsByCompanyIdAndBatchReference(companyId, reference)) {
            throw new ConflictException("Batch reference '" + reference + "' already exists");
        }
        batch.updateMutableFields(reference, req.quantityTonnes(), req.periodStart(), req.periodEnd());
        return BatchResponse.from(batches.save(batch));
    }

    @Transactional(readOnly = true)
    public PageResponse<BatchResponse> list(Pageable pageable) {
        UUID companyId = tenant.currentCompanyId();
        return PageResponse.of(batches.findAllByCompanyId(companyId, pageable), BatchResponse::from);
    }

    @Transactional(readOnly = true)
    public BatchResponse get(UUID id) {
        ProductionBatch batch = batches.findByIdAndCompanyId(id, tenant.currentCompanyId())
                .orElseThrow(() -> new NotFoundException("ProductionBatch", id));
        return BatchResponse.from(batch);
    }

    private static String normalizeReference(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return raw.trim();
    }
}
