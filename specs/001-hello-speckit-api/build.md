# Build notes: Hello Speckit API

Status: **VERIFIED** locally. `./gradlew clean build` passes (JDK 21 Temurin): 13 tests, 0 failures, 0 skipped. `analyze-ac.mjs --phase tests`: 6 of 6 ACs have a test.

## Built
- Gradle (Groovy) project with committed wrapper (sha256 pinned), Spring Boot, Java 21 toolchain, springdoc Swagger UI.
- `GET /hello` returns `{"message":"Hello Speckit"}`; 404/405/500 as RFC 9457 problem details; Actuator exposes `health` only.
- Swagger UI at `/swagger-ui.html`, OpenAPI JSON at `/v3/api-docs`.
- Tests in `src/test/java/com/speckit/hello/` with AC IDs in names.
- `.github/workflows/ci.yml` (push + PR, `contents: read`, SHA-pinned actions, wrapper validation, `./gradlew build`) and `.github/dependabot.yml`. The workflow was copied in by a person from `specs/001-hello-speckit-api/ci/`; Claude did not write under `.github/workflows/`.

## Not done
- T024 optional security-headers filter (skipped: minimal scope). T023 is met by Dependabot alerts (no workflow change, keeps `contents: read`); T025 done in quickstart.md.
- Secret scan (T027) was only a light check of `src` and `.github`; no secrets seen.
- The workflow has not run on GitHub yet; only the local build is verified.

## T029 WarPackagingTest (2026-12-22)

Added src/test/java/com/speckit/hello/ops/WarPackagingTest.java (AC-001-1-1, AC-001-2-1). It checks HelloApplication is a SpringBootServletInitializer, build.gradle uses the war plugin with Tomcat as providedRuntime, and /hello and /v3/api-docs answer. ./gradlew clean build passes; analyze-ac.mjs --phase tests reports 6 of 6 ACs with a test.

T024 (security headers, optional in tasks.md) was skipped to keep scope minimal.
