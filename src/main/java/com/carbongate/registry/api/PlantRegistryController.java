package com.carbongate.registry.api;

import com.carbongate.common.web.PageResponse;
import com.carbongate.registry.api.dto.InstallationDetailResponse;
import com.carbongate.registry.api.dto.InstallationRequest;
import com.carbongate.registry.api.dto.InstallationResponse;
import com.carbongate.registry.api.dto.ProcessRequest;
import com.carbongate.registry.api.dto.ProcessResponse;
import com.carbongate.registry.service.InstallationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/installations")
public class PlantRegistryController {

    private final InstallationService plantService;

    public PlantRegistryController(InstallationService plantService) {
        this.plantService = plantService;
    }

    @PostMapping
    public ResponseEntity<InstallationResponse> registerPlant(@Valid @RequestBody InstallationRequest req) {
        var created = plantService.create(req);
        var uri = UriComponentsBuilder.fromPath("/api/installations/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(uri).body(created);
    }

    @GetMapping
    public PageResponse<InstallationResponse> listPlants(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return plantService.list(pageable);
    }

    @GetMapping("/{id}")
    public InstallationDetailResponse getPlantSummary(@PathVariable UUID id) {
        return plantService.getDetail(id);
    }

    @PutMapping("/{id}")
    public InstallationResponse revisePlant(@PathVariable UUID id, @Valid @RequestBody InstallationRequest req) {
        return plantService.update(id, req);
    }

    @PostMapping("/{id}/processes")
    @ResponseStatus(HttpStatus.CREATED)
    public ProcessResponse defineProcess(@PathVariable UUID id, @Valid @RequestBody ProcessRequest req) {
        return plantService.addProcess(id, req);
    }

    @GetMapping("/{id}/processes")
    public List<ProcessResponse> listProcesses(@PathVariable UUID id) {
        return plantService.listProcesses(id);
    }
}
