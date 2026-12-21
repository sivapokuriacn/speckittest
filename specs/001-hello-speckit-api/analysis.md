# Specification Analysis Report: Hello Speckit API

Scope: spec.md, plan.md, tasks.md, data-model.md, constitution v1.1.0. Read-only analysis. No `before_analyze` or `after_analyze` hooks are registered in `.specify/extensions.yml`.

## Findings

| ID | Category | Severity | Location(s) | Summary | Recommendation |
|----|----------|----------|-------------|---------|----------------|
| D1 | Constitution | CRITICAL | constitution.md Principle I; plan.md L13, L50, L122; tasks.md T003 | Principle I says the project MUST use the latest Java LTS supported by Boot. The plan uses Java 21 and notes that Java 25 support in Boot 4.2.1 "was not verified". The deviation is documented in Complexity Tracking and the owner approved it, but the constitution was not amended and the plan still marks Principle I as "PASS (justified)". | Either verify Java 25 on Boot 4.2.1 and move `build.gradle`, `ci.yml` and T003 to it, or amend the constitution in a separate explicit update. Re-label the plan's Principle I status as a deviation, not PASS. |
| D2 | Constitution | HIGH | constitution.md VI; plan.md L55; tasks.md T025 | Principle VI says a failing workflow MUST block merge. Only T025 covers this, and it only documents branch protection (a repository setting) in quickstart.md. No task configures or verifies it. | Add a task or checklist item to confirm the `CI` status check is required on the default branch. State in the plan that this is a manual setting. |
| D3 | Constitution | MEDIUM | constitution.md II, V; plan.md L15 | `spring-boot-starter-validation` is a planned dependency, but the plan says there is no input to validate. This contradicts Principle II (no dependency without a current need). Principle V (validate input at boundaries) is vacuous here. | Drop the starter from T003 and the plan, or justify it in Complexity Tracking. |
| C1 | Coverage | MEDIUM | spec.md SC-001, SC-002, SC-004; tasks.md | No task measures or verifies SC-001 (under 1 s), SC-002 (docs usable in under 2 min) or SC-004 (pipeline result within 10 min). T021 and T026 only partly touch them. | Mark them as verified manually in quickstart.md. Optionally add a response-time assertion to `HelloControllerTest`. |
| C2 | Coverage | MEDIUM | spec.md AC-001-2-2; plan.md L110; tasks.md T017 | AC-001-2-2 ("executing from the docs page displays the response") is covered only by checking the OpenAPI example. The Swagger UI "Try it out" action is not automatically tested. | Accept this as a documented limit, or add a note in T017 and quickstart.md that the UI step is manual. |
| C3 | Coverage | LOW | tasks.md T024 | T024 (security headers, C-09) is optional and unchecked. It maps to no spec requirement. | Decide to do it or drop it, so the task list has no open item. |
| I1 | Inconsistency | MEDIUM | plan.md L76-94; tasks.md T010, T018, T024 | The plan's source tree omits files that tasks create: `service/GreetingServiceTest.java`, `config/OpenApiConfig.java` and `config/SecurityHeadersFilter.java` (T024, optional). | Update the plan's project structure to match tasks.md. |
| I2 | Inconsistency | MEDIUM | tasks.md T007 vs T014/T015 | T007 already implements the 405 handler ("404, 405 and 500"). T014 then says its test "fails until T015", and T015 asks only to "ensure" the same branch. The 405 test may pass before T015, which breaks the test-first rule (Principle III), and T015 duplicates T007. | Move the 405 handling out of T007 into T015, or merge T014/T015 into the foundational phase. |
| I3 | Inconsistency | LOW | spec.md L116 vs data-model.md L9, tasks.md T006 | The spec's error format lists type, title, status and detail. The plan, data model and T006 also require `instance`. | Add `instance` to the spec's Clarification, or note it as an extension. |
| I4 | Inconsistency | LOW | tasks.md L18 vs ux.md | ux.md shows `text/plain` for `/hello`, but the spec and plan say JSON. tasks.md notes this and follows JSON. | Fix ux.md so the artifacts agree. |
| I5 | Inconsistency | LOW | spec.md L105 vs working tree | The spec puts deployment out of scope, but untracked `deploy/`, `deploy-local.mjs` and `deploy-config.mjs` exist in the working tree. They are not in tasks.md. | Confirm they belong to the SDLC extension and not this feature. Keep them out of this feature's commit. |
| A1 | Ambiguity | LOW | tasks.md T002, T003, T021; plan.md L13 | Versions (Boot 4.2.1, Gradle 9.9.4, springdoc 3.3.0) are fixed in the plan, while T002 looks them up "latest GA" at implementation time. The two could disagree. | Treat T002 as verifying the plan's pins, or update the plan to the T002 result. |
| A2 | Ambiguity | LOW | spec.md SC-001, SC-003 | "100% of requests in normal operation" and "100% of the time on a healthy codebase" cannot be tested. | Rephrase as testable statements, for example "the build passes from a clean checkout". |

No unresolved TODO or placeholder text was found. No duplicate requirements were found.

## Coverage Summary

| Requirement Key | Has Task? | Task IDs | Notes |
|---|---|---|---|
| FR-001 greeting endpoint | Yes | T010-T013 | |
| FR-002 structured errors | Yes | T006, T007, T014, T015 | See I2 |
| FR-003 interactive docs | Yes | T016-T018 | See C2 |
| FR-004 health | Yes | T008, T009 | |
| FR-005 single-command build | Yes | T003-T005, T026 | |
| FR-006 CI pipeline | Yes | T019-T023 | See D2 |
| SC-001 response under 1 s | No | none | See C1 |
| SC-002 docs usable in 2 min | No | none | See C1 |
| SC-003 clean build | Yes | T005, T026 | |
| SC-004 pipeline result within 10 min | Partial | T021 | See C1 |

Acceptance criteria: all six (AC-001-1-1 to AC-001-3-2) are named in test tasks, per the Test-to-AC map in tasks.md.

## Constrained-Field Coverage

| Field | Canonical Location | Implementing Task IDs | Coverage / Consistency Notes |
|---|---|---|---|
| `Greeting.message` | data-model.md L6 | T010, T012 (both cite data-model.md `Greeting.message`) | Covered. The constant `"Hello Speckit"` is consistent across spec, plan and tasks. |
| `Error` (ProblemDetail): `type`, `title`, `status`, `detail`, `instance` | data-model.md L9 | T006, T007 | The tasks state the fields but do not cite data-model.md. These are standard framework fields with no custom constraints, so this is informational only. See I3. |

## Constitution Alignment Issues

- Principle I: Java 21 instead of the latest LTS (D1, CRITICAL, documented waiver but no amendment).
- Principle VI: merge-blocking is only documented (D2).
- Principle II: unused validation starter (D3).
- Principle IV and the JPA constraint: the missing repository layer and the missing JPA are justified in Complexity Tracking, which Governance allows. No finding.

## Unmapped Tasks

- T024 (optional) maps to no requirement. It maps only to security control C-09.
- T001, T002 and T027 map to security controls (security.md), not to FR or SC items. This is acceptable.

## Metrics

- Total requirements: 6 FR + 4 SC = 10 (6 acceptance criteria tracked separately)
- Total tasks: 28 (27 checked, T024 optional and open)
- Coverage (requirements with at least one task): 7/10 = 70% (100% of FRs, 100% of ACs)
- Ambiguity count: 2
- Duplication count: 0
- Critical issues count: 1

## Next Actions

- Resolve D1 before `/speckit-implement` or any release: verify Java 25 on Boot 4.2.1 and switch, or amend the constitution in a separate update. The owner decision on 2026-12-21 is recorded, but the constitution still reads MUST.
- Address D2 (branch protection) and I2 (a test-first ordering problem) in tasks.md.
- The remaining items are MEDIUM or LOW and do not block progress. Improve them with a manual edit of plan.md (I1, D3) and spec.md (I3, A2).

No remediation edits were applied. This run is unattended, so none were offered.
