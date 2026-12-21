# Specification Analysis Report: Hello Speckit API

Scope: `spec.md`, `plan.md`, `tasks.md`, `data-model.md`, and the constitution (v1.1.0). Read-only analysis. `.specify/extensions.yml` has no `before_analyze` or `after_analyze` hooks. Java 21 appears in both `build.gradle` (line 14) and `ci.yml` (line 18).

## Findings

| ID | Category | Severity | Location(s) | Summary | Recommendation |
|----|----------|----------|-------------|---------|----------------|
| D1 | Constitution | HIGH | constitution I; plan.md Complexity Tracking (Java row), L13, L50; tasks.md T002/T003 | Principle I says MUST use the latest Java LTS supported by the Boot release. The plan pins Java 21 by an owner decision dated 2026-12-21 and records it as a deviation, which the Workflow section allows. The same row says Java 25 support in Boot 4.2.1 "was not verified", so the deviation has no verified justification. T002 and T003 still say "latest LTS" and contradict the plan. | Verify Java 25 support on Boot 4.2.1. Adopt 25 if supported, otherwise record the reason. Reword T002/T003 to "Java 21 (owner decision)". If 21 is to stay, amend the constitution outside this command. |
| D2 | Constitution | MEDIUM | constitution Technology Constraints ("Persistence: Spring Data JPA"); plan.md Complexity Tracking | JPA is omitted because there is no persistence. The deviation is documented. The constitution text reads as if JPA is required. | Amend the constitution to say "if persistence is needed" via `/speckit-constitution`. |
| D3 | Constitution | MEDIUM | constitution IV; plan.md Constitution Check row IV | Principle IV requires controller → service → repository. The repository layer is omitted and documented. Same class of issue as D2. | Amend Principle IV to make the repository layer conditional on persistence. |
| D4 | Constitution | MEDIUM | constitution VI ("failing workflow MUST block merge"); tasks.md T025 | Blocking merge needs a branch-protection repository setting. T025 only documents it in quickstart.md, and no task verifies it. | Add a manual verification checklist item. Note in the plan that code cannot enforce this. |
| D5 | Constitution | LOW | constitution II, V; plan.md dependencies | `spring-boot-starter-validation` is included although there is no input to validate. That works against YAGNI (Principle II). Principle V's validation rule is vacuously met. | Drop the dependency or justify it in Complexity Tracking. |
| C1 | Coverage | MEDIUM | spec AC-001-2-2; tasks.md T017; plan.md Test layout | AC-001-2-2 covers executing the endpoint from the Swagger UI. T017 checks the documented example and a direct GET. The Try-it-out step is manual. Constitution III requires an automated test per AC. | State that this AC is verified through the OpenAPI contract plus a manual quickstart step, or add a UI-level test. |
| C2 | Coverage | LOW | spec SC-001, SC-002, SC-004 | No task measures the response time (SC-001), discoverability (SC-002) or the 10-minute CI result (SC-004). | Accept them as informational targets, or add a latency assertion to `HelloControllerTest`. |
| C3 | Coverage | LOW | tasks.md T024 (unchecked) | The optional security-header task (C-09) is not done and nothing else covers it. | Record a skip decision or complete it. |
| I1 | Inconsistency | MEDIUM | plan.md Project Structure vs tasks.md | The plan's source tree omits files that tasks create: `config/OpenApiConfig.java`, `service/GreetingServiceTest.java`, `config/SecurityHeadersFilter.java` and `SecurityHeadersTest` (T024), and `.github/dependabot.yml`. The documentation tree omits `security.md`, `ux.md` and `context.md`. | Sync the plan's structure with the tasks. |
| I2 | Inconsistency | MEDIUM | tasks.md T019/T020/T022 `[P]` markers | T019, T020 and T022 all edit `CiWorkflowTest.java`. T019 and T022 are marked `[P]` and T022 is in the parallel example. T020 says it must follow T019. | Remove `[P]` from tasks that share a file. |
| I3 | Inconsistency | LOW | spec Clarifications (error format: type, title, status, detail) vs data-model.md and T006 (add `instance`) | The spec's error-format definition lacks `instance`, which the data model and tasks require. | Add `instance` to the spec clarification. |
| I4 | Inconsistency | LOW | spec FR-002 vs T006/T007 | FR-002 names unsupported methods and unknown paths. The tasks also implement and test a 500 handler, and the Clarifications mention 500. | Add 500 to FR-002. |
| I5 | Inconsistency | LOW | tasks.md "Note on response type" vs ux.md | The note says ux.md wireframes show `text/plain`. ux.md contains only "No screens". The note is stale. | Remove or reword the note. |
| U1 | Overlap | LOW | T007 vs T015, T014 | T007 already implements the 405 branch, so T015 is redundant and T014 may pass before T015. That conflicts with the Principle III fail-first rule. | Merge T015 into T007, or make T014 target behavior that is actually missing. |
| A1 | Ambiguity | LOW | spec SC-001 | "Normal operation" is undefined. | Define it or treat SC-001 as informational. |
| A2 | Ambiguity | LOW | plan.md Technical Context (Boot 4.2.1, Gradle 9.9.4, springdoc 3.3.0) | The versions are asserted. This analysis did not verify that they exist, are GA, or are compatible. | Confirm against start.spring.io and Maven Central. |

## Coverage Summary

| Requirement Key | Has Task? | Task IDs | Notes |
|---|---|---|---|
| FR-001 greeting endpoint | Yes | T010-T013 | |
| FR-002 error responses | Yes | T006, T007, T014, T015 | Tasks also cover 500, which the FR does not name (I4). |
| FR-003 interactive docs | Yes | T016-T018 | The UI step is manual (C1). |
| FR-004 health | Yes | T008, T009 | |
| FR-005 single-command build | Yes | T003-T005, T026 | |
| FR-006 CI pipeline | Yes | T019-T023 | |
| SC-003 clean-checkout build | Yes | T005, T026 | |
| SC-004 CI result in 10 minutes | Partial | T021 | Time is not asserted (C2). |

All six ACs map to at least one test task: AC-001-1-1 → T010/T011, AC-001-1-2 → T014, AC-001-2-1 → T016, AC-001-2-2 → T017 (partial, C1), AC-001-3-1 → T019/T022, AC-001-3-2 → T020.

## Constrained-Field Coverage

| Field | Canonical Location | Implementing Task IDs | Notes |
|---|---|---|---|
| `Greeting.message` | data-model.md:L6 | T010, T012 (both cite data-model.md `Greeting.message`) | Constant `"Hello Speckit"`. The task-stated value matches the data model. No conflicts. |

The error fields (`type`, `title`, `status`, `detail`, `instance`) carry no constraints beyond their names, so no constraint checks apply.

## Constitution Alignment Issues

- D1 (Principle I): Java 21 deviates from "latest LTS". The deviation is documented as an owner decision, but its justification is unverified. T002/T003 still say "latest LTS".
- D2, D3: documented deviations (no JPA, no repository layer). The constitution text should be amended.
- D4 (Principle VI): merge blocking depends on a repository setting that no task verifies.
- D5 (Principles II and V): the validation dependency is unused.
- Principles III and VI are otherwise satisfied in the plan and tasks (wrapper, push and PR triggers, least privilege, caching, action pinning, tests first).

## Unmapped Tasks

None. T001, T002, T025 and T027 are supporting tasks that map to the security controls (C-xx) rather than to FRs.

## Metrics

- Total requirements: 8 (6 FR, plus SC-003 and SC-004 as buildable)
- Total tasks: 28 (27 checked, T024 optional and unchecked)
- Coverage: 100% of requirements have at least one task (SC-004 partial)
- Ambiguity count: 2 (A1, A2)
- Duplication/overlap count: 1 (U1)
- Critical issues: 0 (D1 is documented as an owner-decided deviation, rated HIGH)
- Total findings: 16

## Next Actions

- No CRITICAL issues. Implementation can proceed, but resolve D1 first: verify Java 25 support, or keep Java 21 and amend the constitution and T002/T003.
- Run `/speckit-plan` to sync the structure (I1) and decide on the validation dependency (D5).
- Edit tasks.md to fix the `[P]` markers (I2), merge T015 into T007 (U1), reword T002/T003 (D1) and drop the stale note (I5).
- Update the spec for `instance` and 500 (I3, I4), and settle the AC-001-2-2 verification approach (C1).
- Run `/speckit-constitution` for D2 and D3.
