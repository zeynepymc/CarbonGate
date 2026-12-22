package com.carbongate.calculation.api;

import com.carbongate.calculation.api.dto.BatchCalculationRequest;
import com.carbongate.calculation.api.dto.EmbeddedEmissionsResponse;
import com.carbongate.calculation.service.BatchCalculationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/production-batches")
public class BatchCalculationController {

    private final BatchCalculationService calculationService;

    public BatchCalculationController(BatchCalculationService calculationService) {
        this.calculationService = calculationService;
    }

    @PostMapping("/{id}/calculations")
    public ResponseEntity<EmbeddedEmissionsResponse> runCalculation(
            @PathVariable UUID id,
            @Valid @RequestBody BatchCalculationRequest payload) {
        EmbeddedEmissionsResponse result = calculationService.calculate(id, payload);
        URI resultLocation = UriComponentsBuilder
                .fromPath("/api/production-batches/{id}/embedded-emissions")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.accepted().location(resultLocation).body(result);
    }

    @GetMapping("/{id}/embedded-emissions")
    public EmbeddedEmissionsResponse fetchEmbeddedEmissions(@PathVariable UUID id) {
        return calculationService.getLatestForBatch(id);
    }
}
