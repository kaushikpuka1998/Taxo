package com.kgstrivers.taxapi.controller;

import com.kgstrivers.taxapi.dto.PanVerificationRequest;
import com.kgstrivers.taxapi.dto.PanVerificationResponse;
import com.kgstrivers.taxapi.service.KycService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * YOUR public API. Clients hit this; they never know Sandbox exists.
 */
@RestController
@RequestMapping("/api/v1/kyc")
public class KycController {

    private final KycService kycService;

    public KycController(KycService kycService) {
        this.kycService = kycService;
    }

    @PostMapping("/pan/verify")
    public ResponseEntity<PanVerificationResponse> verifyPan(
            @Valid @RequestBody PanVerificationRequest request) {
        return ResponseEntity.ok(kycService.verifyPan(request));
    }
}
