package com.kgstrivers.taxapi.dto.entitylocker;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.List;
import java.util.Map;

/** DTOs for Sandbox EntityLocker consent flow (/kyc/entitylocker/*). */
public final class EntityLockerDtos {

    private EntityLockerDtos() {}

    /** Public request to start a consent session. */
    public record InitiateSessionRequest(
            @JsonProperty("flow")
            @NotBlank
            @Pattern(regexp = "signin|signup", message = "flow must be 'signin' or 'signup'")
            String flow,

            @JsonProperty("redirect_url")
            @NotBlank
            @Pattern(regexp = "^https://.*", message = "redirect_url must be an https URL")
            String redirectUrl,

            /** Optional. Unix millis; must be >= 1h from now per Sandbox. */
            @JsonProperty("consent_expiry")
            Long consentExpiry
    ) {}

    /** Internal payload sent to Sandbox (adds the @entity discriminator). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SandboxInitiateSessionRequest(
            @JsonProperty("@entity") String entity,
            @JsonProperty("flow") String flow,
            @JsonProperty("redirect_url") String redirectUrl,
            @JsonProperty("consent_expiry") Long consentExpiry
    ) {
        private static final String ENTITY = "in.co.sandbox.kyc.entitylocker.session.request";

        public static SandboxInitiateSessionRequest from(InitiateSessionRequest r) {
            return new SandboxInitiateSessionRequest(
                    ENTITY, r.flow(), r.redirectUrl(), r.consentExpiry());
        }
    }

    /** data of POST /sessions/init: redirect the user to authorizationUrl, keep sessionId. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SessionInitiated(
            @JsonProperty("authorization_url") String authorizationUrl,
            @JsonProperty("session_id") String sessionId
    ) {}

    /** data of GET /sessions/{id}/status. documentsConsented present only when status=succeeded. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SessionStatus(
            @JsonProperty("id") String id,
            @JsonProperty("status") String status,
            @JsonProperty("documents_consented") List<String> documentsConsented,
            @JsonProperty("created_at") Long createdAt,
            @JsonProperty("updated_at") Long updatedAt
    ) {}

    /** data of GET /sessions/{id}/documents/{doc_type}. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DocumentFiles(
            @JsonProperty("files") List<DocumentFile> files
    ) {}

    /** One downloadable file; url is a pre-signed S3 link (expires ~1h, docs deleted after 60 min). */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DocumentFile(
            @JsonProperty("url") String url,
            @JsonProperty("size") Long size,
            @JsonProperty("metadata") Map<String, Object> metadata
    ) {}

    /** data of GET /sessions/{id}/entity. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record EntityDetails(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("date_of_incorporation") String dateOfIncorporation,
            @JsonProperty("email") String email,
            @JsonProperty("mobile") String mobile,
            @JsonProperty("verified_by") String verifiedBy
    ) {}

    /** data of GET /sessions/{id}/user/profile. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UserProfile(
            @JsonProperty("id") String id,
            @JsonProperty("name") String name,
            @JsonProperty("date_of_birth") String dateOfBirth,
            @JsonProperty("mobile") String mobile,
            @JsonProperty("gender") String gender,
            @JsonProperty("eaadhaar") Boolean eaadhaar
    ) {}
}
