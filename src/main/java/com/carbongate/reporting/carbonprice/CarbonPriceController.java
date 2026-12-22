package com.carbongate.reporting.carbonprice;

import com.carbongate.reporting.carbonprice.CarbonPriceDtos.CarbonPriceResponse;
import com.carbongate.reporting.carbonprice.CarbonPriceDtos.CreateCarbonPriceRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/installations/{installationId}/carbon-prices")
public class CarbonPriceController {

    private final CarbonPriceService carbonPriceService;

    public CarbonPriceController(CarbonPriceService carbonPriceService) {
        this.carbonPriceService = carbonPriceService;
    }

    @PostMapping
    public ResponseEntity<CarbonPriceResponse> recordCarbonPrice(
            @PathVariable UUID installationId,
            @Valid @RequestBody CreateCarbonPriceRequest req) {
        CarbonPriceResponse created = carbonPriceService.record(installationId, req);
        URI location = UriComponentsBuilder
                .fromPath("/api/installations/{installationId}/carbon-prices/{id}")
                .buildAndExpand(installationId, created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<CarbonPriceResponse> listCarbonPrices(
            @PathVariable UUID installationId,
            @RequestParam(required = false) Integer year) {
        return carbonPriceService.listForInstallation(installationId, year);
    }
}
