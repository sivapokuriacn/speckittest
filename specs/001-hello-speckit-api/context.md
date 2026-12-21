# Context for 001-hello-speckit-api

## Sources used
- `specs/001-hello-speckit-api/spec.md` (the feature spec and the request text).
- `.specify/guides.md` (organization guides). It is still the placeholder template and lists only example entries, with no real Confluence, SharePoint or Jira sources.
- `.specify/local-guides.txt`. It has only comments and no guide paths.

No Jira keys, Confluence links or SharePoint links appear in the spec or the request.

## What matters for this feature
- Requirement: a read-only `GET /hello` returns JSON `{"message": "Hello Speckit"}` (FR-001, AC-001-1-1).
- Non-GET requests and unknown paths return structured problem-detail JSON errors (type, title, status, detail) for 404, 405 and 500 (FR-002).
- Interactive docs are at `/swagger-ui.html`, with the OpenAPI spec at `/v3/api-docs` (FR-003). Health is at `/actuator/health` (FR-004).
- The build must run with a single repeatable command from a clean checkout (FR-005). The user stated Spring Boot and Gradle.
- The pipeline is GitHub Actions. It builds and tests on every push to any branch and on every pull request, and reports pass or fail (FR-006, SC-004: result within 10 minutes).
- Constraints: no authentication, no persistence, no deployment. Deployment and hosting are out of scope.
- Decisions made without a human answer are listed at the end of the spec's Clarifications section. These are the JSON body, the `/hello` path, the docs and health URLs, no auth, pipeline triggers and the error format.
- No organization guides or related-work links exist to add further constraints.

## Unavailable
None. There were no external sources to read, so no Atlassian or SharePoint tools were called. The Atlassian and SharePoint MCP tools were not needed because nothing named them.
