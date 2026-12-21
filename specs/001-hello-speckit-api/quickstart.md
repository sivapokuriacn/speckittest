# Quickstart: Hello Speckit API

**Prerequisites**: JDK (latest LTS, per Gradle toolchain). No other installs; use the wrapper.

1. **Build and test (FR-005, SC-003)**: `./gradlew build` → expect `BUILD SUCCESSFUL`.
2. **Run**: `./gradlew bootRun`
3. **Greeting (AC-001-1-1)**: `curl -i http://localhost:8080/hello` → `200`, `{"message":"Hello Speckit"}`.
4. **Wrong method (AC-001-1-2)**: `curl -i -X POST http://localhost:8080/hello` → `405`, `application/problem+json`.
5. **Unknown path**: `curl -i http://localhost:8080/nope` → `404` problem detail.
6. **Docs (AC-001-2-1/2)**: open `http://localhost:8080/swagger-ui.html`, expand `GET /hello`, "Try it out" → "Hello Speckit". Spec: `/v3/api-docs` (see [contracts/openapi.yaml](./contracts/openapi.yaml)).
7. **Health**: `curl http://localhost:8080/actuator/health` → `{"status":"UP"}`.
8. **CI (AC-001-3-1/2)**: push a branch / open a PR; the `CI` workflow runs `./gradlew build`. Make a test fail to see the run fail. Mark the check as required in GitHub branch protection so failures block merge.

Entities: see [data-model.md](./data-model.md).

## CI operations

**Branch protection (repository setting, done by a person)**: Settings → Branches → add a rule for `main` → require status check `CI / build` to pass before merging.

**Updating pinned action SHAs (C-01)**: every `uses:` in `.github/workflows/ci.yml` is pinned to a full commit SHA with a `# vX.Y.Z` comment. Dependabot (`.github/dependabot.yml`, weekly, `github-actions` and `gradle`) opens PRs that bump both the SHA and the comment. To update by hand: look up the tag's commit (`gh api repos/<owner>/<action>/commits/<tag> --jq .sha`), replace the SHA, update the comment, and let CI run. `CiWorkflowTest` fails if any action is not pinned to a 40-hex SHA.

**Dependency vulnerability check (C-06, non-blocking)**: enable Dependabot alerts and security updates (Settings → Code security). This keeps the workflow at `permissions: contents: read`; the `dependency-submission` action needs `contents: write`, which C-02 forbids. To make it blocking at High or above, add a dependency-review job (`actions/dependency-review-action` with `fail-on-severity: high`, SHA-pinned, `pull_request` only) in a reviewed change to `ci.yml`, and require that check in branch protection.
