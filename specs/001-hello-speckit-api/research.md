# Research: Hello Speckit API

No NEEDS CLARIFICATION remain.

- **Decision**: Spring Boot latest GA + Java latest LTS (Java 25 expected), pinned via Gradle toolchain; versions confirmed at implementation time.
  **Rationale**: Constitution I. **Alternatives**: older LTS (rejected: constitution).
- **Decision**: springdoc-openapi (`springdoc-openapi-starter-webmvc-ui`) for Swagger UI at `/swagger-ui.html` and spec at `/v3/api-docs`.
  **Rationale**: de facto Spring Boot integration; zero config. **Alternatives**: springfox (unmaintained), hand-written OpenAPI (no live UI).
- **Decision**: Endpoint path `/hello`, JSON `{"message":"Hello Speckit"}` via a `Greeting` record.
  **Rationale**: spec clarification; records at API boundary. **Alternatives**: plain text (rejected in clarification).
- **Decision**: Errors via Spring `ProblemDetail` (`spring.mvc.problemdetails.enabled=true` plus a small `@RestControllerAdvice` for 404/405/500).
  **Rationale**: Constitution V. **Alternatives**: custom error DTO (non-standard).
- **Decision**: Health via Actuator `/actuator/health`, exposing only `health`.
  **Rationale**: Constitution V, FR-004; minimal exposure.
- **Decision**: Gradle Groovy DSL with wrapper checked in.
  **Rationale**: Constitution VI. **Alternatives**: Kotlin DSL (equivalent; no need).
- **Decision**: GitHub Actions `ci.yml`: triggers `push` and `pull_request`; `actions/checkout@v4`, `actions/setup-java@v4` (temurin, same Java as toolchain), `gradle/actions/setup-gradle@v4` (caching); `permissions: contents: read`; runs `./gradlew build`.
  **Rationale**: Constitution VI. Mark action majors verified at implementation. Branch protection requiring the check is a repository setting (documented in quickstart), not code.
