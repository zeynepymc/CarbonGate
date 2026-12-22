package com.carbongate.registry.api;

import com.carbongate.common.web.PageResponse;
import com.carbongate.registry.api.dto.BatchRequest;
import com.carbongate.registry.api.dto.BatchResponse;
import com.carbongate.registry.api.dto.BatchUpdateRequest;
import com.carbongate.registry.service.ProductionBatchService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/production-batches")
public class BatchRegistryController {

    private final ProductionBatchService batchService;

    public BatchRegistryController(ProductionBatchService batchService) {
        this.batchService = batchService;
    }

    @PostMapping
    public ResponseEntity<BatchResponse> recordProductionBatch(@Valid @RequestBody BatchRequest payload) {
        BatchResponse saved = batchService.create(payload);
        URI location = UriComponentsBuilder.fromPath("/api/production-batches/{id}")
                .buildAndExpand(saved.id())
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @GetMapping
    public PageResponse<BatchResponse> listCompanyBatches(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return batchService.list(pageable);
    }

    @GetMapping("/{id}")
    public BatchResponse fetchProductionBatch(@PathVariable UUID id) {
        return batchService.get(id);
    }

    @PutMapping("/{id}")
    public BatchResponse reviseProductionBatch(@PathVariable UUID id,
                                               @Valid @RequestBody BatchUpdateRequest payload) {
        return batchService.update(id, payload);
    }
}
