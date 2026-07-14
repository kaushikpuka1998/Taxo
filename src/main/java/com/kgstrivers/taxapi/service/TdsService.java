package com.kgstrivers.taxapi.service;

import com.kgstrivers.taxapi.client.SandboxApiClient;
import com.kgstrivers.taxapi.dto.SandboxEnvelope;
import com.kgstrivers.taxapi.dto.TdsEfileJobStatus;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class TdsService {

    private static final ParameterizedTypeReference<SandboxEnvelope<TdsEfileJobStatus>>
            JOB_STATUS_TYPE = new ParameterizedTypeReference<>() {};

    private final SandboxApiClient sandboxApiClient;

    public TdsService(SandboxApiClient sandboxApiClient) {
        this.sandboxApiClient = sandboxApiClient;
    }

    /** Poll the status of an e-filed TDS return job. */
    public TdsEfileJobStatus getEfileJobStatus(String jobId) {
        String path = UriComponentsBuilder.fromPath("/tds/compliance/e-file")
                .queryParam("job_id", jobId)
                .toUriString();
        return sandboxApiClient.get(path, JOB_STATUS_TYPE).data();
    }
}
