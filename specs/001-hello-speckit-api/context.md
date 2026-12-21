# Context: Hello Speckit API

## Sources used
- `specs/001-hello-speckit-api/spec.md` (feature spec and the request: GET "Hello Speckit" endpoint, Spring Boot, Swagger, Gradle, GitHub Actions).
- `.specify/guides.md` (organization guides). It is still a placeholder. It holds only example entries, no real sources.
- `.specify/local-guides.txt`: exists but has only comments and no paths.

## What matters for this feature
- No Jira key, Confluence link or SharePoint link is named in the spec or the request, so there is nothing external to fetch.
- Requirements come from the spec alone:
  - GET greeting endpoint returning JSON `{"message": "Hello Speckit"}`.
  - Non-GET requests and unknown paths get structured errors in a standard format.
  - Interactive Swagger documentation that can execute the endpoint.
  - Health check.
  - Gradle build that works from a clean checkout.
  - GitHub Actions pipeline on push and pull request that builds, runs tests and fails on a test failure.
- No organization-level constraints or decisions were found. Decision: proceed on the spec alone (nobody can answer questions in this unattended run).

## Unavailable
None. The Atlassian and SharePoint MCP tools were not called because no source named them. The guides file lists only placeholder examples, which were not fetched.
