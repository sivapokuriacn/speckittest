Verdict: APPROVE

# Security Review / Threat Model: Hello Speckit API

Feature: `001-hello-speckit-api`. Inputs: `spec.md`, `plan.md`, plus a read-only look at `tasks.md`, `build.gradle`, `.github/workflows/ci.yml`, `application.yml`, `deploy/Dockerfile`.
Decision (unattended run): no questions were asked. Verdict is APPROVE because the design has no data, no auth surface and no secrets, and every High/Medium threat has a control mapped to a task that is already implemented. The residual items below are non-blocking.

## Assets (ranked)

1. **Source repository and CI pipeline integrity** (workflow, Gradle wrapper, dependencies). Compromise gives code execution on runners and a poisoned build. Highest value asset here.
2. **Build artifact (executable jar / container image)**: what operators will run.
3. **Service availability and trustworthy error/health output**: low value (demo service).
4. **Information about the runtime** (stack traces, class names, actuator details, versions): useful to an attacker for recon.
5. **Greeting data** `{"message":"Hello Speckit"}`: public constant, no confidentiality. No user data, no persistence, no PII.

## Trust boundaries and what can go wrong

| # | Boundary | Threats |
|---|---|---|
| B1 | Internet/consumer → HTTP API (`/hello`, errors) | Verb tampering, unknown-path probing, info leak via error pages, request flooding |
| B2 | Browser → Swagger UI / `/v3/api-docs` | API surface disclosure; "Try it out" executes requests from the page; third-party UI scripts |
| B3 | Operator/monitor → Actuator | Over-exposed endpoints (`env`, `heapdump`, `beans`) leaking config and secrets |
| B4 | Contributor / fork PR → GitHub Actions | Malicious PR runs with secrets or write token; mutable action tags hijacked; wrapper jar swapped |
| B5 | Maven Central / Gradle plugin portal → build | Vulnerable or typosquatted dependencies; unpinned versions |
| B6 | CI → artifact storage; build → container image | Secrets or sensitive data in uploaded reports; container running as root; image tag drift |

## Threats, ranked by impact

| ID | Threat | Boundary | Severity | Status / control |
|---|---|---|---|---|
| T-1 | Supply-chain compromise via mutable GitHub Action tags or tampered `gradle-wrapper.jar` | B4/B5 | **High** | Mitigated: all 5 `uses:` pinned to 40-hex SHA with version comment; `gradle/actions/wrapper-validation` step present; `distributionSha256Sum` required by test (C-01, C-03) |
| T-2 | Workflow over-privilege / `pull_request_target` secret exposure | B4 | **High** | Mitigated: `permissions: contents: read`; only `push` and `pull_request` triggers; no secrets used (C-02) |
| T-3 | Actuator exposes `env`/`heapdump`/`beans` | B3 | **High** if wrong | Mitigated: exposure `include: health` only; no `show-details`; test asserts others 404 (C-04) |
| T-4 | Stack trace / internals leak in error responses | B1 | Medium | Mitigated: `include-stacktrace: never`, `include-message: never`, ProblemDetail handler with fixed generic 500 detail, test T006 (C-05) |
| T-5 | Known-vulnerable dependency | B5 | Medium | Partially mitigated: versions pinned, Dependabot (gradle + github-actions), non-blocking vuln check (C-06, C-10). Residual: not blocking |
| T-6 | Secrets or sensitive data in CI-uploaded test reports | B6 | Medium | Mitigated: `upload-artifact` path limited to `build/reports/tests/**` and `build/test-results/**`, 14-day retention; tests use no credentials (see hygiene) |
| T-7 | Container runs as root / unpinned base image | B6 | Low-Medium | Partly mitigated: `deploy/Dockerfile` uses a non-root `app` user. Residual: base image `eclipse-temurin:21-jre` is a floating tag, not a digest. Recommend pinning by digest and adding a `HEALTHCHECK`. Non-blocking, deploy step not in the spec scope |
| T-8 | Denial of service by request flooding | B1 | Low | Accepted: demo service, constant response, no auth or data; rate limiting is the job of the fronting gateway |
| T-9 | Swagger UI / OpenAPI discloses API surface; third-party UI JS | B2 | Low | Accepted: one public read-only endpoint; UI is unmodified springdoc, version pinned (3.3.0). If deployed beyond demo, consider disabling `springdoc` in production profile |
| T-10 | Missing hardening headers (`nosniff`, `no-store`) | B1 | Low | Optional (C-09, T024). T024 is the only open task; skipping it is acceptable for a JSON-only demo |
| T-11 | Plain HTTP, no TLS, no auth | B1 | Low (by design) | Accepted: public read-only constant. TLS terminates at ingress/proxy in any real deployment |
| T-12 | Secrets committed to repo | all | Low | No secret found: pattern scan of `src/`, `.github/` found no password/token/key assignments; `.env` is git-ignored (C-07, C-11) |

## Required controls mapped to tasks

| Control | Requirement | Task(s) | State |
|---|---|---|---|
| C-01 | Actions pinned to SHA; Dependabot for actions | T019, T021, T022 | Done |
| C-02 | Least-privilege token, no `pull_request_target`, no `continue-on-error` | T019, T020, T021 | Done |
| C-03 | Wrapper validation and pinned distribution checksum | T004, T019, T021 | Done |
| C-04 | Actuator exposes only `health` | T008, T009 | Done |
| C-05 | No stack traces/messages in errors | T006, T007 | Done |
| C-06 | Dependency vulnerability check | T023 | Done (non-blocking) |
| C-07 | `.gitignore` for build output and `.env` | T001, T026 | Done |
| C-09 | Security headers (optional) | T024 | Open, optional |
| C-10 | Pinned, current, GA-only versions | T002, T022 | Done |
| C-11 | Secret scan | T027 | Done |
| C-12 (new, recommended) | Pin Docker base image by digest, add HEALTHCHECK; disable Swagger UI in production profile if exposed beyond demo | none yet; add a task if the container is shipped | Recommended |

## Test-hygiene findings

- **Fake users / stubbed sign-in**: the service has no authentication, no users and no sign-in; tests use MockMvc or a random port and need no identities, tokens or accounts. Nothing to stub. If auth is added later, tests must use fake users and a stubbed sign-in only. **Pass.**
- **Secrets in code and config**: no secret found in `src/main`, `src/test`, `application.yml`, or `.github/`. No values to report. **Pass.**
- **Reports and traces**: CI uploads only Gradle test reports/results (no traces, no screenshots; `ux.md` says there are no screens). Test output contains only the public greeting and generic error bodies. `CiWorkflowTest` is required not to print secret values. **Pass.**
- **Retention**: 14 days, acceptable.
- **Untracked files**: `deploy/` and `.specify/sdlc-deploy` are not yet committed; review them before committing to make sure no generated credentials or deploy targets land in the repo. `deploy/Dockerfile` itself holds none.

## Conclusion

No blocking findings. The one open task (T024, optional headers) and recommended C-12 (image digest pin, healthcheck, Swagger toggle) are follow-ups, not conditions for approval.
