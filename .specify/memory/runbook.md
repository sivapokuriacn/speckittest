# Runbook: speckittest

> How to run, check, roll back and recover this app. Commands only, no credentials.
> Every entry needs `- Source:` and `- Date: YYYY-MM-DD`. Optional: `- Status: active|stale|retired` and `- Verify:` rules (`path-exists <path>`, `file-contains <path> :: <text>`, `endpoint GET /path`)
> that `memory.mjs stale` re-checks. Entries are added only after human approval (gate sdlc-approve-memory) or by hand in a commit.
> Never write secrets, tokens or personal data here (`memory.mjs check` rejects them).

### Run the app and local container
- Source: specs/001-hello-speckit-api/smoke.md
- Date: 2026-12-22
- Verify: path-exists gradlew
- Status: active
- Approved: 2026-12-22 (gate sdlc-approve-memory, feature 001-hello-speckit-api)
Run `./gradlew bootRun` (add `--args='--server.port=18423'` to change the port). Check `/hello`, `/swagger-ui.html`, `/v3/api-docs` and `/actuator/health`. Build and test with `./gradlew clean build`. For a local container run `node .specify/extensions/sdlc/deploy-local.mjs` (`--no-docker` runs the jar, `--stop` removes it) and never commit the `deploy/app.jar` it creates.

### Cloud deploy pipeline is not installed
- Source: specs/001-hello-speckit-api/deploy.md
- Date: 2026-12-22
- Verify: path-exists .github/workflows/deploy.yml
- Status: retired
- Approved: 2026-12-22 (gate sdlc-approve-memory, feature 001-hello-speckit-api)
`deploy.yml`, `deploy/deploy.conf` and the deploy setup guide are missing and `clouds=` is empty in `.specify/sdlc-deploy`, so `deploy-config.mjs` stops with "deploy/deploy.conf not found". Rerun the SDLC installer with a cloud (see `sdlc-setup.sh`) before expecting a cloud release.

### Cloud deploys need the installer to add a cloud first
- Source: specs/001-hello-speckit-api/deploy.md
- Date: 2026-12-22
- Verify: file-contains .specify/sdlc-deploy :: clouds=
- Status: active
- Approved: 2026-12-23 (gate sdlc-approve-memory, feature 001-hello-speckit-api)
`.github/workflows/deploy.yml`, `deploy/deploy.conf` and the deploy setup guide do not exist and `clouds=` is empty in `.specify/sdlc-deploy`, so `deploy-config.mjs` stops with "deploy/deploy.conf not found". Rerun the SDLC installer with a cloud (see `sdlc-setup.sh`) before expecting a cloud release. Drop this entry once `deploy.yml` exists.
