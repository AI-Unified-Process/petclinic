# AIUP PetClinic

A demo project accompanying a talk on **Spec-Driven Development with the AI Unified Process (AIUP)**.

It revisits the classic [Spring PetClinic](https://github.com/spring-projects/spring-petclinic) sample, but built from
the ground up using specifications first — use cases, an entity model, and UI flows — and then letting AI assistants
implement the code against those specs.

## AI Unified Process

Spec-Driven Development (SDD) flips the usual "prompt and pray" workflow on its head. Instead of asking an AI to produce
code from a one-line request, you invest upfront in a precise, machine-readable specification of what the system should
do. The AI then works *against* that spec — generating code, tests, and documentation that can be verified against a
stable source of truth.

The [**AI Unified Process (AIUP)**](https://unifiedprocess.ai/) is a lightweight adaptation of the Unified Process for
AI-assisted development. It keeps the artifacts that matter — use cases, domain models, architectural decisions — and
drops the ceremony that doesn't. The result is a workflow where humans stay in charge of *intent* and AI handles the
mechanical translation to code.

This repository is the running example used in the talk.

## Branches

The repository has two branches, marking the beginning and the end of the demo.

| Branch  | Description                                                                                                                                                              |
|---------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `start` | The state right after reverse-engineering the original Spring PetClinic. All ten use cases are specified in [`docs/`](docs/), but only UC-001 (welcome page) is built. **This is where the live demo begins.** |
| `main`  | The end state: every use case implemented against those specifications, covered by server-side view tests and a Playwright end-to-end journey.                            |

`main` began as a single commit on top of `start`. Both branches have moved on since (dependency updates and
fixes), so compare the source trees to see what the demo built:

```bash
git diff start main -- src docs
```

To follow along yourself, start from the beginning:

```bash
git switch start
```

Or create your own branch from it and let your AI assistant implement the remaining use cases:

```bash
git switch -c my-experiment start
```

## Stack

- **Java 25**
- **Spring Boot 4.1**
- **Vaadin 25.2** — UI
- **jOOQ** — type-safe SQL
- **Flyway** — database migrations
- **PostgreSQL** (via Testcontainers for tests and for jOOQ code generation)

## Specs

The specifications that drive the implementation live in [`docs/`](docs/) and are the source of truth — when the code
and a use case disagree, the use case wins:

On this branch Gherkin is the only specification format. Every scenario runs against the application with
`./mvnw test -Dtest=FeaturesTest`; the step definitions are in `src/test/java/.../features`.

- [`docs/vision.feature`](docs/vision.feature) — the problem and the goals
- [`docs/requirements.feature`](docs/requirements.feature) — functional requirements
- [`docs/quality.feature`](docs/quality.feature) — non-functional requirements and constraints
- [`docs/entity_model.feature`](docs/entity_model.feature) — the domain model, compared with the schema
- [`docs/processes.feature`](docs/processes.feature) — the business processes
- [`docs/use_cases/`](docs/use_cases) — one specification per use case
- [`docs/test_cases/`](docs/test_cases) — end-to-end journeys spanning several use cases
- [`docs/architecture/`](docs/architecture) — the 4+1 views (logical, process, development, physical), the code and
  test conventions the generated code must follow, and the ADRs behind them

The link between specs and code is enforced by tests, the *sensors*: `UseCaseTraceabilityTest` checks that every
`@UseCase` annotation points at a use case, flow, and business rule that really exists, `TestCaseTraceabilityTest` does
the same for the test cases, `BusinessRuleTraceabilityTest` keeps the shared business rules and the use cases that
reference them in agreement, and `RequirementTraceabilityTest` does the same for the requirements. Together with the
ArchUnit rules in `ArchitectureTest` and `TestLayerConventionsTest` they run in seconds, without Docker:
`./mvnw -q test -Dgroups=sensor`. What each sensor checks is in
[`docs/architecture/testing.md`](docs/architecture/testing.md#the-traceability-sensors), and how they fit into the
harness is in [`docs/architecture/README.md`](docs/architecture/README.md#the-harness) and
[ADR-007](docs/architecture/decisions/ADR-007-traceability-sensors.md).

The guardrails an AI coding agent works under are part of the repository too: the Claude Code hooks in
[`.claude/`](.claude) refuse to end a turn while changed code or specs are unverified, and
[ADR-010](docs/architecture/decisions/ADR-010-hooks-guard-the-session.md) explains why that is a hook and not a test.

## Running locally

Docker must be running — Testcontainers provides PostgreSQL for the application, the tests, and jOOQ code generation.

```bash
./mvnw spring-boot:test-run
```

The application is then available at <http://localhost:8080>.

## Tests

```bash
./mvnw test     # server-side Vaadin view tests and the traceability sensors (*Test)
./mvnw verify   # additionally runs the Playwright browser tests (*IT)
```

## Structure

```
docs/       — specifications (the source of truth)
src/main/   — implementation derived from the specs
src/test/   — tests verifying the implementation against the specs
```

## License

Licensed under the [Apache License, Version 2.0](LICENSE).
