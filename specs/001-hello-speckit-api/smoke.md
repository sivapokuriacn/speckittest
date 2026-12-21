Verdict: PASS

The app was started once with `./gradlew bootRun --args=--server.port=18457` and answered on every URL below. I stopped it afterwards by killing the listening Java process (pid 38139), and port 18457 was free again. Log: `.specify/smoke/app.log`. Gradle's non-zero exit came from stopping the app.

## What was checked

| URL | Expected | Actual |
|---|---|---|
| `GET /actuator/health` | 200, status UP | 200 `application/vnd.spring-boot.actuator.v3+json`, `{"status":"UP",...}` |
| `GET /hello` | 200, `{"message":"Hello Speckit"}` | 200 `application/json`, `{"message":"Hello Speckit"}` |
| `POST /hello` | 405 problem detail | 405 `application/problem+json`, "Method 'POST' is not supported." |
| `GET /nope` | 404 problem detail | 404 `application/problem+json`, "No endpoint GET /nope." |
| `GET /swagger-ui.html` | Swagger UI page | 302 redirect (the normal Swagger UI redirect) |
| `GET /swagger-ui/index.html` | Swagger UI page | 200 `text/html`, Swagger UI |
| `GET /v3/api-docs` | OpenAPI document | 200 `application/json`, OpenAPI 3.1.0, "Hello Speckit API", path `/hello` |

## Run it yourself

```
./gradlew bootRun
```

Then open:

- http://localhost:8080/hello
- http://localhost:8080/swagger-ui.html
- http://localhost:8080/v3/api-docs
- http://localhost:8080/actuator/health

To use another port: `./gradlew bootRun --args=--server.port=18457`.
