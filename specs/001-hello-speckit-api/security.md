Verdict: APPROVE

# Security Review: Hello Speckit API (001-hello-speckit-api)

Scope: `spec.md`, `plan.md`, `tasks.md`, plus a read-only look at `build.gradle`, `application.yml`, `.github/workflows/ci.yml`, `gradle/wrapper/gradle-wrapper.properties`, `sdlc-setup.sh` and `git status`. No scanners, fuzzers or exploits were run. Bash was used only to print files, `diff` and grep.

Latest unattended re-run (2026-12-21): re-read `spec.md`, `plan.md`, `tasks.md`, `application.yml`, `ci.yml` and the wrapper properties. Actuator exposes `health` only, error detail is hidden, `distributionSha256Sum` is present, there is no `pull_request_target` or `continue-on-error`, and `ci/ci.yml` is identical to the workflow. Nothing changed, so the verdict stays APPROVE. T024 (security headers) remains optional and unchecked.

Latest unattended re-run (2026-12-21, no questions asked): re-read `spec.md`, `plan.md`, `tasks.md`, `application.yml`, `ci.yml` (all actions SHA-pinned, `contents: read`, artifact upload limited to test reports) and the wrapper properties (`distributionSha256Sum` present). Nothing changed and no new threat appeared, so the verdict stays APPROVE and no finding or control was altered.

Decision (unattended run, no questions asked): the existing review still holds against the current tree, so the verdict stays APPROVE and only this note was refreshed. A fresh read-only check on 2026-12-21 again confirmed Actuator exposure is `health` only, error detail is hidden, the wrapper checksum is pinned, Dependabot lists `github-actions` and `gradle`, `ci.yml` has no `pull_request_target` and a copy under `ci/` is identical, and no secret-like assignments exist in `src/`, `.github/` or `build.gradle`.

Re-checked 2026-12-21 against `plan.md`, `application.yml`, `ci.yml`, the wrapper properties and `.github/dependabot.yml`: every status below still holds, and F-06 is now rated Low (T023 documents Dependabot alerts in `quickstart.md` instead of adding a `ci.yml` step). The secret scan again found only the intentional fake marker string in `ErrorHandlingTest.java` (lines 36 and 61). `specs/001-hello-speckit-api/ci/ci.yml` is still identical to `.github/workflows/ci.yml`.

This refreshes the earlier APPROVE review against the current `plan.md` and tree. The service is stateless, takes no input, holds no secrets and has no persistence, so it is low risk. Real privilege exists only in the repository and CI pipeline. One low follow-up (F-06: enable the Dependabot setting, add a blocking review job) does not block approval but should close before any deployment. The untracked `.specify/sdlc-mcp`, `.specify/guides.md`, `.specify/rules`, `sdlc.sh` and `sdlc-setup.sh` were also scanned and hold no credential values.

## 1. Assets (ranked by impact)

| # | Asset | Why it matters |
|---|---|---|
| A1 | Repository and GitHub Actions pipeline (workflow, `GITHUB_TOKEN`, repo/org secrets) | The only place real privilege exists. A compromised pipeline can tamper with code and build output. |
| A2 | Build supply chain (Gradle wrapper jar and distribution, Maven Central deps, third-party actions) | Third-party code runs on developer machines and CI runners. |
| A3 | Operational information (Actuator output, OpenAPI spec, stack traces) | Leaks aid later attacks. |
| A4 | Service availability and greeting integrity | Low value (demo), but a public HTTP surface. |
| A5 | Developer workstation and CI runner | Executes build-time dependency code. |

No user data, credentials, sessions or persistence exist.

## 2. Trust boundaries and what can go wrong

| # | Boundary | Main risks |
|---|---|---|
| B1 | Network client → HTTP service (`/hello`, `/swagger-ui.html`, `/v3/api-docs`, `/actuator/*`) | Flooding, verb tampering, Actuator probing, error leakage, docs exposure |
| B2 | Browser → Swagger UI (bundled JS) | XSS or clickjacking in the UI; "Try it out" sending requests elsewhere if the spec is altered |
| B3 | Maven Central / Gradle distribution / wrapper download → build | Malicious or vulnerable dependency, tampered wrapper or distribution |
| B4 | Contributor (fork/PR) → GitHub Actions | Token or secret theft, workflow injection, mutable action tags |
| B5 | Service → host/runtime | Verbose logs; no container in scope |

## 3. Threats, ranked by impact

| ID | Threat | Boundary | Severity | Status |
|---|---|---|---|---|
| T1 | Mutable or compromised action tag runs attacker code in CI | B4 / A1 | Medium | Mitigated. All 5 `uses:` in `ci.yml` are 40-hex SHAs with version comments; `CiWorkflowTest` enforces it; Dependabot keeps pins current. |
| T2 | Malicious/vulnerable dependency or tampered Gradle wrapper | B3 / A2 | Medium | Mostly mitigated. `distributionSha256Sum` pinned, `validateDistributionUrl=true`, `wrapper-validation` runs in CI, dependency versions pinned. No vulnerability gate yet (F-06). |
| T3 | Fork-PR privilege escalation (`pull_request_target`, write token) | B4 / A1 | Low | Mitigated. Triggers are `push` and `pull_request` only, `permissions: contents: read`, no secrets referenced. |
| T4 | Actuator over-exposure (`env`, `heapdump`, `beans`) | B1 / A3 | Low | Mitigated. `exposure.include: health`, no `show-details`. |
| T5 | Verbose errors in 404/405/500 | B1 / A3 | Low | Mitigated. `include-stacktrace` and `include-message` are `never`; problem-details enabled; generic 500 handler. |
| T6 | Request flooding | B1 / A4 | Low | Accepted until hosting is in scope. |
| T7 | Swagger UI and `/v3/api-docs` public | B1, B2 / A3 | Low | Accepted; the spec requires it. Becomes a finding if non-public endpoints are added. |
| T8 | Swagger UI front-end vulnerabilities | B2 | Low | Mitigated by Dependabot on `gradle`. Optional headers (C-09). |
| T9 | Missing HTTP security headers | B1 | Low | Optional (T024). |
| T10 | Build artifacts or secrets committed | A1 | Low | Mitigated. `.gitignore` covers build output and env files; `git status` shows no build output. |
| T11 | Unauthenticated access | B1 | Accepted | By design (spec assumptions). |
| T12 | Test-report artifact upload leaks workspace data | A1 | Low | Mitigated. Upload limited to `build/reports/tests/**` and `build/test-results/**`, 14-day retention. |

## 4. Required controls (mapped to tasks)

| Control | Addresses | Tasks | Status |
|---|---|---|---|
| C-01 Pin every action to a 40-hex SHA with a version comment; Dependabot for `github-actions` and `gradle` | T1, T2 | T019, T021, T022 | Met |
| C-02 `permissions: contents: read`, only `push` and `pull_request`, no `continue-on-error`, no secrets | T3 | T019, T020, T021 | Met |
| C-03 `wrapper-validation` step and pinned `distributionSha256Sum` | T2 | T004, T019, T021 | Met |
| C-04 Actuator exposes only `health` | T4 | T008, T009 | Met in config |
| C-05 Generic 500 detail, no traces or messages | T5 | T006, T007 | Met in config and code |
| C-06 Dependency vulnerability check in CI, non-blocking first | T2 | T023 | Met in part. Dependabot alerts and security updates, documented in `quickstart.md` line 22. Kept out of `ci.yml` because `dependency-submission` needs `contents: write`, which C-02 forbids. The repository setting must be enabled by hand. |
| C-07 `.gitignore`, and `git status` clean after a build | T10 | T001, T026 | Met. Re-verify at T026. |
| C-09 (optional) `nosniff` and `no-store` headers | T9 | T024 | Optional |
| C-10 Current GA versions recorded in `build.gradle` | T2, T8 | T002 | Met. Boot 4.2.1, springdoc 3.3.0, Java 21 and Gradle 9.9.4 are pinned; `plan.md` now agrees on Java 21. |
| C-11 No secrets in workflow, config, tests or reports | A1 | T027 | Met. See section 5. |
| C-08 Non-root container | B5 | none | Out of scope. No container. |

## 5. Test-hygiene findings

| # | Finding | Severity | Action |
|---|---|---|---|
| H1 | The service has no auth, so no users or sign-in exist. Tests use MockMvc and need no fake users or stubbed sign-in. If auth is added later, tests must use fixture users and a stubbed security context, never real accounts. | Info | Future note |
| H2 | Secret scan of `src/`, `.github/`, `build.gradle` and `sdlc-setup.sh` found no real token, password or key. Matches: `src/test/java/com/speckit/hello/error/ErrorHandlingTest.java:36` and `:61` (a fake marker string proving exception text is not leaked, intended); `sdlc-setup.sh:15, 24, 352, 510, 511` (comments and a placeholder usage example, no credential values). | Info | None |
| H3 | `CiWorkflowTest` parses `ci.yml` structure only and prints no values. | Low | Keep |
| H4 | Reports (`build/reports/tests`, `build/test-results`) hold only the greeting and status codes. The upload step is limited to those paths. | Low | Keep |
| H5 | Tests use MockMvc or a random port and make no outbound calls. | Low | Keep |
| H6 | `ux.md` says no screens, so no screenshots or traces exist to hold secrets. | Info | Re-check if screens are added |
| H7 | The dependabot check in `CiWorkflowTest` matches raw text, so a comment containing `gradle` would pass. | Low | Optionally parse the YAML |

## 6. Findings and follow-ups (none block approval)

| # | Finding | Severity | Fix |
|---|---|---|---|
| F-06 | `ci.yml` has no dependency vulnerability step. T023 chose Dependabot alerts, documented in `quickstart.md` line 22 with steps to go blocking via `dependency-review-action`. That keeps `contents: read`, but it relies on a manual repository setting that no test checks. | Low | Enable Dependabot alerts and security updates in the repository settings. Before deploying, add the SHA-pinned dependency-review job on `pull_request` with `fail-on-severity: high`. |
| F-08 | `specs/001-hello-speckit-api/ci/ci.yml` duplicates `.github/workflows/ci.yml`. It is identical today (diff is clean), but it can drift and mislead reviewers. | Low | Keep identical or remove it. |
| F-09 | `sdlc-setup.sh` and `.gitattributes` are untracked, and `.gitignore` and the registries are modified. The script uses `sudo`. | Low | Review `sdlc-setup.sh` before committing. Never run it from CI. |
| F-10 | `.gitignore` lists machine-local `.specify` paths that are already tracked, so the rule has no effect on them. | Info | `git rm --cached` them if they should stay local. |

F-07 (Java version mismatch) is closed: `build.gradle`, `ci.yml` and `plan.md` all say Java 21. I could not verify GA status or CVEs of the pinned versions from here, so T002 should confirm them.

## 7. Residual risk and accepted items

- T11 (no authentication): accepted, public demo with no data.
- T6 (flooding): accepted until hosting is in scope.
- T7 (public Swagger UI): accepted because the spec requires it.

## 8. Conditions to keep APPROVE

1. Close F-06 before any deployment (enable the Dependabot setting, add the blocking review job). At `/speckit-sdlc-review`, re-confirm: no `pull_request_target`, every action pinned, Actuator limited to `health`, no secrets (re-run the scan), and `git status` clean after a build.
2. Keep the Java version aligned across `plan.md`, `build.gradle` and `ci.yml`.
