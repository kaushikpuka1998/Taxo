package com.kgstrivers.taxapi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Sandbox wraps most responses as { "code": 200, "timestamp": ..., "data": {...} }.
 * Generic envelope so every DTO doesn't repeat this.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SandboxEnvelope<T>(
        Integer code,
        Long timestamp,
        String transactionId,
        T data
) {}
