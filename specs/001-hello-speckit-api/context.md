# Context: Hello Speckit API

## Sources used

- `specs/001-hello-speckit-api/spec.md`: the feature spec and the request. It names no Jira keys and no Confluence or SharePoint links.
- `.specify/guides.md`: organization guides. It is still the placeholder, and its Confluence, SharePoint and Jira entries are examples only (`your-company` URLs, key `PROJ`). None apply, so none were fetched.
- `.specify/local-guides.txt`: this developer's guides. It has only comment lines and no paths.

## What matters for this feature

- The request is a simple GET REST service that returns "Hello Speckit", built with Spring Boot and Gradle, with Swagger/OpenAPI docs and a GitHub Actions pipeline.
- Decisions already in the spec:
  - `GET /hello` returns `{"message": "Hello Speckit"}`.
  - Docs are at `/swagger-ui.html`, with the OpenAPI spec at `/v3/api-docs`.
  - Health is at `/actuator/health`.
  - There is no authentication, no rate limiting and no persistence.
  - Errors (404, 405, 500) use problem-detail JSON.
  - The pipeline runs on every push and pull request.
- Constraints: one repeatable build-and-test command from a clean checkout. Deployment is out of scope.
- No external requirements, related tickets or organization standards were found to add.

## Unavailable

None. No Jira, Confluence or SharePoint source was named, so nothing was requested from those systems. No secrets were found.
