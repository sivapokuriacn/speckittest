# Deploy: Hello Speckit API (001-hello-speckit-api)

Status: PREPARED, NOT DEPLOYED. Unattended run: nothing was committed, pushed, merged or deployed.

Inputs read: `test-report.md` (Verdict: PASS, 17 of 17 tests over 3 headless runs, no flaky tests), `build.md` (VERIFIED locally), `smoke.md` (PASS), `.specify/sdlc-deploy` and `deploy/Dockerfile`.

## What ships

- Spring Boot / Java 21 service built with the Gradle wrapper (checksum pinned), springdoc Swagger UI. Version `1.0.0`.
- `GET /hello` returns `{"message":"Hello Speckit"}`. Swagger UI at `/swagger-ui.html`, OpenAPI at `/v3/api-docs`, health at `/actuator/health` (only `health` exposed).
- Build output: `build/libs/hello-speckit-1.0.0.war` (git-ignored; the `-plain.war` is not deployed). Container image from `deploy/Dockerfile` (`tomcat:11.0-jre21-temurin`, non-root user, port 8080, serves the WAR as `ROOT.war`, copies `deploy/app.war`). Packaging is recorded in plan.md Complexity Tracking.
- CI: `.github/workflows/ci.yml` and `.github/dependabot.yml` (already on `main`).

## The deploy pipeline as it exists today

`.specify/sdlc-deploy` says: `build=gradle`, `packaging=war`, `clouds=` (empty), `artifactory=no`.

The pipeline is only partly installed:

- Present: `deploy/Dockerfile`, `.specify/extensions/sdlc/deploy-config.mjs`, `.specify/extensions/sdlc/deploy-local.mjs`.
- Missing: `.github/workflows/deploy.yml`, `deploy/deploy.conf` and `.specify/deploy-setup.md`. No cloud is configured (`clouds=` is empty).
- Result: there is no `DEPLOY`, `TARGETS`, `PRODUCTION` or `ON_PUSH` value to report, and `deploy-config.mjs` will stop with "deploy/deploy.conf not found". A `v*` tag or a manual run will not deploy to any cloud today, and I did not invent a pipeline.
- To enable cloud deploys, a person runs the cloud setup below. Whether deployment is in scope at all is a decision for the owner, recorded in `plan.md`; this step does not make it.

### Cloud setup (exact commands)

`clouds=` is empty, so:

```sh
./sdlc-setup.sh . --deploy aws --packaging war     # use --deploy aws,azure for both
```

It writes `.github/workflows/deploy.yml`, `deploy/deploy.conf`, `.specify/deploy-setup.md` and, for aws, `deploy/aws/stack.yml`. Then:

```sh
node .specify/extensions/sdlc/deploy-config.mjs --deploy yes --targets aws --on-push yes
```

First time in AWS only:

```sh
aws sso login
node .specify/extensions/sdlc/provision-aws.mjs --env dev
node .specify/extensions/sdlc/provision-aws.mjs --env production
```

This creates the stack `<app>-<env>` from `deploy/aws/stack.yml` (ECR, ECS Fargate, load balancer, GitHub deploy role), asks before creating anything and skips a stack that exists. If the app already runs in AWS, skip it and set the GitHub variables by hand. It prints the GitHub environment variables (`AWS_ROLE_ARN` and `APP_URL` required; `AWS_REGION`, `ECR_REPOSITORY`, `ECS_CLUSTER`, `ECS_SERVICE` have defaults) and the secret `MONITOR_BASE_URL`. None are confirmed set. Then:

```sh
node .specify/extensions/sdlc/live-check.mjs       # lists what is still missing
```
- Intended design once installed (from the deploy skill, not yet present here): the workflow starts from a `v*` tag or by hand, builds the image from `deploy/Dockerfile`, deploys to `dev`, health checks, then deploys to `production` (needs a reviewer) and health checks again. A failed health check restores the previous version.

Variables and secrets: the setup guide does not exist, so no cloud variable names are known. None are confirmed set. The app itself needs none.

## CI

`ci.yml` runs on push and pull_request with `contents: read`, SHA-pinned actions and Gradle wrapper validation. It runs `./gradlew build` headless (tests included), then uploads `build/reports/tests/**` and `build/test-results/**` as the `test-reports` artifact (`if: always()`, 14 days). No CI change is needed for this release. Green status on GitHub has not been seen.

Also present but not yet committed (not part of the deploy pipeline, not reviewed here): `.github/workflows/agent.yml`, `.github/workflows/monitor.yml`, `.claude/agents/`, `.specify/agent*`, `.specify/monitor.yml`, `.specify/memory/`. Do not stage `agent.yml`, `monitor.yml`, `.claude/agents` or `.specify/agent*` until the open threat-model controls (C-13, C-14, C-15 in `security.md`) are closed. The commands below leave them out.

## Configuration

No environment variables or secrets are required (`application.yml` has no `${...}` placeholders). Optional standard Spring overrides, names only: `SERVER_PORT` (default 8080), `SPRING_PROFILES_ACTIVE`.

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

Another port: `./gradlew bootRun --args='--server.port=18080'`.

Local container deployment, to run before pushing (builds the app, builds the image from `deploy/Dockerfile`, runs it in Docker, health checks it):

```
node .specify/extensions/sdlc/deploy-local.mjs            # needs Docker
node .specify/extensions/sdlc/deploy-local.mjs --no-docker # not available for a WAR: it needs Docker (Tomcat)
node .specify/extensions/sdlc/deploy-local.mjs --stop      # removes the container
```

This script copies the WAR to `deploy/app.war`. Do not commit that file.

## Rollout steps

1. Branch (not `main`), stage named paths only, commit, push, open a pull request.
2. Wait for the `CI` check to go green and the `test-reports` artifact to appear. Merge only after a person confirms.
3. Recommended: require the `CI` check in branch protection.
4. Run it: the local container command above, or `java -jar build/libs/hello-speckit-1.0.0.war` (the executable WAR, for a quick local run). Cloud release is not possible until the pipeline is installed (see above).

## Health checks (release is not done until these pass)

- `curl -s http://localhost:8080/actuator/health` returns status `UP`.
- `curl -i http://localhost:8080/hello` returns `200` and `{"message":"Hello Speckit"}`.
- `curl -i -X POST http://localhost:8080/hello` returns `405` as `application/problem+json`.
- The `CI` run on the pull request is green and has a `test-reports` artifact.

## Rollback

- Before merge: close the pull request and delete the remote branch. `main` is untouched.
- After merge: `git revert -m 1 <merge-commit>` on a branch, push, merge via pull request so CI checks the revert.
- Local container: `node .specify/extensions/sdlc/deploy-local.mjs --stop`, then start the previous WAR or tag.
- Cloud (once the pipeline exists): rerun the deploy workflow on the previous tag.

## Not verified

- CI has not been seen green on GitHub; only the workflow's contents were checked by `CiWorkflowTest`.
- No cloud deploy workflow exists, so no cloud deploy, health check or automatic restore was run. `deploy-local.mjs` was not run in this unattended session.
- Rollback was not tested. Practise the revert once on the pull request branch.
- Swagger UI "Try it out" in a browser was not exercised.
- No dependency vulnerability scan; Dependabot only opens update PRs.
- Secret check of new files was light (grep only). `.claude/settings.json` and `.specify/sdlc-mcp` are deliberately not staged.

## Commands for a person to run

Run from the repo root, in order.

```sh
# 1. Branch
git switch -c chore/001-deploy-pipeline

# 2. Stage named paths only (never git add -A); generated folders and deploy/app.war excluded
#    agent.yml, monitor.yml, .claude/agents and .specify/agent* are left out on purpose:
#    security.md (REQUEST CHANGES, C-13/C-14/C-15) blocks them until they are threat-modelled.
git add specs/001-hello-speckit-api .gitignore sdlc-setup.sh .specify .claude/skills deploy/Dockerfile \
  ':(exclude).specify/agent.yml' \
  ':(exclude).specify/agent' \
  ':(exclude).specify/sdlc-agent' \
  ':(exclude).specify/extensions/agent' \
  ':(exclude).specify/presets/sdlc/.composed' \
  ':(exclude).specify/extensions/sdlc/.specify-dev' \
  ':(exclude).specify/workflows/runs' \
  ':(exclude).specify/sdlc-mcp'
git status --short
git diff --cached --stat   # confirm no .composed, .specify-dev, deploy/app.war, .env or settings.local.json

# 3. Commit
git commit -m "Add SDLC deploy tooling and feature 001 deploy docs"

# 4. Push and open the pull request
git push -u origin chore/001-deploy-pipeline
gh pr create --base main --head chore/001-deploy-pipeline \
  --title "Add SDLC deploy tooling and feature 001 deploy docs" \
  --body "App code unchanged. See specs/001-hello-speckit-api/deploy.md."

# 5. Whether and where to deploy.
#    Current values: none. deploy/deploy.conf does not exist (clouds= is empty), so DEPLOY, TARGETS, PRODUCTION, ON_PUSH are unset.
#    First install the cloud pipeline:
./sdlc-setup.sh . --deploy aws --packaging war
node .specify/extensions/sdlc/deploy-config.mjs --deploy yes --targets aws --on-push yes
#    First time in AWS only:
aws sso login
node .specify/extensions/sdlc/provision-aws.mjs --env dev
node .specify/extensions/sdlc/provision-aws.mjs --env production
node .specify/extensions/sdlc/live-check.mjs
#    Then choose for this release and commit with the change:
node .specify/extensions/sdlc/deploy-config.mjs --deploy yes --targets aws --production no
git add deploy/deploy.conf && git commit -m "Set deploy targets for this release"
#    Or put [skip deploy] / [deploy aws] in a commit message.

# 6. Local container deployment, before pushing a release
node .specify/extensions/sdlc/deploy-local.mjs
curl -s http://localhost:8080/actuator/health
curl -i http://localhost:8080/hello
node .specify/extensions/sdlc/deploy-local.mjs --stop

# 7. Wait for CI, then merge after you approve
gh pr checks --watch
gh pr merge --merge

# 8. Release (only once deploy.yml exists)
git switch main && git pull
git tag v1.0.0 && git push origin v1.0.0     # or GitHub Actions > Deploy > Run workflow

# 9. Roll back: rerun the Deploy workflow on the previous tag (Actions > Deploy > Run workflow),
#    or revert the merge:
git switch -c revert/001 && git revert -m 1 <merge-commit> && git push -u origin revert/001
```
