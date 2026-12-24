# Patterns: speckittest

> Run-time: recurring behaviours seen in production, each with its signature and what it usually means. Counts and timings only.
> Every entry needs `- Source:` and `- Date: YYYY-MM-DD`. Optional: `- Status: active|stale|retired` and `- Verify:` rules (`path-exists <path>`, `file-contains <path> :: <text>`, `endpoint GET /path`)
> that `memory.mjs stale` re-checks. Entries are added only after human approval (gate sdlc-approve-memory) or by hand in a commit.
> Never write secrets, tokens or personal data here (`memory.mjs check` rejects them).
>
> Required fields: `- Signature:` `- Environment:` `- Window:` `- Seen:`. Signature: how to recognise it (metric, endpoint, normalised error class). Seen: how often in the Window.

