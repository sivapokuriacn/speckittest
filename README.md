# Hello Speckit API

A small Spring Boot service. `GET /hello` returns `{"message":"Hello Speckit"}`. Swagger UI documents it. Built with Gradle; GitHub Actions builds and tests every push and pull request.

## Run the app

Requires JDK 21. No other installs; use the Gradle wrapper.

```
./gradlew build      # compile and run the tests
./gradlew bootRun    # start on http://localhost:8080
```

| URL | What |
|---|---|
| `http://localhost:8080/hello` | The greeting |
| `http://localhost:8080/swagger-ui.html` | Swagger UI (try the endpoint here) |
| `http://localhost:8080/v3/api-docs` | OpenAPI definition (JSON) |
| `http://localhost:8080/actuator/health` | Health check |

Use another port with `SERVER_PORT=8081 ./gradlew bootRun`. The app needs no secrets or other environment variables.

## CI

`.github/workflows/ci.yml` runs `./gradlew build` on every push and pull request, then uploads the test report as the `test-reports` artifact. Every action is pinned to a commit SHA; Dependabot proposes updates weekly. To block merging on a red run, mark the `CI` check as required in the repository's branch protection settings.

## Spec Kit workflow (optional)

The feature was built with Spec Kit plus SDLC gates. The framework files are committed (`.specify/`, `.claude/`), so after a clone there is **no install step for the project**. You only need these tools once per machine:

1. `specify` CLI 1.5.1: `uv tool install "specify-cli==1.5.1"`. Other versions may not match the committed files.
2. Claude Code, then run `claude` once in this folder, sign in and trust the folder.
3. Node 20+ (the gate scripts are Node) and JDK 21.

Then, for example:

```
specify workflow run speckit -i spec="Describe the app or feature"
specify workflow resume <run-id> -i speckit_review_spec_verdict=approve
```

The workflow pauses at human gates (spec, plan, deploy). Feature documents go under `specs/<NNN-name>/`: spec, plan, tasks, security, reviews, test report, deploy plan.

Rerun the framework's `install.sh` only to **update** the framework files, then commit the result. Per-run state in `.specify/workflows/runs/` is git-ignored because it holds local paths.

## Layout

| Path | Purpose |
|---|---|
| `src/main`, `src/test` | The app and its tests (test names start with acceptance-criteria IDs) |
| `specs/001-hello-speckit-api/` | Spec, plan, tasks and the review, test and deploy records |
| `.github/` | CI workflow and Dependabot config |
| `.specify/`, `.claude/` | Spec Kit framework, SDLC extension, `/speckit-*` commands |
