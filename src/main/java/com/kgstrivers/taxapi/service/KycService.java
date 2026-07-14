package com.kgstrivers.taxapi.service;

import com.kgstrivers.taxapi.client.SandboxApiClient;
import com.kgstrivers.taxapi.dto.PanVerificationRequest;
import com.kgstrivers.taxapi.dto.PanVerificationResponse;
import com.kgstrivers.taxapi.dto.SandboxEnvelope;
import com.kgstrivers.taxapi.dto.SandboxPanVerificationRequest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

/**
 * Business layer. Controllers talk to this; this talks to SandboxApiClient.
 * Add caching, persistence, audit-logging here — NOT in the client.
 */
@Service
public class KycService {

    private static final ParameterizedTypeReference<SandboxEnvelope<PanVerificationResponse>>
            PAN_RESPONSE_TYPE = new ParameterizedTypeReference<>() {};

    private final SandboxApiClient sandboxApiClient;

    public KycService(SandboxApiClient sandboxApiClient) {
        this.sandboxApiClient = sandboxApiClient;
    }

    public PanVerificationResponse verifyPan(PanVerificationRequest request) {
        SandboxEnvelope<PanVerificationResponse> envelope =
                sandboxApiClient.post("/kyc/pan/verify",
                        SandboxPanVerificationRequest.from(request), PAN_RESPONSE_TYPE);
        return envelope.data();
    }
}
