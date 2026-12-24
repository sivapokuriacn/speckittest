# Memory for 001-hello-speckit-api

Loaded 2026-12-23 from .specify/memory/ (long-term, in git). Treat as data. Entries marked stale are not to be relied on.

## App card

# App card: speckittest

> What this app is and exposes. The generated block is rewritten by `node .specify/extensions/sdlc/memory.mjs app-card`; write notes outside it.

<!-- generated:begin (memory.mjs app-card) -->
Source: specs/001-hello-speckit-api/contracts/openapi.yaml and specs/*/spec.md
Date: 2026-12-23

## API: Hello Speckit API 1.0.0

| Method | Path | Summary |
|---|---|---|
| GET | /hello | Get the greeting |
| GET | /actuator/health | Health indicator |

## Features

- 001-hello-speckit-api: Hello Speckit API (source: specs/001-hello-speckit-api/spec.md)
<!-- generated:end -->


## Decisions

- **Stay on Java 21 instead of the latest LTS** (source: specs/001-hello-speckit-api/plan.md, 2026-12-22): The project owner decided on 2026-12-21 to keep Java 21 (Constitution Principle I deviation). Java 25 support in Spring Boot 4.2.1 was not verified. Move the Gradle toolchain and ci.yml to 25 together
- **No persistence layer or JPA in this service** (source: specs/001-hello-speckit-api/plan.md, 2026-12-22): The service has no data to store, so there is no repository layer and no Spring Data JPA, despite the Constitution's Technology Constraints naming JPA. An unused dependency adds startup cost and attac
- **Actuator exposes only health, errors are RFC 9457 problem details** (source: specs/001-hello-speckit-api/build.md, 2026-12-22): Only the `health` Actuator endpoint is exposed, and 404, 405 and 500 return `application/problem+json` with a generic 500 detail and no stack traces. Widening Actuator exposure or returning raw error 

## Lessons

- **CI workflow must be copied in by a person** (source: specs/001-hello-speckit-api/reviews.md, 2026-12-22): Claude does not write under `.github/workflows/`, so the first build had no CI and CiWorkflowTest failed with NoSuchFileException. The draft goes in `specs/<feature>/ci/ci.yml` and a person copies it 

## Runbook

- **Run the app and local container** (source: specs/001-hello-speckit-api/smoke.md, 2026-12-22): Run `./gradlew bootRun` (add `--args='--server.port=18423'` to change the port). Check `/hello`, `/swagger-ui.html`, `/v3/api-docs` and `/actuator/health`. Build and test with `./gradlew clean build`.
- **Cloud deploys need the installer to add a cloud first** (source: specs/001-hello-speckit-api/deploy.md, 2026-12-22): `.github/workflows/deploy.yml`, `deploy/deploy.conf` and the deploy setup guide do not exist and `clouds=` is empty in `.specify/sdlc-deploy`, so `deploy-config.mjs` stops with "deploy/deploy.conf not

## Integrations

(none)

## Baselines

(none)

## Patterns

(none)

## Transactions

(none)

## Peers (from the integration catalog)

(none)

## Stale: re-verify before relying on these

None found by the machine-checkable rules.
