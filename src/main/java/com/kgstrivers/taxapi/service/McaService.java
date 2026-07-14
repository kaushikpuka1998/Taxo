package com.kgstrivers.taxapi.service;

import com.kgstrivers.taxapi.client.SandboxApiClient;
import com.kgstrivers.taxapi.dto.CompanyMasterData;
import com.kgstrivers.taxapi.dto.SandboxEnvelope;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class McaService {

    private static final ParameterizedTypeReference<SandboxEnvelope<List<CompanyMasterData>>>
            COMPANY_RESPONSE_TYPE = new ParameterizedTypeReference<>() {};

    private final SandboxApiClient sandboxApiClient;

    public McaService(SandboxApiClient sandboxApiClient) {
        this.sandboxApiClient = sandboxApiClient;
    }

    /** Fetch company master data by CIN or LLPIN. */
    public List<CompanyMasterData> getCompanyMasterData(String cin) {
        SandboxEnvelope<List<CompanyMasterData>> envelope = sandboxApiClient.post(
                "/kyc/mca/company/master-data", Map.of("cin", cin), COMPANY_RESPONSE_TYPE);
        return envelope.data();
    }
}
