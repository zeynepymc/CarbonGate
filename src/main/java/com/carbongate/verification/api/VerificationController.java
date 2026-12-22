package com.carbongate.verification.api;

import com.carbongate.verification.api.dto.VerificationDtos.CreateVerificationRequest;
import com.carbongate.verification.api.dto.VerificationDtos.VerificationDecisionRequest;
import com.carbongate.verification.api.dto.VerificationDtos.VerificationResponse;
import com.carbongate.verification.service.VerificationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

@RestController
@RequestMapping("/api/verifications")
public class VerificationController {

    private final VerificationService verificationService;

    public VerificationController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }

    @PostMapping
    public ResponseEntity<VerificationResponse> requestReview(@Valid @RequestBody CreateVerificationRequest req) {
        var created = verificationService.submit(req);
        var uri = UriComponentsBuilder.fromPath("/api/verifications/{id}")
                .buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(uri).body(created);
    }

    @PutMapping("/{id}")
    public VerificationResponse recordDecision(@PathVariable UUID id,
                                               @Valid @RequestBody VerificationDecisionRequest req) {
        return verificationService.decide(id, req);
    }

    @GetMapping("/{id}")
    public VerificationResponse getReview(@PathVariable UUID id) {
        return verificationService.get(id);
    }
}
