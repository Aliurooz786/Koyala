# Koyala — Module M0 Foundation Low Level Design (LLD)

| Field | Value |
| --- | --- |
| **Project** | Koyala — Multi-Agent Communication & Decision Intelligence Platform |
| **Document Type** | Low Level Design (LLD) |
| **Module** | M0 — Foundation |
| **Version** | 1.0 |
| **Audience** | Backend Engineers, Tech Lead, Architects |
| **Status** | Implementation-Ready |
| **Based On** | Vision, FRD, Use Cases, ADD, ODD, TAD, HLD, SDP, IRM |
| **Technology** | Java 21 · Spring Boot 3.x · Spring AI · Spring Data JPA · PostgreSQL · Flyway · Lombok · React · TypeScript |

***

# 1. Module Overview

## 1.1 Purpose

Module M0 establishes the **runnable platform baseline** for Koyala. It creates a production-shaped Spring Boot application with PostgreSQL connectivity, configuration management, exception handling, logging, health monitoring, Spring AI wiring (without business agents), and security package scaffolding (without authentication implementation).

M0 is the dependency root for all subsequent modules (M1–M11). No domain feature (teams, agents, discussions, orchestration) is delivered here. The goal is a **stable, extensible skeleton** that later modules plug into without rework.

## 1.2 Responsibilities

| Responsibility | Description |
| --- | --- |
| Application bootstrap | Spring Boot 3.x entry point, component scan root `com.koyala` |
| Project structure | Package layout for config, common, exception, security, AI, orchestrator placeholders, and future domain layers |
| Configuration | Externalized `application.yml` + profiles (`local`, `dev`, `prod`) + environment variables |
| Database connectivity | PostgreSQL datasource, Spring Data JPA, Flyway baseline (empty business schema) |
| Cross-cutting API contract | Standard success/error response envelope for all future controllers |
| Exception framework | Global exception handler mapping failures to consistent HTTP payloads |
| Logging | Structured logging, correlation ID propagation, package-level log levels |
| Security scaffolding | Package and filter chain placeholders for JWT (implemented in M1) |
| Spring AI foundation | ChatClient / OpenAI beans and retry strategy (no agents yet) |
| Health monitoring | Actuator liveness and readiness (including DB) |
| Test baseline | Unit + integration test layout with Testcontainers PostgreSQL |
| Frontend shell (optional track) | React + TypeScript app bootstrap so UI work can proceed in parallel after M0 |

## 1.3 Scope

**In scope for M0**

- Spring Boot application skeleton (Java 21)
- Package hierarchy and layering conventions
- `application.yml` / profile-specific overrides
- Environment variable contract for DB, LLM, JWT (JWT values unused until M1), logging, Actuator
- Flyway enabled with baseline migration only (`V1__baseline.sql` — extensions/schema comments, no business tables)
- Global exception handling + standard API response DTOs
- Correlation ID filter and logging pattern
- Security package structure + disabled/permissive SecurityFilterChain stub (or open health endpoints only)
- Spring AI OpenAI ChatClient configuration + retry policy beans
- Actuator health, liveness, readiness
- Backend test infrastructure (JUnit 5, Spring Boot Test, Testcontainers)
- Optional: React + TypeScript frontend repository/app shell with API client placeholder
- README / runbook for local startup

**Out of scope for M0** (deferred)

| Deferred Item | Target Module |
| --- | --- |
| User registration / login / JWT issuance | M1 |
| Team / Agent / Discussion / Document entities & APIs | M2–M5 |
| Business LLM agent prompts and orchestration | M6–M8 |
| Discussion history / frontend feature screens | M9–M10 |
| Alpha hardening, rate limits, production ops runbooks | M11 |
| Debate, memory, RAG, multi-LLM, integrations | Post-MVP |

## 1.4 Out of Scope (Explicit)

- No business tables (`team`, `agent`, `discussion`, etc.)
- No authentication or authorization rules beyond placeholder structure
- No public domain REST APIs under `/api/teams`, `/api/agents`, `/api/discussions`
- No Orchestrator pipeline execution
- No document upload or text extraction
- No Summarizer / user agent implementations
- No source code samples in this LLD (design only)

***

# 2. Project Structure

## 2.1 Backend Root Layout

```text
koyala-backend/
├── pom.xml                          (or build.gradle.kts)
├── src/
│   ├── main/
│   │   ├── java/com/koyala/
│   │   │   ├── KoyalaApplication.java
│   │   │   ├── config/
│   │   │   ├── common/
│   │   │   ├── exception/
│   │   │   ├── security/
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   ├── entity/
│   │   │   ├── dto/
│   │   │   ├── ai/
│   │   │   └── orchestrator/
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-local.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       └── db/migration/
│   │           └── V1__baseline.sql
│   └── test/
│       ├── java/com/koyala/
│       │   ├── unit/
│       │   └── integration/
│       └── resources/
│           └── application-test.yml
└── README.md
```

## 2.2 Package Hierarchy

```text
com.koyala
 ├── config
 ├── common
 ├── exception
 ├── security
 ├── controller
 ├── service
 ├── repository
 ├── entity
 ├── dto
 ├── ai
 └── orchestrator
```

## 2.3 Package Purpose

| Package | Purpose in M0 | Future Growth |
| --- | --- | --- |
| **`com.koyala`** | Application entry (`KoyalaApplication`). Root for `@SpringBootApplication` component scan. | Remains thin; no business logic. |
| **`config`** | Cross-cutting Spring `@Configuration` classes: datasource/JPA (defaults via Boot), Jackson, CORS, Actuator exposure, async executor placeholders, WebMvc config (correlation ID interceptor registration). | Module-specific configs may remain here or move under feature packages; prefer keeping infra configs here. |
| **`common`** | Shared utilities, constants, enums foundations, correlation ID holder (`CorrelationIdContext`), API envelope helpers, validation constants. | Shared helpers only; no domain services. |
| **`exception`** | `GlobalExceptionHandler`, base/custom exception types (`ApiException`, `ResourceNotFoundException` stubs), error codes enum, error response builders. | Domain exceptions added by M1+ map into the same handler. |
| **`security`** | Placeholder SecurityConfig, JWT filter stubs (empty/disabled), CORS security alignment. **No real auth in M0.** | M1 fills JwtService, filters, UserDetailsService. |
| **`controller`** | Health/info convenience controllers if needed beyond Actuator; empty domain controllers **not** created yet. Keep package ready. | M1–M9 controllers land here (or subpackages `controller.team`, etc.). |
| **`service`** | Empty package in M0 (or a no-op `HealthProbeService` if useful). Establishes service-layer convention. | Domain services: Team, Agent, Discussion, Document, Auth. |
| **`repository`** | Empty in M0. Spring Data JPA repositories appear with first entities (M1 User, M2 Team). | One repository per aggregate root. |
| **`entity`** | Empty in M0. No JPA entities until M1+. | Team, Agent, Discussion, Document, AgentResponse, DiscussionSummary, User. |
| **`dto`** | Standard API response wrappers (`ApiResponse`, `ErrorResponse`, `ErrorDetail`). Request/response DTOs for domain arrive later. | Feature DTOs under `dto.team`, `dto.agent`, etc., or colocated with feature modules. |
| **`ai`** | Spring AI foundation: `AiConfig`, `OpenAiProperties`, `ChatClient` bean, `LlmClient` facade interface + impl, `LlmRetryPolicy`. No business prompts. | M6–M8 consume facade for agents and summarizer. |
| **`orchestrator`** | Package placeholder only (empty or marker README comment in LLD terms). No pipeline classes in M0. | M7–M8: ContextBuilder, AgentExecutor, ResponseCollector, SummaryGenerator. |

## 2.4 Recommended Subpackage Detail (M0)

```text
com.koyala.config
 ├── WebConfig
 ├── JacksonConfig                    (optional; Boot defaults often enough)
 ├── AsyncConfig                      (placeholder executor for future M7 parallel agents)
 ├── OpenApiConfig                    (optional stub for later OpenAPI)
 └── CorsProperties                  (bound from yaml)

com.koyala.common
 ├── constants.AppConstants
 ├── context.CorrelationIdContext
 ├── filter.CorrelationIdFilter
 └── util.UuidUtils                  (if needed)

com.koyala.exception
 ├── GlobalExceptionHandler
 ├── ApiException
 ├── ErrorCode
 ├── ErrorResponse
 └── ErrorDetail

com.koyala.dto
 ├── ApiResponse
 └── MetaInfo                        (optional: timestamp, correlationId)

com.koyala.security
 ├── SecurityConfig                   (permissive / health-open stub)
 ├── jwt.JwtProperties                (bound; unused until M1)
 ├── jwt.JwtAuthenticationFilter      (stub class, not wired until M1)
 └── jwt.JwtService                  (interface stub; impl in M1)

com.koyala.ai
 ├── AiConfig
 ├── OpenAiClientProperties
 ├── LlmClient
 ├── LlmClientImpl
 └── LlmRetryPolicy

com.koyala.orchestrator
 └── (empty — reserved)
```

## 2.5 Frontend Structure (Optional Parallel Track)

```text
koyala-frontend/
├── package.json
├── tsconfig.json
├── vite.config.ts                   (or CRA/Next equivalent — Vite recommended)
├── src/
│   ├── main.tsx
│   ├── App.tsx
│   ├── api/
│   │   └── client.ts                (base URL from env; no auth interceptor yet)
│   ├── layouts/
│   │   └── AppShell.tsx             (nav skeleton)
│   ├── pages/
│   │   └── PlaceholderHome.tsx
│   └── styles/
└── .env.example
```

Frontend M0 deliverable is a **compile-and-run shell**, not feature screens (those are M10 / incremental after M1).

***

# 3. Application Architecture

## 3.1 Layered Architecture

Koyala backend follows a classic layered architecture consistent with the HLD:

```text
┌────────────────────────────────────────────────────────────┐
│ Presentation Layer                                         │
│ Controllers · DTOs · Exception Handler · Correlation Filter│
├────────────────────────────────────────────────────────────┤
│ Application / Service Layer                                │
│ Use-case services (empty in M0; patterns established)      │
├────────────────────────────────────────────────────────────┤
│ Domain Layer                                               │
│ Entities · Domain rules (appear from M1+)                  │
├────────────────────────────────────────────────────────────┤
│ AI Layer                                                   │
│ Spring AI ChatClient · LlmClient · Retry Policy            │
├────────────────────────────────────────────────────────────┤
│ Infrastructure Layer                                       │
│ JPA · Flyway · PostgreSQL · Config · Actuator · Security   │
└────────────────────────────────────────────────────────────┘
```

**M0 implements** Presentation (envelope + exceptions + filters), AI foundation, and Infrastructure. Service/Domain packages exist as empty conventions.

## 3.2 Controller Layer

| Aspect | Design |
| --- | --- |
| Role | HTTP boundary: map requests to services, validate input, return `ApiResponse` |
| M0 content | Prefer Actuator for health; optional thin `HealthController` only if product wants `/api/health` alias |
| Conventions | Controllers never call repositories or LLM directly; no business logic |
| Validation | Bean Validation (`@Valid`) on request bodies once domain APIs exist |
| Versioning | Base path `/api` for business APIs (from M1+); Actuator under `/actuator` |

## 3.3 Service Layer

| Aspect | Design |
| --- | --- |
| Role | Transaction boundaries, use-case orchestration, ownership checks (post-M1) |
| M0 content | No domain services required |
| Conventions | Interfaces optional; prefer concrete `@Service` classes unless multiple implementations expected |
| Transactions | `@Transactional` on service methods that mutate data (M1+) |
| Dependency direction | Service → Repository / LlmClient; never Controller → Repository |

## 3.4 Repository Layer

| Aspect | Design |
| --- | --- |
| Role | Spring Data JPA interfaces extending `JpaRepository` |
| M0 content | None (no entities) |
| Conventions | One repository per aggregate; custom queries via `@Query` or Specifications later |
| Naming | `TeamRepository`, `AgentRepository`, etc. |

## 3.5 AI Layer

| Aspect | Design |
| --- | --- |
| Role | Sole LLM boundary for the platform (HLD / SDP principle: one LLM boundary) |
| M0 content | Configure OpenAI via Spring AI; expose `LlmClient` for text completion; retry policy |
| Non-goals | No agent prompt libraries, no summarizer, no orchestrator invocation |
| Future consumers | M7 AgentExecutor, M8 SummarizerService |

## 3.6 Infrastructure Layer

| Concern | M0 Design |
| --- | --- |
| Database | PostgreSQL + HikariCP (Spring Boot default) + Flyway |
| Config | YAML + env vars; profile-specific files |
| Observability | Actuator health; structured logs with correlation ID |
| Security infra | Package + stub SecurityFilterChain |
| File storage | Not configured in M0 (M5) |
| Message queue | Not in MVP topology; do not introduce |

## 3.7 Request Flow (Foundation)

```text
HTTP Request
    → CorrelationIdFilter (ensure X-Correlation-Id)
    → SecurityFilterChain (M0: permit health/actuator; rest open or deny-all except actuator — see §8)
    → DispatcherServlet
    → Controller (future) / Actuator
    → Service (future)
    → Repository / LlmClient (future)
    → GlobalExceptionHandler (on errors)
    → ApiResponse / ErrorResponse JSON
```

***

# 4. Configuration Design

## 4.1 Configuration Principles

- Secrets **never** committed; only placeholders in `.env.example` / docs
- Profile-specific files override shared `application.yml`
- All environment-sensitive values bound via `${ENV_VAR:default}` where defaults are safe for local only
- LLM keys required in `dev`/`prod`; optional mock path for unit tests

## 4.2 `application.yml` Structure (Logical)

```yaml
spring:
  application:
    name: koyala
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:local}
  datasource:
    url: ${DB_URL}
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: validate          # Flyway owns schema; never update/create in app
    properties:
      hibernate:
        jdbc:
          time_zone: UTC
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true
  servlet:
    multipart:
      max-file-size: 10MB         # prepared for M5; harmless in M0
      max-request-size: 12MB
  ai:
    openai:
      api-key: ${OPENAI_API_KEY:}
      chat:
        options:
          model: ${OPENAI_MODEL:gpt-4o-mini}
          temperature: ${OPENAI_TEMPERATURE:0.3}

server:
  port: ${SERVER_PORT:8080}
  error:
    include-message: never
    include-stacktrace: never

management:
  endpoints:
    web:
      exposure:
        include: health,info
  endpoint:
    health:
      probes:
        enabled: true
      show-details: when_authorized
  health:
    livenessstate:
      enabled: true
    readinessstate:
      enabled: true

koyala:
  cors:
    allowed-origins: ${CORS_ALLOWED_ORIGINS:http://localhost:5173}
  security:
    jwt:
      secret: ${JWT_SECRET:}       # unused until M1; validate presence in prod profile
      expiration-ms: ${JWT_EXPIRATION_MS:86400000}
  ai:
    timeout-ms: ${AI_TIMEOUT_MS:60000}
    max-retries: ${AI_MAX_RETRIES:1}
  logging:
    correlation-header: X-Correlation-Id

logging:
  level:
    root: INFO
    com.koyala: INFO
    org.springframework: WARN
    org.hibernate.SQL: WARN
```

> Exact Spring AI property keys must match the Spring AI / Spring Boot 3.x starter version chosen at implementation; bind via `@ConfigurationProperties` under `koyala.ai` for app-owned timeouts/retries regardless of starter property names.

## 4.3 Profile: `local`

**Purpose:** Developer laptop.

| Setting | Value |
| --- | --- |
| Datasource | Local PostgreSQL (Docker Compose recommended) |
| Flyway | Enabled |
| JPA `ddl-auto` | `validate` |
| Actuator health details | `always` (developer convenience) |
| Security | Fully open for non-actuator paths **or** open all (M0); JWT not enforced |
| AI | Real key optional; missing key should not block app startup (lazy fail on first LLM call) |
| Log level `com.koyala` | `DEBUG` |

`application-local.yml` overrides: verbose logging, health details, CORS localhost origins.

## 4.4 Profile: `dev`

**Purpose:** Shared development / Alpha-like environment (maps to SDP “alpha” intent; named `dev` per this LLD).

| Setting | Value |
| --- | --- |
| Datasource | Managed/dev PostgreSQL |
| Secrets | Required via env |
| Actuator | Health without sensitive details publicly |
| Security | Still stub until M1; after M1 JWT enforced |
| AI | `OPENAI_API_KEY` required |
| Log level `com.koyala` | `INFO` |

## 4.5 Profile: `prod`

**Purpose:** Production / public post-hardening.

| Setting | Value |
| --- | --- |
| Datasource | Managed PostgreSQL (SSL preferred) |
| `ddl-auto` | `validate` only |
| Flyway | Enabled; migrations applied by deploy pipeline or app start (team choice — document one) |
| Actuator | Only `health` (and probe endpoints); no `env`/`beans` exposure |
| Security | JWT required (M1+); HTTPS terminated at reverse proxy |
| AI | Key required; timeouts enforced |
| Logging | INFO; no request/response body logging of prompts/PII |
| Fail-fast | Missing `JWT_SECRET`, `DB_*`, `OPENAI_API_KEY` must fail startup |

## 4.6 Environment Variables (Complete Contract)

| Variable | Required Profiles | Description | Example |
| --- | --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | all | Active profile | `local` |
| `SERVER_PORT` | optional | HTTP port | `8080` |
| `DB_URL` | all | JDBC URL | `jdbc:postgresql://localhost:5432/koyala` |
| `DB_USERNAME` | all | DB user | `koyala` |
| `DB_PASSWORD` | all | DB password | `***` |
| `OPENAI_API_KEY` | `dev`, `prod` (optional `local`) | OpenAI API key | `sk-...` |
| `OPENAI_MODEL` | optional | Chat model name | `gpt-4o-mini` |
| `OPENAI_TEMPERATURE` | optional | Sampling temperature | `0.3` |
| `AI_TIMEOUT_MS` | optional | LLM call timeout | `60000` |
| `AI_MAX_RETRIES` | optional | Transient retry count (MVP = 1) | `1` |
| `JWT_SECRET` | `prod` (required from M1; prepare in M0) | HMAC signing secret (≥ 256-bit) | `***` |
| `JWT_EXPIRATION_MS` | optional | Access token TTL | `86400000` |
| `CORS_ALLOWED_ORIGINS` | all | Comma-separated origins | `http://localhost:5173` |
| `LOG_LEVEL_KOYALA` | optional | Override package log level | `DEBUG` |

**Frontend (if bootstrapped in M0)**

| Variable | Description |
| --- | --- |
| `VITE_API_BASE_URL` | Backend base URL, e.g. `http://localhost:8080` |

## 4.7 Configuration Classes (Design Names)

| Class | Responsibility |
| --- | --- |
| `CorsProperties` | Binds `koyala.cors.*` |
| `JwtProperties` | Binds `koyala.security.jwt.*` (unused until M1) |
| `OpenAiClientProperties` / `KoyalaAiProperties` | Binds timeout, max-retries, model overrides |
| `AiConfig` | Declares ChatClient / related beans |
| `SecurityConfig` | Filter chain stub |
| `WebConfig` | Register correlation filter / interceptors |

***

# 5. Database Design

## 5.1 Flyway Setup

| Item | Decision |
| --- | --- |
| Tool | Flyway |
| Location | `classpath:db/migration` |
| Naming | `V{version}__{description}.sql` (double underscore) |
| Baseline | `V1__baseline.sql` |
| `ddl-auto` | `validate` — Hibernate never mutates schema |
| `baseline-on-migrate` | `true` for empty DBs in early life |
| Out of order | Disabled in prod (`out-of-order: false`) |

## 5.2 `V1__baseline.sql` Intent

M0 creates **no business tables**. Baseline may:

- Set schema comment / ensure `public` schema usage
- Optionally create PostgreSQL extensions only if required later (e.g., `pgcrypto` for gen_random_uuid) — include only if the team standardizes on DB-generated UUIDs
- Be otherwise empty of domain DDL

Example intent (not source code deliverable of this LLD):

```sql
-- V1__baseline.sql
-- Koyala M0: schema baseline. Business tables begin in M1+.
-- Optional: CREATE EXTENSION IF NOT EXISTS "pgcrypto";
```

## 5.3 Naming Conventions (Locked for All Modules)

| Object | Convention | Example |
| --- | --- | --- |
| Tables | snake_case, singular or plural — **choose plural** for consistency with TAD sketches | `teams`, `agents` |
| Columns | snake_case | `created_at`, `system_prompt` |
| Primary key | `id` (UUID preferred) | `id UUID PRIMARY KEY` |
| Foreign keys | `{ref}_id` | `team_id` |
| Unique constraints | `uk_{table}_{columns}` | `uk_users_email` |
| Indexes | `idx_{table}_{columns}` | `idx_discussions_created_at` |
| Flyway files | `V{n}__{short_snake}.sql` | `V2__create_users.sql` |
| JPA entities | PascalCase singular | `Team` |
| Entity table mapping | `@Table(name = "teams")` | — |

**UUID strategy (recommended):** application-generated UUIDv7 or UUIDv4 via entity `@PrePersist`, or DB `gen_random_uuid()`. Pick one in M1 and keep consistent.

## 5.4 Schema Strategy

| Principle | Detail |
| --- | --- |
| Single schema | `public` for MVP monolith |
| Ownership of DDL | Flyway only |
| Soft deletes | Not introduced in M0; decide per entity from M2+ |
| Audit columns | Standardize later: `created_at`, `updated_at`, `created_by` |
| No vector extensions | Explicitly out of MVP (HLD) |
| Migration discipline | One logical change per version; never edit applied migrations |

## 5.5 Connection Pool (Hikari)

Defaults acceptable for M0. Document overrides for prod later:

- `maximum-pool-size` sized to instance concurrency
- Connection timeout / idle timeout tuned per environment

***

# 6. Exception Handling Framework

## 6.1 Goals

- Single JSON error shape for all APIs (FR-015 platform foundation)
- Controllers stay free of try/catch boilerplate
- Correlation ID always present on error responses
- Stack traces never leaked to clients in `dev`/`prod`

## 6.2 Components

| Component | Responsibility |
| --- | --- |
| `GlobalExceptionHandler` | `@RestControllerAdvice`; maps exceptions → HTTP + `ErrorResponse` |
| `ApiException` | Base runtime exception with `ErrorCode` + HTTP status |
| `ErrorCode` | Stable machine-readable codes (`VALIDATION_ERROR`, `NOT_FOUND`, etc.) |
| `ErrorResponse` | Wire format for failures |
| `ApiResponse<T>` | Wire format for successes |

## 6.3 Standard Success Response

```json
{
  "success": true,
  "data": { },
  "meta": {
    "correlationId": "7f2c9a1e-4b3d-4f0a-9c1e-12ab34cd56ef",
    "timestamp": "2026-07-25T03:17:00Z"
  }
}
```

For Actuator health, native Actuator JSON may remain unchanged (do not force-wrap Actuator).

## 6.4 Error Response Structure

```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Request validation failed",
    "details": [
      {
        "field": "name",
        "message": "must not be blank"
      }
    ]
  },
  "meta": {
    "correlationId": "7f2c9a1e-4b3d-4f0a-9c1e-12ab34cd56ef",
    "timestamp": "2026-07-25T03:17:00Z"
  }
}
```

### Field Dictionary

| Field | Type | Description |
| --- | --- | --- |
| `success` | boolean | Always `false` on errors |
| `error.code` | string | Stable `ErrorCode` enum name |
| `error.message` | string | Human-readable summary safe for UI |
| `error.details` | array | Optional field-level or multi-cause details |
| `meta.correlationId` | string | From request header or generated |
| `meta.timestamp` | ISO-8601 UTC | Server time |

## 6.5 Exception → HTTP Mapping (M0 Baseline)

| Exception | HTTP | ErrorCode |
| --- | --- | --- |
| `MethodArgumentNotValidException` | 400 | `VALIDATION_ERROR` |
| `ConstraintViolationException` | 400 | `VALIDATION_ERROR` |
| `HttpMessageNotReadableException` | 400 | `BAD_REQUEST` |
| `ApiException` (custom) | as declared | as declared |
| `NoHandlerFoundException` / not found stubs | 404 | `NOT_FOUND` |
| `AccessDeniedException` (post-M1) | 403 | `FORBIDDEN` |
| `AuthenticationException` (post-M1) | 401 | `UNAUTHORIZED` |
| Unhandled `Exception` | 500 | `INTERNAL_ERROR` |

## 6.6 Response Examples

### Validation Failure (400)

```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Request validation failed",
    "details": [
      { "field": "email", "message": "must be a well-formed email address" }
    ]
  },
  "meta": {
    "correlationId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "timestamp": "2026-07-25T03:20:11Z"
  }
}
```

### Unexpected Server Error (500)

```json
{
  "success": false,
  "error": {
    "code": "INTERNAL_ERROR",
    "message": "An unexpected error occurred",
    "details": []
  },
  "meta": {
    "correlationId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "timestamp": "2026-07-25T03:21:00Z"
  }
}
```

Server logs for 500 must include full stack trace + correlation ID; client message stays generic.

## 6.7 Error Codes Reserved for Later Modules

| Code | Intended Use |
| --- | --- |
| `UNAUTHORIZED` / `FORBIDDEN` | M1 |
| `TEAM_NOT_FOUND` | M2 |
| `AGENT_LIMIT_EXCEEDED` | M3 |
| `DISCUSSION_INVALID_STATE` | M4 |
| `DOCUMENT_UNSUPPORTED_TYPE` | M5 |
| `LLM_UNAVAILABLE` | M6–M7 |
| `AGENT_EXECUTION_FAILED` | M7 (often warning, not always HTTP error) |

***

# 7. Logging Strategy

## 7.1 Log Levels

| Level | When to Use |
| --- | --- |
| `ERROR` | Unexpected failures, unhandled exceptions, failed migrations, LLM outage |
| `WARN` | Recoverable issues, deprecated usage, partial failures (future agent warnings) |
| `INFO` | Application lifecycle, request completion summaries, Flyway migrate success |
| `DEBUG` | Detailed flow for local diagnosis (prompt assembly later — never in prod with full PII) |
| `TRACE` | Extremely verbose; not used in MVP defaults |

## 7.2 Package Logging

| Logger | `local` | `dev` | `prod` |
| --- | --- | --- | --- |
| `root` | INFO | INFO | INFO |
| `com.koyala` | DEBUG | INFO | INFO |
| `com.koyala.ai` | DEBUG | INFO | INFO |
| `org.springframework.security` | DEBUG | WARN | WARN |
| `org.hibernate.SQL` | DEBUG (optional) | WARN | WARN |
| `org.flywaydb` | INFO | INFO | INFO |

## 7.3 Correlation ID Strategy

| Item | Design |
| --- | --- |
| Header name | `X-Correlation-Id` |
| Inbound | If present and valid UUID/opaque string (max length capped), reuse; else generate UUID |
| Propagation | Store in `CorrelationIdContext` (ThreadLocal / Micrometer baggage / MDC) |
| MDC key | `correlationId` |
| Response | Echo header `X-Correlation-Id` on every response |
| Downstream | Future LLM/log lines include MDC value; discussion logs will also add `discussionId` (M4+) |
| Async | When M7 introduces parallel agents, wrap executors to copy MDC to child threads |

## 7.4 Log Format

**Recommended pattern (console, logback):**

```text
%d{yyyy-MM-dd'T'HH:mm:ss.SSSXXX} %-5level [%thread] [correlationId=%X{correlationId}] %logger{36} - %msg%n
```

**JSON logging (optional for `dev`/`prod`):** structured fields `timestamp`, `level`, `logger`, `message`, `correlationId`, `application=koyala`.

## 7.5 Logging Rules

- Never log `OPENAI_API_KEY`, `JWT_SECRET`, or raw passwords
- Do not log full document contents in INFO
- From M6+, prefer logging token counts / latency metrics over full prompts in INFO
- All `GlobalExceptionHandler` ERROR logs include correlation ID

***

# 8. Security Foundation

> M0 prepares security integration points only. **Authentication and JWT enforcement are M1.**

## 8.1 Goals for M0

- Establish `com.koyala.security` package layout
- Introduce `SecurityFilterChain` stub compatible with Spring Security 6
- Bind `JwtProperties` from configuration
- Document filter ordering for M1
- Keep Actuator health reachable without auth
- Enable CORS for local frontend origin

## 8.2 Security Package Structure

```text
com.koyala.security
 ├── SecurityConfig                 # Filter chain + CORS + CSRF policy
 ├── CorsConfig                     # optional split
 ├── jwt
 │   ├── JwtProperties             # secret, expiration
 │   ├── JwtService                # interface only in M0
 │   ├── JwtAuthenticationFilter   # class present; not registered in M0
 │   └── JwtAuthenticationEntryPoint  # stub for 401 JSON (M1)
 └── user
     └── (UserDetailsService appears in M1)
```

## 8.3 Future JWT Integration Points

| Integration Point | M0 State | M1 Action |
| --- | --- | --- |
| `JwtProperties` | Bound from env | Validate non-empty secret on startup |
| `JwtService` | Interface stub | Implement create/parse/validate |
| `JwtAuthenticationFilter` | Unwired class | Register before `UsernamePasswordAuthenticationFilter` |
| `SecurityFilterChain` | Permit health; permit `/api/**` temporarily **or** deny `/api/**` with no controllers | Protect `/api/**`; permit `/api/auth/**`, `/actuator/health` |
| `AuthenticationEntryPoint` | Unused | Return standard `ErrorResponse` 401 |
| `AccessDeniedHandler` | Unused | Return standard `ErrorResponse` 403 |
| Password encoder | Not present | `BCryptPasswordEncoder` bean |
| User entity / repo | Not present | M1 migration + entity |

## 8.4 Filters Location & Order (Target Chain)

```text
CorrelationIdFilter          (Servlet Filter, earliest — may live in common)
    → SecurityFilterChain
        → JwtAuthenticationFilter     (M1)
        → Authorization filters
    → DispatcherServlet
```

**Location rules**

- Correlation filter: `com.koyala.common.filter`
- JWT filter: `com.koyala.security.jwt`
- Do not put business logic in filters

## 8.5 M0 SecurityFilterChain Behavior

Recommended M0 policy:

| Path | Access |
| --- | --- |
| `/actuator/health`, `/actuator/health/**`, `/actuator/info` | Permit all |
| `/actuator/**` (other) | Deny or not exposed |
| All other endpoints | Permit all (temporary) **until M1** |

CSRF: disabled for stateless JWT API (document decision for M1).  
Session: `STATELESS`.

## 8.6 Roles (Documented, Not Enforced)

| Role | Meaning |
| --- | --- |
| `USER` | Default application user |
| `ADMIN` | Elevated operational access (e.g., future AI health) |

***

# 9. Spring AI Foundation

## 9.1 Design Goals

- Prove OpenAI connectivity path via Spring AI
- Provide a single `LlmClient` facade for M7/M8
- Encode MVP retry policy: **one retry** on transient failure (ODD / HLD)
- No business agents, prompts, or orchestrator calls

## 9.2 AI Config Classes

| Class | Responsibility |
| --- | --- |
| `AiConfig` | Declares Spring beans: `ChatClient` (or ChatModel wrapper), `LlmClient`, `LlmRetryPolicy` |
| `KoyalaAiProperties` | `timeoutMs`, `maxRetries`, optional model override |
| `OpenAiClientProperties` | Bridges env/YAML to Spring AI starter properties if needed |

## 9.3 ChatClient Configuration

| Item | Design |
| --- | --- |
| Bean | Application-scoped `ChatClient` built from Spring AI `ChatModel` / OpenAI auto-config |
| Usage | Only through `LlmClient` — controllers/services must not inject `ChatClient` directly (keeps testability) |
| Default model | From `OPENAI_MODEL` (e.g., `gpt-4o-mini` or team-chosen GPT model) |
| Temperature | Configurable; default low-moderate for deterministic MVP analyses |

**`LlmClient` contract (logical)**

| Method | Behavior |
| --- | --- |
| `complete(systemPrompt, userPrompt) → String` | Sends messages; returns assistant text |
| Errors | Map timeouts/provider errors to `ApiException(LLM_UNAVAILABLE)` or dedicated AI exception |

## 9.4 OpenAI Configuration

| Property | Source |
| --- | --- |
| API key | `OPENAI_API_KEY` |
| Model | `OPENAI_MODEL` |
| Temperature | `OPENAI_TEMPERATURE` |
| Base URL | Default OpenAI; leave extension point for Azure OpenAI later (Version 3) |

**Startup policy**

- `local`: missing key → app starts; first LLM call fails clearly
- `dev`/`prod`: prefer fail-fast if key missing (especially prod)

## 9.5 Retry Strategy

Aligned with Orchestrator Design / HLD:

| Scenario | Behavior |
| --- | --- |
| Transient HTTP 429 / 5xx / timeout | Retry **once** (`AI_MAX_RETRIES=1`) |
| Non-retryable 4xx (invalid request) | No retry; fail immediately |
| Empty content | Return empty; caller decides (M7 marks EMPTY) |
| After retry exhausted | Propagate failure to caller |

| Parameter | Default |
| --- | --- |
| Max attempts | 2 (1 initial + 1 retry) |
| Backoff | Short fixed delay (e.g., 500–1000 ms) — keep simple for MVP |
| Timeout | `AI_TIMEOUT_MS` (default 60s) |

Retry is implemented in `LlmRetryPolicy` / `LlmClientImpl`, not in business agents.

## 9.6 Optional Diagnostic Endpoint

| Method | Path | Notes |
| --- | --- | --- |
| GET | `/api/admin/ai/health` | **Not required for M0 DoD**; if added, must be disabled or admin-only after M1 |

Prefer verifying AI via integration test profile `ai-it` rather than a public endpoint.

## 9.7 Explicit Non-Goals

- No Orchestrator Agent
- No Summarizer Agent
- No per-role prompt templates
- No multi-provider routing
- No token billing UI

***

# 10. Health Monitoring

## 10.1 Actuator Endpoints

| Endpoint | M0 Exposure | Purpose |
| --- | --- | --- |
| `/actuator/health` | Yes | Aggregate health |
| `/actuator/health/liveness` | Yes (probes enabled) | Process up |
| `/actuator/health/readiness` | Yes | Ready to accept traffic (DB up) |
| `/actuator/info` | Optional | App name/version |
| `/actuator/env`, `/beans`, `/mappings` | **No** in prod | Security risk |

## 10.2 Liveness Checks

| Check | Meaning |
| --- | --- |
| Liveness | JVM process / Spring context alive |
| Failure action | Orchestrator (K8s) restarts pod |
| Dependencies | Should **not** include DB or OpenAI (avoid restart loops on dependency blips) |

## 10.3 Readiness Checks

| Check | Meaning |
| --- | --- |
| DB connectivity | PostgreSQL HealthIndicator (Spring Boot default when datasource present) |
| Flyway | Optional; typically readiness implies migrations already applied |
| OpenAI | **Not** part of readiness in M0 (external dependency; would block deploys unnecessarily) |

## 10.4 Health Response Expectations

- `UP` when app + DB reachable
- `DOWN` on readiness when DB unreachable
- Local profile may show component details; prod hides details from anonymous callers

## 10.5 Optional Alias

If product prefers `/api/health`, a thin controller may delegate to the same indicators — not required if Actuator is accepted by ops.

***

# 11. Testing Strategy

## 11.1 Unit Testing Structure

```text
src/test/java/com/koyala/unit/
 ├── exception/GlobalExceptionHandlerTest
 ├── common/CorrelationIdFilterTest
 ├── ai/LlmRetryPolicyTest
 └── config/JwtPropertiesBindingTest   (optional)
```

| Focus | Examples |
| --- | --- |
| Exception mapping | Validation → 400 body shape |
| Retry policy | Transient failure → exactly one retry then fail |
| Correlation ID | Missing header → generated; present → reused |
| Pure utilities | UUID / constants |

Tools: JUnit 5, Mockito, AssertJ (recommended).

## 11.2 Integration Testing Structure

```text
src/test/java/com/koyala/integration/
 ├── KoyalaApplicationIT              # context loads
 ├── HealthEndpointIT                  # /actuator/health UP with DB
 └── FlywayMigrationIT                # migrations apply on empty DB
```

| Annotation / Pattern | Use |
| --- | --- |
| `@SpringBootTest` | Full context |
| `@AutoConfigureMockMvc` | HTTP health checks |
| `@ActiveProfiles("test")` | `application-test.yml` |
| Testcontainers PostgreSQL | Real DB for Flyway + health |

## 11.3 Testcontainers Usage

| Item | Design |
| --- | --- |
| Image | `postgres:16` (or team-standard 15+) |
| Reuse | Optional `withReuse(true)` for local speed |
| Config | Dynamic JDBC URL/username/password via `@ServiceConnection` (Boot 3.1+) or `@DynamicPropertySource` |
| Scope | Integration tests only; unit tests do not start containers |
| CI | Docker available in pipeline |

## 11.4 AI Testing Policy (M0)

| Type | Approach |
| --- | --- |
| Default CI | Mock `ChatModel` / `LlmClient`; no real OpenAI calls |
| Optional gated | Profile `ai-it` + real key for manual/nightly smoke |

## 11.5 Frontend Tests (If Shell Exists)

- Smoke: app renders placeholder route
- No E2E against backend required for M0 DoD

***

# 12. Non Functional Requirements

## 12.1 Scalability

| Concern | M0 Stance |
| --- | --- |
| Topology | Single Spring Boot monolith (HLD) |
| Horizontal scale | Not required yet; avoid in-memory state in foundation |
| DB | Connection pool ready; schema migrations forward-only |
| AI | Stateless client; no local model cache required |
| Async foundation | Optional `AsyncConfig` thread pool placeholder sized for future ≤ 10 parallel agents |

## 12.2 Maintainability

| Practice | Requirement |
| --- | --- |
| Package conventions | Follow §2 strictly |
| Schema changes | Flyway only |
| Config | Env-based; no hardcoded secrets |
| API envelope | All future APIs use `ApiResponse` / `ErrorResponse` |
| Module boundaries | No domain leakage into M0 packages beyond placeholders |
| Documentation | Local runbook updated with env vars |

## 12.3 Observability

| Signal | M0 Requirement |
| --- | --- |
| Logs | Correlation ID in MDC + format §7 |
| Health | Liveness + readiness with DB |
| Metrics | Actuator metrics optional; not DoD-critical |
| Tracing | Future; correlation ID is MVP trace substitute |
| Discussion correlation | Reserved MDC key `discussionId` for M4+ |

## 12.4 Performance

| Metric | Target / Note |
| --- | --- |
| Application startup (local) | Comfortable for developers (&lt; ~30s typical) |
| Health endpoint | &lt; 100 ms when DB healthy |
| LLM timeout default | 60s (supports ODD &lt; 60s discussion budget with parallel agents later) |
| Overhead | Correlation filter and exception handler must be negligible |

NFR product targets (discussion &lt; 60s, start &lt; 5s) are **validated in M7–M11**, not M0.

***

# 13. Deliverables

Module M0 is **DONE** when all items below are complete and reviewed.

## 13.1 Backend Deliverables

| # | Deliverable |
| --- | --- |
| 1 | Spring Boot 3.x app on Java 21 boots successfully |
| 2 | Package hierarchy created per §2 (including empty `orchestrator`, `entity`, `repository`, `service` as needed) |
| 3 | `application.yml` + `application-local.yml` + `application-dev.yml` + `application-prod.yml` |
| 4 | Environment variable contract documented (`.env.example` or README) |
| 5 | PostgreSQL connectivity verified |
| 6 | Flyway enabled; `V1__baseline.sql` applied on empty database |
| 7 | JPA `ddl-auto=validate` confirmed |
| 8 | `GlobalExceptionHandler` + `ApiResponse` / `ErrorResponse` DTOs |
| 9 | Correlation ID filter + MDC logging pattern |
| 10 | Security package + stub `SecurityFilterChain` (health permitted) |
| 11 | JWT property binding stubs (no auth enforcement) |
| 12 | Spring AI / OpenAI configuration + `LlmClient` + retry policy (no business agents) |
| 13 | Actuator liveness & readiness with DB health |
| 14 | Lombok adopted for DTOs/config properties as appropriate |
| 15 | Unit tests for exception handler / retry / correlation |
| 16 | Integration tests with Testcontainers: context load, Flyway, health UP |
| 17 | README: how to run locally (Docker Postgres + env vars) |
| 18 | No secrets committed; `.gitignore` covers `.env` |

## 13.2 Frontend Deliverables (Optional but Recommended)

| # | Deliverable |
| --- | --- |
| 1 | React + TypeScript app scaffolds and runs |
| 2 | Env-based API base URL |
| 3 | Minimal AppShell / placeholder home |
| 4 | README for frontend start |

## 13.3 Explicit Non-Deliverables (Must Remain Absent)

- User/Team/Agent/Discussion tables
- Login/JWT filter enforcement
- Domain REST controllers
- Orchestrator pipeline classes
- Agent prompt libraries

## 13.4 Suggested Git Commit (from SDP)

```text
chore: bootstrap Spring Boot app with PostgreSQL and health checks
```

Additional commits may split AI foundation and exception framework if preferred:

```text
chore: add foundation exception envelope and correlation logging
chore: add Spring AI ChatClient foundation with retry policy
```

***

# 14. Future Integration Points

M0 reserves packages and extension seams so later modules integrate without restructuring.

## 14.1 Team Module (M2)

| Hook | Preparation in M0 |
| --- | --- |
| Package | Controllers → `controller` (or `controller.team`); services → `service`; entities → `entity`; repos → `repository`; DTOs → `dto` |
| API prefix | `/api/teams` |
| Security | Ownership checks rely on M1 `SecurityContext` |
| Migrations | `V{n}__create_teams.sql` after M1 users |
| Response envelope | Reuse `ApiResponse` |

## 14.2 Agent Module (M3)

| Hook | Preparation in M0 |
| --- | --- |
| Package | Same layered packages; entity `Agent` with `team_id` |
| API prefix | `/api/agents`, `/api/teams/{id}/agents` |
| Validation | Bean Validation patterns established via exception handler |
| Limits | Constants placeholder in `AppConstants` (e.g., `MAX_AGENTS_PER_TEAM = 10`) optional |

## 14.3 Discussion Module (M4+)

| Hook | Preparation in M0 |
| --- | --- |
| Package | Discussion under service/controller/entity |
| Logging | MDC key `discussionId` reserved in logging strategy |
| Status model | No enums required in M0; document lifecycle for M4 |
| Async start | `AsyncConfig` executor reserved for processing pipeline |
| API prefix | `/api/discussions` |

## 14.4 Orchestrator Module (M7–M8)

| Hook | Preparation in M0 |
| --- | --- |
| Package | `com.koyala.orchestrator` reserved empty |
| AI | Inject `LlmClient` only — do not bypass AI layer |
| Parallelism | Use foundation async executor; propagate correlation MDC |
| Failure policy | Map agent failures to warnings (domain); infra retries already in `LlmRetryPolicy` |
| Components to add later | `ContextBuilder`, `AgentTaskDistributor`, `AgentExecutor`, `ResponseCollector`, `SummaryGenerator` |

## 14.5 Integration Map (Visual)

```text
M0 Foundation
 ├── config / common / exception / security(stub) / ai(LlmClient) / actuator / flyway
 │
 ├──► M1 Auth ────────── fills security.jwt.* + User entity
 ├──► M2 Team ────────── entity/service/controller
 ├──► M3 Agent ───────── entity/service/controller
 ├──► M4 Discussion ──── entity + status machine + MDC discussionId
 ├──► M5 Documents ───── storage (new infra) + multipart already sized
 ├──► M6 AI usage ────── hardens LlmClient metrics
 ├──► M7 Orchestrator ── populates com.koyala.orchestrator.*
 └──► M8 Summary ─────── system agent via LlmClient
```

## 14.6 Stability Contracts (Do Not Break)

1. `ApiResponse` / `ErrorResponse` envelope  
2. Flyway-only schema ownership  
3. `LlmClient` as the only LLM entry point  
4. Correlation ID header/MDC behavior  
5. Package root `com.koyala` and reserved `orchestrator` / `ai` / `security` locations  

***

# Appendix A — Traceability to Platform Docs

| Source | M0 Alignment |
| --- | --- |
| SDP Module M0 | Skeleton, PostgreSQL, profiles, exceptions, Actuator, Flyway, logging, optional FE shell |
| HLD §4 / §11 | Layered backend, env config, health, monolith MVP |
| TAD | Stack: Java 21, Spring Boot, Spring AI, JPA, PostgreSQL |
| ODD / HLD AI failure | Single retry policy encoded in AI foundation |
| FR-015 | Error handling framework baseline |
| IRM Sprint 1 | Foundation sprint deliverable: running application |

## Appendix B — Profile Naming Note

SDP mentions profiles `local` and `alpha`. This LLD standardizes on **`local` / `dev` / `prod`**. Treat `dev` as the shared non-prod environment (including Alpha deployments) unless ops requires an additional `alpha` profile that clones `dev` settings.

***

**End of Module M0 Foundation Low Level Design v1.0**
