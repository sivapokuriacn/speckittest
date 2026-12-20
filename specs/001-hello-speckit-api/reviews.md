# Reviews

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
