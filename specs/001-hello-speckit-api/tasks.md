# Tasks: Hello Speckit API

**Input**: Design documents from `/specs/001-hello-speckit-api/` (spec.md, plan.md, research.md, data-model.md, contracts/openapi.yaml, quickstart.md, ux.md, security.md)

**UX**: ux.md says "No screens" (Swagger UI is third-party and unmodified), so no screenshot tasks are needed.

**Tests**: Required by the SDLC rule and Constitution III: every build task is preceded by an automated test task that names the `AC-###-#-#` IDs it covers. Write each test first and confirm it fails before the build task.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: US1, US2, US3 (from spec.md)

## Path Conventions

Single-module Gradle project at repo root. Main code in `src/main/java/com/speckit/hello/`, tests in `src/test/java/com/speckit/hello/`, per plan.md.

**Note on response type**: spec.md (clarified) and plan.md say `GET /hello` returns JSON `{"message":"Hello Speckit"}`. ux.md wireframes show `text/plain`. Follow spec/plan (JSON). The UX copy requirement still holds: the example and live response must contain exactly `Hello Speckit`. Tag name decision: use `Greeting` (ux.md recommendation) and keep it consistent.

---

## Phase 1: Setup (Shared Infrastructure)

- [X] T001 Create `.gitignore` at repo root covering `.gradle/`, `build/`, `node_modules/`, `.env`, `*.log`, `.idea/`, `*.iml`, `.vscode/` (security C-07); note in the file or quickstart.md that `package.json`, `package-lock.json` and `node_modules/` are not part of this feature and are decided separately
- [X] T002 Look up the latest GA versions (no milestones/RCs) of Spring Boot, Java LTS, springdoc-openapi and Gradle from start.spring.io / Maven Central / gradle.org, and record them in a comment block at the top of `build.gradle` (C-10)
- [X] T003 Create `settings.gradle` (`rootProject.name = 'hello-speckit'`) and `build.gradle` (Groovy DSL) with the Spring Boot plugin, dependency-management plugin, Java toolchain set to Java 21 (plan.md Complexity Tracking, owner decision 2026-12-21), and dependencies `spring-boot-starter-web`, `spring-boot-starter-actuator`, `spring-boot-starter-validation`, `springdoc-openapi-starter-webmvc-ui`, `spring-boot-starter-test` (test scope); no JPA
- [X] T004 Generate the Gradle wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties`) with `gradle wrapper --gradle-version <T002 version> --gradle-distribution-sha256-sum <sha256 from gradle.org>` so `distributionSha256Sum` is pinned (C-03); make `gradlew` executable
- [X] T005 Create `src/main/java/com/speckit/hello/HelloApplication.java` (`@SpringBootApplication` main class) and empty `src/main/resources/application.yml`; confirm `./gradlew build` succeeds from a clean checkout (FR-005)

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Cross-cutting error handling and safe configuration that US1 and US2 depend on.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [X] T006 [P] Write automated test `ErrorHandlingTest.unknownPath_returns404ProblemDetail` in `src/test/java/com/speckit/hello/error/ErrorHandlingTest.java`: `GET /nope` returns 404 with `application/problem+json` and `type`, `title`, `status`, `detail`, `instance`; plus a forced-exception test returning 500 with the fixed generic `detail` and no class names or stack trace (security C-05). Supports the edge case in spec.md and FR-002. (Fails until T007.)
- [X] T007 Implement `src/main/java/com/speckit/hello/error/GlobalExceptionHandler.java` (`@RestControllerAdvice`, RFC 9457 `ProblemDetail` for 404, 405 and 500; the 500 handler logs the full error with SLF4J and returns a fixed generic `detail`) and set in `src/main/resources/application.yml`: `spring.mvc.problemdetails.enabled=true`, `spring.mvc.throw-exception-if-no-handler-found=true`, `spring.web.resources.add-mappings=false`, `server.error.include-stacktrace=never`, `server.error.include-message=never` (C-05). Make the T006 tests pass.
- [X] T008 [P] Write automated test `HealthTest.health_isUp` in `src/test/java/com/speckit/hello/ops/HealthTest.java` covering FR-004: `/actuator/health` returns exactly `{"status":"UP"}`, and `/actuator/env`, `/actuator/beans`, `/actuator/heapdump` return 404 (security C-04). (Fails until T009.)
- [X] T009 Configure Actuator in `src/main/resources/application.yml`: `management.endpoints.web.exposure.include=health`, do not set `management.endpoint.health.show-details`. Make T008 pass.

**Checkpoint**: Foundation ready; user stories can begin.

---

## Phase 3: User Story 1 - Retrieve the greeting (Priority: P1) 🎯 MVP

**Goal**: `GET /hello` returns `{"message":"Hello Speckit"}`; other methods are rejected with a 405 problem detail.

**Independent Test**: Run `./gradlew bootRun`, then `curl -i http://localhost:8080/hello` returns 200 with `{"message":"Hello Speckit"}`, and `curl -i -X POST http://localhost:8080/hello` returns 405 `application/problem+json`.

- [X] T010 [P] [US1] Write automated test `GreetingServiceTest` in `src/test/java/com/speckit/hello/service/GreetingServiceTest.java` covering AC-001-1-1: `GreetingService.greet()` returns a `Greeting` whose `message` is `"Hello Speckit"` (data-model.md `Greeting.message`). (Fails until T012.)
- [X] T011 [P] [US1] Write automated test `HelloControllerTest.getHello_returnsHelloSpeckitJson` in `src/test/java/com/speckit/hello/controller/HelloControllerTest.java` (MockMvc) covering AC-001-1-1: `GET /hello` returns 200, content type `application/json`, body `{"message":"Hello Speckit"}`. (Fails until T013.)
- [X] T012 [P] [US1] Create `src/main/java/com/speckit/hello/model/Greeting.java` (`record Greeting(String message)`, per data-model.md `Greeting.message`) and `src/main/java/com/speckit/hello/service/GreetingService.java` returning `new Greeting("Hello Speckit")`. Make T010 pass.
- [X] T013 [US1] Implement `src/main/java/com/speckit/hello/controller/HelloController.java` (`@RestController`, `@GetMapping("/hello")` producing `application/json`, delegates to `GreetingService`, SLF4J debug log). Make T011 pass. (Depends on T012.)
- [X] T014 [US1] Write automated test `ErrorHandlingTest.postHello_returns405ProblemDetail` in `src/test/java/com/speckit/hello/error/ErrorHandlingTest.java` covering AC-001-1-2: `POST`, `PUT` and `DELETE` on `/hello` return 405 with `application/problem+json` and an `Allow: GET` header (fails until T015 if the handler does not yet cover 405). Do this after T006 since it is the same file.
- [X] T015 [US1] Ensure the 405 branch in `src/main/java/com/speckit/hello/error/GlobalExceptionHandler.java` returns a `ProblemDetail` with status 405 for `HttpRequestMethodNotSupportedException`, preserving the `Allow` header. Make T014 pass.

**Checkpoint**: US1 is functional and testable on its own (MVP).

---

## Phase 4: User Story 2 - Explore the API through interactive documentation (Priority: P2)

**Goal**: Swagger UI at `/swagger-ui.html` lists `GET /hello` with its description and response, and the operation can be executed from the page.

**Independent Test**: Open `http://localhost:8080/swagger-ui.html`, expand `GET /hello`, click Try it out, then Execute; the response shows `Hello Speckit`.

- [X] T016 [P] [US2] Write automated test `OpenApiDocsTest.apiDocs_listsHelloEndpointWithDescription` in `src/test/java/com/speckit/hello/docs/OpenApiDocsTest.java` covering AC-001-2-1: `/v3/api-docs` contains path `/hello` with a `get` operation, summary `Returns the Speckit greeting`, a non-empty description, title `Hello Speckit API`, description `Simple greeting service.`, tag `Greeting`; and `/swagger-ui.html` is reachable (redirects to or serves the UI). (Fails until T018.)
- [X] T017 [P] [US2] Write automated test `OpenApiDocsTest.apiDocs_helloResponseExampleIsHelloSpeckit` in the same file `src/test/java/com/speckit/hello/docs/OpenApiDocsTest.java` covering AC-001-2-2: the documented 200 response for `GET /hello` has an example containing `Hello Speckit`, and a `GET /hello` call made with the documented request returns that same text (the "Try it out" button executes this same documented GET). (Fails until T018.) Run after T016 (same file).
- [X] T018 [US2] Add OpenAPI metadata: create `src/main/java/com/speckit/hello/config/OpenApiConfig.java` (`@OpenAPIDefinition` or an `OpenAPI` bean with title `Hello Speckit API`, version `1.0.0`, description `Simple greeting service.`), and annotate `HelloController` with `@Tag(name = "Greeting")`, `@Operation(summary = "Returns the Speckit greeting", description = ...)` and `@ApiResponse(responseCode = "200", description = "OK")` with a schema example `{"message":"Hello Speckit"}`; set `springdoc.swagger-ui.path=/swagger-ui.html` and `springdoc.api-docs.path=/v3/api-docs` in `src/main/resources/application.yml`. Make T016 and T017 pass. Align with `contracts/openapi.yaml`.

**Checkpoint**: US1 and US2 both work independently.

---

## Phase 5: User Story 3 - Automated build and verification on every change (Priority: P3)

**Goal**: GitHub Actions builds and tests on every push and pull request and reports pass or fail, hardened per security.md.

**Independent Test**: Push a branch or open a PR; the `CI` workflow runs `./gradlew build`; a deliberately failing test turns the run red.

- [X] T019 [P] [US3] Write automated test `CiWorkflowTest.workflow_triggersOnPushAndPullRequest_andRunsGradleBuild` in `src/test/java/com/speckit/hello/ci/CiWorkflowTest.java` covering AC-001-3-1: parse `.github/workflows/ci.yml` (use SnakeYAML, which ships with Spring Boot) and assert triggers include `push` and `pull_request`, and a step runs `./gradlew build`. Also assert (security C-01, C-02, C-03): every `uses:` is pinned to a 40-hex commit SHA with a version comment (or a documented exception in the file), no `pull_request_target`, `permissions` equals `contents: read`, a `gradle/actions/wrapper-validation` step exists, and `gradle/wrapper/gradle-wrapper.properties` contains `distributionSha256Sum`. The test must not print any secret values. (Fails until T021.)
- [X] T020 [P] [US3] Write automated test `CiWorkflowTest.workflow_hasNoContinueOnError_soFailuresFailTheJob` in `src/test/java/com/speckit/hello/ci/CiWorkflowTest.java` covering AC-001-3-2: no job or step in `ci.yml` sets `continue-on-error: true`, and no `|| true` follows the Gradle command. (Same file as T019, so write after it. Fails until T021.)
- [X] T021 [US3] Create `.github/workflows/ci.yml` (name `CI`; triggers `push` and `pull_request`; `permissions: contents: read`; job on `ubuntu-latest` with `actions/checkout`, `actions/setup-java` (temurin, same Java as the Gradle toolchain), `gradle/actions/wrapper-validation`, `gradle/actions/setup-gradle` for caching, then `./gradlew build`; each action pinned to a full SHA with a `# vX.Y.Z` comment, verified at implementation time; no secrets; if you add an upload-artifact step restrict `path` to `build/reports/tests/**` and `build/test-results/**`). Make T019 and T020 pass.
- [X] T022 [P] [US3] Create `.github/dependabot.yml` enabling the `github-actions` and `gradle` ecosystems on a weekly schedule (C-01, C-10). Extend `CiWorkflowTest` in `src/test/java/com/speckit/hello/ci/CiWorkflowTest.java` with a check that the file exists and lists both ecosystems (write this check first and see it fail; it covers AC-001-3-1, automated test).
- [X] T023 [US3] Add a dependency vulnerability check (C-06): a non-blocking Dependabot alerts or `gradle/actions/dependency-submission` step in `.github/workflows/ci.yml` (SHA pinned, with the permission it needs scoped to that job only if required), and document in `specs/001-hello-speckit-api/quickstart.md` how to move it to blocking at High or above. Keep the T019 assertions passing.

**Checkpoint**: All three stories work independently.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [ ] T024 [P] Optional (C-09): write an automated MockMvc header test `SecurityHeadersTest` in `src/test/java/com/speckit/hello/ops/SecurityHeadersTest.java` asserting `X-Content-Type-Options: nosniff` and `Cache-Control: no-store` on `/hello` and `/actuator/health`, then add the small servlet filter `src/main/java/com/speckit/hello/config/SecurityHeadersFilter.java`. Skip if scope is to stay minimal.
- [X] T025 [P] Update `specs/001-hello-speckit-api/quickstart.md` with: branch protection requiring the `CI` check (repository setting), the pinned-SHA update process.
- [X] T026 Run the full quickstart.md validation from a clean checkout (`./gradlew clean build`, `bootRun`, each curl, Swagger UI, health) and confirm `git status` is clean after a build (C-07).
- [X] T027 Secret scan: confirm no secret, token or credential appears in the workflow, `application.yml`, tests or screenshots (C-11); re-check Actuator exposure is only `health` and no `pull_request_target` exists.
- [X] T028 Run `node .specify/extensions/sdlc/analyze-ac.mjs --phase tests` after implementation and confirm every AC has an automated test.

## Phase 7: Packaging change - WAR on Tomcat 11 (plan.md Complexity Tracking, owner decision 2026-12-22)

**Purpose**: Build, image and docs agree on `ROOT.war` for the standard Tomcat 11 container image. Supersedes the executable-jar assumption in T003/T005.

- [X] T029 [P] [US1] Write automated test `WarPackagingTest` in `src/test/java/com/speckit/hello/ops/WarPackagingTest.java` covering AC-001-1-1 and AC-001-2-1: `HelloApplication` is a `SpringBootServletInitializer` subclass, `build.gradle` applies the `war` plugin with Tomcat jars as `providedRuntime`, and `GET /hello` plus `/v3/api-docs` still answer in a `@SpringBootTest` context. (Currently missing; write it and confirm it passes against the existing change.)
- [X] T030 [US1] Switch packaging to WAR: apply `war` plugin and `providedRuntime` Tomcat jars in `build.gradle`, make `src/main/java/com/speckit/hello/HelloApplication.java` extend `SpringBootServletInitializer`, and use the Tomcat 11 image in `deploy/Dockerfile` (`.specify/sdlc-deploy` says `packaging=war`). Verified manually: runs as `ROOT.war`; `/hello`, `/actuator/health`, `/v3/api-docs` answer.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: no dependencies. T001 and T002 first; T003, T004, T005 follow in order.
- **Foundational (Phase 2)**: needs Setup; blocks all stories.
- **US1 (Phase 3)**: needs Phase 2 (error handler). MVP.
- **US2 (Phase 4)**: needs US1 (the endpoint it documents).
- **US3 (Phase 5)**: needs Setup only (wrapper and build); can run in parallel with US1 and US2, but the CI run is only meaningful once tests exist.
- **Polish (Phase 6)**: after the desired stories.

### Within Each Story

- Test task first, see it fail, then the build task.
- T010/T011 → T012 → T013 → T014 → T015.
- T016/T017 → T018.
- T019/T020 → T021 → T022 → T023.

### Test-to-AC map

| AC | Test tasks |
|---|---|
| AC-001-1-1 | T010, T011, T029 |
| AC-001-1-2 | T014 |
| AC-001-2-1 | T016, T029 |
| AC-001-2-2 | T017 |
| AC-001-3-1 | T019, T022 |
| AC-001-3-2 | T020 |

---

## Parallel Examples

```bash
# US1 tests together:
Task: T010 GreetingServiceTest
Task: T011 HelloControllerTest.getHello_returnsHelloSpeckitJson

# Foundational tests together:
Task: T006 ErrorHandlingTest (404/500)
Task: T008 HealthTest

# US3 can run beside US1/US2 once Setup is done:
Task: T019 CiWorkflowTest (triggers, pinning)
Task: T022 dependabot.yml
```

---

## Implementation Strategy

### MVP First (US1 only)

1. Phase 1 Setup, then Phase 2 Foundational.
2. Phase 3 US1.
3. **Stop and validate**: `curl /hello` and the 405 case.

### Incremental Delivery

1. Setup + Foundational → build is green.
2. US1 → greeting works (MVP).
3. US2 → Swagger UI.
4. US3 → CI pipeline, hardened per security.md.
5. Polish → quickstart validation, secret scan, AC gate.

## Notes

- Security controls map: C-01 → T019/T021/T022; C-02 → T019/T020/T021; C-03 → T004/T019/T021; C-04 → T008/T009; C-05 → T006/T007; C-06 → T023; C-07 → T001/T026; C-10 → T002/T022; C-11 → T027; C-09 (optional) → T024.
- Commit after each task or logical group.
- No data-model constraints beyond `Greeting.message` (constant `"Hello Speckit"`), cited in T010 and T012.
