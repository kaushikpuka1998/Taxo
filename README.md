# Tax API

Spring Boot service that wraps [Sandbox](https://developer.sandbox.co.in/) tax/KYC APIs behind a clean internal API. Clients never talk to Sandbox directly — this service handles authentication, token caching, retries, and error translation.

## Stack

- Java 21, Spring Boot 3.4.x (Gradle, wrapper included)
- Spring Web (REST API) + WebFlux `WebClient` (outbound calls to Sandbox)
- Bean Validation (jakarta-validation)

## Setup

### Prerequisites

- JDK 21
- Sandbox API credentials ([sign up](https://accounts.sandbox.co.in/signup))

### Configuration

Credentials are read from environment variables (see `src/main/resources/application.yml`):

```bash
export SANDBOX_API_KEY=your_key
export SANDBOX_API_SECRET=your_secret
```

In IntelliJ, set these under Run Configuration → Environment variables.

`application.yml` defaults:

| Property | Default | Notes |
|---|---|---|
| `server.port` | `8081` | |
| `sandbox.base-url` | `https://api.sandbox.co.in` | Use `https://test-api.sandbox.co.in` with test credentials |
| `sandbox.api-version` | `1.0` | |

### Run

```bash
./gradlew bootRun
# or override the port:
./gradlew bootRun --args='--server.port=9090'
```

## API Endpoints

### KYC — PAN

**POST** `/api/v1/kyc/pan/verify`

```bash
curl -X POST http://localhost:8081/api/v1/kyc/pan/verify \
  -H "Content-Type: application/json" \
  -d '{"pan":"ABCDE1234F","name_as_per_pan":"John Doe","date_of_birth":"01/01/1990","consent":"Y","reason":"KYC verification"}'
```

Validation: `pan` matches `[A-Z]{5}[0-9]{4}[A-Z]`, `date_of_birth` is `DD/MM/YYYY`, `consent` must be `Y`/`y`, all fields required.

### MCA — Company Master Data

**GET** `/api/v1/mca/company/{cin}` — accepts CIN (21 chars) or LLPIN.

```bash
curl http://localhost:8081/api/v1/mca/company/U47219GJ2023PTC143977
```

Returns a list of company records (name, ROC, capital, registration date, address, status, ...).

### TDS — E-file Job Status

**GET** `/api/v1/tds/e-file/jobs/{jobId}`

```bash
curl http://localhost:8081/api/v1/tds/e-file/jobs/<job_id>
```

`status` is `queued`, `succeeded` (includes `receipt_number` and receipt/FVU/Form 27A download URLs), or `failed` (includes `message`). Download URLs are time-limited S3 links.

### EntityLocker — Consent-based Business Documents

Flow: initiate a session → redirect the user to `authorization_url` → poll status until `succeeded` → fetch documents/details. Sandbox retains retrieved documents for only **60 minutes**.

**POST** `/api/v1/entitylocker/sessions`

```bash
curl -X POST http://localhost:8081/api/v1/entitylocker/sessions \
  -H "Content-Type: application/json" \
  -d '{"flow":"signin","redirect_url":"https://yourapp.com/callback"}'
```

`flow` is `signin` or `signup`; `redirect_url` must be https; optional `consent_expiry` (unix ms, ≥ 1 hour ahead). Returns `authorization_url` + `session_id`.

**GET** `/api/v1/entitylocker/sessions/{sessionId}/status` — `documents_consented` appears once `status` = `succeeded`.

**GET** `/api/v1/entitylocker/sessions/{sessionId}/documents/{docType}` — `docType` is one of `company_master_details`, `gstn_details`, `udhyam_certificate`. Returns pre-signed download URLs.

**GET** `/api/v1/entitylocker/sessions/{sessionId}/entity` — verified entity details (name, incorporation date, `verified_by`: pan/ud/cin).

**GET** `/api/v1/entitylocker/sessions/{sessionId}/user-profile` — authorized representative's profile.

## Error Responses

| HTTP | Body `error` | Meaning |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Request failed validation (detail in `message`) |
| 422 | `TAX_PROVIDER_ERROR` | Sandbox rejected the request (4xx upstream) |
| 502 | `TAX_PROVIDER_ERROR` | Sandbox unavailable or returned 5xx/521/523 |

Upstream error bodies are logged but never leaked to clients.

## Architecture

```mermaid
flowchart LR
    Client([API Client])

    subgraph app["Tax API · Spring Boot · :8081"]
        direction LR
        subgraph controllers["Controllers /api/v1"]
            KC[KycController]
            MC[McaController]
            TC[TdsController]
            EC[EntityLockerController]
        end
        subgraph services["Services"]
            KS[KycService]
            MS[McaService]
            TS[TdsService]
            ES[EntityLockerService]
        end
        SAC[SandboxApiClient<br/>auth injection · 401 retry<br/>error translation]
        AUTH[SandboxAuthClient<br/>JWT cache 24h<br/>refresh 5 min early]
        GEH[GlobalExceptionHandler]
    end

    SB[(Sandbox API<br/>api.sandbox.co.in)]

    Client -->|REST/JSON| controllers
    KC --> KS
    MC --> MS
    TC --> TS
    EC --> ES
    KS & MS & TS & ES --> SAC
    SAC -->|Bearer token| SB
    SAC -.->|get/refresh token| AUTH
    AUTH -->|POST /authenticate| SB
    SAC -.->|SandboxApiException| GEH
    GEH -.->|sanitized error| Client
```

### EntityLocker consent flow

```mermaid
sequenceDiagram
    autonumber
    actor U as User (authorized rep)
    participant C as Your App
    participant T as Tax API
    participant S as Sandbox
    participant E as EntityLocker (Govt)

    C->>T: POST /api/v1/entitylocker/sessions
    T->>S: POST /kyc/entitylocker/sessions/init
    S-->>T: authorization_url + session_id
    T-->>C: authorization_url + session_id
    C->>U: redirect to authorization_url
    U->>E: login & grant consent
    E-->>C: redirect back (redirect_url)
    loop until status = succeeded
        C->>T: GET /sessions/{id}/status
        T->>S: GET status
    end
    C->>T: GET /sessions/{id}/documents/{docType}
    T->>S: fetch document
    S-->>T: pre-signed S3 URLs
    T-->>C: download links (valid ~60 min)
```

- `SandboxAuthClient` — calls `/authenticate`, caches the JWT in memory for 24h, refreshes 5 min early; thread-safe. For multi-instance deployments move the cache to Redis.
- `SandboxApiClient` — single choke-point for all outbound calls: injects `Authorization`, retries once on 401 after force-refreshing the token, translates errors to `SandboxApiException`.
- `SandboxClientConfig` — `WebClient` with connect/read timeouts and a Jackson mapper tolerant of Sandbox's inconsistent `data` shapes (object vs array).
- `GlobalExceptionHandler` — maps validation and upstream errors to the responses above.

Package layout:

```
com.kgstrivers.taxapi
├── client/      SandboxApiClient, SandboxAuthClient
├── config/      SandboxClientConfig, SandboxProperties
├── controller/  KycController, McaController, TdsController, EntityLockerController
├── dto/         request/response records (+ dto/entitylocker)
├── exception/   SandboxApiException, GlobalExceptionHandler
└── service/     KycService, McaService, TdsService, EntityLockerService
```

## Adding a New Sandbox API

1. Check the [API reference](https://developer.sandbox.co.in/) — note whether the body needs an `@entity` discriminator and whether `data` is an object or array.
2. Add DTO record(s) with `@JsonProperty` snake_case mappings and `@JsonIgnoreProperties(ignoreUnknown = true)`.
3. Add a service method using `sandboxApiClient.get/post(...)` with `SandboxEnvelope<T>`.
4. Expose a controller endpoint with validation.
# Taxo
