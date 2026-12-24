# Decisions: speckittest

> Choices made and why (stack, patterns, deviations from the constitution).
> Every entry needs `- Source:` and `- Date: YYYY-MM-DD`. Optional: `- Status: active|stale|retired` and `- Verify:` rules (`path-exists <path>`, `file-contains <path> :: <text>`, `endpoint GET /path`)
> that `memory.mjs stale` re-checks. Entries are added only after human approval (gate sdlc-approve-memory) or by hand in a commit.
> Never write secrets, tokens or personal data here (`memory.mjs check` rejects them).

### Stay on Java 21 instead of the latest LTS
- Source: specs/001-hello-speckit-api/plan.md
- Date: 2026-12-22
- Verify: file-contains specs/001-hello-speckit-api/plan.md :: Java 21 instead of latest LTS
- Status: active
- Approved: 2026-12-22 (gate sdlc-approve-memory, feature 001-hello-speckit-api)
The project owner decided on 2026-12-21 to keep Java 21 (Constitution Principle I deviation). Java 25 support in Spring Boot 4.2.1 was not verified. Move the Gradle toolchain and ci.yml to 25 together, only once verified and wanted.

### No persistence layer or JPA in this service
- Source: specs/001-hello-speckit-api/plan.md
- Date: 2026-12-22
- Verify: file-contains specs/001-hello-speckit-api/plan.md :: No Spring Data JPA
- Status: active
- Approved: 2026-12-22 (gate sdlc-approve-memory, feature 001-hello-speckit-api)
The service has no data to store, so there is no repository layer and no Spring Data JPA, despite the Constitution's Technology Constraints naming JPA. An unused dependency adds startup cost and attack surface. Add both only when a feature needs persistence.

### Actuator exposes only health, errors are RFC 9457 problem details
- Source: specs/001-hello-speckit-api/build.md
- Date: 2026-12-22
- Verify: endpoint GET /actuator/health
- Status: active
- Approved: 2026-12-22 (gate sdlc-approve-memory, feature 001-hello-speckit-api)
Only the `health` Actuator endpoint is exposed, and 404, 405 and 500 return `application/problem+json` with a generic 500 detail and no stack traces. Widening Actuator exposure or returning raw error bodies breaks the security review baseline.
