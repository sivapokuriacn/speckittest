# Build notes: Hello Speckit API

Status: **UNVERIFIED**. This machine has no Java runtime (`/usr/bin/java` is a stub), so nothing was compiled or tested. Network lookups (`gh`, Maven Central) were also not permitted.

## Written
- `build.gradle`, `settings.gradle` (Spring Boot 3.5.0, Java 21 toolchain, springdoc 2.8.9: versions unverified as latest GA), `.gitignore`
- `src/main/resources/application.yml` (problem details, health-only Actuator, springdoc paths)
- `src/main/java/com/speckit/hello/`: `HelloApplication`, `controller/HelloController`, `service/GreetingService`, `model/Greeting`, `config/OpenApiConfig`, `error/GlobalExceptionHandler`
- Tests in `src/test/java/com/speckit/hello/` (AC IDs in test names): `GreetingServiceTest`, `HelloControllerTest`, `ErrorHandlingTest`, `HealthTest`, `OpenApiDocsTest`, `CiWorkflowTest`
- `.github/dependabot.yml`
- `specs/001-hello-speckit-api/ci/ci.yml`: the CI workflow (push + pull_request, `contents: read`, checkout, setup-java temurin 21, wrapper-validation, setup-gradle, `./gradlew build`).

## Waiting on a person (T021 not done)
- **A person must review `specs/001-hello-speckit-api/ci/ci.yml` and copy it to `.github/workflows/ci.yml`.** Claude Code does not write under `.github/workflows/`. `CiWorkflowTest` fails until the copy exists.
- Before copying, pin each action to a full commit SHA (the file has a TODO). Actions use version tags for now.

## Not done
- Gradle wrapper (T004): run `gradle wrapper --gradle-version <latest> --gradle-distribution-sha256-sum <sha>`; needs a JDK.
- T002 latest-version lookup, T023 vulnerability-check step, T024 `SecurityHeadersTest` (optional), quickstart edits (T025), T026 quickstart run, T027 secret scan.
- Install a JDK 21, then run `gradle wrapper` and `./gradlew build` to verify.
