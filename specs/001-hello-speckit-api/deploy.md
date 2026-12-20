# Deploy: Hello Speckit API (001-hello-speckit-api)

Status: PREPARED, NOT DEPLOYED. Nothing has been committed, pushed or merged. Waiting for approval of the exact commands below.

Inputs read: `test-report.md` (Verdict: PASS, 13 of 13 tests, 3 runs, no flaky tests) and `build.md`. Code review: APPROVE.

## What ships

- A Spring Boot 4.2.1 / Java 21 service, Gradle 9.9.4 wrapper (checksum pinned), springdoc 3.3.0.
- `GET /hello` returns `{"message":"Hello Speckit"}`. Swagger UI at `/swagger-ui.html`, API definition at `/v3/api-docs`, health at `/actuator/health` (only `health` is exposed).
- Build output: `build/libs/hello-speckit-1.0.0.jar` (runnable jar).
- CI: `.github/workflows/ci.yml` (push and pull request, `contents: read`, wrapper validation, `./gradlew build`, then uploads the test report) and `.github/dependabot.yml`.

There is no hosting target in the spec ("deployment and hosting are out of scope"). "Deploying" here means publishing the source to GitHub so CI runs. Running the jar somewhere is up to you; steps are given below.

## CI change made for this release

`ci.yml` now ends with an `actions/upload-artifact` step (pinned to a commit SHA, v7.0.2, `if: always()`, retention 14 days) that uploads only `build/reports/tests/**` and `build/test-results/**`, so the report exists even when tests fail. The suite already runs headless. A copy is in `specs/001-hello-speckit-api/ci/ci.yml`. `./gradlew clean build` is green with this file in place (13 tests, 0 failures).

## Configuration

No environment variables or secrets are required. `src/main/resources/application.yml` has no `${...}` placeholders.
Standard Spring overrides you can use without code changes: `SERVER_PORT` (default 8080), `SPRING_PROFILES_ACTIVE`. No GitHub secrets are used by the workflow.

## What to commit (proposed, nothing staged yet)

Include: `.github/`, `.gitignore`, `build.gradle`, `settings.gradle`, `gradle/`, `gradlew`, `gradlew.bat`, `src/`, `specs/001-hello-speckit-api/` (spec, plan, tasks, reports, `ci/ci.yml`).
Excluded by `.gitignore`: `.gradle/`, `build/`, `.env`, `*.log`. No traces, videos or screenshots exist.
Needs your decision: `.specify/` (Spec Kit framework files; `.specify/workflows/runs/` holds run state, which I'd leave out) and `.claude/` (local Claude Code settings and skills; I'd leave it out). Nothing secret was found in any of them by grep, but I haven't read every file.

## Rollout steps

Each command needs your yes when I run it.

1. Stage the files above, then commit on `main` (there are no commits yet):
   `git add .github .gitignore build.gradle settings.gradle gradle gradlew gradlew.bat src specs/001-hello-speckit-api`
   `git commit -m "Add Hello Speckit API with Swagger, Gradle build and CI"`
2. Create the GitHub repository and set the remote. **I need the repo URL or owner/name from you.** There is currently no remote (`git remote -v` is empty).
   `git remote add origin <url>`
3. Push to a branch, not straight to `main`:
   `git push -u origin HEAD:refs/heads/feature/001-hello-speckit-api`
4. Open a pull request into `main` and wait for the `CI` check. I will not merge without your explicit confirmation.
5. In GitHub settings, require the `CI` check in branch protection so a red run blocks the merge (repository setting, done by you).
6. To run the service after merge: `./gradlew bootRun`, or `java -jar build/libs/hello-speckit-1.0.0.jar` (set `SERVER_PORT` if 8080 is taken).

## Health checks (release is not "done" until these pass)

- `curl -s http://localhost:8080/actuator/health` returns status `UP` (verified on the built jar: `{"groups":["liveness","readiness"],"status":"UP"}`).
- `curl -i http://localhost:8080/hello` returns `200` and `{"message":"Hello Speckit"}`.
- `curl -i -X POST http://localhost:8080/hello` returns `405` as `application/problem+json`.
- The `CI` run on the pull request is green and has a `test-reports` artifact.

## Rollback

- Before merge: close the pull request and delete the branch (`git push origin --delete feature/001-hello-speckit-api`). `main` is untouched.
- After merge: `git revert -m 1 <merge-commit>` on `main` and push through a pull request, so CI checks the revert. Redeploy the previous jar if one was running. With no earlier release there is nothing to go back to except removing the service.
- Running instance: stop the process (`pkill -f hello-speckit`) and start the previous jar.

**Rollback was not tested.** The repo has no earlier release or remote, so I could not practise a revert or a redeploy of a previous jar. Test it once on the pull request branch (revert, push, confirm CI is green) before relying on it.

## Known gaps (from the review and test report)

- The workflow has never run on GitHub; the pinned action SHAs are unconfirmed until the first push.
- No dependency vulnerability check yet (T023); Dependabot covers update PRs only.
- Java 25, mentioned in the plan, is not used; Java 21 is.
