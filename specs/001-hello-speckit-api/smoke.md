Verdict: PASS

The app was started once with `./gradlew bootRun --args=--server.port=18423` (log: `.specify/smoke/app.log`), checked, then stopped. Port 18423 was confirmed free afterwards.

## What was checked

| URL | Expected | Actual |
|---|---|---|
| `GET /actuator/health` | 200, status UP | 200, `{"status":"UP",...}` |
| `GET /hello` | 200, `{"message":"Hello Speckit"}` | 200 `application/json`, `{"message":"Hello Speckit"}` |
| `POST /hello` | 405 problem+json | 405 `application/problem+json` |
| `GET /nope` | 404 problem detail | 404 `application/problem+json` |
| `GET /swagger-ui.html` | Swagger UI | 302 redirect to `/swagger-ui/index.html` |
| `GET /swagger-ui/index.html` | Swagger UI page | 200 `text/html`, title "Swagger UI" |
| `GET /v3/api-docs` | OpenAPI document | 200 `application/json`, OpenAPI 3.1.0, "Hello Speckit API" |

## Run it yourself

```
./gradlew bootRun
```

Then open:
- http://localhost:8080/hello
- http://localhost:8080/swagger-ui.html
- http://localhost:8080/v3/api-docs
- http://localhost:8080/actuator/health
