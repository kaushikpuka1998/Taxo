package com.kgstrivers.taxapi.service;

import com.kgstrivers.taxapi.client.SandboxApiClient;
import com.kgstrivers.taxapi.dto.SandboxEnvelope;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.DocumentFiles;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.EntityDetails;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.InitiateSessionRequest;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.SandboxInitiateSessionRequest;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.SessionInitiated;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.SessionStatus;
import com.kgstrivers.taxapi.dto.entitylocker.EntityLockerDtos.UserProfile;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

/**
 * EntityLocker consent flow:
 *  1. initiateSession -> redirect user to authorization_url
 *  2. getSessionStatus -> poll until status = succeeded
 *  3. fetchDocument / getEntityDetails / getUserProfile using the session_id
 * Documents are retained by Sandbox for only 60 minutes after retrieval.
 */
@Service
public class EntityLockerService {

    private static final ParameterizedTypeReference<SandboxEnvelope<SessionInitiated>>
            INIT_TYPE = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<SandboxEnvelope<SessionStatus>>
            STATUS_TYPE = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<SandboxEnvelope<DocumentFiles>>
            DOCUMENT_TYPE = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<SandboxEnvelope<EntityDetails>>
            ENTITY_TYPE = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<SandboxEnvelope<UserProfile>>
            PROFILE_TYPE = new ParameterizedTypeReference<>() {};

    private final SandboxApiClient sandboxApiClient;

    public EntityLockerService(SandboxApiClient sandboxApiClient) {
        this.sandboxApiClient = sandboxApiClient;
    }

    public SessionInitiated initiateSession(InitiateSessionRequest request) {
        return sandboxApiClient.post("/kyc/entitylocker/sessions/init",
                SandboxInitiateSessionRequest.from(request), INIT_TYPE).data();
    }

    public SessionStatus getSessionStatus(String sessionId) {
        return sandboxApiClient.get(
                "/kyc/entitylocker/sessions/" + sessionId + "/status", STATUS_TYPE).data();
    }

    /** docType: company_master_details | gstn_details | udhyam_certificate (must be consented). */
    public DocumentFiles fetchDocument(String sessionId, String docType) {
        return sandboxApiClient.get(
                "/kyc/entitylocker/sessions/" + sessionId + "/documents/" + docType,
                DOCUMENT_TYPE).data();
    }

    public EntityDetails getEntityDetails(String sessionId) {
        return sandboxApiClient.get(
                "/kyc/entitylocker/sessions/" + sessionId + "/entity", ENTITY_TYPE).data();
    }

    public UserProfile getUserProfile(String sessionId) {
        return sandboxApiClient.get(
                "/kyc/entitylocker/sessions/" + sessionId + "/user/profile", PROFILE_TYPE).data();
    }
}
