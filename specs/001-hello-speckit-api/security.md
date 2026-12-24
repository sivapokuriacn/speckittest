Verdict: APPROVE

# Security Threat Model: Hello Speckit API

Feature: `specs/001-hello-speckit-api` (spec.md, plan.md, tasks.md, `.github/workflows/*.yml`, `build.gradle`, `deploy/Dockerfile` and `application.yml` read). Unattended run: decisions are made here and not asked. No scanner or exploit was run; only file reads and a read-only grep.

**Decision and reason:** APPROVE. The service is an unauthenticated, input-free, stateless demo that holds no data. Every high-impact control (pinned and least-privilege CI, Actuator limited to `health`, no stack traces, wrapper checksum) is in the plan and tasks, and is present in the code I read. The open items are Medium or Low and are listed as follow-ups. None blocks the feature.

## 1. Assets (ranked by impact if lost)

| # | Asset | Why it matters |
|---|---|---|
| A1 | Repository write access and CI/CD secrets (`ANTHROPIC_API_KEY`, `AGENT_GITHUB_TOKEN`, `AGENT_PEER_TOKEN`, `MONITOR_BASE_URL`, AWS/deploy credentials) | Compromise gives code execution on runners, a poisoned build, or a push to `main`. This is the largest asset because the service itself holds nothing. |
| A2 | Build and supply chain (Gradle wrapper jar, GitHub Actions, Maven dependencies, base image `tomcat:11.0-jre21-temurin`, npm `@anthropic-ai/claude-code`) | A tampered input becomes the deployed WAR. |
| A3 | Deployed container and its ECS execution role | Runs the WAR; a weak container or an over-broad role extends a bug into the account. |
| A4 | Service availability and integrity of the `/hello` response | Low business value (demo). |
| A5 | Internal details in errors, health and OpenAPI output (class names, stack traces, versions, beans, env) | Information disclosure that helps further attacks. |
| A6 | Test reports, traces and logs uploaded as artifacts | Must not carry secrets. |

No personal data, no database, no sessions, no user input are stored or processed.

## 2. Trust boundaries and what can go wrong

| ID | Boundary | Main risks |
|---|---|---|
| B1 | Internet client to the service (`/hello`, `/swagger-ui.html`, `/v3/api-docs`, `/actuator/health`) | Unauthenticated by design. Request floods, unknown paths and wrong methods, information leaks in errors and Actuator, public Swagger UI. |
| B2 | Contributor or fork to CI (`push`, `pull_request`, `ci.yml`) | Untrusted PR code running with secrets or a write token; mutable action tags; a swapped wrapper jar. |
| B3 | Public issue text and CI logs to the agent workflow (`agent.yml`, a model with `Edit/Write/Bash`, `ANTHROPIC_API_KEY`, a repo-scoped write token) | Prompt injection from an issue or log, secret exfiltration, a malicious branch, workflow tampering. |
| B4 | Repository to build to image to ECS (`deploy/Dockerfile`, `deploy/app.war`, deploy workflow, `provision-aws.mjs`) | Unpinned base image, root process, an over-broad IAM role, a tampered artifact. |
| B5 | Monitor to deployed environments (`monitor.yml`, per-environment secrets) | Environment secrets exposed to a wrong ref; issue-write token misuse. |
| B6 | Dependency and package registries to the build (Maven Central, Gradle distribution, npm, Docker Hub) | Typosquatting, a compromised release, a vulnerable transitive dependency. |

## 3. Threats, ranked

Severity is impact times likelihood for a demo service. "Status" is what I verified in the files.

| # | Threat | Boundary | Severity | Status |
|---|---|---|---|---|
| T-01 | A compromised or mutable third-party action runs with repo access | B2/B6 | High | Mitigated: every `uses:` in `ci.yml`, `agent.yml` and `monitor.yml` is pinned to a 40-hex SHA with a version comment; `permissions: contents: read` at the top of each workflow; `dependabot.yml` exists. |
| T-02 | A malicious PR runs with secrets (`pull_request_target`, or secrets in `ci.yml`) | B2 | High | Mitigated: `ci.yml` uses plain `pull_request`, has no secrets and no `pull_request_target`. |
| T-03 | A tampered Gradle wrapper jar or distribution | B2/B6 | High | Mitigated: `distributionSha256Sum` is set in `gradle-wrapper.properties`, and `gradle/actions/wrapper-validation` runs before the build. |
| T-04 | Prompt injection through an issue or failing-CI log makes the agent leak `ANTHROPIC_API_KEY` or alter workflows | B3 | High | Largely mitigated: the framework scripts are copied to a trusted directory; the model step gets only the model key, with no push or API token; `git push`, `git remote`, `git config`, `curl`, `wget` and `gh` are disallowed; there is a budget cap, a kill switch (`AGENT_ENABLED`) and a diff guard in `finish`; the agent never merges or deploys. Residual: `Edit`/`Write` are unrestricted in the checkout and `agent.yml` triggers on any user's `issues: opened`. See C-12 and C-13. |
| T-05 | Shell injection through `${{ steps.pre.outputs.branch }}` and `${{ steps.pre.outputs.id }}` interpolated into `run:` | B3 | Medium | Unverified. If `branch` or `id` is derived from the issue title or body, it is attacker-controlled. `agent.mjs` was not in scope. See C-12. |
| T-06 | Information disclosure through error pages, Actuator or springdoc | B1 | Medium | Mitigated: `server.error.include-stacktrace` and `include-message` are `never`; ProblemDetail 500s return a fixed `detail`; Actuator exposure is `health` only, with no `show-details`; `add-mappings: false`. Swagger UI and `/v3/api-docs` are public on purpose (spec FR-003), and the docs only describe `/hello`. |
| T-07 | The container runs as root, or the base image is swapped or has known CVEs | B4 | Medium | Partly mitigated: the Dockerfile creates a non-root `app` user, runs `USER app` and removes the default webapps. The base tag `tomcat:11.0-jre21-temurin` is not pinned by digest. See C-14. |
| T-08 | A vulnerable dependency (Spring Boot, springdoc, Tomcat) | B6 | Medium | Partly mitigated: versions are pinned and Dependabot covers `gradle` and `github-actions`. Dependabot does not cover `docker` or `npm`. Plan C-06 (a vulnerability check) is non-blocking. See C-14. |
| T-09 | The ECS task or deploy role is over-privileged, or the deploy runs without an approval gate | B4 | Medium | Not verifiable from the feature files. Deployment is out of scope for spec.md, but `provision-aws.mjs` exists. Re-checked this run: `.github/workflows/` holds only `agent.yml`, `ci.yml` and `monitor.yml`; no `Deploy` workflow exists yet, although `agent.yml` and `monitor.yml` trigger on a workflow named "Deploy". Anyone who later adds a workflow with that name will trigger them, so review it when added (environment approval, OIDC role, least privilege). |
| T-10 | Denial of service on the open endpoint | B1 | Low | Accepted. Spec Clarification 4: no auth and no rate limiting for a demo. Use a platform limit (ALB or WAF) if the service is exposed publicly. |
| T-11 | Missing browser hardening headers (`nosniff`, `no-store`) | B1 | Low | Optional task T024, not done. Accepted for a JSON-only demo. |
| T-12 | Secrets in uploaded artifacts, logs or reports | A6 | Low | Mitigated: the `ci.yml` upload path is limited to `build/reports/tests/**` and `build/test-results/**`, kept 14 days. `agent.yml` uploads `agent-out/`, `.specify/incidents/` and `agent-out-model.json`, which are model output; see C-13. |
| T-13 | `continue-on-error: true` on the agent model step hides failures | B3 | Low | By design (the next step handles hand-off). It is outside the `CiWorkflowTest` scope, which covers only `ci.yml`. |
| T-14 | WAR on Tomcat: the default Tomcat shutdown port and Manager apps | B4 | Low | Mitigated: the Dockerfile deletes `webapps/*`, so there is no Manager or host-manager. Port 8005 is not exposed. |

## 4. Required controls mapped to tasks

| Control | Requirement | Tasks | Status |
|---|---|---|---|
| C-01 | Actions pinned to a full SHA; Dependabot for `github-actions` | T019, T021, T022 | Done |
| C-02 | `permissions: contents: read`; no `pull_request_target`; no `continue-on-error` or `\|\| true` on the build | T019, T020, T021 | Done |
| C-03 | Wrapper checksum plus `wrapper-validation` | T004, T019, T021 | Done |
| C-04 | Actuator exposes `health` only, without details | T008, T009 | Done |
| C-05 | ProblemDetail errors, no stack traces or messages returned | T006, T007 | Done |
| C-06 | Dependency vulnerability check | T023 | Done as non-blocking. Make it blocking at High or above once the baseline is clean. |
| C-07 | `.gitignore` keeps `.env`, `build/` and `.gradle/` out of git | T001, T026 | Done |
| C-09 | Security headers filter (optional) | T024 | Not done; accepted (T-11) |
| C-10 | Pinned versions, recorded in `build.gradle` | T002, T022 | Done |
| C-11 | Secret scan | T027 | Done; re-verified below |
| **C-12 (new)** | In `agent.yml`, pass `steps.pre.outputs.branch` and `id` to shell through `env:` variables (not `${{ }}` inside `run:`) and validate them against `^[A-Za-z0-9._/-]+$` in `agent.mjs preflight`. | New follow-up task (the agent extension owner; not in tasks.md) | Open, Medium |
| **C-13 (new)** | Restrict the agent: limit `Write`/`Edit` to `src/**` and `specs/**` (deny `.github/**`, `.specify/**`, `deploy/**`); restrict `issues: opened` handling to the `agent`-labelled issues of repo members; scrub the uploaded audit files for secrets. | New follow-up task | Open, Medium |
| **C-14 (new)** | Pin the Docker base image by digest and add the `docker` ecosystem to Dependabot; consider `npm` for the pinned CLI. | New follow-up task (deploy owner) | Open, Medium |
| **C-15 (new)** | Branch protection on `main` requiring the `CI` check and a review, environment approval for `prod`, and a least-privilege ECS task role. | quickstart.md (T025) and the deploy review | Repository settings; cannot be verified from files |

## 5. Test-hygiene findings

- **Fake users and stubbed sign-in:** the service has no users, login or tokens. Tests use MockMvc or a random port with no credentials, so there is nothing to stub. If authentication is ever added, tests must use fake users and a stubbed sign-in and never real accounts. **Pass.**
- **Secrets in code:** a read-only grep of `src/`, `.github/`, `deploy/`, `build.gradle`, `gradle/` and `.gitignore` for secret-like assignments found no secret value. The only hit is a comment in `.github/workflows/agent.yml:3` that lists secret *names*, with no values. **Pass.**
- **Reports, traces and screenshots:** `ci.yml` uploads only Gradle test reports and test results. The spec has no screens (ux.md: "No screens"), so there are no screenshots. `CiWorkflowTest` is specified not to print secret values. The agent and monitor artifacts (`agent-out/`, `monitor-out`) hold logs, so they should be checked for secrets (C-13). **Pass with a note.**
- **CI-file tests:** `CiWorkflowTest` checks only `ci.yml`. It does not cover `agent.yml` or `monitor.yml` (SHA pinning, `permissions`, no `pull_request_target`). Extending it to every file in `.github/workflows/` would keep C-01 and C-02 true as workflows are added. **Recommended.**
- **Test data:** no production URLs, hostnames or credentials appear in tests. `MONITOR_BASE_URL` is read from a secret, not from the repository.

## 6. Verdict summary

The core feature (the `/hello` endpoint, Swagger UI, Actuator health and the CI workflow) is low risk and meets its controls. The workflows added by the SDLC tooling (agent, monitor, deploy) carry the real risk: secrets plus a model that reads public issue text. They are already built defensively. C-12 to C-15 are tracked follow-ups, not blockers for this feature.
