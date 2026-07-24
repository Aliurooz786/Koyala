# Koyala Backend — Module M0 Foundation

Multi-agent communication platform baseline: Spring Boot 3.4, Java 21, PostgreSQL, Flyway, Spring AI, Actuator.

## Prerequisites

- Java 21+
- Maven 3.9+ (or use `./mvnw`)
- Docker (for PostgreSQL)

## Quick start

### 1. Start PostgreSQL

```bash
docker compose up -d
```

### 2. Configure environment (optional)

```bash
cp .env.example .env
# Edit .env if needed — defaults work with docker-compose
```

### 3. Run the application

```bash
export JAVA_HOME="/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"
export PATH="/opt/homebrew/opt/openjdk@21/bin:$PATH"

mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Or with explicit DB settings:

```bash
DB_URL=jdbc:postgresql://localhost:5432/koyala \
DB_USERNAME=koyala \
DB_PASSWORD=koyala \
SPRING_PROFILES_ACTIVE=local \
mvn spring-boot:run
```

> Tip: `docker compose up -d` starts Postgres 16. You can also use a local Homebrew PostgreSQL with database/user `koyala` / password `koyala`.
### 4. Verify health

```bash
curl -i http://localhost:8080/actuator/health
curl -i http://localhost:8080/actuator/health/liveness
curl -i http://localhost:8080/actuator/health/readiness
```

Expected: HTTP 200 with `"status":"UP"`.

## Profiles

| Profile | Use |
| --- | --- |
| `local` | Developer laptop (default) |
| `dev` | Shared / Alpha-like environment |
| `prod` | Production |

## Environment variables

See `.env.example` for the full contract (`DB_*`, `OPENAI_API_KEY`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`, etc.).

`OPENAI_API_KEY` is optional for local startup. Without a real key, the app boots; LLM calls fail with a clear `LLM_UNAVAILABLE` error.

## Tests

```bash
mvn test
```

- Unit + integration tests run against local PostgreSQL by default (`DB_URL` / docker-compose / Homebrew Postgres).
- Optional Testcontainers smoke test:

```bash
TESTCONTAINERS_ENABLED=true mvn -Dtest=PostgresTestcontainersIT test
```

Requires a Docker daemon that Testcontainers can detect.

## Module M0 scope

In scope: project structure, config, Flyway baseline, exception envelope, correlation logging, security stubs, Spring AI `LlmClient`, Actuator.

Out of scope: auth, teams, agents, discussions, orchestrator (M1+).
