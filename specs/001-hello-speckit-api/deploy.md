# Deploy: Hello Speckit API (001-hello-speckit-api)

Status: PREPARED, NOT DEPLOYED. Unattended run: nothing was committed, pushed, merged or deployed.

Inputs read: `test-report.md` (Verdict: PASS, 13 of 13 tests, no flaky tests) and `build.md` (VERIFIED locally).

## What ships

- Spring Boot / Java 21 service built with the Gradle wrapper (checksum pinned), springdoc Swagger UI. Version `1.0.0`.
- `GET /hello` returns `{"message":"Hello Speckit"}`. Swagger UI at `/swagger-ui.html`, OpenAPI at `/v3/api-docs`, health at `/actuator/health` (only `health` exposed).
- Build output: `build/libs/hello-speckit-1.0.0.jar` (git-ignored).
- CI: `.github/workflows/ci.yml` and `.github/dependabot.yml`.

Hosting is out of scope in the spec. "Deploying" here means publishing the source to GitHub so CI runs; running the jar is up to the operator.

## Current repo state

- Branch `main`, remote `origin` = `https://github.com/sivapokuriacn/speckittest.git`. App source, `ci.yml` and `dependabot.yml` are already committed on `main` (`fbc6f21`, `12f23db`, `a90a9f9`). No diff in `src/` or `.github/`. `build.gradle` differs only by a two-line comment about the Java 21 pin (no behaviour change); `.gitignore` gains machine-local SDLC entries.
- Uncommitted: modified and untracked Spec Kit / SDLC framework files and the feature docs under `specs/001-hello-speckit-api/`. None is application code.
- Caution: `.specify/presets/sdlc/.composed/*` and `.specify/extensions/sdlc/.specify-dev/*` are listed as modified, so they are tracked even though `.gitignore` names them. Do not commit them. The staging command below excludes them with pathspecs.

## CI

`ci.yml` runs on push and pull_request with `contents: read`, SHA-pinned actions and Gradle wrapper validation. It runs `./gradlew build` headless (tests included), then uploads `build/reports/tests/**` and `build/test-results/**` as the `test-reports` artifact (`if: always()`, 14 days). No CI change is needed for this release. Green status on GitHub has not been seen.

## Configuration

No environment variables or secrets are required (`application.yml` has no `${...}` placeholders). Optional standard Spring overrides, names only: `SERVER_PORT` (default 8080), `SPRING_PROFILES_ACTIVE`. The workflow uses no GitHub secrets.

## Run it locally

From `smoke.md` (Verdict: PASS; app started, every URL answered, then stopped):

```
./gradlew bootRun
```

Then open (default port 8080):

- http://localhost:8080/hello
- http://localhost:8080/swagger-ui.html
- http://localhost:8080/v3/api-docs
- http://localhost:8080/actuator/health

To use another port: `./gradlew bootRun --args='--server.port=18080'`.

## Rollout steps

1. Create a branch (not `main`).
2. Stage named paths only, excluding generated/machine-local folders; review the staged list.
3. Commit, push, open a pull request into `main`.
4. Wait for the `CI` check to go green and the `test-reports` artifact to appear. Merge only after a person confirms.
5. Recommended repo setting: require the `CI` check in branch protection.
6. Run the service: `./gradlew bootRun` or `java -jar build/libs/hello-speckit-1.0.0.jar`, then do the health checks.

## Health checks (release is not done until these pass)

- `curl -s http://localhost:8080/actuator/health` returns status `UP`.
- `curl -i http://localhost:8080/hello` returns `200` and `{"message":"Hello Speckit"}`.
- `curl -i -X POST http://localhost:8080/hello` returns `405` as `application/problem+json`.
- The `CI` run on the pull request is green and has a `test-reports` artifact.

## Rollback

- Before merge: close the pull request and delete the remote branch. `main` is untouched.
- After merge: `git revert -m 1 <merge-commit>` on a branch, push, merge via pull request so CI checks the revert.
- Running process: stop it (`pkill -f hello-speckit`) and start the previous jar.
- App source is already on `main`; reverting it means reverting `fbc6f21` the same way.

## Not verified

- CI has not been seen green on GitHub; only the workflow's contents were checked by `CiWorkflowTest`.
- Rollback was not tested. Practise the revert once on the pull request branch before relying on it.
- Swagger UI "Try it out" in a real browser was not exercised. `bootRun` against a live port was checked by the smoke run (`smoke.md`), not by the tests (MockMvc).
- No dependency vulnerability scan (T023); Dependabot only opens update PRs.
- `.claude/settings.json` is modified but deliberately not staged; review it yourself if you want it committed.
- Secret check of new files was light (grep only). `.specify/sdlc-mcp` is a tiny file: the commands below leave it out; add it only if you want it.

## Commands for a person to run

Run from the repo root, in order.

```sh
# 1. Branch
git switch -c chore/001-sdlc-docs

# 2. Stage named paths only (never git add -A); generated folders excluded
git add specs/001-hello-speckit-api build.gradle .specify .claude/skills .gitattributes .gitignore sdlc.sh sdlc-setup.sh \
  ':(exclude).specify/presets/sdlc/.composed' \
  ':(exclude).specify/extensions/sdlc/.specify-dev' \
  ':(exclude).specify/workflows/runs' \
  ':(exclude).specify/sdlc-mcp'
git status --short
git diff --cached --stat   # confirm no .composed, .specify-dev, .env or settings.local.json

# 3. Commit
git commit -m "Add SDLC framework updates and feature 001 deploy docs"

# 4. Push
git push -u origin chore/001-sdlc-docs

# 5. Open the pull request
gh pr create --base main --head chore/001-sdlc-docs \
  --title "Add SDLC framework updates and feature 001 deploy docs" \
  --body "Docs and framework files for 001-hello-speckit-api. App code unchanged. See specs/001-hello-speckit-api/deploy.md."

# 6. Wait for CI
gh pr checks --watch

# 7. After CI is green and you approve, merge
gh pr merge --merge

# 8. Rollout: run the service and check health
git switch main && git pull
./gradlew bootRun    # in another terminal:
curl -s http://localhost:8080/actuator/health
curl -i http://localhost:8080/hello
curl -i -X POST http://localhost:8080/hello
```

Rollback commands:

```sh
# Before merge
gh pr close chore/001-sdlc-docs --delete-branch

# After merge
git switch main && git pull
git switch -c revert/001-sdlc-docs
git revert -m 1 <merge-commit>
git push -u origin revert/001-sdlc-docs
gh pr create --base main --head revert/001-sdlc-docs --title "Revert 001 sdlc docs" --body "Rollback"

# Running process
pkill -f hello-speckit   # then start the previous jar: java -jar <previous>.jar
```
