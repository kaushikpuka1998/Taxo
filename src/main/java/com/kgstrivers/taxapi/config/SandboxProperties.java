package com.kgstrivers.taxapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds Sandbox credentials & base URL from application.yml.
 *
 * sandbox:
 *   base-url: https://api.sandbox.co.in
 *   api-key: ${SANDBOX_API_KEY}
 *   api-secret: ${SANDBOX_API_SECRET}
 *   api-version: 1.0
 */
@ConfigurationProperties(prefix = "sandbox")
public record SandboxProperties(
        String baseUrl,
        String apiKey,
        String apiSecret,
        String apiVersion
) {}
