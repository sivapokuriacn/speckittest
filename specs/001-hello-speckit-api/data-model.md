# Data Model: Hello Speckit API

No persistence. One transient value object:

**Greeting** (Java `record Greeting(String message)`)
- `message`: string, constant `"Hello Speckit"` produced by `GreetingService`.
- No validation (no input), no relationships, no state transitions.

**Error** (Spring `ProblemDetail`, RFC 9457): `type`, `title`, `status`, `detail`, `instance`; used for 404, 405, 500.
