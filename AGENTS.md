# AGENTS.md

Operational instructions for AI coding agents working in `security-question-api`.

## Stack & Commands

- **Java:** 25 (Gradle toolchain)
- **Framework:** Spring Boot 3.5.16 (Groovy DSL Gradle)
- **Database / Migrations:** MySQL + Spring Data JDBC + Flyway (`src/main/resources/db/migration`)
- **Cache:** Redis (`@EnableCaching`, TTL configured via `REDIS_TTL`)
- **Build & Verify:**
  - macOS / Linux: `./gradlew build --no-daemon`
  - Windows: `.\gradlew.bat build --no-daemon`
- **Static Analysis:** Error Prone (`4.4.0` / `error_prone_core:2.54.0`) with NullAway (`0.14.4`) enabled at `ERROR` severity for `com.elleined` in JSpecify mode (`NullAway:JSpecifyMode=true`), disabled on test compilation tasks.
- **Packaging:** `bootJar` produces `build/libs/security-question-api.jar`; plain `jar` task is disabled.

## Architecture & Conventions

- **Base package:** `com.elleined.security_question_api`
- **Package-by-feature layout:**
  - `question/` — Catalog of reusable security questions (`GET /security-questions`)
  - `pre_defined_security_question/` — Resource-linked answers to catalog questions (`GET`, `POST`, `PATCH`, `POST /is-answer-correct`)
  - `user_defined_security_question/` — Resource-linked custom questions and answers (`GET`, `POST`, `PATCH`, `POST /is-answer-correct`)
  - `config/` — `ApplicationConfig` (`BCryptPasswordEncoder(12)`), `CORSConfig`
  - `exception/` — `SecurityQuestionAPIException` and `ExceptionController` (`@ControllerAdvice`)
  - `paging/` — Custom `Pageable` and `PageRequest`
- Use constructor injection and preserve JSpecify `@Nullable` annotations where NullAway expects them.
- Keep `CORSConfig` `.allowedMethods(...)` restricted strictly to HTTP methods actually exposed by controllers (`GET`, `POST`, `PATCH`).
- Keep `ALLOWED_ORIGINS` comma-separated with **no spaces** after commas.

## Critical Invariants & Security

- **Never commit `.env` files.** Only edit and commit `.env.example` templates in `deployment/dev/` and `deployment/prod/`.
- Security question answers are hashed with `BCryptPasswordEncoder` (strength `12`); DB column `answer` is `CHAR(60)`. Never store or return plaintext answers.
- Flyway manages schema migrations (`V1__schema.sql`, `V2__initial_values.sql`, and repeatable `R__*.sql` files). Validate-on-migrate is enabled; never mutate applied versioned migrations.
- `deployment/prod/docker-compose.yaml` runs the API container non-root (`UID`/`GID`), `read_only: true`, `cap_drop: [ALL]`, `no-new-privileges:true`, with `/tmp` as `tmpfs`. Preserve these hardening settings.

## Testing & Skills

- Use JUnit 5 via `useJUnitPlatform()`.
- Companion project skills installed in `.agents/skills/`:
  - `standardizing-spring-boot-repo`
  - `java-springboot`
  - `spring-boot-testing`
  - `java-junit`
  - `springboot-security`
  - `spring-boot-openapi-documentation`
