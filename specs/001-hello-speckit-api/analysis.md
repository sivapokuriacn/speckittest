## Specification Analysis Report

Feature: 001-hello-speckit-api. Artifacts: spec.md, plan.md, tasks.md, data-model.md, constitution v1.1.0. Read-only analysis. Hooks: `.specify/extensions.yml` registers only `after_tasks` and `after_implement` AC-gate hooks. There are no `before_analyze` or `after_analyze` hooks.

| ID | Category | Severity | Location(s) | Summary | Recommendation |
|----|----------|----------|-------------|---------|----------------|
| C1 | Constitution | CRITICAL | tasks.md T029, T030 (L106-107); constitution III | Principle III (Test-First, NON-NEGOTIABLE) requires tests written first and failing before the code. Phase 7 inverts this. T030 (WAR switch) was done first. T029's test was added afterwards, and its text says it was to "confirm it passes against the existing change". It can never have failed first. T029 is now marked `[X]` on a pass-only run. | Record the test-first breach explicitly in plan.md Complexity Tracking. Or prove the test fails against the pre-WAR (jar) code. |
| C2 | Constitution | HIGH | plan.md L122; constitution I | Principle I says the latest Java LTS MUST be used. The plan keeps Java 21 because Java 25 support in Boot 4.2.1 "was not verified". The deviation is documented, but the stated reason is an unverified assumption, not a known blocker. | Verify Java 25 against Boot 4.2.1, then move to 25 or record a concrete blocker. |
| C3 | Constitution | MEDIUM | plan.md L41, L120-121; constitution IV and Technology Constraints | The layered rule (controller → service → repository) and the Spring Data JPA constraint are not met. Both are documented in Complexity Tracking, so Development Workflow is satisfied. | Amend the constitution (separate change) for persistence-free services. |
| C4 | Constitution | MEDIUM | constitution VI ("A failing workflow MUST block merge"); tasks.md T025 | Blocking merge is a GitHub branch-protection setting. The only task is documentation in quickstart.md. Nothing verifies or configures it. | Keep T025 and add a manual verification note. |
| C5 | Constitution | LOW | constitution II; plan.md L15; tasks.md T003 | `spring-boot-starter-validation` is added with no input to validate. This is an unused dependency, against YAGNI. | Drop it or justify it in Complexity Tracking. |
| F2 | Inconsistency | HIGH | spec.md Assumptions L105 vs plan.md L123, tasks.md Phase 7 | The spec says deployment and hosting are out of scope. The plan and tasks now add WAR packaging, a Tomcat 11 image, `deploy/Dockerfile`, an ECS target and `packaging=war`. No FR or AC backs Phase 7. T029 borrows AC-001-1-1 and AC-001-2-1 for a packaging concern. | Amend spec.md with a packaging or deployment requirement, and map T029 and T030 to it. |
| D1 | Coverage | MEDIUM | spec.md FR-004, Edge Cases L71 | FR-004 (health) has no user story or AC ID. It appears only as an edge case, so the AC gate does not enforce it. T008 and T009 exist. | Add an AC ID (for example AC-001-1-3), or accept edge-case coverage. |
| D2 | Coverage | MEDIUM | spec.md FR-005; tasks.md T005, T026 | FR-005 (one repeatable build command) and the clean-checkout edge case have no AC and no automated test. T026 checks them by hand. | State that the CI run (AC-001-3-1) covers this, or add an AC. |
| D3 | Coverage | LOW | spec.md SC-001, SC-002 | The under-1-second and under-2-minute outcomes have no measuring task. SC-001 is met trivially. SC-002 is a manual usability outcome. | Note both as verified manually. |
| D4 | Coverage | MEDIUM | tasks.md T017; spec.md AC-001-2-2 | AC-001-2-2 asks for executing the endpoint from the docs page. T017 checks only the OpenAPI example and a direct GET. The UI "Try it out" step is manual. | Document the manual step as accepted, or add a browser-level check. |
| E1 | Ambiguity | MEDIUM | spec.md SC-001 "normal operation", SC-003 "100% of the time", SC-004 "within 10 minutes" | The terms are vague or untestable. "Normal operation" is undefined. "100% of the time" cannot be tested. CI duration depends on runner availability. | Define conditions, and reword SC-003 and SC-004 as targets. |
| F1 | Inconsistency | MEDIUM | tasks.md L18 vs ux.md wireframes | ux.md shows `text/plain`, while spec and plan say JSON. tasks.md resolves this with a note, but ux.md is still unaligned. | Update ux.md to the JSON response. |
| F3 | Inconsistency | MEDIUM | tasks.md T003, T005 vs T030 | T003 and T005 describe an executable-jar build. Phase 7 says it supersedes them, but T003 and T005 are not annotated. | Add a "superseded by T030" note to T003 and T005. |
| F4 | Inconsistency | LOW | plan.md Project Structure vs tasks.md | The plan tree omits files that exist: `config/OpenApiConfig.java`, `service/GreetingServiceTest.java`, `ops/WarPackagingTest.java`, `.github/dependabot.yml`, `deploy/Dockerfile`. It also omits the optional `config/SecurityHeadersFilter.java` from T024. | Refresh the plan tree. |
| F5 | Inconsistency | LOW | spec.md Clarifications L116 vs tasks.md T006 | The spec lists the error fields type, title, status, detail. The tasks, plan and data-model also include `instance`. | Add `instance` to the spec clarification. |
| G1 | Unmapped task | LOW | tasks.md T024 (optional, unchecked), T027, T028 | T024 is an optional task left open. T027 and T028 are cross-cutting gates with no FR. | Decide whether T024 is in scope, or drop it. |

### Coverage Summary

Buildable requirements only: FR-001 to FR-006, plus the buildable success criteria SC-003 and SC-004.

| Requirement Key | Has Task? | Task IDs | Notes |
|---|---|---|---|
| FR-001 greeting endpoint | Yes | T010-T013, T029, T030 | AC-001-1-1 |
| FR-002 structured errors | Yes | T006, T007, T014, T015 | AC-001-1-2; 404 and 500 are edge cases only |
| FR-003 interactive docs | Yes | T016-T018, T029 | AC-001-2-1, AC-001-2-2 (see D4) |
| FR-004 health | Yes | T008, T009 | No AC ID (D1) |
| FR-005 single build command | Yes | T003-T005, T026 | No automated test of its own (D2) |
| FR-006 CI pipeline | Yes | T019-T023 | AC-001-3-1, AC-001-3-2 |
| SC-003 clean-checkout build | Yes | T005, T026 | Manual verification |
| SC-004 CI result in 10 min | Yes | T021 | Timing is not asserted |

### Constrained-Field Coverage

| Field | Canonical Location | Implementing Task IDs | Notes |
|---|---|---|---|
| `Greeting.message` | data-model.md L6 | T010, T012 | Constant "Hello Speckit". The tasks cite data-model.md for this field, with no contradiction. |
| `Error` (ProblemDetail) fields | data-model.md L9 | T006, T007 | No length or required-field constraints. T006 lists `instance`, consistent with data-model.md. |

### Constitution Alignment Issues

- Principle III (CRITICAL): the T029 and T030 ordering (C1).
- Principle I (HIGH): the Java 21 deviation rests on an unverified assumption (C2).
- Principles II, IV, VI and Technology Constraints: documented deviations or gaps (C3, C4, C5).

### Unmapped Tasks

T024, T027 and T028 have no FR mapping (cross-cutting). T029 and T030 map to no requirement (see F2).

### Metrics

- Total requirements: 8 (6 FR plus 2 buildable SC)
- Total tasks: 30 (29 checked; only the optional T024 is open)
- Coverage (requirements with at least one task): 100%
- Ambiguity count: 1 (E1)
- Duplication count: 0
- Critical issues: 1
- High issues: 2
- Medium issues: 8
- Low issues: 5

### Next Actions

- Resolve CRITICAL C1 before accepting the Phase 7 packaging change. Show that the T029 test fails against the pre-WAR code, or record the exception in plan.md.
- Resolve F2: run `/speckit-specify` to refine spec.md so it covers WAR packaging and deployment, then re-map T029 and T030.
- Verify Java 25 support (C2), or record a concrete blocker in plan.md.
- Manually edit tasks.md to annotate T003 and T005 as superseded (F3). Edit ux.md for the JSON response (F1).
- The remaining items are MEDIUM or LOW and are not blocking.

No remediation edits were applied, because this run is read-only.
