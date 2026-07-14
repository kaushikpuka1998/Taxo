package com.kgstrivers.taxapi.client;

import com.kgstrivers.taxapi.config.SandboxProperties;
import com.kgstrivers.taxapi.dto.SandboxAuthResponse;
import com.kgstrivers.taxapi.exception.SandboxApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Handles POST /authenticate and caches the access token in memory.
 *
 * Sandbox tokens are valid for 24h; we refresh 5 minutes early to avoid
 * racing against expiry. Thread-safe: only one thread refreshes at a time,
 * others reuse the cached token.
 *
 * NOTE: in a multi-instance deployment, move this cache to Redis so all
 * nodes share one token instead of each fetching its own.
 */
@Component
public class SandboxAuthClient {

    private static final Logger log = LoggerFactory.getLogger(SandboxAuthClient.class);
    private static final Duration SAFETY_WINDOW = Duration.ofMinutes(5);
    private static final Duration TOKEN_TTL = Duration.ofHours(24);

    private final WebClient webClient;
    private final SandboxProperties props;
    private final ReentrantLock refreshLock = new ReentrantLock();

    private volatile String cachedToken;
    private volatile Instant expiresAt = Instant.EPOCH;

    public SandboxAuthClient(WebClient sandboxWebClient, SandboxProperties props) {
        this.webClient = sandboxWebClient;
        this.props = props;
    }

    public String getAccessToken() {
        if (isValid()) {
            return cachedToken;
        }
        refreshLock.lock();
        try {
            // Double-check: another thread may have refreshed while we waited
            if (isValid()) {
                return cachedToken;
            }
            return refreshToken();
        } finally {
            refreshLock.unlock();
        }
    }

    /** Force-refresh, e.g. after a 401 from Sandbox. */
    public String forceRefresh() {
        refreshLock.lock();
        try {
            return refreshToken();
        } finally {
            refreshLock.unlock();
        }
    }

    private boolean isValid() {
        return cachedToken != null && Instant.now().isBefore(expiresAt.minus(SAFETY_WINDOW));
    }

    private String refreshToken() {
        log.info("Refreshing Sandbox access token");
        SandboxAuthResponse response = webClient.post()
                .uri("/authenticate")
                .header("x-api-secret", props.apiSecret())
                .retrieve()
                .bodyToMono(SandboxAuthResponse.class)
                .blockOptional()
                .orElseThrow(() -> new SandboxApiException(502, "Empty auth response from Sandbox"));

        if (response.accessToken() == null) {
            throw new SandboxApiException(502, "Sandbox auth failed: no access_token in response");
        }

        cachedToken = response.accessToken();
        expiresAt = Instant.now().plus(TOKEN_TTL);
        return cachedToken;
    }
}
