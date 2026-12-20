# Implementation Plan: Hello Speckit API

**Branch**: `001-hello-speckit-api` | **Date**: 2026-12-19 | **Spec**: [spec.md](./spec.md)

## Summary

A single-module Spring Boot service exposing `GET /hello` → `{"message": "Hello Speckit"}`, with
springdoc-openapi Swagger UI, Actuator health, RFC 9457 problem-detail errors, a Gradle (wrapper)
build, and a GitHub Actions workflow running `./gradlew build` on every push and pull request.

## Technical Context

**Language/Version**: Java latest LTS supported by the chosen Spring Boot (Java 25 expected), set via Gradle toolchain

**Primary Dependencies**: spring-boot-starter-web (webmvc), spring-boot-starter-actuator, spring-boot-starter-validation, springdoc-openapi-starter-webmvc-ui (version compatible with the chosen Boot major)

**Storage**: N/A (no persistence; JPA deliberately not added — Simplicity First)

**Testing**: JUnit 5 + Spring Boot test support (`@WebMvcTest`, `@SpringBootTest` with MockMvc)

**Target Platform**: JVM on Linux/macOS; CI on `ubuntu-latest`

**Project Type**: web-service

**Performance Goals**: greeting responds < 1 s (SC-001); trivially met

**Constraints**: no auth, no input parameters; build from clean checkout with one command

**Scale/Scope**: starter/demo service, 1 endpoint

Exact versions (Spring Boot, Java, springdoc, Gradle wrapper) are pinned at implementation by
checking start.spring.io / Maven Central for the latest GA release (no milestones/RCs).

## Constitution Check

| Principle | Status | Notes |
|---|---|---|
| I. Latest Stable Platform | PASS | Latest GA Boot + Java LTS, pinned in `build.gradle` toolchain |
| II. Simplicity First | PASS | Only starters needed; no DB, no extra modules |
| III. Test-First | PASS | Tests written first per tasks; every AC mapped (see Test layout) |
| IV. Layered, Clean Code | PASS (justified) | Controller → service for greeting text; no repository since there is no persistence (see Complexity Tracking) |
| V. Secure and Observable | PASS | ProblemDetail errors, Actuator health, SLF4J; no secrets, no input to validate |
| VI. Automated Build and CI | PASS | Wrapper checked in; workflow runs `./gradlew build`, pinned actions, least-privilege permissions, Gradle caching |

Post-design re-check: still PASS.

## Project Structure

### Documentation (this feature)

```text
specs/001-hello-speckit-api/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── openapi.yaml
└── tasks.md             # created by /speckit-tasks
```

### Source Code (repository root)

```text
build.gradle
settings.gradle
gradlew, gradlew.bat, gradle/wrapper/
.github/workflows/ci.yml
src/main/java/com/speckit/hello/
├── HelloApplication.java
├── controller/HelloController.java      # GET /hello, OpenAPI annotations
├── service/GreetingService.java         # returns Greeting
├── model/Greeting.java                  # record Greeting(String message)
└── error/GlobalExceptionHandler.java    # ProblemDetail for 404/405/500
src/main/resources/application.yml       # actuator exposure, springdoc paths
src/test/java/com/speckit/hello/
├── controller/HelloControllerTest.java
├── error/ErrorHandlingTest.java
├── docs/OpenApiDocsTest.java
├── ops/HealthTest.java
└── ci/CiWorkflowTest.java
```

**Structure Decision**: single-module Gradle project, standard Maven layout.

## Test layout

- **Framework**: JUnit 5 with Spring Boot test support (MockMvc; `@SpringBootTest` with `webEnvironment=RANDOM_PORT` where a real port helps).
- **Location**: `src/test/java/com/speckit/hello/...` (run by `./gradlew test`).
- **Base URL**: `http://localhost:8080` when running (`./gradlew bootRun`); tests use MockMvc / random port.
- **Endpoints**: `GET /hello`, `/swagger-ui.html`, `/v3/api-docs`, `/actuator/health`.

| AC | Named test |
|---|---|
| AC-001-1-1 | `HelloControllerTest.getHello_returnsHelloSpeckitJson` |
| AC-001-1-2 | `ErrorHandlingTest.postHello_returns405ProblemDetail` |
| AC-001-2-1 | `OpenApiDocsTest.apiDocs_listsHelloEndpointWithDescription` (+ Swagger UI page reachable) |
| AC-001-2-2 | `OpenApiDocsTest.apiDocs_helloResponseExampleIsHelloSpeckit` (UI "Try it out" executes the same documented GET; manual step in quickstart) |
| AC-001-3-1 | `CiWorkflowTest.workflow_triggersOnPushAndPullRequest_andRunsGradleBuild` (parses `.github/workflows/ci.yml`) |
| AC-001-3-2 | `CiWorkflowTest.workflow_hasNoContinueOnError_soFailuresFailTheJob` |

Edge cases: `ErrorHandlingTest.unknownPath_returns404ProblemDetail`, `HealthTest.health_isUp` (FR-004).

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|---|---|---|
| No repository layer (Principle IV) | No persistence exists | A repository would be unused code, contradicting Principle II |
