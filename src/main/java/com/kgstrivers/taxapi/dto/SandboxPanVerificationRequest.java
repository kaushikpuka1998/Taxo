package com.kgstrivers.taxapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Internal payload for Sandbox POST /kyc/pan/verify.
 * Sandbox requires the "@entity" discriminator field; our public DTO doesn't expose it.
 */
public record SandboxPanVerificationRequest(
        @JsonProperty("@entity") String entity,
        @JsonProperty("pan") String pan,
        @JsonProperty("name_as_per_pan") String nameAsPerPan,
        @JsonProperty("date_of_birth") String dateOfBirth,
        @JsonProperty("consent") String consent,
        @JsonProperty("reason") String reason
) {
    private static final String ENTITY = "in.co.sandbox.kyc.pan_verification.request";

    public static SandboxPanVerificationRequest from(PanVerificationRequest r) {
        return new SandboxPanVerificationRequest(
                ENTITY, r.pan(), r.nameAsPerPan(), r.dateOfBirth(), r.consent(), r.reason());
    }
}
