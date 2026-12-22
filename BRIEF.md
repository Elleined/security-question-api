# BRIEF.md

## Purpose & Scope

`security-question-api` is a standalone Spring Boot REST API that manages both catalog-based (predefined) and custom (user-defined) security questions for external resources (e.g., user accounts). It handles question CRUD and answer verification with BCrypt hashing, while delegating authentication/authorization and user identity management to calling services.

## Core Flows & Endpoints

All endpoints are served under context path `/api/v2/sqa`:

- **Security Questions (`/security-questions`)**
  - `GET` — List/query predefined catalog questions (supports pagination).
- **Predefined Security Questions (`/predefined-security-questions`)**
  - `GET` — Retrieve a resource's selected predefined security questions.
  - `POST` — Save a resource's answer to a predefined security question.
  - `PATCH` — Update an existing answer.
  - `POST /is-answer-correct` — Verify a submitted answer against the stored BCrypt hash.
- **User-Defined Security Questions (`/user-defined-security-questions`)**
  - `GET` — Retrieve a resource's custom security questions.
  - `POST` — Create a custom question and hashed answer.
  - `PATCH` — Update an existing custom question/answer.
  - `POST /is-answer-correct` — Verify a submitted answer against the stored BCrypt hash.

Data is persisted in MySQL using Spring Data JDBC and Flyway migrations (`V1__schema.sql`, `V2__initial_values.sql`, repeatable `R__*.sql` files). Read operations leverage Redis caching (`spring.cache.type=redis`, default TTL `1800s`).

## Key Design Decisions

- **Spring Data JDBC over JPA:** Keeps SQL explicit, lightweight, and predictable with HikariCP tuned for prepared statements.
- **BCrypt cost factor 12:** Answers are stored in fixed `CHAR(60)` columns and never returned in DTOs.
- **Virtual threads enabled:** `spring.threads.virtual.enabled=true` for efficient blocking I/O (JDBC/Redis).
- **Null safety enforced at compile time:** Error Prone + NullAway in JSpecify mode (`ERROR` severity for `com.elleined`).
- **Hardened production container:** Non-root, `read_only: true`, dropped capabilities, `no-new-privileges`, memory/CPU limits, and `json-file` log rotation.

## Operations Snapshot

- **Development:** Port `8090`, zero-config defaults in `src/main/resources/application.properties`, Swagger UI at `http://localhost:8090/api/v2/sqa/swagger-ui/index.html`, local MySQL/Redis via `deployment/dev/docker-compose.yml`.
- **Production:** Port `8091`, deployed via `deployment/prod/docker-compose.yaml` with `deployment/prod/.env` (copied from `.env.example`), OpenAPI disabled (`SPRING_OPENAPI_ENABLED=false`).
- **Health check:** `GET /api/v2/sqa/actuator/health` (expected `{"status":"UP"}`).
- **Gotchas:**
  - `ALLOWED_ORIGINS` must have no spaces after commas.
  - Spring Boot `3.5.x` OSS support ended June 2026; plan a follow-up upgrade to Spring Boot `4.x`.
