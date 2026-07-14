package com.kgstrivers.taxapi.client;

import com.kgstrivers.taxapi.exception.SandboxApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * The single choke-point through which ALL Sandbox calls flow.
 *
 * Responsibilities:
 *  - inject Authorization (access token) on every request
 *  - retry exactly once on 401 after force-refreshing the token
 *  - translate Sandbox errors into SandboxApiException so the rest of
 *    the codebase never sees WebClientResponseException
 */
@Component
public class SandboxApiClient {

    private static final Logger log = LoggerFactory.getLogger(SandboxApiClient.class);

    private final WebClient webClient;
    private final SandboxAuthClient authClient;

    public SandboxApiClient(WebClient sandboxWebClient, SandboxAuthClient authClient) {
        this.webClient = sandboxWebClient;
        this.authClient = authClient;
    }

    public <T> T get(String path, ParameterizedTypeReference<T> responseType) {
        return execute(path, null, responseType, "GET");
    }

    public <B, T> T post(String path, B body, ParameterizedTypeReference<T> responseType) {
        return execute(path, body, responseType, "POST");
    }

    private <B, T> T execute(String path, B body, ParameterizedTypeReference<T> type, String method) {
        try {
            return doCall(path, body, type, method, authClient.getAccessToken());
        } catch (WebClientResponseException.Unauthorized e) {
            log.warn("Sandbox returned 401 for {} {} — refreshing token and retrying once", method, path);
            return doCallSafely(path, body, type, method, authClient.forceRefresh());
        } catch (WebClientResponseException e) {
            throw translate(e, path);
        }
    }

    private <B, T> T doCallSafely(String path, B body, ParameterizedTypeReference<T> type,
                                  String method, String token) {
        try {
            return doCall(path, body, type, method, token);
        } catch (WebClientResponseException e) {
            throw translate(e, path);
        }
    }

    private <B, T> T doCall(String path, B body, ParameterizedTypeReference<T> type,
                            String method, String token) {
        WebClient.RequestBodySpec spec = webClient
                .method(org.springframework.http.HttpMethod.valueOf(method))
                .uri(path)
                .header("Authorization", token);

        WebClient.ResponseSpec response = (body != null)
                ? spec.bodyValue(body).retrieve()
                : spec.retrieve();

        return response
                .onStatus(HttpStatusCode::is5xxServerError, r ->
                        r.bodyToMono(String.class).map(msg ->
                                new SandboxApiException(r.statusCode().value(),
                                        "Sandbox upstream error: " + msg)))
                .bodyToMono(type)
                .block();
    }

    private SandboxApiException translate(WebClientResponseException e, String path) {
        log.error("Sandbox call failed [{}] {}: {}", e.getStatusCode(), path,
                e.getResponseBodyAsString());
        return new SandboxApiException(e.getStatusCode().value(),
                "Sandbox API error on " + path + ": " + e.getResponseBodyAsString());
    }
}
