# Security Question API

A RESTful microservice written in Java with Spring Boot for managing predefined and user-defined security questions, securely hashing answers with BCrypt, storing data in MySQL via Spring Data JDBC and Flyway migrations, and caching results with Redis.

## Tech Stack

- **Language:** Java 25 (toolchain)
- **Framework:** Spring Boot 3.5.16 (`spring-boot-starter-web`, `spring-boot-starter-data-jdbc`, `spring-boot-starter-data-redis`, `spring-boot-starter-validation`, `spring-boot-starter-actuator`)
- **Database & Migrations:** MySQL, Flyway
- **Caching:** Redis
- **Security:** Spring Security Crypto (`BCryptPasswordEncoder`, strength 12)
- **API Docs:** Springdoc OpenAPI (`2.9.0`)
- **Build Tool:** Gradle (Groovy DSL, Gradle Wrapper `9.9.4`)
- **Static Analysis:** Error Prone (`4.4.0` / `error_prone_core:2.54.0`) + NullAway (`0.14.4`, JSpecify mode)

## Prerequisites

- **JDK 25** (Eclipse Temurin recommended)
- **Docker & Docker Compose** (for MySQL, Redis, and production deployment)
- **Git**
- No global Gradle installation required — use the included Gradle Wrapper (`./gradlew` / `.\gradlew.bat`).

## Project Structure

```text
security-question-api/
├── .agents/skills/          # Installed AI coding skills
├── .github/
│   ├── dependabot.yml       # Weekly dependency, CI, and Docker updates
│   └── workflows/ci.yml     # Build, static analysis, test, and Docker push
├── deployment/
│   ├── dev/
│   │   ├── .env.example     # Dev template (copy to gitignored .env)
│   │   └── docker-compose.yml
│   └── prod/
│       ├── .env.example     # Prod template (copy to gitignored .env)
│       └── docker-compose.yaml
├── src/main/
│   ├── java/com/elleined/security_question_api/
│   └── resources/
│       ├── application.properties
│       └── db/migration/    # Flyway SQL migrations
├── AGENTS.md
├── BRIEF.md
├── build.gradle
├── Dockerfile
└── settings.gradle
```

> Local `.env` files are gitignored. Copy them from `.env.example` in `deployment/dev/` or `deployment/prod/`.

## Configuration & Environment Variables

### Application Variables

| Variable | Dev Default | Prod Example | Description |
| :--- | :--- | :--- | :--- |
| `PORT` | `8090` | `8091` | HTTP server port |
| `LOG_LEVEL` | `DEBUG` | `INFO` | Logging level for app and JDBC |
| `ALLOWED_ORIGINS` | Localhost frontend origins (comma-separated, no spaces) | `https://app.example.com` | Allowed CORS origins |
| `SPRING_OPENAPI_ENABLED` | `true` | `false` | Enables OpenAPI docs & Swagger UI |
| `MYSQL_HOST` | `localhost` | `prod-sqa-mysql-server` | MySQL host |
| `MYSQL_PORT` | `3307` | `3306` | MySQL port |
| `MYSQL_DATABASE` | `security_question_api_db` | `security_question_api_db` | MySQL database name |
| `MYSQL_USER` | `root` | `root` | MySQL username |
| `MYSQL_PASSWORD` | *(empty)* | `changeme` | MySQL password (required in prod) |
| `REDIS_HOST` | `localhost` | `prod-sqa-redis-server` | Redis host |
| `REDIS_PORT` | `6380` | `6379` | Redis port |
| `REDIS_DATABASE` | `0` | `0` | Redis database index |
| `REDIS_PASSWORD` | *(empty)* | `changeme` | Redis password (required in prod) |
| `REDIS_TTL` | `1800s` | `1800s` | Cache entry TTL |

### Docker Compose Variables

| Variable | Default / Example | Description |
| :--- | :--- | :--- |
| `CONTAINER_NAME` | `security-question-api` | API container name |
| `IMAGE_TAG` | `latest` | Docker image tag to pull |
| `UID` / `GID` | `1000` / `1000` | Host user/group ID for non-root execution |
| `TZ` | `Asia/Manila` | Container timezone |
| `MYSQL_IMAGE_TAG` | `8.4.6` | MySQL image tag |
| `MYSQL_HOST_PORT` | `3307` | Host port mapped to MySQL |
| `MYSQL_CONTAINER_NAME` | `prod-sqa-mysql-server` | MySQL container name |
| `MYSQL_CONTAINER_PORT` | `3306` | Internal MySQL container port |
| `REDIS_IMAGE_TAG` | `8.0.2-alpine` | Redis image tag |
| `REDIS_HOST_PORT` | `6380` | Host port mapped to Redis |
| `REDIS_CONTAINER_NAME` | `prod-sqa-redis-server` | Redis container name |
| `REDIS_CONTAINER_PORT` | `6379` | Internal Redis container port |
| `NETWORK_NAME` | `prod-sqa-network` | Docker network name |
| `VOLUME_NAME` | `prod-sqa-volume` | MySQL data volume name |

## Setup & Running in Development Mode

1. Copy the development environment template:
   - **macOS / Linux:**
     ```bash
     cp deployment/dev/.env.example deployment/dev/.env
     ```
   - **Windows (PowerShell):**
     ```powershell
     Copy-Item deployment/dev/.env.example deployment/dev/.env
     ```
2. Start MySQL and Redis for local development:
   ```bash
   docker compose -f deployment/dev/docker-compose.yml --env-file deployment/dev/.env up -d
   ```
3. Run `SecurityQuestionApiApplication` from your IDE with environment variables loaded from `deployment/dev/.env` in your Run Configuration. All properties have zero-config dev defaults in `src/main/resources/application.properties` (port `8090`).
4. Verify the service is healthy:
   ```bash
   curl http://localhost:8090/api/v2/sqa/actuator/health
   ```
   Expected response includes `{"status":"UP"}`.

## Setup & Running in Production Mode (Docker)

1. Copy the production environment template and populate all required secrets:
   ```bash
   cp deployment/prod/.env.example deployment/prod/.env
   ```
2. Checklist before starting:
   - Set `ALLOWED_ORIGINS` (comma-separated, no spaces).
   - Set `MYSQL_PASSWORD` and `REDIS_PASSWORD` to strong secrets.
   - Set `UID` and `GID` to match the host user (`id -u` and `id -g`) so the non-root, `read_only: true` container runs cleanly.
   - Confirm `PORT=8091`, `IMAGE_TAG=latest`, and `SPRING_OPENAPI_ENABLED=false`.
3. Pull the image and start the stack:
   ```bash
   docker compose -f deployment/prod/docker-compose.yaml --env-file deployment/prod/.env pull
   docker compose -f deployment/prod/docker-compose.yaml --env-file deployment/prod/.env up -d
   ```
4. Verify status, logs, and health:
   ```bash
   docker compose -f deployment/prod/docker-compose.yaml --env-file deployment/prod/.env ps
   docker compose -f deployment/prod/docker-compose.yaml --env-file deployment/prod/.env logs -f security-question-api
   curl http://localhost:8091/api/v2/sqa/actuator/health
   ```
   Expected response includes `{"status":"UP"}`.
5. Day-2 operations:
   - Stop: `docker compose -f deployment/prod/docker-compose.yaml --env-file deployment/prod/.env down`
   - Update: `docker compose -f deployment/prod/docker-compose.yaml --env-file deployment/prod/.env pull && docker compose -f deployment/prod/docker-compose.yaml --env-file deployment/prod/.env up -d`

## Access API Endpoints Easily

Dev Swagger UI: http://localhost:8090/api/v2/sqa/swagger-ui/index.html

---

## Code Quality

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/quality_gate?project=Elleined_security-question-api)](https://sonarcloud.io/summary/overall?id=Elleined_security-question-api)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_security-question-api&metric=reliability_rating)](https://sonarcloud.io/summary/overall?id=Elleined_security-question-api)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_security-question-api&metric=sqale_rating)](https://sonarcloud.io/summary/overall?id=Elleined_security-question-api)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_security-question-api&metric=security_rating)](https://sonarcloud.io/summary/overall?id=Elleined_security-question-api)