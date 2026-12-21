Verdict: PASS

The app was started with `./gradlew bootRun --args='--server.port=18080'`, answered on every URL below, and was then stopped (java process 23191; port 18080 confirmed free). The Gradle task exited with code 1 because the app was killed, which is expected. Log: `.specify/smoke/app.log`.

## What was checked

| URL | Expected | Actual |
|---|---|---|
| `GET /actuator/health` | 200, status UP | 200, `{"groups":["liveness","readiness"],"status":"UP"}` |
| `GET /hello` | 200, `{"message":"Hello Speckit"}` | 200 `application/json`, `{"message":"Hello Speckit"}` |
| `POST /hello` | 405 problem detail | 405 `application/problem+json` |
| `GET /nope` | 404 problem detail | 404 `application/problem+json` |
| `GET /swagger-ui.html` | docs page | 302 redirect, then `/swagger-ui/index.html` returned 200 `text/html` (Swagger UI) |
| `GET /v3/api-docs` | OpenAPI spec | 200 JSON, OpenAPI 3.1.0, title "Hello Speckit API", path `/hello` |

## Run it yourself

```
./gradlew bootRun
```

Then open (default port 8080):

- http://localhost:8080/hello
- http://localhost:8080/swagger-ui.html
- http://localhost:8080/v3/api-docs
- http://localhost:8080/actuator/health

To use another port: `./gradlew bootRun --args='--server.port=18080'`.
