---
name: standardizing-spring-boot-repo
description: Use when migrating a Maven-based Spring Boot 3.x project to Gradle (Groovy DSL), Java 25, and Spring Boot 3.5.x, or when refactoring, modernizing, and onboarding-proofing a Java/Gradle Spring Boot service with Docker Compose, CI, Dependabot, CORSConfig, environment templates, documentation, GitHub topics, and SonarQube Cloud.
---

# Standardizing a Spring Boot Repository

## Overview

Migrate (when starting from Maven) and standardize a Spring Boot repository end-to-end: convert **Maven → Gradle 9.x (Groovy DSL) + Java 25 + Spring Boot 3.5.x** as a stepping stone before Spring Boot 4.x, then apply a consistent baseline across project AI skills, `AGENTS.md` & `BRIEF.md`, CI, Dependabot, Git/Docker ignore rules, zero-config Spring properties, `CORSConfig.java`, hardened production Docker Compose, developer onboarding docs, GitHub repository topics, and SonarQube Cloud metadata, notifications, and `README.md` badges without breaking local `.env` files or test suites.

Reference templates live in [references/templates.md](./references/templates.md).

## Target Version Quick Reference (Maven → Gradle / Boot 3.5.x)

| Component | Target Version | Notes |
| :--- | :--- | :--- |
| Java (Toolchain & Docker) | **25** | Use `eclipse-temurin:25-jdk-alpine` |
| Gradle Wrapper | **9.9.4+** | Gradle 9.1.0+ is required for Java 25 daemon and toolchain support; use Groovy DSL (`build.gradle`, `settings.gradle`) |
| Spring Boot | **3.5.16** | Final OSS patch of the 3.5 line; keeps `spring-boot-starter-web` (OSS EOL: June 2026) |
| Dependency Management | **1.1.7** | `id 'io.spring.dependency-management' version '1.1.7'` |
| Lombok | **1.18.48** | Minimum for Java 25 is `1.18.40`; older versions fail compilation (if kept during migration) |
| Error Prone Plugin | **4.4.0** | `id 'net.ltgt.errorprone' version '4.4.0'` with `error_prone_core:2.54.0` |
| NullAway | **0.14.4** | `com.uber.nullaway:nullaway:0.14.4` (JSpecify mode enabled, disabled on tests) |
| Springdoc OpenAPI | **2.8.x** (Boot 3.5) / **3.3.0** (Boot 4.x) | `3.3.0` requires Spring Boot 4.x; use `2.8.x` (e.g., `2.8.5`) on Spring Boot 3.5.x |

## Workflow

### 0. Prerequisites Gate (GitHub & SonarQube Cloud)

Before applying changes (especially repository topics, SonarQube Cloud setup, and `README.md` badges), verify that both **GitHub** and **SonarQube Cloud** are configured. If either is missing or unauthenticated, stop and ask the user to configure it first before continuing:

1. **GitHub:**
   - Confirm a GitHub `origin` remote exists (`git remote -v`).
   - Confirm `gh` CLI is authenticated (`gh auth status`). If not, have the user run `gh auth login`.
2. **SonarQube Cloud:**
   - Confirm `SONAR_TOKEN` is available in the shell environment (never commit it to `.env` or Git). If `SONAR_TOKEN` is **not** set, stop and guide the user step by step before continuing:
     1. Sign in at [sonarcloud.io](https://sonarcloud.io) and click your profile avatar (top-right) -> **My Account** -> **Security**.
     2. Enter a token name (e.g., `cli-automation`), click **Generate**, and copy the token immediately.
     3. Add `SONAR_TOKEN` to environment variables:
        - **Windows (PowerShell — persistent user env var):**
          ```powershell
          [Environment]::SetEnvironmentVariable("SONAR_TOKEN", "<your-token>", "User")
          ```
          *(Or via **System Properties -> Environment Variables -> User variables -> New**; then open a new terminal so the shell picks it up.)*
        - **macOS / Linux (`~/.zshrc` or `~/.bashrc`):**
          ```bash
          export SONAR_TOKEN="<your-token>"
          ```
          *(Run `source ~/.zshrc` or `source ~/.bashrc` after saving.)*
   - Confirm the project is imported into SonarQube Cloud (`sonarcloud.io`) and obtain:
     - Organization key (`<sonar-org>`) and project key (`<sonar-project-key>`).
     - If the project is **private**, obtain the **project badge token** from **Project Information -> Badges** in SonarQube Cloud (needed for `README.md` badge URLs).
   - If the project uses CI-based Sonar analysis (instead of SonarCloud Automatic Analysis), confirm `SONAR_TOKEN` is also configured in GitHub Actions secrets (`gh secret set SONAR_TOKEN`).

### 1. Audit the Project & Local Environment

Inspect `pom.xml` (if Maven) or `build.gradle` & `settings.gradle` (if already Gradle), `Dockerfile`, `.gitignore`, `src/main/resources/application.properties`, `src/test/resources/application.properties`, `src/test/` (whether `@Test` methods exist), `.github/`, `deployment/`, root `.env`, `docker-compose.yml`, and `Jenkinsfile` before editing so every name, port, Java version, context path, and JAR filename matches the target project.

- Check `java -version`, `$env:JAVA_HOME`, and cached Gradle distributions (e.g., `~/.gradle/wrapper/dists`).
- Confirm `JAVA_HOME` points to the JDK root directory, **not** its `bin/` subdirectory.
- Confirm which dependencies should stay pinned vs. bumped.

### 2. Upgrade to Java 25 + Spring Boot 3.5.16 + Gradle 9.9.4+ *(Maven → Gradle if `pom.xml` exists)*

Apply the target versions from the Quick Reference table above for **both** Maven and already-Gradle Spring Boot 3.x (Java 17/21) repositories:

1. **Create or update Groovy DSL Gradle files** at the repository root using the templates in [references/templates.md](./references/templates.md):
   - **If `pom.xml` exists (Maven → Gradle):** create `settings.gradle` (`rootProject.name = '<artifactId>'`), `gradle.properties` (`org.gradle.jvmargs=-Xmx2g -Dfile.encoding=UTF-8`), and `build.gradle`.
   - **If already Gradle:** update `build.gradle` to Java `25`, Spring Boot `3.5.16`, Dependency Management `1.1.7`, Error Prone `4.4.0`, NullAway `0.14.4` (JSpecify mode), and Springdoc `2.8.x` *(skip creating `settings.gradle`/`gradle.properties` and skip deleting Maven files)*.
   - **Do not** add `org.jspecify:jspecify` in `build.gradle`.
   - Keep Spring Boot `3.5.16` and `spring-boot-starter-web` (not Boot `4.x`'s `spring-boot-starter-webmvc`); match `bootJar.archiveFileName` to `<finalName>.jar` and disable the plain `jar` task so `build/libs/` contains only the executable JAR; set `failOnNoDiscoveredTests = false` only if test sources exist with zero `@Test` methods. Reference: [`build.gradle`](https://github.com/Elleined/file-server-api/blob/main/build.gradle).
2. **Bootstrap or upgrade the Gradle Wrapper (`9.9.4+`):**
   - If `gradlew` already exists, bump it via `./gradlew wrapper --gradle-version 9.9.4 --distribution-type bin --no-daemon` (or `.\gradlew.bat` on Windows).
   - If migrating from Maven and `gradle` is not installed globally, reuse a cached Gradle `9.9.4` distribution under `~/.gradle/wrapper/dists` (or install/download one outside the repo) and generate the wrapper:
     ```powershell
     <path-to-gradle>\bin\gradle.bat wrapper --gradle-version 9.9.4 --distribution-type bin --no-daemon
     ```
   - Commit `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, and `gradle/wrapper/gradle-wrapper.properties`.
3. **Update `Dockerfile`** to the Java 25 template in [references/templates.md](./references/templates.md).
4. **Update `.gitignore`** (see Step 4 below) so Maven `target/` entries are replaced with Gradle entries before building.
5. **Verify before deleting Maven files:**
   - Run `.\gradlew.bat --version` (or `./gradlew --version`) and expect Gradle `9.9.4+` and JVM `25.x`.
   - Run `.\gradlew.bat clean build --no-daemon` (or `./gradlew clean build --no-daemon`).
   - Confirm `build/libs/` contains only `<final-jar-name>.jar`.
6. **Remove Maven files *(if migrating from Maven)*:** Only after `clean build` passes, delete `pom.xml`, `mvnw`, `mvnw.cmd`, and `.mvn/`.

### 3. Install Project AI Skills

Install the companion Spring Boot, testing, security, and OpenAPI skills into the target repository (`.agents/skills/` and `skills-lock.json`):

```bash
npx skills add github/awesome-copilot -s java-springboot spring-boot-testing java-junit -p -y
npx skills add affaan-m/ecc -s springboot-security -p -y
npx skills add giuseppe-trisciuoglio/developer-kit -s spring-boot-openapi-documentation -p -y
```

*(Omit skills not applicable to the project—for example, `spring-boot-openapi-documentation` if the service does not use Springdoc.)*

### 4. Git Ignore, Docker Ignore, Deployment Layout & Env Tracking

1. Update `.gitignore` (replacing Maven-specific entries like `target/` and `!.mvn/wrapper/maven-wrapper.jar` if present):
   - Ignore `.gradle`, `**/build/` (with `!**/src/**/build/`), `.mvn/`, `.idea/`, `.vscode/`, `.env`, `.env.*`, and un-ignore `!.env.example` and Gradle wrapper files.
   - Remove unused IDE sections (e.g., STS, NetBeans).
   - Verify any keep-file negation (`!.gitkeep` vs `!.git-keep`) matches the actual filename on disk.
2. Create `deployment/dev/` and `deployment/prod/` folders if missing:
   - Create `deployment/dev/.env.example` (`PORT=8090`) and `deployment/prod/.env.example` (`PORT=8091`, `IMAGE_TAG=latest`) with anonymized placeholder values and generic host paths (`/path/to/...`), never personal home paths.
   - If a root `.env` file exists, delete it **only after** confirming its anonymized `.env.example` copies exist in `deployment/dev/` and `deployment/prod/`.
3. Untrack local artifacts from Git without deleting them from disk:
   ```bash
   git rm -r --cached .gradle/ .mvn/
   git rm --cached deployment/dev/.env deployment/prod/.env
   ```
   *(Skip any path not currently tracked in `git ls-files`.)*
4. Update or create `.dockerignore` following [references/templates.md](./references/templates.md) to ignore `*` and allow only `!/build/libs/<jar-name>.jar` (removing nonexistent paths like `!/docker`). Reference: [`.dockerignore`](https://github.com/Elleined/file-server-api/blob/main/.dockerignore).

### 5. CI & Dependabot

1. Delete `Jenkinsfile` from the repository root if present.
2. Rename `.github/workflows/gradle.yml` to `.github/workflows/ci.yml` if still named `gradle.yml` (or create `.github/workflows/ci.yml` following [references/templates.md](./references/templates.md)).
3. Add `permissions: contents: read`, PR-only `concurrency` cancellation (`cancel-in-progress: ${{ github.event_name == 'pull_request' }}`), and `./gradlew build --no-daemon`.
4. Replace `mr-smithers-excellent/docker-build-push` with the official Docker actions ([build-and-push-action](https://github.com/marketplace/actions/build-and-push-docker-images)), keeping the `push`-to-`main` `if:` guard:
   ```yaml
   - name: Log in to Docker Hub
     if: github.event_name == 'push' && github.ref == 'refs/heads/main'
     uses: docker/login-action@v3
     with:
       username: ${{ secrets.DOCKER_USERNAME }}
       password: ${{ secrets.DOCKER_PASSWORD }}

   - name: Build and Push Docker Image
     if: github.event_name == 'push' && github.ref == 'refs/heads/main'
     uses: docker/build-push-action@v6
     with:
       context: .
       push: true
       tags: <owner>/<image>:latest
   ```
5. Update `.github/dependabot.yml` with `gradle`, `github-actions`, and `docker` ecosystems:
   - Weekly schedule (`saturday`, `10:00`, `Asia/Manila` or repo timezone)
   - Ignore `version-update:semver-major`
   - Group updates and set commit prefixes: `chore(deps)`, `chore(ci)`, `chore(docker)`.

### 6. Spring Properties & `CORSConfig`

1. In `src/main/resources/application.properties`:
   - Match the section structure and Boot 3.5.x actuator properties (`management.endpoints.access.default=read_only`), keeping only sections that apply to the service:
     - Without database: [`email-sender-api/src/main/resources/application.properties`](https://github.com/Elleined/email-sender-api/blob/main/src/main/resources/application.properties)
     - With database: [`philippine-location-api/src/main/resources/application.properties`](https://github.com/Elleined/philippine-location-api/blob/main/src/main/resources/application.properties)
   - Remove unused properties whose dependencies are absent in `build.gradle` (e.g., unused `eureka.client.service-url.defaultZone`).
   - Add dev-ready `${VAR:default}` fallbacks (`PORT:8090`, `LOG_LEVEL:DEBUG`, `ALLOWED_ORIGINS`, `SPRING_OPENAPI_ENABLED:true`) so IDE runs work zero-config.
   - Standardize dev port to `8090` and prod port to `8091` across `application.properties`, `deployment/dev/.env*`, `deployment/prod/.env*`, and `README.md`.
   - Default `ALLOWED_ORIGINS` (and update dev/prod `.env` + `.env.example`) to the standard comma-separated frontend list with **no spaces** (from [references/templates.md](./references/templates.md)).
   - Remove `CONTEXT_PATH` from `.env`/`.env.example` if `server.servlet.context-path` is fixed.
2. Add or update `CORSConfig.java` in `<base-package>` (see [references/templates.md](./references/templates.md)):
   - Inspect all controller files (`@RestController` / `@Controller`) for their HTTP mapping annotations (`@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`, `@RequestMapping(method = ...)`) and allow only those HTTP methods in `.allowedMethods(...)` using `HttpMethod.<METHOD>.name()` (e.g., `HttpMethod.GET.name()`, `HttpMethod.POST.name()`).
3. In `src/test/resources/application.properties`:
   - Remove empty placeholder workarounds (`PORT=`, `LOG_LEVEL=`, `ALLOWED_ORIGINS=`) and keep only explicit test overrides (plus any `@Value("${ENV_VAR}")` keys referenced directly by integration tests).

### 7. Production Docker Compose Hardening

If `docker-compose.yml` exists at the repository root, move it to `deployment/prod/docker-compose.yaml` and remove the deprecated `version:` field. Then harden `deployment/prod/docker-compose.yaml` (see [references/templates.md](./references/templates.md), keeping only environment variables and volumes that apply to the service):

- Rename the service, image, container name, and network references to match the current project name.
- Change `restart: always` to `restart: unless-stopped`.
- Run non-root (`user: "${UID:-1000}:${GID:-1000}"`), `read_only: true`, `security_opt: [no-new-privileges:true]`, `cap_drop: [ALL]`, and `tmpfs: [/tmp:size=64m]`.
- Parameterize `TZ=${TZ:-Asia/Manila}` and remove `/etc/localtime` and `/etc/timezone` bind mounts.
- Set `JAVA_TOOL_OPTIONS=-XX:MaxRAMPercentage=75.0`, `deploy.resources.limits` (`memory`, `cpus`), and `json-file` log rotation (`max-size: "10m"`, `max-file: "5"`).
- Require critical vars (`${VAR:?message}`) and default optional vars (`${VAR:-default}`).
- Fix healthcheck to probe `http://127.0.0.1:${PORT}/<context-path>/actuator/health` with `wget -q -O /dev/null` (not `wget --spider` against `${CONTAINER_NAME}`).
- Remove redundant `ipam: driver: default`.

### 8. Onboarding `README.md`, `AGENTS.md`, & `BRIEF.md`

1. Rewrite `README.md` following the streamlined section checklist in [references/templates.md](./references/templates.md): tech stack, prerequisites, structure (noting gitignored `.env` files), env var tables (`8090` dev, `8091` prod, `IMAGE_TAG=latest`, `UID`/`GID` ownership), self-contained IDE-only dev steps (with `.env` copy commands and `{"status":"UP"}` health check), self-contained prod Docker steps (`docker compose pull`, `UID`/`GID` ownership check, `up -d`, day-2 stop/update commands, omitting local Docker build), a single-line dev Swagger UI link under `Access API Endpoints Easily` (omitting prod Swagger UI, `Build & Test`, `API Overview`, and Postman links), and the **SonarQube Cloud** badges (Quality Gate Status, Reliability Rating, Maintainability Rating, Security Rating) at the very bottom.
2. Generate `AGENTS.md` and `BRIEF.md` at the repository root based on the inspected project context (see [references/templates.md](./references/templates.md)):
   - `AGENTS.md`: concise AI agent instructions covering stack/build commands, Error Prone/NullAway or static analysis rules, package layout & coding conventions, security/domain invariants, test rules, and installed `.agents/skills/` references.
   - `BRIEF.md`: concise high-level project brief summarizing service purpose, core endpoints/flows, key architectural & security decisions, environment/deployment layout, and maintenance gotchas.

### 9. GitHub Repository Topics

1. Inspect existing topics first so nothing curated is lost:
   ```bash
   gh repo view <owner>/<repo> --json repositoryTopics
   ```
2. Derive concise, lowercase hyphenated topics directly from the inspected project context (e.g., `java`, `spring-boot`, `rest-api`, `gradle`, `docker`, domain/feature keywords, notable libraries/analyzers such as `openapi`, `virtual-threads`, `nullaway`, and `ai-assisted` / `ai-skills` when `.agents/skills/` is installed), staying within GitHub's 20-topic limit.
3. Add only the new topics with `--add-topic` to preserve existing ones:
   ```bash
   gh repo edit <owner>/<repo> --add-topic <topic1> --add-topic <topic2>
   ```

### 10. SonarQube Cloud Tags, Notifications & `README.md` Badges

If `sonar-project.properties` exists at the repository root, delete it.

Using `SONAR_TOKEN` (HTTP Basic auth with token as username and empty password, `-u "$SONAR_TOKEN:"`) against `https://sonarcloud.io`:

1. **Tags (from project context):**
   - Inspect existing component info and tags first so curated tags are preserved:
     ```bash
     curl -s -u "$SONAR_TOKEN:" "https://sonarcloud.io/api/components/show?component=<sonar-project-key>"
     ```
   - Derive lowercase hyphenated tags from the inspected project context (e.g., `java`, `spring-boot`, `gradle`, `docker`, `rest-api`, domain keywords).
   - Set tags (merging existing + new, comma-separated, no spaces):
     ```bash
     curl -s -u "$SONAR_TOKEN:" -X POST "https://sonarcloud.io/api/project_tags/set" \
       -d "project=<sonar-project-key>" \
       -d "tags=<merged-comma-separated-tags>"
     ```

2. **Project Notifications:**
   - Check existing subscriptions via `GET https://sonarcloud.io/api/notifications/list`.
   - Enable the three project-level email notifications (`CeReportTaskFailure` for background task failure, `NewAlerts` for quality gate status changes, and `NewIssues` for new issues):
     ```bash
     for type in CeReportTaskFailure NewAlerts NewIssues; do
       curl -s -u "$SONAR_TOKEN:" -X POST "https://sonarcloud.io/api/notifications/add" \
         -d "project=<sonar-project-key>" \
         -d "type=$type" \
         -d "channel=EmailNotificationChannel"
     done
     ```

3. **`README.md` Badges (Bottom of File):**
   - Add the **Code Quality** section at the very bottom of `README.md` with the SonarQube Cloud badges — **Quality Gate Status**, **Reliability Rating** (`reliability_rating`), **Maintainability Rating** (`sqale_rating`), and **Security Rating** (`security_rating`) — formatted cleanly per [references/templates.md](./references/templates.md) (including `&token=<badge-token>` if the SonarCloud project is private).

## Source-Level Changes (Lombok Removal)

Run **after** verifying the Gradle build in Step 2 (so Maven files are only removed on a green build) and only when removing Lombok from the project:

- Remove the Lombok dependency from `build.gradle` (including `lombokVersion`, `compileOnly`, and `annotationProcessor` entries).
- Remove all Lombok imports, annotations, and usages inside `src/`.
- **Leave the resulting compile errors unfixed** — do not generate replacement boilerplate or refactor the affected classes.

## Verification

- Confirm `gradlew --version` reports Gradle `9.9.4+` and JVM `25.x`, `build/libs/` contains only `<final-jar-name>.jar`, and `sonar-project.properties` and `Jenkinsfile` (plus Maven files `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/` if migrated from Maven) are removed.
- Check `.agents/skills/` and `skills-lock.json` to confirm the companion project skills are installed.
- Run `git status` and `git ls-files` to confirm `.env`, `.gradle/`, and `.mvn/` are untracked while `.env.example` files are ready to commit, and local `.env` files still exist on disk.
- Run `./gradlew build` (or `.\gradlew.bat build` on Windows) to verify compilation, static analysis, and tests pass without needing `.env` loaded *(unless Lombok removal was performed intentionally, in which case report the remaining Lombok-related compile errors)*.
- Confirm `CORSConfig.java` exists in `<base-package>` and its `.allowedMethods(...)` matches the HTTP methods used across all controller files.
- Check `README.md`, `AGENTS.md`, `BRIEF.md`, and `.env.example` for stale defaults, personal filesystem paths, or `file:///` links, and confirm the SonarQube Cloud badges (Quality Gate Status, Reliability Rating, Maintainability Rating, Security Rating) appear cleanly at the bottom of `README.md`.
- Run `gh repo view <owner>/<repo> --json repositoryTopics` to confirm the repository topics reflect the project context and stay within 20 topics.
- Query `https://sonarcloud.io/api/components/show?component=<sonar-project-key>` and `https://sonarcloud.io/api/notifications/list` to confirm SonarQube Cloud tags and the three notifications (`CeReportTaskFailure`, `NewAlerts`, `NewIssues`) are active.
- If the service is on **Spring Boot 3.5.x**, note when reporting completion that OSS support ended June 2026 and the next step is upgrading via `spring-boot-4-migration`.

## Common Mistakes & Gotchas

| Symptom / Mistake | Cause | Fix |
| :--- | :--- | :--- |
| `ERROR: JAVA_HOME is set to an invalid directory: ...\bin` | `JAVA_HOME` ends with `\bin` | Set `JAVA_HOME` to the JDK root directory |
| Lombok compilation error on Java 25 | Lombok `< 1.18.40` lacks Java 25 support | Upgrade Lombok to `1.18.48` in both `compileOnly` and `annotationProcessor` (or remove Lombok if requested) |
| `:test FAILED` — *did not discover any tests to execute* | Gradle 9 fails when test sources exist with no `@Test` methods | Set `failOnNoDiscoveredTests = false` in `tasks.named('test')` until real tests are added |
| `spring-boot-starter-webmvc` not found | That starter rename is Spring Boot **4.x** only | Keep `spring-boot-starter-web` on Spring Boot 3.5.x |
| Springdoc `3.3.0` crashes on startup | `springdoc-openapi` `3.x` requires Spring Boot **4.x** | Use `2.8.x` (e.g., `2.8.5`) on Spring Boot 3.5.x; switch to `3.3.0` after upgrading to Boot 4.x |
| Spaces after commas in `ALLOWED_ORIGINS` | `@Value("#{'${allowed-origins}'.split(',')}")` does not trim whitespace | Keep commas tight with no spaces |
| Adding `.env` to `.gitignore` without untracking | Tracked `.env` stays tracked until removed from index | Run `git rm --cached deployment/dev/.env deployment/prod/.env` |
| Empty `PORT=` or `MAX_FILE_SIZE=` in test properties | Masks missing defaults | Rely on `${VAR:default}` in main properties; set real values in test properties |
| `wget --spider http://${CONTAINER_NAME}:...` in healthcheck | Fails against container name / BusyBox spider | Use `wget -q -O /dev/null http://127.0.0.1:${PORT}/...` |
| Hardcoding `file-server-api` JAR or context path | Copied verbatim from reference repo | Read `settings.gradle`, `Dockerfile`, and `application.properties` in the target repo |
| Follow-up upgrade needed | Spring Boot 3.5.x OSS support ended June 2026 | Note this when reporting completion so the next step (`spring-boot-4-migration`) is clear |
