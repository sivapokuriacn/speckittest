<!--
Sync Impact Report (temporary; remove before commit)
- Version change: 1.0.0 → 1.1.0
- Modified principles: none renamed; I (Latest Stable Platform) now references Gradle pinning
- Added sections: VI. Automated Build and CI (Gradle + GitHub Actions)
- Removed sections: none
- Resolved TODOs: TODO(BUILD_TOOL) → Gradle chosen
- Deferred items:
  - Exact Java/Spring Boot/Gradle version numbers intentionally not hardcoded; pinned in the
    build file and Gradle wrapper at first /speckit-plan.
-->
# Speckittest Constitution

## Core Principles

### I. Latest Stable Platform
The project MUST use the latest stable (GA) Spring Boot release and the latest Java LTS release
supported by it. Milestone, RC, and snapshot versions MUST NOT be used. Exact versions MUST be
pinned in the Gradle build files (Java via a toolchain), and deprecated Spring APIs MUST NOT be
introduced.
Rationale: staying current minimizes security exposure and avoids costly migrations later.

### II. Simplicity First
This is a small project. Prefer Spring Boot defaults and starters over custom configuration.
Do not add a layer, module, or dependency without a concrete current need (YAGNI). Any added
complexity MUST be justified in the plan.

### III. Test-First (NON-NEGOTIABLE)
Tests MUST be written before implementation and MUST fail before the code that satisfies them is
written. Every acceptance criterion in a spec MUST map to at least one automated test.
Service logic uses JUnit 5; HTTP behavior uses Spring's test support (`@SpringBootTest` /
`@WebMvcTest`).

### IV. Layered, Clean Code
Code MUST follow controller → service → repository separation. Controllers handle HTTP only and
contain no business logic. Use constructor injection (no field injection) and DTOs/records at API
boundaries; JPA entities MUST NOT be exposed directly.

### V. Secure and Observable by Default
Input MUST be validated (Bean Validation) at API boundaries. Secrets MUST NOT be committed;
configuration comes from environment or profile files (in CI, from GitHub Actions secrets).
Errors MUST return consistent problem-detail responses, and logging MUST use SLF4J with no
sensitive data logged. Expose health via Spring Boot Actuator.

### VI. Automated Build and CI
Gradle is the sole build tool, and the Gradle wrapper (`gradlew`) MUST be checked in and used for
every build and test run, locally and in CI. A GitHub Actions workflow under
`.github/workflows/` MUST run `./gradlew build` (compile, tests, and checks) on every push and
pull request, using the same Java version as the build. Workflows MUST use the Gradle wrapper,
pin third-party actions to a released major version or commit SHA, request least-privilege
`permissions`, and cache Gradle dependencies. A failing workflow MUST block merge.
Rationale: one reproducible build path keeps local and CI results identical and enforces the
test-first rule automatically.

## Technology Constraints

- Language/framework: Java (latest LTS) with Spring Boot (latest stable).
- Build: single-module Gradle project (Groovy or Kotlin DSL) with the wrapper checked in.
- CI: GitHub Actions is the only CI system.
- Persistence: Spring Data JPA; use an in-memory database for tests unless a spec requires
  otherwise.
- Dependencies MUST come from Maven Central (or the Gradle Plugin Portal for plugins) and be kept
  up to date.

## Development Workflow

- Work follows the Spec Kit flow: specify → plan → tasks → implement.
- The build and all tests MUST pass (`./gradlew build` locally and the GitHub Actions run) before
  a change is considered complete.
- Changes are reviewed against this constitution; deviations MUST be documented in the plan's
  complexity notes.
- Commits are small and focused with descriptive messages.

## Governance

This constitution supersedes other practices. Amendments require a documented change to this
file, a version bump, and an update to any affected plans or tasks. Versioning follows semantic
versioning: MAJOR for incompatible principle removals or redefinitions, MINOR for added or
materially expanded principles, PATCH for clarifications. All reviews MUST verify compliance with
these principles.

**Version**: 1.1.0 | **Ratified**: 2026-12-19 | **Last Amended**: 2026-12-19
