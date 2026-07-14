package com.kgstrivers.taxapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SandboxAuthResponse(
        @JsonProperty("access_token") String accessToken
) {}
