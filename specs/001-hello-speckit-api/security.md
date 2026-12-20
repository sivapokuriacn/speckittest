Verdict: REQUEST CHANGES

# Security Review: Hello Speckit API (001-hello-speckit-api)

Scope: `spec.md`, `plan.md`, `tasks.md`, plus a read-only look at what exists in the repo (`build.gradle`, `application.yml`, `GlobalExceptionHandler.java`, `CiWorkflowTest.java`, `.github/dependabot.yml`, `.gitignore`). No scanners or exploits were run. Bash was used only to list and read files.

The design is sound and tasks.md maps every control to a task (C-01..C-07, C-10, C-11; C-09 optional). The verdict is REQUEST CHANGES because the code already written weakens or contradicts the controls. The items in section 6 must be fixed before the CI and supply-chain controls count as met. The service itself (stateless, no input, no secrets, no persistence) is low risk.

## 1. Assets (ranked by impact)

| # | Asset | Why it matters |
|---|---|---|
| A1 | Repository and GitHub Actions pipeline (workflow, `GITHUB_TOKEN`, repo/org secrets) | The only place real privilege exists. A compromised pipeline can tamper with code and build output. |
| A2 | Build supply chain (Gradle wrapper jar, Maven Central/Plugin Portal deps, third-party actions) | Third-party code runs on developer machines and CI runners. |
| A3 | Operational information (Actuator output, OpenAPI spec, stack traces, version banners) | Leaks aid later attacks. |
| A4 | Service availability and greeting integrity | Low value (demo), but a public HTTP surface. |
| A5 | Developer workstation and CI runner | Executes build-time dependency code. |

No user data, credentials, sessions or persistence exist.

## 2. Trust boundaries and what can go wrong

| # | Boundary | Main risks |
|---|---|---|
| B1 | Network client → HTTP service (`/hello`, `/swagger-ui.html`, `/v3/api-docs`, `/actuator/*`) | Flooding, verb tampering, Actuator probing, error leakage, docs exposure |
| B2 | Browser → Swagger UI (bundled JS) | XSS or clickjacking in the UI; "Try it out" sending requests elsewhere if the spec is altered |
| B3 | Maven Central / Plugin Portal / wrapper download → build | Malicious or vulnerable dependency, tampered wrapper, unverified versions |
| B4 | Contributor (fork/PR) → GitHub Actions | Token or secret theft, workflow injection, mutable action tags |
| B5 | Service → host/runtime | Root user, verbose logs (no container in scope) |
| B6 | Screenshot tooling (Playwright, `capture.mjs`, T019/T020) → repo | npm supply chain, committing `node_modules`, images leaking data |

## 3. Threats, ranked by impact

| ID | Threat | Boundary | Severity | Notes |
|---|---|---|---|---|
| T1 | Mutable or compromised action tag runs attacker code in CI | B4 / A1 | **Medium** | `ci.yml` does not exist yet. The current test does not check SHA pinning (finding F-02). |
| T2 | Malicious/vulnerable dependency or tampered Gradle wrapper | B3 / A2 | **Medium** | No `gradle/wrapper/` and no `gradlew` exist, so there is no pinned `distributionSha256Sum` (F-01). `build.gradle` versions are marked UNVERIFIED. |
| T3 | Fork-PR privilege escalation (`pull_request_target`, write token) | B4 / A1 | Low as planned | Safe if the workflow stays `pull_request` with `contents: read`. The test asserts this, but the workflow is missing. |
| T4 | Actuator over-exposure (`env`, `heapdump`, `beans`) | B1 / A3 | Low (mitigated) | `application.yml` exposes only `health` and sets no `show-details`. Keep `HealthTest` as the guard. |
| T5 | Verbose errors in 404/405/500 | B1 / A3 | Low (mitigated) | The 500 handler logs server-side and returns the fixed text "An unexpected error occurred." `include-stacktrace` and `include-message` are `never`. |
| T6 | Request flooding | B1 / A4 | Low, accepted | Rate limiting belongs to the future hosting layer. |
| T7 | Swagger UI and `/v3/api-docs` public | B1, B2 / A3 | Low, accepted | Spec requires it. It becomes a finding if non-public endpoints are added. |
| T8 | Swagger UI front-end vulnerabilities | B2 | Low | Keep springdoc current (Dependabot). Optional headers (C-09). |
| T9 | Missing HTTP security headers | B1 | Low, optional | T026 is optional. |
| T10 | Build artifacts or secrets committed | A1 | Low (mitigated) | `.gitignore` exists and covers `.gradle/`, `build/`, `node_modules/`, `.env`, `*.log`, IDE files. |
| T11 | Screenshot tooling pulls npm packages / commits `node_modules` or images with sensitive content | B6 | Low | `node_modules/` is ignored. T019 says to install Playwright outside tracked files. The screenshots show only Swagger UI and the greeting. |
| T12 | Unauthenticated access | B1 | Accepted | By design (spec assumptions). |

## 4. Required controls (mapped to tasks)

| Control | Addresses | Tasks | Status |
|---|---|---|---|
| C-01 Pin every action to a 40-hex SHA with a version comment. Dependabot for `github-actions` and `gradle`. | T1, T2 | T021, T023, T024 | `dependabot.yml` done. Workflow missing. Pinning not asserted in the test (F-02). |
| C-02 Workflow: `permissions: contents: read`, only `push` and `pull_request`, no `continue-on-error`, no secrets. | T3 | T021, T022, T023 | Tests exist. Workflow missing. |
| C-03 `gradle/actions/wrapper-validation` step and a pinned `distributionSha256Sum`. | T2 | T004, T021, T023 | Wrapper not generated (F-01). The test does not check the checksum (F-02). |
| C-04 Actuator exposes only `health`. | T4 | T008, T009 | Config done. Confirm the test passes. |
| C-05 Generic 500 detail, no traces or messages. | T5 | T006, T007 | Implemented. Confirm the test passes. |
| C-06 Dependency vulnerability check in CI, non-blocking first. | T2 | T025 | Not started. Depends on `ci.yml`. |
| C-07 `.gitignore`, and `git status` clean after a build. | T10 | T001, T028 | `.gitignore` done. Verify at T028. |
| C-09 (optional) `nosniff` and `no-store` headers. | T9 | T026 | Optional. |
| C-10 Current GA versions, recorded in `build.gradle`. | T2, T8 | T002, T024 | Not met (F-03). |
| C-11 No secrets in workflow, config, tests or screenshots. | A1 | T029 | See section 5. |
| C-08 Non-root container | B5 | none | Out of scope. No container. |

## 5. Test-hygiene findings

| # | Finding | Severity | Action |
|---|---|---|---|
| H1 | The service has no auth, so no users or sign-in exist. Tests use MockMvc and need no fake users or stubbed sign-in. If auth is added later, tests must use fixture users and a stubbed security context, never real accounts. | Info | Future note |
| H2 | Secret scan of `src/`, `.github/`, `build.gradle`, `settings.gradle` and `.gitignore` found no token, password or key. The only "secret" match is `src/test/java/com/speckit/hello/error/ErrorHandlingTest.java:36` and `:62`, a fake marker string used to prove exception text is not leaked. This is intended and harmless. | Info | None |
| H3 | `CiWorkflowTest` reads `ci.yml` structure only and prints no values. | Low | Keep |
| H4 | Reports (`build/reports/tests`, `build/test-results`) hold only the greeting and status codes. Any upload-artifact step must be limited to those two paths and must not upload `.env` or the workspace. | Low | T023 already says this |
| H5 | Tests use MockMvc or `RANDOM_PORT` and make no outbound calls. | Low | Keep |
| H6 | Screenshots (T020) and traces must show only the Swagger UI and the `Hello Speckit` response. The `error` state is captured by blocking `/v3/api-docs` locally, so it exposes no real URLs or tokens. `screenshots/` does not exist yet, so nothing to check. | Low | Re-check at T029 |
| H7 | `build/` and `.gradle/` exist locally and are ignored by `.gitignore`. | Info | Verify with `git status` at T028 |

## 6. Findings that block approval

| # | Finding | Severity | Fix |
|---|---|---|---|
| F-01 | There is no `gradlew`, no `gradle/wrapper/` and no `distributionSha256Sum`. FR-005 and C-03 cannot be met without them. | Medium | Do T004, with the checksum taken from gradle.org. |
| F-02 | `CiWorkflowTest` (header comment: SHA-pinning and wrapper-checksum assertions "not asserted yet", pointing to a TODO in `ci.yml`). T021 requires asserting 40-hex SHA pins, `permissions` equal `contents: read`, and `distributionSha256Sum`. `ci.yml` does not exist, so the current tests fail and the TODO points at nothing. | Medium | Add the missing assertions (test first), then create `ci.yml` (T023). |
| F-03 | `build.gradle` lines 1-2 say versions are UNVERIFIED (Boot 3.5.0, springdoc 2.8.9, Java 21). `plan.md` expects the latest GA and Java 25. Unverified versions may carry known CVEs. | Medium | Do T002 from an environment that can reach Maven Central/start.spring.io, then update `build.gradle`. Keep the Java version in `ci.yml`'s `setup-java` equal to the toolchain. |
| F-04 | `.github/workflows/ci.yml` is absent, so FR-006, C-01, C-02 and C-06 are unmet. | Medium | T023 and T025. |
| F-05 | `tasks.md` T019 is phrased as a test but is a Playwright script, and it installs npm packages. | Low | Install in a scratch directory outside the repo, pin the version, and never commit `node_modules` or `package*.json` without a decision (T001). |

## 7. Residual risk and accepted items

- T12 (no authentication) is accepted: public demo, no data.
- T6 (flooding) is accepted until hosting is in scope.
- T7 (public Swagger UI) is accepted because the spec requires it.

## 8. Conditions to move to APPROVE

1. F-01 to F-04 are closed: wrapper with pinned checksum, strengthened `CiWorkflowTest`, a SHA-pinned least-privilege `ci.yml` with wrapper validation, and verified GA versions.
2. At `/speckit-sdlc-review`, confirm no `pull_request_target`, every action pinned, Actuator limited to `health`, no secrets (re-run the scan), and `git status` clean after a build.
