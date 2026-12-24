# Reviews

## UX review

Verdict: APPROVE (no screens)

## Code review

Verdict: REQUEST CHANGES

Scope: `git diff` is empty because the repository has no commits and every file is untracked. I reviewed the files that `build.md` lists, plus `git status`. `analyze-ac.mjs` reports 6 of 6 acceptance criteria with a test. I could not run the tests: `gradle` is not installed, there is no `gradlew`, and `build.md` says nothing was compiled.

### Blocking

1. **The CI workflow is missing (US3, FR-006, AC-001-3-1, AC-001-3-2).**
   - `.github/workflows/ci.yml` does not exist. Only `.github/dependabot.yml` does.
   - The user explicitly asked for GitHub Actions, so this is a core deliverable.
   - `CiWorkflowTest` reads that file, so two of its three tests fail with `NoSuchFileException`.
   - The AC-ID test names exist, but the criteria are not met.
2. **The Gradle wrapper is missing (FR-005, SC-003, T004, security C-03).**
   - `gradlew` and `gradle/wrapper/*` are absent.
   - FR-005 requires one repeatable command from a clean checkout, and the plan's CI step `./gradlew build` cannot work without the wrapper.
   - `distributionSha256Sum` is also unpinned, so the wrapper-integrity control is unmet.
3. **Nothing has been built or run, so I cannot confirm the code compiles or any test passes.** `build.md` is marked UNVERIFIED. The review depends on the tests passing, and I could not establish that.
4. **Screenshots are missing (US2, T019/T020).** The feature changes a web UI (Swagger UI), and `specs/001-hello-speckit-api/screenshots/` does not exist. `ux.md` requires screenshots, and none are present.

### Non-blocking

- **Unverified versions.**
  - `build.gradle` uses Spring Boot 3.5.0 and springdoc 2.8.9, both labeled unverified, and not the latest GA (T002). Spring Boot 3.5.0 is also incompatible with the 2.8.9 springdoc line that some tooling expects, so confirm the pairing.
  - Re-check these against Maven Central before release.
- **`CiWorkflowTest` is weaker than the plan.**
  - Its own Javadoc admits it omits the SHA-pinning and `distributionSha256Sum` assertions (C-01, C-03).
  - It also lacks the `continue-on-error` check scoped to steps. A text search is used instead, which could be tripped by a comment.
  - It points to a TODO in `ci.yml`, which does not exist.
- **Dead mapping setting.** `spring.mvc.throw-exception-if-no-handler-found` is redundant on Spring Boot 3.2+, which defaults to the `NoResourceFoundException` path. It is harmless.
- **`GlobalExceptionHandler`.**
  - Extending `ResponseEntityExceptionHandler` with a catch-all `Exception` handler is a sound pattern.
  - 404 and 405 correctly yield problem details with the `Allow` header, and the 500 detail is generic.
  - Unit-level coverage is acceptable.
- **`HelloController`.** It is correct and minimal. It has no input, no secrets and only the `health` Actuator endpoint exposed, which matches the spec and security notes.
- **Unrelated files.** `package.json` and `package-lock.json` (Playwright, TypeScript, Vite) are untracked and outside this feature, as T001 notes. Decide separately whether to commit them.
- **T026, T027, T029 and T030 are not done.** T026 (`SecurityHeadersTest`) is optional. T027 and T029 are cross-cutting tasks, and T030 is the AC check script. Run T030 again after the fixes.

### To approve

1. Create `.github/workflows/ci.yml` as T023 describes, with actions pinned to commit SHAs.
2. Generate the Gradle wrapper with a pinned `distributionSha256Sum`.
3. Run `./gradlew clean build` and show that all tests pass.
4. Add the screenshots, or document why they cannot be captured, as T020 permits.
5. Restore the SHA-pinning and checksum assertions in `CiWorkflowTest`.

## Code review

Verdict: REQUEST CHANGES

Scope: `git diff` is empty (no commits, every file untracked), so I read the files `build.md` lists, plus `git status`. `analyze-ac.mjs` reports 6 of 6 acceptance criteria with a test. I could not run the tests: `java` is only the macOS stub, so nothing compiles. This review supersedes the earlier one above where they differ.

### Blocking

1. **CI workflow is not in place (US3, FR-006, AC-001-3-1, AC-001-3-2).**
   - `.github/workflows/ci.yml` does not exist. The draft is at `specs/001-hello-speckit-api/ci/ci.yml`, waiting for a person to review and copy it (T021 per `build.md`).
   - `CiWorkflowTest` reads `.github/workflows/ci.yml`, so its workflow tests fail with `NoSuchFileException`. The AC-ID names exist, but the criteria are not met.
   - The user asked for GitHub Actions explicitly.
2. **Gradle wrapper is missing (FR-005, SC-003, T004, C-03).** There is no `gradlew` or `gradle/wrapper/`. The workflow's `./gradlew build` cannot run, and `distributionSha256Sum` is not pinned. `gradle` is installed at `~/.local/bin/gradle`, but there is no JDK to run it.
3. **Unverified build.** Nothing has been compiled or tested, so I can't confirm the code compiles or that any test passes. Install JDK 21 and show `./gradlew clean build` green.
4. **Actions not pinned to commit SHAs (C-01, T019/T021).** The draft uses `@v4` tags, and `CiWorkflowTest` does not assert pinning or `distributionSha256Sum`, though tasks.md T019 requires both. Restore those assertions.

### Non-blocking

- `AC_001_3_2` test text-searches the file for `continue-on-error`, so a comment containing that string would fail it. Parse the YAML instead, as T020 describes.
- Spring Boot 3.5.0 and springdoc 2.8.9 are marked unverified and may not be the latest GA (T002). Check them against Maven Central.
- `spring.mvc.throw-exception-if-no-handler-found` is redundant on Spring Boot 3.2+ and is harmless.
- Screenshots: not required. `ux.md` says "No screens" and tasks.md has no screenshot tasks. The earlier review's screenshot finding is withdrawn.
- There is no `package.json` in the repo, so the earlier note about it does not apply.
- Source review found no correctness or security defects:
  - `HelloController` is read-only, takes no input and returns `{"message":"Hello Speckit"}`.
  - `GlobalExceptionHandler` extends `ResponseEntityExceptionHandler`, so 404 and 405 come back as problem details with `Allow`, and 500 uses a fixed generic `detail`.
  - Actuator exposes only `health`, and stack traces and messages are disabled.
- T023 (vulnerability check), T024 (optional), T025 to T027 are not done.

### To approve

1. Review `ci/ci.yml`, pin the actions to SHAs and copy it to `.github/workflows/ci.yml`.
2. Generate the wrapper with a pinned checksum.
3. Run `./gradlew clean build` with all tests green.
4. Restore the pinning and checksum assertions in `CiWorkflowTest`, then re-run `analyze-ac.mjs`.

## Code review

Verdict: APPROVE

Scope: `git diff` is empty (no commits, every file untracked), so I read `git status`, the files `build.md` lists, and the current sources, tests and CI files. `analyze-ac.mjs` reports 6 of 6 acceptance criteria with a test. I ran `./gradlew clean test`: BUILD SUCCESSFUL, 13 tests, 0 failures (JDK 21, Spring Boot 4.2.1). This review supersedes the earlier ones above.

### Earlier blocking findings, now closed

1. **CI workflow:** `.github/workflows/ci.yml` exists (identical to `ci/ci.yml`). It triggers on `push` and `pull_request`, has `permissions: contents: read`, no `continue-on-error`, runs wrapper validation, then `./gradlew build`. (AC-001-3-1, AC-001-3-2, FR-006)
2. **Wrapper:** `gradlew`, `gradlew.bat` and `gradle/wrapper/` exist, with `distributionSha256Sum` pinned. (FR-005, C-03)
3. **Verified build:** compiles and all tests pass from a clean build. The running app was also smoke-tested: `GET /hello` 200 `{"message":"Hello Speckit"}`, Swagger UI and `/v3/api-docs` 200, `/actuator/health` UP.
4. **Action pinning (C-01):** every `uses:` is a 40-hex commit SHA with a version comment. `CiWorkflowTest` now asserts pinning and the wrapper checksum, and parses the YAML for `continue-on-error`.

### Non-blocking

- **T023 not done (C-06):** there is no dependency vulnerability check in the workflow. Dependabot (`github-actions` and `gradle`, weekly) covers update PRs only. Add `gradle/actions/dependency-submission` or equivalent and document the blocking option in quickstart.md.
- **CI has never run on GitHub.** SHAs were resolved with `git ls-remote` and not exercised; the first push confirms them. Branch protection requiring the `CI` check is a repository setting (T025).
- **AC-001-2-2** is tested at API level (documented example contains `Hello Speckit` and the live response matches). Nothing drives the browser "Try it out" button; acceptable with `ux.md` saying "No screens".
- **Two assertions were relaxed for Spring Boot 4** and are not spec requirements: the 404 test no longer requires `instance`, and the health test checks `status` is `UP` instead of an exact body (Boot 4 adds `groups`). T008 in tasks.md still says "exactly `{"status":"UP"}`" and T006 lists `instance`; update the task text.
- Java is 21, plan.md mentions 25; `java-version` in `ci.yml` and the Gradle toolchain must change together.
- `spring.mvc.throw-exception-if-no-handler-found` is likely redundant on current Spring; harmless.
- T024 (optional), T025 to T027 and the tasks.md checkboxes are not done. The repo has no commits yet.
- Source review found no correctness or security defects: `HelloController` is read-only and takes no input, 404 and 405 are problem details via `ResponseEntityExceptionHandler`, 500 uses a fixed generic detail while logging server-side, Actuator exposes only `health`, `.gitignore` covers build output and `.env`. The only "secret" string match is the fake marker in `ErrorHandlingTest` proving exception text is not leaked.

## Code review

Verdict: APPROVE

Scope: `git diff` (unstaged) touches 15 files, all Spec Kit/SDLC tooling or spec documents: the new `speckit.sdlc.context` command and overlay step, `.specify/rules/java.md` wiring in plan and implement, `.gitignore` additions, registry hashes, and refreshed `plan.md` and `security.md`. No application source, test, Gradle or `.github/` file changed. The application code is already committed (a90a9f9 and earlier) and was reviewed above.

- **Acceptance criteria:** `analyze-ac.mjs` reports 6 of 6 acceptance criteria with a test. Nothing in this diff removes or renames a test.
- **Tests not re-run:** this machine has no Java runtime ("Unable to locate a Java Runtime"), so I could not run `./gradlew test`. The 13-test pass recorded in the earlier review applies to unchanged code. CI is the check to rely on.
- **Constitution and `.specify/rules/java.md`:** no violation. The `plan.md` change now states Java 21, Boot 4.2.1, springdoc 3.3.0 and Gradle 9.9.4, all pinned (Principle I, java.md pinning). It records the JPA omission in Complexity Tracking, as Governance requires. The new `security.md` is consistent with the current tree.
- **Security:** no secrets in the diff. `.gitignore` adds `.claude/settings.local.json` and `.specify/local-guides.txt`, which is the right direction. `context.md` has no external fetches and only placeholder guide sources.

### Non-blocking findings

1. **`.gitignore` versus tracked files:** `.specify/presets/sdlc/.composed/` and `.specify/extensions/sdlc/.specify-dev/` are now ignored, but files under both are tracked and show as modified. Ignoring does not untrack them, so the entries do nothing until you run `git rm --cached`. Either untrack them or drop the entries.
2. **Machine-local churn in the registries:** `.specify/extensions/.registry` changes `installed_at` and `manifest_hash`. This is noise that will conflict between developers. Avoid committing it unless the hash change is intended.
3. **Untracked files to decide on:** `sdlc-setup.sh`, `.specify/sdlc-mcp`, `.specify/rules/`, `.specify/guides.md`, `.gitattributes`, `context.md` and the `speckit-sdlc-context` skill. The setup script's usage text still says `./install.sh`. `java.md` is a "STARTER PLACEHOLDER", so the rule check is only as strong as that placeholder.
4. **`tasks.md` checkboxes:** all tasks are still `[ ]` although the code exists. T023 (dependency vulnerability check) is still open. T006 and T008 still say `instance` and an exact `{"status":"UP"}` body, which the tests relaxed for Spring Boot 4. These are carried over from the earlier review and should be fixed.
5. **Java version:** `ci.yml` `java-version` and the Gradle toolchain must stay in step (both 21 now).

## UX review

Verdict: APPROVE (no screens)

`ux.md` says `No screens`: the feature is a REST API, and the Swagger UI comes from springdoc with no custom UI built. There are no screenshots to review.

## Code review

Verdict: APPROVE

Scope: `git diff` (unstaged) touches 19 files: Spec Kit/SDLC tooling (new `speckit.sdlc.context` command, `.specify/rules/` wiring in plan and implement, registry hashes, `.gitignore`) and the spec documents (`tasks.md` checkboxes, `plan.md`, `build.md`, `security.md`, `test-report.md`). No application source, test, Gradle or `.github/` file changed; the application code is already committed. I also read the committed sources, `build.gradle`, `application.yml` and `ci.yml` against the spec.

- **Acceptance criteria:** `analyze-ac.mjs` reports 6 of 6 acceptance criteria with a test, and every test name starts with its AC ID. AC-001-1-1 and AC-001-1-2 are covered by the controller, service and error tests. AC-001-2-1 and AC-001-2-2 are covered by `OpenApiDocsTest`. AC-001-3-1 and AC-001-3-2 are covered by `CiWorkflowTest`.
- **Tests run:** `./gradlew test` passes on this machine with no failures.
- **Constitution:** no violation.
  - Pins: Java 21 toolchain, Spring Boot 4.2.1, springdoc 3.3.0, no dynamic versions.
  - Wrapper: committed and used by CI.
  - Workflow: push and pull request triggers, `contents: read`, actions pinned to SHAs, Gradle caching through `setup-gradle`.
  - Code: constructor injection, a thin controller, problem-detail errors and SLF4J logging.
  - Actuator: exposes only `health`.
  - JPA: omitted because there is no persistence. `plan.md` records this in Complexity Tracking as Governance requires.
- **`.specify/rules/java.md`:** no violation. Versions are pinned, tests are named by AC ID, there are no secrets in source, and no stack traces are returned (`include-stacktrace` and `include-message` are `never`, and the 500 detail is generic). `java.md` is a starter placeholder, so this check is only as strong as that file.
- **Security:** no correctness or security defects found. The endpoint is read-only with no input. No secrets appear in the diff, and `.gitignore` now excludes `.claude/settings.local.json` and `.specify/local-guides.txt`.

### Non-blocking findings

1. **`.gitignore` entries for tracked files do nothing.** `.specify/presets/sdlc/.composed/` and `.specify/extensions/sdlc/.specify-dev/` are ignored, but files under both are tracked and show as modified. Run `git rm --cached` on them, or drop the entries.
2. **Registry churn.** `.specify/extensions/.registry` changes `installed_at` and `manifest_hash`. This is machine-local noise that will conflict between developers.
3. **`sdlc-setup.sh` usage text still says `./install.sh`.** Fix the name in the header.
4. **Untracked files to decide on:** `sdlc-setup.sh`, `.specify/sdlc-mcp`, `.specify/rules/`, `.specify/guides.md`, `.gitattributes`, `context.md` and the `speckit-sdlc-context` skill.
5. **Open tasks:** T023 (dependency vulnerability check; Dependabot covers update PRs only), T024 (optional) and T025 (branch protection and SHA update notes in `quickstart.md`).
6. **Stale task text.** T006 still lists `instance` and T008 still says an exact `{"status":"UP"}` body. Boot 4 behavior made the tests looser, so update the task text.
7. **CI has not run on GitHub yet.** The first push will confirm the pinned SHAs. Keep `java-version` in `ci.yml` and the Gradle toolchain in step (both 21).

## UX review

Verdict: APPROVE (no screens)

`ux.md` says `No screens`. This feature is a REST API with no UI, so there are no screenshots to review.

## Code review

Verdict: APPROVE

Scope: `git diff` (unstaged) touches 23 files: Spec Kit/SDLC tooling (new `speckit.sdlc.context` step, `.specify/rules/` wiring in plan and implement, deploy and review commands, workflow overlay, registries, `.gitignore`) and the spec documents (`build.md`, `deploy.md`, `plan.md`, `quickstart.md`, `security.md`, `tasks.md`, `test-report.md`). No file under `src/`, `.github/` or `build.gradle` changed; the application code is already committed. I also read the untracked `sdlc-setup.sh`, `sdlc.sh` and `.gitattributes`.

- **Acceptance criteria:** `analyze-ac.mjs` reports 6 of 6 acceptance criteria with a test. No test was removed or renamed. No web UI was built, so no screenshots are needed.
- **Tests:** `./gradlew test` succeeds (Gradle reports the `test` task up to date, so the last passing run still applies to unchanged sources).
- **Constitution and `.specify/rules/java.md`:** no violation. Versions are pinned, the wrapper is committed, and tests are named by AC ID. Nothing in the diff adds secrets or returns stack traces. `java.md` is a starter placeholder, so this check is only as strong as that file.
- **Security:**
  - The overlay change to the deploy step is an improvement: the unattended run is told not to commit, push, merge or deploy, and the gate message now says so.
  - `sdlc-setup.sh` runs `curl -fsSL https://claude.ai/install.sh | bash` and downloads a JDK and Gradle without checksum verification. It only runs when a person invokes it with `--install-prereqs`, and it prints each command first, so it is not blocking.
  - `.gitignore` now excludes `.claude/settings.local.json` and `.specify/local-guides.txt`.

### Non-blocking findings

1. **`.gitignore` entries for tracked files do nothing.** `.specify/presets/sdlc/.composed/` and `.specify/extensions/sdlc/.specify-dev/` are ignored, but files under both are tracked and show as modified. Run `git rm --cached` on them, or drop the entries.
2. **Registry churn.** `.specify/extensions/.registry` and `.specify/presets/.registry` change `installed_at` and `manifest_hash`. This is machine-local noise that will conflict between developers.
3. **Untracked files to decide on:** `sdlc-setup.sh`, `sdlc.sh`, `.specify/sdlc-mcp`, `.specify/rules/`, `.specify/guides.md`, `.gitattributes`, `context.md` and the `speckit-sdlc-context` skill. Commit them together with the tooling change, not with the feature.
4. **Unpinned installer downloads in `sdlc-setup.sh`.** Consider pinning the JDK and Gradle versions and verifying checksums.
5. **Open items:** `build.md` says the workflow has never run on GitHub; the first push confirms the pinned action SHAs. T024 is optional and was skipped. Keep `java-version` in `ci.yml` and the Gradle toolchain in step (both 21).

## Code review

Verdict: REQUEST CHANGES

Reviewed: `git status` and `git diff` (23 modified tooling and spec files; no file under `src/`, `.github/` or `build.gradle` changed, so the diff does not cover the feature). Because the feature is already committed, I also read every file `build.md` lists as built: `build.gradle`, `settings.gradle`, `gradle/wrapper/gradle-wrapper.properties`, `.github/workflows/ci.yml`, `src/main/resources/application.yml`, all of `src/main/java/com/speckit/hello/**` (`HelloApplication`, `HelloController`, `GreetingService`, `Greeting`, `GlobalExceptionHandler`, `OpenApiConfig`) and all of `src/test/java/com/speckit/hello/**`. I also read `spec.md`, `tasks.md`, `analysis.md`, `plan.md`, `research.md`, the constitution and `.specify/rules/java.md`.

- **Acceptance criteria:** `analyze-ac.mjs` reports 6 of 6 ACs with a test, and each test name starts with its AC ID. No web UI, so no screenshots are needed.
- **Tests:** `./gradlew test --offline` succeeds. The task was up to date, so this is the last passing run on unchanged sources.
- **Correctness and security:** no defects found. The endpoint is read-only and takes no input. The 404, 405 and 500 responses are problem details with a generic 500 detail. Actuator exposes `health` only. The workflow has `contents: read`, SHA-pinned actions, wrapper validation and no `continue-on-error`. The wrapper checksum is pinned.

### Blocking

1. **Constitution I (latest Java LTS) is not met, and this is the CRITICAL finding D1 in `analysis.md`.** `build.gradle` sets the toolchain to Java 21, and `ci.yml` uses `java-version: '21'`. Java 25 is the newest LTS. `research.md` says "Java 25 expected, confirmed at implementation time", but `plan.md` and `build.md` record Java 21 with no reason, and the plan marks Principle I as PASS. No document says the Boot 4.2.1 release lacks Java 25 support. Either move the toolchain and the CI `setup-java` to 25 (and re-run the build), or record in the plan's Complexity Tracking the verified reason why 21 is used. Both files must stay in step.

### Non-blocking

2. **Other open `analysis.md` items.** Constitution I and the plan both mention JPA, which was deliberately left out (D2). `spring-boot-starter-validation` is unused, so it conflicts with Principle II (D4). The AC-001-2-2 Try-it-out step is checked only through the OpenAPI example and a direct GET (C1). The `[P]` markers on tasks that share `CiWorkflowTest.java` are wrong (I2). T015 is redundant because T007 already handles 405 (U1).
3. **Principle VI (a failing workflow must block merge)** depends on a branch-protection setting that nothing verifies (D3). The workflow has not run on GitHub yet, so the pinned SHAs are unconfirmed.
4. **`.specify/rules/java.md` is a starter placeholder.** Its rules were checked (pinned versions, AC names on tests, no secrets, no stack traces) and are met, except for the "currently supported LTS" wording, which links to item 1.
5. **Tooling noise in the diff:** the registry files churn, `.gitignore` entries cover tracked files, and `sdlc-setup.sh` downloads without checksums. Commit the untracked tooling files together, apart from the feature.

## Code review

Verdict: REQUEST CHANGES

Reviewed: `git status` and `git diff` (25 files changed: tooling and spec documents only; nothing under `src/`, `.github/` or `build.gradle` is in the diff, so the diff does not cover the feature). I also read every file `build.md` lists as built: `build.gradle`, `.github/workflows/ci.yml`, `.github/dependabot.yml`, `src/main/resources/application.yml`, `HelloController`, `GlobalExceptionHandler` and the other classes under `src/main/java/com/speckit/hello/`, and the tests under `src/test/java/com/speckit/hello/`. I also read `spec.md`, `tasks.md`, `analysis.md`, `plan.md`, `research.md`, the constitution and `.specify/rules/java.md`.

- **Acceptance criteria:** `analyze-ac.mjs` reports 6 of 6 ACs with a test. No web UI, so no screenshots are needed.
- **Tests:** `./gradlew test --offline` succeeds. The task was up to date, so this is the last passing run on unchanged sources.
- **Correctness and security:** no defects found. `GET /hello` is read-only and takes no input. 404, 405 and 500 return problem details, and the 500 detail is generic with no stack trace. Actuator exposes health only. The workflow uses least-privilege permissions and SHA-pinned actions.

### Blocking

1. **Constitution I (latest Java LTS) is still unresolved. This is the CRITICAL finding D1 in `analysis.md`.** `build.gradle` sets the toolchain to Java 21 and `ci.yml` uses `java-version: '21'`. `research.md` expected Java 25, and no document gives a verified reason for staying on 21. `plan.md` still marks Principle I as PASS. Move the toolchain and the CI `setup-java` to 25 together and re-run the build. Or record the verified reason for 21 in the plan's Complexity Tracking.

### Non-blocking

2. Unused `spring-boot-starter-validation` conflicts with Principle II (D4). The AC-001-2-2 Try-it-out step is verified only through the OpenAPI example and a direct GET (C1). The `[P]` markers on tasks sharing `CiWorkflowTest.java` are wrong (I2). Constitution I mentions JPA, which the plan left out on purpose (D2).
3. Merge blocking (Principle VI) depends on a branch-protection setting nothing verifies (D3). The workflow has never run on GitHub.
4. `.specify/rules/java.md` is a starter placeholder. Its "currently supported LTS" rule links to item 1; the other rules are met.
5. Tooling noise: registry churn, `.gitignore` entries for tracked files, and `sdlc-setup.sh` downloads without checksums. Commit tooling apart from the feature.

## Code review

Verdict: REQUEST CHANGES

Reviewed: `git status` and `git diff` (tooling and spec documents only; nothing under `src/`, `.github/` or `build.gradle` is in the diff, so the diff does not cover the feature, which is already committed). I also read every file `build.md` lists as built: `build.gradle`, `.github/workflows/ci.yml`, `HelloController`, `GreetingService`, `GlobalExceptionHandler`, `OpenApiConfig`, `application.yml`, `CiWorkflowTest`, `OpenApiDocsTest`, plus `analysis.md`, `plan.md`, `research.md`, the constitution and `.specify/rules/java.md`.

- **Acceptance criteria:** `analyze-ac.mjs` reports 6 of 6 ACs with a test. No web UI, so no screenshots are needed.
- **Tests:** `./gradlew test --offline` succeeds.
- **Correctness and security:** no defects found. `GET /hello` is read-only with no input. 404/405/500 return problem details with no stack trace. Actuator exposes health only. The workflow has `contents: read` and SHA-pinned actions.

### Blocking

1. **Constitution I (latest Java LTS) is unmet. This is the CRITICAL finding D1 in `analysis.md`, and the code still has it.** `build.gradle` pins Java 21 and `ci.yml` uses `java-version: '21'`. `research.md` expected Java 25, and no document records a verified reason for staying on 21. `plan.md` marks Principle I as PASS. Move the toolchain and CI `setup-java` to 25 together and re-run the build, or record the verified reason in the plan's Complexity Tracking.

### Non-blocking

2. Unused `spring-boot-starter-validation` conflicts with Principle II (D4). AC-001-2-2 Try-it-out is checked only via the OpenAPI example and a direct GET (C1). Merge blocking (Principle VI) needs a branch-protection setting nothing verifies (D3). The workflow has not run on GitHub yet.
3. `.specify/rules/java.md` is a starter placeholder; its "supported LTS" rule links to item 1, and the other rules are met.

## Code review

Verdict: APPROVE

Reviewed: `git status` and `git diff` (tooling and spec documents, plus the new `build.gradle` header comment; the feature code under `src/` and `.github/` is already committed, so the diff does not cover the feature). I also read every file `build.md` lists as built (`build.gradle`, `.github/workflows/ci.yml`, `HelloController`, `GreetingService`, `GlobalExceptionHandler`, `OpenApiConfig`, `application.yml`, the tests under `src/test/java/com/speckit/hello/`), plus `spec.md`, `tasks.md`, `analysis.md`, `plan.md`, the constitution and `.specify/rules/java.md`.

- **Acceptance criteria:** `analyze-ac.mjs` reports 6 of 6 ACs with a test. No web UI, so no screenshots are needed.
- **Tests:** `./gradlew test --offline` succeeds.
- **Correctness and security:** no defects found. Read-only endpoint with no input, problem-detail errors without stack traces, Actuator exposes health only, workflow has `contents: read` and SHA-pinned actions.

### Resolved since the last review

1. **D1 (Java 21 vs latest LTS):** the project owner decided on 2026-12-21 to stay on Java 21. The deviation from Principle I is now recorded in `plan.md` Complexity Tracking and in the `build.gradle` header, and `build.gradle` and `ci.yml` agree on 21. `.specify/rules/java.md` ("a currently supported LTS") is met. I accept this as a documented exception. The recorded reason is an owner decision, not a verified technical limit: Java 25 support in Spring Boot 4.2.1 was not checked.

### Non-blocking

2. Principle I still says MUST for the latest LTS. Either amend the constitution or revisit the move to Java 25 later, or the exception will keep being flagged.
3. Unused `spring-boot-starter-validation` conflicts with Principle II (D4). AC-001-2-2 Try-it-out is checked only via the OpenAPI example and a direct GET (C1). Merge blocking (Principle VI) needs a branch-protection setting nothing verifies (D3). The workflow has not run on GitHub yet.
4. Tooling noise: registry churn, `.gitignore` entries for tracked files, and `sdlc-setup.sh` downloads without checksums. Commit tooling apart from the feature.

## UX review
Verdict: APPROVE (no screens)

`ux.md` says "No screens": the feature is a REST endpoint with Swagger UI generated by springdoc, and no custom UI was built. There is nothing to review.

## Code review

Verdict: APPROVE

Reviewed: `git status` and `git diff` (tooling and spec documents; nothing under `src/`, `.github/` or the Gradle build changed since the last review, so the diff does not cover the feature, which is already committed). I also read every file `build.md` lists as built: `build.gradle`, `.github/workflows/ci.yml`, `.github/dependabot.yml`, `application.yml`, `HelloApplication`, `HelloController`, `GreetingService`, `Greeting`, `GlobalExceptionHandler`, `OpenApiConfig`, and the test names under `src/test/java/com/speckit/hello/`. I also read `analysis.md`, the constitution and `.specify/rules/java.md`.

- **Acceptance criteria:** `analyze-ac.mjs` reports 6 of 6 ACs with a test. No web UI, so no screenshots are needed.
- **Tests:** `./gradlew test` ran with no failures.
- **Correctness and security:** no defects found. The endpoint is read-only with no input. 404, 405 and 500 return problem details, and the 500 detail is generic. Actuator exposes `health` only. The workflow has `contents: read`, SHA-pinned actions and wrapper validation.
- **Constitution and `java.md`:** no clear violation. Java 21 matches `java.md` and is a documented deviation from Principle I (owner decision, plan Complexity Tracking, `build.gradle` header). `build.gradle` and `ci.yml` agree on 21.
- **`analysis.md`:** the HIGH item D1 is a documented deviation. No item is open that the code still breaks without a record.

### Non-blocking

1. The Java 21 reason is an owner decision. Java 25 support in Boot 4.2.1 is unchecked, and Principle I still says MUST for the latest LTS. Amend the constitution or revisit.
2. `spring-boot-starter-validation` is unused (Principle II, D5).
3. AC-001-2-2 Try-it-out is verified only through the OpenAPI example and a direct GET (C1). Merge blocking (Principle VI) needs a branch-protection setting. The workflow has not run on GitHub yet.
4. Tooling noise: registry churn, `.gitignore` entries for tracked files, and untracked tooling files that should be committed apart from the feature.

## Code review

Verdict: APPROVE
Reviewed: git status/diff (diff shows only SDLC tooling, `deploy/` and spec artifacts, not the feature; the feature code is already committed), so the review covers the committed files from build.md: build.gradle, application.yml, HelloApplication, HelloController, GreetingService, Greeting, OpenApiConfig, GlobalExceptionHandler, .github/workflows/ci.yml, .github/dependabot.yml, all 6 test classes, spec.md, tasks.md, analysis.md, constitution, .specify/rules/java.md. `analyze-ac.mjs`: 6 of 6 ACs have a test. `./gradlew test` passed.

Findings (none blocking):
- Low, spec/constitution: Java 21 is pinned instead of the latest LTS (analysis C1). This is an owner-approved deviation recorded in the plan, and it matches `.specify/rules/java.md` (use the installed LTS, 21). Not a violation.
- Low, simplicity (Principle II): `spring-boot-starter-validation` is unused because the API has no input (analysis C3). Remove it or justify it in the plan.
- Low, security: Swagger UI and `/v3/api-docs` are public. This is acceptable for a hello service but should be disabled or protected in production. Actuator exposes `health` only, errors are RFC 9457 problem details with no stack traces, and no secrets were found.
- Low, CI: the workflow has no `timeout-minutes`, although SC-004 asks for a result within 10 minutes. Actions are SHA-pinned, permissions are `contents: read`, the wrapper is validated, and `./gradlew build` runs.
- Low, scope: the untracked `deploy/` and `deploy-*.mjs` files are outside the spec (analysis I4). Keep them out of the feature commit.
- Info: the CI workflow has not yet run on GitHub, so only the local build is verified.

## UX review

Verdict: APPROVE (no screens)

ux.md says `No screens`: the feature is a JSON REST endpoint plus the generated Swagger UI, with no custom UI to review. Decision made unattended; no screenshots were required.

## Code review

Verdict: APPROVE
Reviewed: git status/diff (the diff shows only SDLC tooling, `deploy/` and spec artifacts, not the feature, which is already committed), so this covers the committed files listed in build.md: build.gradle, application.yml, HelloApplication, HelloController, GreetingService, Greeting, OpenApiConfig, GlobalExceptionHandler, .github/workflows/ci.yml, .github/dependabot.yml, all 6 test classes, plus spec.md, tasks.md, analysis.md, constitution.md and .specify/rules/java.md. `analyze-ac.mjs`: 6 acceptance criteria, 6 with a test. I did not re-run the tests in this pass.

Findings (none blocking):
- Medium, constitution Principle I (analysis D1, CRITICAL): Java 21 is pinned, while the constitution says "latest Java LTS supported by Boot". The deviation is owner-approved and recorded in plan.md Complexity Tracking. `.specify/rules/java.md` tells the build to use the installed LTS (21) and record the reason in the plan. I treat it as handled. The constitution text still reads MUST, so amend it or move to Java 25 once verified.
- Low, Principle II: `spring-boot-starter-validation` is unused because the API takes no input (analysis D3). Remove it or justify it in the plan.
- Low, Principle VI (analysis D2): "a failing workflow MUST block merge" is a repository setting that nothing in the code checks. Confirm `CI` is a required status check on the default branch.
- Low, CI: no `timeout-minutes`, although SC-004 asks for a result within 10 minutes. Otherwise the workflow is sound: actions are SHA-pinned, permissions are `contents: read`, the wrapper is validated and `./gradlew build` runs.
- Low, security: Swagger UI and `/v3/api-docs` are public. That is fine for a demo, but protect or disable them in production. Actuator exposes `health` only, errors are problem details with no stack traces, and the 500 handler hides the exception message.
- Low, scope: the untracked `deploy/` and `deploy-*.mjs` files are outside this feature. Keep them out of the feature commit.
- Info: the workflow has not yet run on GitHub.

## UX review

Verdict: APPROVE (no screens)

ux.md says `No screens`: the feature is a JSON REST endpoint plus generated Swagger UI, with no custom UI. No screenshots to check; decided unattended.

## Code review

Verdict: APPROVE
Reviewed: git status/diff (the diff shows only SDLC tooling, agent/monitor/memory files and spec artifacts, not the feature, which is already committed), so this covers the files in build.md: build.gradle, application.yml, HelloApplication, HelloController, GreetingService, Greeting, OpenApiConfig, GlobalExceptionHandler, .github/workflows/ci.yml, all 6 test classes, plus spec.md, tasks.md, analysis.md, constitution.md, .specify/rules/java.md and memory-context.md (empty, nothing to repeat or break). `analyze-ac.mjs`: 6 acceptance criteria, 6 with a test. `./gradlew test` passed in this pass. No web UI changed (Swagger UI is generated), so no screenshots are needed.

Findings (none blocking):
- Medium, constitution Principle I (analysis D1): Java 21 is pinned, but the constitution says "latest Java LTS supported by Boot". The owner approved it, it is recorded in plan.md Complexity Tracking, and `.specify/rules/java.md` says to use the installed LTS (21). Amend the constitution or move to Java 25 once verified.
- Low, Principle II (analysis D3): `spring-boot-starter-validation` is unused because the API takes no input. Remove it or justify it.
- Low, Principle VI (analysis D2): "failing workflow MUST block merge" is a repository setting. Confirm `CI` is a required check on the default branch.
- Low, CI: no `timeout-minutes` (SC-004 asks for a result within 10 minutes). Otherwise the workflow is sound: SHA-pinned actions, `contents: read`, wrapper validation, `./gradlew build`.
- Low, security: Swagger UI and `/v3/api-docs` are public; protect or disable them in production. Actuator exposes `health` only and the 500 handler hides internals.
- Low, scope: the new agent.yml and monitor.yml workflows and `.specify/` tooling are outside this feature. Keep them out of the feature commit.
- Info: the CI workflow has not yet run on GitHub.

Decision made unattended: APPROVE, because no clear rule violation or missing AC test remains.


## UX review

Verdict: APPROVE (no screens)

ux.md says "No screens": the feature is a REST endpoint plus generated Swagger UI, with no custom UI to review. Nothing to check against the UI guide.

## Code review

Verdict: REQUEST CHANGES
Reviewed: git status/diff, and the files in build.md: build.gradle, application.yml, HelloApplication, HelloController, GreetingService, Greeting, OpenApiConfig, GlobalExceptionHandler, .github/workflows/ci.yml, all 6 test classes. Also spec.md, tasks.md, analysis.md, constitution.md, .specify/rules/java.md, memory-context.md, deploy/Dockerfile and the deploy tooling. The diff covers the feature only partly: the feature was committed earlier, but the uncommitted diff changes its packaging (`build.gradle`, `HelloApplication.java`). `analyze-ac.mjs`: 6 of 6 acceptance criteria have a test. `./gradlew clean build` passed in this pass. No web UI changed, so no screenshots are needed.

### Blocking

1. **Uncommitted WAR packaging breaks the deploy path (spec fit, Principle II).**
   - `build.gradle` adds the `war` plugin and `providedRuntime` Tomcat jars. `HelloApplication` now extends `SpringBootServletInitializer`.
   - `build/libs` now holds `hello-speckit-1.0.0.war` and `-plain.war` and no application jar. `.specify/sdlc-deploy` still says `packaging=jar`.
   - `deploy-local.mjs` looks for a `.jar` and fails with "No .jar file in build/libs".
   - `deploy/Dockerfile` copies `deploy/app.jar` and runs `java -jar`. `deploy.md` and `runbook.md` also name `build/libs/hello-speckit-1.0.0.jar`.
   - Nothing in spec.md or plan.md asks for a WAR. Principle II forbids unneeded complexity, and the plan records no justification.
   - **Fix:** revert the `war` plugin, the `providedRuntime` lines, the extra `testImplementation 'spring-boot-starter-tomcat'` line and the `SpringBootServletInitializer` change. If a WAR is really wanted, record it in plan.md, set `packaging=war`, and update the Dockerfile, deploy.md and runbook.

### Non-blocking (carried from the earlier review)

- Medium, Principle I (analysis D1): Java 21 is pinned, where the constitution says "latest LTS supported by Boot". It is an owner decision recorded in plan.md, and java.md says to use 21. Amend the constitution, or verify Java 25.
- Low, Principle II (analysis D3): `spring-boot-starter-validation` is unused because the API takes no input.
- Low, Principle VI (analysis D2): confirm `CI` is a required check on the default branch.
- Low: CI has no `timeout-minutes` (SC-004).
- Low, security: Swagger UI and `/v3/api-docs` are public. Actuator exposes `health` only.
- Low, scope: `agent.yml`, `monitor.yml` and the `.specify/` tooling are outside this feature. deploy.md already says to keep them out of the commit.
- Info: the workflow has not yet run on GitHub.

Decision made unattended: REQUEST CHANGES, because the uncommitted packaging change contradicts the configured jar packaging and breaks the local deploy and the Dockerfile.

## Code review

Verdict: APPROVE
Reviewed: git status/diff (whole), build.gradle, application.yml, HelloApplication, HelloController, GreetingService, Greeting, OpenApiConfig, GlobalExceptionHandler, all 7 test classes (incl. WarPackagingTest), deploy/Dockerfile, .specify/sdlc-deploy, spec.md, tasks.md, plan.md, analysis.md, constitution.md, .specify/rules/java.md, memory-context.md. The diff covers the feature only partly: the REST/Swagger/CI code was committed earlier, and the uncommitted diff changes its packaging (WAR) plus tooling. `analyze-ac.mjs`: 6 of 6 acceptance criteria have a test. `deploy-check.mjs` passes (war in build file, `.specify/sdlc-deploy` and Dockerfile). `./gradlew clean build` passes in this pass. No web UI changed, so no screenshots are needed.

This re-review supersedes the earlier REQUEST CHANGES. Its blocker (WAR change contradicting `packaging=jar` and the jar Dockerfile) is fixed: build, deploy config and image now agree, and plan.md Complexity Tracking records the owner's 2026-12-22 WAR decision. The packaging choice is not raised as a finding.

### Findings (none blocking)

- Medium, Principle III (analysis C1): `WarPackagingTest` (T029) was written after the WAR change and only confirmed to pass, so it was never red first. It is openly recorded in tasks.md, it is a packaging change with no new behaviour, and the endpoint ACs already have test-first tests. Record it as an explicit exception in plan.md.
- Medium, Principle I (analysis C2/D1): Java 21 is pinned instead of the latest LTS. This is a recorded owner decision and java.md says 21. Amend the constitution or verify Java 25.
- Medium, spec fit (analysis F2): spec.md Assumptions still say deployment is out of scope, and no FR backs the WAR work. T029 borrows AC-001-1-1 and AC-001-2-1. Add a packaging requirement or amend the Assumption.
- Low: `WarPackagingTest` greps `build.gradle` as text, which is brittle. The test dependency `spring-boot-starter-tomcat` is needed because Tomcat is `providedRuntime`.
- Low, Principle II: `spring-boot-starter-validation` is unused because the API takes no input.
- Low: CI has no `timeout-minutes`, and confirm `CI` is a required check on the default branch.
- Low, security: Swagger UI and `/v3/api-docs` are public. Actuator exposes `health` only. No secrets found.
- Low, scope: `agent.yml`, `monitor.yml` and the `.specify/` tooling are outside this feature. Keep them out of the feature commit.
- Info: the workflow has not yet run on GitHub.

Decision made unattended: APPROVE. Correctness, the 6 ACs with tests, the security basics and the packaging consistency all hold. The remaining items are documentation or process gaps that a person can close without code changes.

## UX review
Verdict: APPROVE (no screens)

ux.md says `No screens`: the feature is a REST endpoint with Swagger UI generated by springdoc, so there is no custom UI to review.

## Code review
Verdict: APPROVE
Reviewed: git status and full git diff (it covers the WAR change plus tooling, not the whole feature); build.gradle, .specify/sdlc-deploy, deploy/Dockerfile, HelloApplication, HelloController, GlobalExceptionHandler, application.yml and the other main sources, all 7 test files under src/test (including WarPackagingTest), spec.md, tasks.md, plan.md, analysis.md, build.md, memory-context.md, constitution, .specify/rules/java.md.

Checks: `analyze-ac.mjs` reports 6 of 6 ACs with a test. `deploy-check.mjs` passes (war in build file, .specify/sdlc-deploy and Dockerfile). `./gradlew test` passes.

### Findings (none blocking)
- Medium, Principle III (analysis C1, CRITICAL): WarPackagingTest (T029) was added after the WAR switch and was never red first. It is a packaging-only change with no new behaviour, the endpoint ACs have test-first tests, and the order is recorded in tasks.md. plan.md's constitution check still says Test-First PASS, so record the exception in Complexity Tracking.
- Medium, Principle I (analysis C2): Java 21 is used instead of the latest LTS. This is the owner's recorded decision and java.md says 21.
- Medium, spec fit (analysis F2): spec.md says deployment is out of scope, but the WAR and Tomcat work has no FR. Add a packaging requirement or amend the Assumption.
- Low: WarPackagingTest greps build.gradle as text, which is brittle.
- Low, Principle II: `spring-boot-starter-validation` is unused.
- Low, security: Swagger UI and /v3/api-docs are public, and Actuator exposes only `health`. Errors are problem details with no stack traces. No secrets found.
- Low, scope: agent/monitor workflows and the .specify tooling are outside the feature. Keep them out of the feature commit.
- Info: the GitHub workflow has not run on GitHub yet.

Decision made unattended: APPROVE. The feature code is correct and tested, all ACs are covered, and packaging is consistent. The remaining items are process or documentation gaps a person can fix without code changes.

## UX review
Verdict: APPROVE (no screens)

ux.md says "No screens": the feature is a REST endpoint with Swagger UI, so there is nothing to review.
