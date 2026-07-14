package com.kgstrivers.taxapi.controller;

import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.DocumentFiles;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.EntityDetails;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.InitiateSessionRequest;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.SessionInitiated;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.SessionStatus;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.UserProfile;
import com.kgstrivers.taxapi.service.EntityLockerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/entitylocker")
public class EntityLockerController {

    private final EntityLockerService entityLockerService;

    public EntityLockerController(EntityLockerService entityLockerService) {
        this.entityLockerService = entityLockerService;
    }

    /** Start a consent session; redirect your user to the returned authorization_url. */
    @PostMapping("/sessions")
    public ResponseEntity<SessionInitiated> initiateSession(
            @Valid @RequestBody InitiateSessionRequest request) {
        return ResponseEntity.ok(entityLockerService.initiateSession(request));
    }

    /** Poll consent status; documents_consented appears once status = succeeded. */
    @GetMapping("/sessions/{sessionId}/status")
    public ResponseEntity<SessionStatus> getSessionStatus(
            @PathVariable @NotBlank String sessionId) {
        return ResponseEntity.ok(entityLockerService.getSessionStatus(sessionId));
    }

    /** Fetch a consented document; returns pre-signed download URLs (valid ~60 min). */
    @GetMapping("/sessions/{sessionId}/documents/{docType}")
    public ResponseEntity<DocumentFiles> fetchDocument(
            @PathVariable @NotBlank String sessionId,
            @PathVariable
            @Pattern(regexp = "company_master_details|gstn_details|udhyam_certificate",
                    message = "docType must be company_master_details, gstn_details or udhyam_certificate")
            String docType) {
        return ResponseEntity.ok(entityLockerService.fetchDocument(sessionId, docType));
    }

    /** Verified details of the business entity that granted consent. */
    @GetMapping("/sessions/{sessionId}/entity")
    public ResponseEntity<EntityDetails> getEntityDetails(
            @PathVariable @NotBlank String sessionId) {
        return ResponseEntity.ok(entityLockerService.getEntityDetails(sessionId));
    }

    /** Profile of the authorized representative who granted consent. */
    @GetMapping("/sessions/{sessionId}/user-profile")
    public ResponseEntity<UserProfile> getUserProfile(
            @PathVariable @NotBlank String sessionId) {
        return ResponseEntity.ok(entityLockerService.getUserProfile(sessionId));
    }
}
