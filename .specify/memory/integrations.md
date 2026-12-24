# Integrations: speckittest

> One entry per inbound or outbound integration. Peers are derived from this catalog.
> Every entry needs `- Source:` and `- Date: YYYY-MM-DD`. Optional: `- Status: active|stale|retired` and `- Verify:` rules (`path-exists <path>`, `file-contains <path> :: <text>`, `endpoint GET /path`)
> that `memory.mjs stale` re-checks. Entries are added only after human approval (gate sdlc-approve-memory) or by hand in a commit.
> Never write secrets, tokens or personal data here (`memory.mjs check` rejects them).
>
> Required fields per entry: `- Direction:` `- Type:` `- Endpoint:` `- Contract:` `- Peer:` `- Delivery:` `- Health:` `- Criticality:` `- Owner:`
> Direction: inbound|outbound. Type: REST|Kafka|MQ|DB|other. Endpoint: URL, topic or queue. Contract: OpenAPI, AsyncAPI, or schema-registry subject and version.
> Delivery: ordering, retries, DLQ, idempotency. Health: the signals that show it is healthy. Criticality: low|medium|high|critical.

