# TreeTriage Backend

**TreeTriage** is a reactive microservice incident-triage and telemetry-classification backend built with **Java 25** and **Spring Boot 4.1.1** (Spring WebFlux). It ingests microservice system telemetry, classifies operational incidents using **ONNX decision-tree models** enriched with temporal state from **Redis**, streams detected incidents in real time via **Server-Sent Events (SSE)**, and secures every endpoint with **AWS KMS-backed RS256 JWTs**, **OAuth2 (Google & GitHub)**, **role-based access control (RBAC)**, **per-resource ownership**, and **Hashids ID obfuscation**.

---

## Table of Contents

- [What This Project Does](#what-this-project-does)
- [Tech Stack](#tech-stack)
- [Architecture & How Everything Connects](#architecture--how-everything-connects)
  - [1. Dual Persistence Layer (R2DBC + JDBC)](#1-dual-persistence-layer-r2dbc--jdbc)
  - [2. Telemetry Ingestion & Real-Time Incident Streaming](#2-telemetry-ingestion--real-time-incident-streaming)
  - [3. Scheduled Batch Processing & ONNX Inference](#3-scheduled-batch-processing--onnx-inference)
  - [4. Model Loading & Lifecycle](#4-model-loading--lifecycle)
  - [5. Authentication, KMS JWTs & Authorization](#5-authentication-kms-jwts--authorization)
  - [6. ID Obfuscation](#6-id-obfuscation)
  - [7. Error Handling](#7-error-handling)
- [API Endpoints Overview](#api-endpoints-overview)
- [Database Schema](#database-schema)
- [Getting Started & Local Setup](#getting-started--local-setup)
- [Running Tests & Coverage](#running-tests--coverage)
- [How to Contribute](#how-to-contribute)

---

## What This Project Does

Microservices emit continuous infrastructure and application metrics (`cpu_utilization`, `memory_usage_bytes`, `http_error_rate_5xx`, `average_response_time_ms`, `db_active_connections`, `db_connection_timeouts`, `thread_count`). TreeTriage:

1. **Ingests & Stores Telemetry**: Exposes reactive REST endpoints for services/developers to submit and manage telemetry snapshots in PostgreSQL.
2. **Runs Scheduled ML Triage**: Periodically processes telemetry records in chunks via Spring Batch, computes temporal memory features (short-term memory delta, 3-step memory delta, and memory growth rate) from Redis, and runs an **ONNX Runtime** model to classify each snapshot (e.g., `healthy`, `memory_leak`, `network_regression`, `database_pool_exhausted`).
3. **Streams Incidents Live**: Publishes newly classified `incident_result` records to clients over an SSE stream (`/api/v1/incident/stream`) with `Last-Event-ID` cursor resumption.
4. **Manages Models, Users, Roles & Ownership**: Provides full CRUD APIs for ML model metadata (stored in S3/MinIO), users, roles, and role assignments, enforcing both role permissions and resource-level ownership.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & Framework** | Java 25, Spring Boot `4.1.1`, Spring WebFlux |
| **Reactive Database** | PostgreSQL via `r2dbc-postgresql` (`spring-boot-starter-data-r2dbc`) |
| **Batch & Sync Database** | PostgreSQL via HikariCP JDBC (`spring-boot-starter-batch`, `spring-boot-starter-jdbc`) |
| **State Store / Cache** | Redis (`spring-boot-starter-data-redis-reactive`) |
| **ML Inference** | Microsoft ONNX Runtime (`com.microsoft.onnxruntime:onnxruntime:1.23.2`) |
| **Cloud / Object & Key Storage** | AWS SDK v2 (`2.57.11`) — S3 (`s3`, `s3-transfer-manager`) & KMS (`kms`) |
| **Security** | Spring Security (OAuth2 Resource Server JWT, OAuth2 Client, BCrypt, AOP) |
| **ID Obfuscation** | Hashids (`org.hashids:hashids:1.0.3`) |
| **Utilities & Build** | Lombok, Jackson 3 (`tools.jackson`), Maven Wrapper (`./mvnw`) |

---

## Architecture & How Everything Connects

```mermaid
flowchart LR
    Client["Client / Microservice"] -->|REST + JWT / OAuth2| Sec["SecurityConfiguration (WebFlux)"]
    Sec -->|"Decode @ObfuscateId"| Ctrl["Controllers (/api/v1/*)"]
    Ctrl --> Svc["Reactive Services"]
    Svc -->|"@Own AOP"| Aspect["ResourceOwnershipAspect"]
    Aspect --> PG[("PostgreSQL (R2DBC)")]
    Svc --> PG
    Svc -->|"SSE /incident/stream"| Client

    Sched["TelemetryBatchScheduler (01:00-05:00 IST)"] --> Batch["TelemetryBatchConfiguration (chunk=10)"]
    Batch -->|"JDBC Cursor Read"| PG
    Batch --> Pred["OnnxSystemTelemetryToIncidentResultPredictor"]
    Pred <-->|"Temporal Memory Features"| Redis[("Redis State Store")]
    S3[("S3 / MinIO")] -->|"ModelConfiguration (/tmp/MODEL_*.onnx)"| ONNX["OnnxConfiguration (OrtSession)"]
    ONNX --> Pred
    Batch -->|"JDBC Write + afterCommit Redis Push"| PG
    KMS[("AWS KMS")] <-->|"Sign & Verify RS256 JWTs"| Auth["JwtKmsKeyManager / Encoder / Decoder"]
    Auth --> Sec
```

### 1. Dual Persistence Layer (R2DBC + JDBC)

Because Spring Boot auto-configuration prioritizes R2DBC when both R2DBC and JDBC drivers are present, `DataSourceConfiguration` explicitly defines a `@Primary` `HikariDataSource` bound to `spring.datasource`.
* **R2DBC** powers all reactive repositories (`ReactiveCrudRepository`) used by controllers, services, security, and AOP. `R2dbcConfiguration` registers `JsonNodeToJsonConverter` and `JsonToJsonNodeConverter` for JSON column mapping.
* **JDBC (`DataSource` & `JdbcTemplate`)** powers Spring Batch job metadata/cursors (`TelemetryBatchConfiguration`) and synchronous startup queries for model paths (`ModelConfiguration`).

### 2. Telemetry Ingestion & Real-Time Incident Streaming

* **Telemetry CRUD**: `SystemTelemetryController` (`/api/v1/telemetry`) delegates to `SystemTelemetryService` and `SystemTelemetryRepository`.
* **Incident CRUD & SSE**: `IncidentResultController` (`/api/v1/incident`) delegates to `IncidentResultService`.
  * `GET /api/v1/incident/stream` (`text/event-stream`) uses `Flux.interval` every 2 seconds with `onBackpressureDrop()`, querying `IncidentResultRepository.findLastIncidentResults(cursor, 100)` ordered by `id asc` and updating an `AtomicLong` cursor from `Last-Event-ID` (defaulting to `0L` when omitted).
  * Each `IncidentResult` is enriched with `service_id` and `environment` via `SystemTelemetryRepository.findServiceIdentifier(...)`.

### 3. Scheduled Batch Processing & ONNX Inference

* **Scheduling**: `TelemetryBatchScheduler` runs on a cron schedule (`Asia/Kolkata` timezone):
  * `01:00` (`startBatchJob`): Starts `telemetryJob` if no prior execution exists or the last execution `COMPLETED`, or restarts it if `STOPPED`/`FAILED`.
  * `05:00` (`stopBatchJob`): Stops the active `telemetryJob` execution.
* **Chunk Pipeline** (`TelemetryBatchConfiguration`):
  1. **Reader**: `JdbcCursorItemReader<SystemTelemetry>` reads `system_telemetry` ordered by `timestamp, created_at, id` in chunks of 10.
  2. **Processor**: Delegates to `OnnxSystemTelemetryToIncidentResultPredictor.predict(systemTelemetry)`:
     * Builds the Redis key `<serviceId>:<environment>` via `RedisKeyCreator`.
     * Reads the latest (`index 0`) and 3rd-latest (`index 2`) telemetry records from `SynchronousTelemetryStateStore`.
     * Computes 3 temporal features: `memoryUsageChange`, `memoryUsageChange3`, and `memoryUsageGrowthRate` (safely defaulting to `0.0f` when prior history is absent or `timeDeltaMs <= 0`).
     * Feeds a 10-element `float[1][10]` tensor into `OrtSession` and reads `output_label`.
  3. **Writer**: Inserts `IncidentResult` into `incident_result` via `JdbcTemplate`, then registers a `TransactionSynchronization.afterCommit()` callback to push the processed `SystemTelemetry` to the left of the Redis list and trim it to 10 entries (`SynchronousTelemetryStateStore`).

### 4. Model Loading & Lifecycle

* `TreetriageModels` records store `model_name` and `model_url` (e.g., `s3://bucket/path/`).
* `ModelConfiguration` queries `treetriage_models` by `model.onnx-system-telemetry-to-incident-result-id` (default `1`), parses the S3 URL via `UrlParser`, and downloads the `.onnx` model and `.json` clarification file to `/tmp/MODEL_<id>.onnx` and `/tmp/MODEL_<id>.json` if not already cached locally.
* `OnnxConfiguration` loads the `.onnx` bytes into an `OrtEnvironment` and `OrtSession`.
* `TreetriageApplication` registers a Spring shutdown handler to delete `/tmp/MODEL_*` files on application exit.

### 5. Authentication, KMS JWTs & Authorization

* **KMS Key Management (`JwtKmsKeyManager`)**:
  * Generates `RSA_2048` (`SIGN_VERIFY`) keys in AWS KMS, stores the active `kid` in `security_key`, and schedules old key deletion. Rotates keys semi-annually (`0 0 0 1 1,7 *`).
  * Retrieves RSA public keys by `kid` from KMS for signature verification.
* **JWT Issuance (`KmsJwtEncoder`)**:
  * Builds RS256 JWTs containing `sub` (user ID), `iss` (`treetriage`), `aud` (`treetriage-api`), `iat`/`nbf`/`exp` (1-hour validity), and `roles`, then signs `header.payload` using `KmsAsyncClient.sign`.
* **JWT Verification (`KeyRouterReactiveJwtDecoder`)**:
  * Parses incoming JWT headers for `kid`, fetches and caches a `NimbusReactiveJwtDecoder` per `kid`, and validates standard timestamps plus `iss` and `aud`.
  * `ReactiveJwtAuthenticationConverterAdapterConfiguration` maps the `roles` claim to `ROLE_<ROLE>` Spring Security authorities.
* **Login Flows**:
  * **Password Login**: `POST /api/v1/auth/login` (`AuthenticationController` -> `PasswordAuthenticationService`) verifies BCrypt hashes via `passwordAuthenticationManager` (`CustomUserDetailsService`), encodes a KMS-signed JWT, and sets an `HttpOnly`, `Secure` `access_token` cookie.
  * **OAuth2 Login**: `SecurityConfiguration` configures `oAuthAuthenticationManager` (supporting Google OIDC verified emails and GitHub `/user/emails` primary+verified emails) and wires `OAuthLoginSuccessHandler` to issue the `access_token` cookie.
* **RBAC & Resource Ownership**:
  * `SecurityConfiguration` enforces role-based route rules (`DEVELOPER`, `ORG_ADMIN`, `SRE`, `ML_ENGINEER`, `VIEWER`, `SUPER_ADMIN`).
  * Updating or deleting a model (`/api/v1/models/update/{id}`, `/api/v1/models/delete/{id}`) requires `ROLE_ML_ENGINEER` **and** a matching record in `resource_ownership` (with `{id}` decoded via `Obfuscator`).
  * Service creation methods annotated with `@Own(resourceType = "...")` are intercepted by `ResourceOwnershipAspect`, which extracts the authenticated user's `sub` from `ReactiveSecurityContextHolder` and persists a `ResourceOwnership` entry once per reactive subscription.

### 6. ID Obfuscation

Database primary/foreign keys (`Long`) are never exposed directly in APIs:
* **JSON Serialization/Deserialization**: Fields annotated with `@ObfuscateId` use `ObfuscateIdSerializer` and `ObfuscateIdDeserializer` (wired into Spring's Jackson mapper via `JacksonConfiguration` and `JacksonHandlerInstantiator`).
* **URL Path Variables**: Controller parameters annotated with `@ObfuscateId` are decoded from Hashids strings to `Long` by `ObfuscateIdUrlConverter` (registered in `ObfuscateIdWebFluxConfigurer`).
* **Implementation**: `IdObfuscator` wraps `org.hashids.Hashids` configured via `hashids.salt` and `hashids.min-length`.

### 7. Error Handling

`GlobalExceptionHandler` (`@RestControllerAdvice`) catches `DataNotFoundException` (the base class for `IncidentResultNotFoundException`, `SystemTelemetryNotFoundException`, `TreetriageModelsNotFoundException`, `UsersNotFoundException`, `RolesNotFoundException`, and `UsersRolesNotFoundException`) and returns an RFC 7807 `ProblemDetail` with HTTP `404 Not Found`.

---

## API Endpoints Overview

| Resource | Base Path | Endpoints | Allowed Roles |
| :--- | :--- | :--- | :--- |
| **Auth** | `/api/v1/auth` | `POST /login` | Public (`permitAll`) |
| **OAuth2** | `/login/**`, `/oauth2/**` | Spring OAuth2 Client endpoints | Public (`permitAll`) |
| **Telemetry** | `/api/v1/telemetry` | `POST /submit` | `DEVELOPER` |
| | | `GET /{id}`, `GET /all` | `ORG_ADMIN`, `SRE`, `ML_ENGINEER`, `DEVELOPER`, `VIEWER` |
| | | `PATCH /update/{id}`, `DELETE /delete/{id}` | `SUPER_ADMIN` |
| **Incidents** | `/api/v1/incident` | `GET /{id}`, `GET /all` | `ORG_ADMIN`, `SRE`, `ML_ENGINEER`, `DEVELOPER`, `VIEWER` |
| | | `GET /stream` (SSE), `POST /submit`, `PATCH /update/{id}`, `DELETE /delete/{id}` | `SUPER_ADMIN` |
| **Models** | `/api/v1/models` | `POST /submit` | `ML_ENGINEER` |
| | | `GET /{id}`, `GET /all` | `ORG_ADMIN`, `SRE`, `ML_ENGINEER` |
| | | `PATCH /update/{id}`, `DELETE /delete/{id}` | `ML_ENGINEER` + Resource Owner |
| **Users** | `/api/v1/users` | `POST /submit`, `GET /{id}`, `GET /all`, `PATCH /update/{id}`, `DELETE /delete/{id}` | `ORG_ADMIN` |
| **Roles** | `/api/v1/roles` | `GET /{id}`, `GET /all` | `ORG_ADMIN` |
| | | `POST /submit`, `PATCH /update/{id}`, `DELETE /delete/{id}` | `SUPER_ADMIN` |
| **Role Assignment** | `/api/v1/roleassignment` | `POST /submit`, `GET /{id}`, `GET /all`, `PATCH /update/{id}`, `DELETE /delete/{id}` | `ORG_ADMIN` |

---

## Database Schema

Initialized automatically on startup via `src/main/resources/schema.sql`:

* `system_telemetry` — Raw telemetry snapshots (indexed on `created_at`).
* `incident_result` — ML classification outputs referencing `system_telemetry(id)`.
* `treetriage_models` — Model names and S3 base URLs.
* `users`, `roles`, `users_roles` — User accounts, role definitions (`ROLE_*`), and many-to-many assignments.
* `security_key` — Active AWS KMS key ID (`kid`) for JWT signing.
* `resource_ownership` — Maps `(resource_type, user_id, resource_id)` for ownership checks.

---

## Getting Started & Local Setup

### Prerequisites
* **Java 25**
* **PostgreSQL** (database `treetriage` on `localhost:5432`)
* **Redis** (`localhost:6379`)
* **S3-compatible storage & KMS endpoint** (e.g., MinIO / LocalStack on `http://localhost:9000` with bucket/model matching `treetriage_models` row `id = 1`)
* *(Optional)* Google / GitHub OAuth2 client credentials for OAuth login

### Configuration
All defaults are in `src/main/resources/application.yaml` (port `5000`). Override credentials and endpoints via environment variables or Spring properties before running in non-local environments:
* `spring.r2dbc.*` / `spring.datasource.*` — PostgreSQL R2DBC & JDBC URLs and credentials
* `spring.data.redis.*` — Redis host, port, and password
* `storage.s3.*` — S3/KMS endpoint, region, access key, and secret key
* `hashids.salt` / `hashids.min-length` — Hashids configuration
* `spring.security.oauth2.client.registration.*` — Google & GitHub OAuth2 credentials

### Run the Application
```bash
./mvnw spring-boot:run
```

---

## Running Tests & Coverage

Run the unit & component test suite (excluding `TreetriageApplicationTests`, which requires live PostgreSQL, Redis, S3, and KMS services):

```bash
./mvnw test -Dtest='!TreetriageApplicationTests'
```

Run tests with **JaCoCo** code coverage reporting (report generated at `target/site/jacoco/index.html`):

```bash
./mvnw org.jacoco:jacoco-maven-plugin:0.8.14:prepare-agent test -Dtest='!TreetriageApplicationTests' org.jacoco:jacoco-maven-plugin:0.8.14:report
```

---

## How to Contribute

### Package Layout
```text
src/main/java/org/microservicemanagement/treetriage/
├── annotation/      # @ObfuscateId, @Own
├── aspects/         # ResourceOwnershipAspect
├── component/       # Auth (KMS/JWT/OAuth), ONNX predictor, Redis store, batch scheduler, converters, serializers
├── config/          # Spring Security, Batch, R2DBC, JDBC, Redis, ONNX, S3, KMS, Jackson, WebFlux
├── controller/      # Reactive REST & SSE controllers
├── data/            # Internal immutable records (batch, auth, config, services)
├── dto/             # Request/Response/Update DTO records
├── enums/           # Environment enum
├── exception/       # Runtime & service exceptions + GlobalExceptionHandler
├── model/           # R2DBC @Table entities
├── repository/      # ReactiveCrudRepository interfaces
├── service/         # Business logic services
└── utils/           # RedisKeyCreator, UrlParser
```

### Conventions for New Features
1. **Adding a New Endpoint / Resource**:
   * Create the `@Table` entity in `model/` and `ReactiveCrudRepository` in `repository/`.
   * Define `PayloadDTO`, `UpdateDTO`, and `ResponseDTO` (implementing `ResponseDTO` so `@Own` works) in `dto/`.
   * Annotate all exposed ID fields and `@PathVariable` / `@RequestParam` IDs with `@ObfuscateId`.
   * Annotate creation methods in `service/` with `@Own(resourceType = "<table_name>")` if per-user ownership is required.
   * Add role/ownership matchers in `SecurityConfiguration`—always place literal paths (e.g., `/all`, `/submit`) **before** `{id}` wildcard paths.
   * Throw a subclass of `DataNotFoundException` for missing records so `GlobalExceptionHandler` returns `404 ProblemDetail`.
2. **Reactive Discipline**:
   * Never block inside WebFlux controller/service chains. Offload blocking work (such as BCrypt hashing in `UsersService`) to `Schedulers.boundedElastic()`.
   * Only subscribe once to cold `Mono`s that perform writes (use `flatMap` + `thenReturn`, not `.then(monoResult)`).
3. **Testing**:
   * Add unit tests under `src/test/java/org/microservicemanagement/treetriage/` mirroring the main package structure.
   * Verify all tests pass and check JaCoCo coverage before submitting changes.
