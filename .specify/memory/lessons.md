# Lessons: speckittest

> What went wrong or surprised us, the fix, and the regression test that guards it.
> Every entry needs `- Source:` and `- Date: YYYY-MM-DD`. Optional: `- Status: active|stale|retired` and `- Verify:` rules (`path-exists <path>`, `file-contains <path> :: <text>`, `endpoint GET /path`)
> that `memory.mjs stale` re-checks. Entries are added only after human approval (gate sdlc-approve-memory) or by hand in a commit.
> Never write secrets, tokens or personal data here (`memory.mjs check` rejects them).

### CI workflow must be copied in by a person
- Source: specs/001-hello-speckit-api/reviews.md
- Date: 2026-12-22
- Verify: path-exists .github/workflows/ci.yml
- Status: active
- Approved: 2026-12-22 (gate sdlc-approve-memory, feature 001-hello-speckit-api)
Claude does not write under `.github/workflows/`, so the first build had no CI and CiWorkflowTest failed with NoSuchFileException. The draft goes in `specs/<feature>/ci/ci.yml` and a person copies it to `.github/workflows/ci.yml`. CiWorkflowTest guards its presence. Check it exists before running review.
