# Baselines: speckittest

> Run-time: the normal range of a metric per endpoint or integration, summarised from monitor observations (never from payloads).
> Every entry needs `- Source:` and `- Date: YYYY-MM-DD`. Optional: `- Status: active|stale|retired` and `- Verify:` rules (`path-exists <path>`, `file-contains <path> :: <text>`, `endpoint GET /path`)
> that `memory.mjs stale` re-checks. Entries are added only after human approval (gate sdlc-approve-memory) or by hand in a commit.
> Never write secrets, tokens or personal data here (`memory.mjs check` rejects them).
>
> Required fields: `- Subject:` `- Metric:` `- Environment:` `- Window:` `- Samples:` `- Normal:`. Subject: endpoint or integration. Metric: latency p95, error rate, volume, lag. Window: for example 14d, weekday 09:00-10:00.
> Samples must be at least 30 (or mark `- Confidence: low`). Normal: the range, with its unit.

