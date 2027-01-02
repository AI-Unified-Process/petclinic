# CLAUDE.md

Guidance for Claude Code when working in this repository.

## Project purpose

Demo for a talk on **Spec-Driven Development with the AI Unified Process
(AIUP)**. Re-implements the classic Spring PetClinic by writing the specs
first (`docs/`) and generating code against them.

**`docs/` is the source of truth, not the code.** When asked to implement
something, read the relevant spec first:

**The specification is Gherkin, and only Gherkin.** Every scenario runs against
the application (`FeaturesTest`, step definitions in the test package
`features`). Ids, status, requirements, and priority are tags.

- `docs/vision.feature`, `docs/requirements.feature`, `docs/quality.feature` —
  the vision, the functional requirements, the NFRs and constraints.
- `docs/entity_model.feature` — one table of attributes per entity, compared
  with the migrated schema.
- `docs/use_cases/UC-NNN-*.feature` — one file per use case. The main success
  scenario, one or more scenarios per alternative flow (`A1: <flow> - <variant>`),
  and one `Rule: BR-NNN: <name>` per business rule.
  UI flows, field labels, and navigation come from these.
  Business rules are numbered per use case. A rule several use cases share
  is stated once, in the use case that introduced it, and cited by the others
  as `UC-NNN BR-NNN`, so follow the citation before implementing that rule.
  **No business rule belongs in `docs/architecture/`**.
- `docs/processes.feature` — the business processes as text, one rule per
  process with its paths.
- `docs/test_cases/TC-NNN-*.feature` — end-to-end journeys spanning several use
  cases; each is verified by a Playwright `TC<NNN><Name>IT`.
- `docs/architecture/` — the 4+1 views (logical, process, development,
  physical), the code and test conventions, and the ADRs behind them. The use
  cases say *what*, these say *how it is built*;
  [`docs/architecture/README.md`](docs/architecture/README.md) says which
  document answers which question.

Four sensors (`./mvnw test`) enforce the links between the documents and the
code: `UseCaseTraceabilityTest`, `TestCaseTraceabilityTest`,
`BusinessRuleTraceabilityTest` — between the business rules of the use cases
and the rules and requirements they cite — and `RequirementTraceabilityTest`, between
the requirements in `docs/requirements.feature` and `docs/quality.feature` and the
tags of every use case.
Because of the first two a `@status:` tag (`Done`/`Tested` on a use case,
`Automated` on a test case) is an assertion that switches the sensor on, not a
label — run
`aiup-core:use-case-coverage UC-NNN` (or `aiup-core:test-case-coverage TC-NNN`)
first; the hooks refuse a status set without it. What each sensor checks is in
[`docs/architecture/testing.md`](docs/architecture/testing.md#the-traceability-sensors).

If a use case and the code disagree, the use case wins unless the user says
otherwise.

## Stack

**Java 25**, **Spring Boot 4.1.1**, **Vaadin Flow 25.2**, **jOOQ** on
**PostgreSQL**, schema owned by **Flyway**, **Testcontainers** for tests and for
jOOQ code generation. Application code lives under
`ai.unifiedprocess.petclinic`, package by feature; generated jOOQ sources under
`ai.unifiedprocess.demo.petclinic.database` (the extra `demo` segment is
deliberate).

The full table, with the decisions behind each choice, is in
[`docs/architecture/development.md`](docs/architecture/development.md#technology-stack).

## Commands

```bash
# Run the app locally (Testcontainers-backed Postgres via TestPetclinicApplication)
./mvnw spring-boot:test-run

# Regenerate jOOQ sources after changing a Flyway migration
./mvnw generate-sources

# Unit / server-side tests: Surefire runs every *Test class
# (browserless Vaadin view tests, UC<NNN><Name>Test, the ArchUnit rules in
# ArchitectureTest and TestLayerConventionsTest, and the four traceability sensors)
./mvnw test

# Only the sensors (ArchitectureTest, TestLayerConventionsTest and the four
# traceability sensors): seconds, no Docker. The run the Stop hook asks for.
./mvnw -q test -Dgroups=sensor

# Run a single *Test class / method
./mvnw test -Dtest=UC004FindOwnersByLastNameTest
./mvnw test -Dtest=UC004FindOwnersByLastNameTest#singleMatchNavigatesDirectlyToDetails

# Integration tests: Failsafe runs every *IT class in the verify phase
# (Playwright browser tests, UC<NNN><Name>IT / TC<NNN><Name>IT).
# verify also runs jOOQ codegen, the frontend build, and all *Test first,
# and writes the merged coverage report SonarQube reads.
./mvnw verify

# Run a single *IT class
./mvnw verify -Dit.test=TC003VisitBookedForNewCustomerIT
./mvnw verify -Dit.test=TC003VisitBookedForNewCustomerIT -Dheadless=false   # watch the browser
```

Test class suffix decides the phase: `*Test` → `test` (Surefire),
`*IT` → `verify` (Failsafe). Never name a browserless test `*IT` or a
Playwright test `*Test` — `TestLayerConventionsTest` fails the build if you do,
because the wrong suffix makes a test silently never run.

Docker must be running for `test`, `verify`, and `generate-sources` — but not
for `test -Dgroups=sensor`, once the generated sources exist. **If
you add or change a migration, jOOQ classes won't update until you re-run
`generate-sources` (or any later phase).**

## Coverage

Coverage spans **both** test layers and the two JaCoCo reports are merged, so a
line reached only by a Playwright `*IT` counts as covered — **don't add a
browserless test just to cover something a `TC<NNN><Name>IT` already
exercises.** Only `./mvnw verify` produces the merged report. Details:
[`docs/architecture/development.md`](docs/architecture/development.md#coverage).

## When to read the detailed guides

- **Before implementing a use case** → read the corresponding
  `docs/use_cases/UC-NNN-*.feature` spec first, and follow every `UC-NNN BR-NNN`
  citation in its business rules into the use case it names. Together they define
  preconditions, the main success scenario, alternative flows, postconditions,
  business rules, field labels, and navigation. The spec is the source of
  truth.

- **Before implementing a use case, writing a view, adding a repository, or
  touching anything in `src/main/java/`** → read
  [`docs/architecture/development.md`](docs/architecture/development.md)
  first. It covers the stack, package layout, jOOQ mapping patterns, the
  transaction boundary, Vaadin view conventions, the shell exception, form
  validation, error handling, the `*Repository` stereotype rule, and the
  build. Much of it is enforced by ArchUnit in `ArchitectureTest`
  (`./mvnw test`) — if you change a convention there, update the matching
  rule in the same commit.

- **Before changing a transaction, a save path, or anything about how the
  application behaves at runtime** → read
  [`docs/architecture/process.md`](docs/architecture/process.md). It holds the
  transaction rule (the repository is the boundary, never a view), the
  check-then-act on duplicate pet names that the database backs up, and the
  fact that nothing here is asynchronous — don't add a job, an event, or server
  push that no use case asks for.

- **Before changing `.claude/` or wondering why a turn refuses to end** → the
  hooks in `.claude/hooks/` enforce what the sensors cannot: that they actually
  ran before work is reported as done, and that a `@status:` tag is not set
  without a coverage audit. They read the repository, not the tool call, and
  accept only positive evidence (a fresh Surefire report, a finished audit). See
  *Agent guardrails* in
  [`docs/architecture/development.md`](docs/architecture/development.md),
  [ADR-010](docs/architecture/decisions/ADR-010-hooks-guard-the-session.md) and
  [ADR-011](docs/architecture/decisions/ADR-011-guards-read-state-and-demand-evidence.md). The rule
  for adding one: if it can be checked by reading the repository, it is a test,
  not a hook.

- **Before writing or modifying any test under `src/test/java/`** → read
  [`docs/architecture/testing.md`](docs/architecture/testing.md) first. It
  covers `SpringBrowserlessTest`, the `UC<NNN><Name>Test` / `*IT` naming
  rule, the `@UseCase` annotation, `PetClinicTestBase`, seed-data
  conventions, locator patterns, the Playwright `*IT` layer, and what you
  must **not** do (no public test getters, no `assertNotNull` on fields, no
  field reach-in, no Karibu).

Do not skip these. The files are short and kept current — drift between
them and the code is a bug to fix, not a style preference to ignore.

## Skills available for this project

**The `aiup-core` skills and AI Unified Process Studio read and write Markdown,
PlantUML, and BPMN.** On this branch they do not find the specification. Use them
for their method only, and write the result as Gherkin.

Prefer these over ad-hoc generation:

- `aiup-core:entity-model`, `aiup-core:use-case-spec`,
  `aiup-core:use-case-diagram`, `aiup-core:requirements` — authoring/updating
  specs in `docs/`.
- `aiup-core:use-case-implement` — implement a use case by running the layer
  skills of the Layers table in
  [`docs/architecture/development.md`](docs/architecture/development.md#layers)
  bottom-up: `aiup-flyway:flyway-schema`, `aiup-jooq:jooq-persistence`,
  `aiup-vaadin:vaadin-flow-ui`. Each also runs on its own
  (`aiup-vaadin:vaadin-flow-ui UC-NNN`). The Layers table marks the Service
  layer `–` (ADR-004), so the view calls the repository directly and the
  repository stays the transaction boundary (ADR-009).
- `aiup-core:use-case-test` — test a use case in its integration layer:
  `aiup-vaadin:vaadin-flow-ui-test` writes server-side view tests
  (`SpringBrowserlessTest`, `find()` locators) named `UC<NNN><Name>Test`, run
  by `./mvnw test`; see `docs/architecture/testing.md`.
- `aiup-core:test-case` — author `docs/test_cases/TC-NNN-*.feature`;
  `aiup-core:test-case-implement TC-NNN` automates it with
  `aiup-vaadin:vaadin-e2e-test` (Playwright + Drama Finder,
  `TC<NNN><Name>IT`, run by `./mvnw verify`).
- `aiup-core:use-case-coverage UC-NNN` / `aiup-core:test-case-coverage TC-NNN`
  — audit a UC/TC against code and tests before changing its `@status:` tag.
  Both run aiup-core's read-only `uc-coverage-layered` agent, whose finish is
  the evidence the status hooks ask for.
- `aiup-core:architecture-test ADR-NNN` — ArchUnit rules for an accepted ADR,
  marked with `@ArchitectureDecision("ADR-NNN")`; without an id it lists which
  ADRs have a test. See `docs/architecture/testing.md`.
