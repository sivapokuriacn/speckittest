# Transactions: speckittest

> Run-time: the usual path of a business transaction across this app and its peers, with typical timings. Correlation IDs may be cited as evidence; no payload values, user identifiers or personal data.
> Every entry needs `- Source:` and `- Date: YYYY-MM-DD`. Optional: `- Status: active|stale|retired` and `- Verify:` rules (`path-exists <path>`, `file-contains <path> :: <text>`, `endpoint GET /path`)
> that `memory.mjs stale` re-checks. Entries are added only after human approval (gate sdlc-approve-memory) or by hand in a commit.
> Never write secrets, tokens or personal data here (`memory.mjs check` rejects them).
>
> Required fields: `- Name:` `- Environment:` `- Path:` `- Typical:` `- Samples:`. Path: hops in order, for example `POST /orders -> orders.v1 topic -> billing-app`. Typical: per-hop timings. A redacted shape (field names and types, no values) may be described in the text.

