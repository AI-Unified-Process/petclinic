# Development View

**Question:** How is the code organized, built, and kept honest?  
**Artifacts:** this document, [`testing.md`](testing.md) (the testing half of this
view), `CLAUDE.md` (the short form an agent always has loaded)  
**Notation:** Markdown  
**For the agent:** the most important view, and the one to read **before writing
anything** in `src/main/java/`. Every rule here saves a correction in every use
case.

Most of what follows is **enforced executably** by
`src/test/java/ai/unifiedprocess/petclinic/ArchitectureTest.java` (ArchUnit, runs
with `./mvnw test`). Each rule names the section it comes from, so a failure
points straight back here; a rule that an ADR decides also names it with
[`@ArchitectureDecision`](testing.md#architecturedecision-on-every-rule-an-adr-decides).
If you change a convention below, change the matching rule in the same commit — a
rule that contradicts this document is the rule that's wrong.

These rules are the harness for use cases that have **not been written yet**, so
a rule may legitimately match no classes — on a branch where only UC-001 exists
there is no `domain` package to check. `src/test/resources/archunit.properties`
sets `archRule.failOnEmptyShould=false` for exactly that reason: a rule about
code that does not exist yet is vacuously satisfied, the same stance the
traceability sensors take towards a use case that is not `Done` yet.

## Technology stack

| Concern               | Choice                                               | Version      | Decided in                                                      |
|-----------------------|------------------------------------------------------|--------------|-----------------------------------------------------------------|
| Language / runtime    | Java                                                 | 25           | C-001                                                           |
| Application framework | Spring Boot                                          | 4.1.1        | C-002                                                           |
| UI                    | Vaadin Flow (server-side Java views)                 | 25.2         | [ADR-002](decisions/ADR-002-vaadin-flow-server-side-ui.md)      |
| Database access       | jOOQ, generated from the schema                      | 3.21         | [ADR-001](decisions/ADR-001-jooq-instead-of-jpa.md)             |
| Schema migration      | Flyway                                               | Boot-managed | [ADR-003](decisions/ADR-003-flyway-owns-the-schema.md)          |
| Database              | PostgreSQL (`postgres:17-alpine` for build and test) | 17           | C-005                                                           |
| Build                 | Maven (wrapper), single module                       | —            | —                                                               |
| View tests            | Vaadin Browserless Testing                           | Vaadin BOM   | [ADR-006](decisions/ADR-006-two-test-layers-merged-coverage.md) |
| Browser tests         | Playwright + Drama Finder                            | 1.1          | [ADR-006](decisions/ADR-006-two-test-layers-merged-coverage.md) |
| Architecture tests    | ArchUnit                                             | 1.5          | —                                                               |
| Coverage              | JaCoCo, merged across both test layers               | 0.8          | —                                                               |
| Quality gate          | SonarQube Cloud                                      | —            | —                                                               |

Exact versions are in `pom.xml`, which wins over this table.

## Layers

Which layer skill of the AI Unified Process builds and tests each technical layer:
`aiup-core:use-case-implement` runs the Skill column bottom-up,
`aiup-core:use-case-test` runs the Test skill column from the integration layer
up, and `aiup-core:use-case-coverage` searches for the markers under
[Markers](#markers).

| Layer       | Technology                | Skill              | Test skill              | Location                           |
|-------------|---------------------------|--------------------|-------------------------|------------------------------------|
| Migration   | Flyway                    | `flyway-schema`    | –                       | `src/main/resources/db/migration/` |
| Persistence | jOOQ                      | `jooq-persistence` | `jooq-persistence-test` | `<feature>/domain/`                |
| Service     | –                         | –                  | –                       | –                                  |
| API         | –                         | –                  | –                       | –                                  |
| UI          | Vaadin Flow               | `vaadin-flow-ui`   | `vaadin-flow-ui-test`   | `<feature>/ui/`                    |
| E2E         | Playwright + Drama Finder | –                  | `vaadin-e2e-test`       | `e2e/` (`*IT`)                     |

There is **no service layer** ([ADR-004](decisions/ADR-004-package-by-feature-ui-domain.md)):
a view calls the feature's `<Entity>Repository` directly, the form is the
validation boundary ([ADR-005](decisions/ADR-005-validation-in-the-form.md)), and the
repository is the transaction boundary
([ADR-009](decisions/ADR-009-repository-is-the-transaction-boundary.md)).
`vaadin-flow-ui` and the persistence skills follow that when the Service row is
`–`. There is no API layer either ([ADR-002](decisions/ADR-002-vaadin-flow-server-side-ui.md)),
and no Hilla: `ArchitectureTest.noRestApi` and `noHilla` check it.

**Integration layer:**

| Use case offered through | Tested in   | Test skill              |
|--------------------------|-------------|-------------------------|
| UI                       | UI          | `vaadin-flow-ui-test`   |
| Service                  | Persistence | `jooq-persistence-test` |

**E2E scope:** Test cases only

Browser tests are written for the TC-* journeys alone, one class per specified
test case ([ADR-006](decisions/ADR-006-two-test-layers-merged-coverage.md)); a use
case is tested in its integration layer.

## Module layout

Single Maven module, **package by feature** under
`ai.unifiedprocess.petclinic`. The features follow the use cases — `owner`,
`pet`, `visit`, `vet`, `welcome` — and each is one package with exactly two
sub-packages:

- **`ui`** — Vaadin views, forms, and other UI components. One view per use
  case / screen.
- **`domain`** — domain types (records) and jOOQ query logic, written against
  the generated `database.*` tables. **No JPA, no Spring Data repositories.**

`core/` holds the app shell (`MainLayout`) and the shared error views.

```
src/main/java/ai/unifiedprocess/petclinic/
  <feature>/ui/       Vaadin views, forms, route parameter holders
  <feature>/domain/   records + <Entity>Repository (jOOQ)
  core/ui/            MainLayout, ErrorPanel, error views
src/main/resources/db/migration/     production schema
src/test/resources/db/migration/     test seed data (test classpath only)
target/generated-sources/jooq/       ai.unifiedprocess.demo.petclinic.database (generated, never edited)
```

The project is intentionally thin on layers — **no service, DTO, or mapper
layer** beyond `ui` + `domain` unless a use case demands one. Put jOOQ query
logic close to where it is used until duplication justifies extraction
([ADR-004](decisions/ADR-004-package-by-feature-ui-domain.md)).

The generated jOOQ package carries an extra `demo` segment on purpose, so no
wildcard over the application package can match generated code — that is what
makes `sonar.exclusions` safe.

## Cross-feature rule — and its one exception

Cross-feature reach-in goes through the other feature's `domain` package, not
its `ui`.

**Exception — routing.** `core/ui/MainLayout` and views that aggregate actions
of other features (the owner details screen of UC-005 links to the add-pet,
edit-pet, and add-visit screens) may import other features' `ui/` classes in
exactly two forms:

- a `@Route` view **as a `.class` route token** for `SideNavItem` or
  `ui.navigate(...)` — no instantiation, no method calls, no state reads; the
  token is only a routing key;
- the feature's **`*RouteParameters` holder**, whose static builders produce the
  parameters for such a navigation. A route nested under another feature's
  route (`/owners/:ownerId/pets/new` under `/owners/:ownerId`) uses that
  feature's holder rather than a second one with the same names.

Anything else — a form, a layout, a helper — is not shared across features
through `ui`; a richer interaction goes through the other feature's `domain`
package. `ArchitectureTest.foreignUiIsOnlyRouteTokensAndRouteParameters` holds
this line; `core` is the shell and stays reachable from every feature.

Because of that exception the *feature*-level dependency graph is cyclic by
design (`owner` → `visit` → `pet` → `owner`), so
`ArchitectureTest.noCyclesBetweenFeatures` slices on `(*).domain..` instead: the
`domain` packages have no cross-feature dependencies at all and must stay that
way.

## Data access (jOOQ)

- **Every repository uses `org.jooq.Records.mapping(Type::new)` as the terminal
  mapper.** Never `fetchInto(Type.class)`, never a manual
  `map(r -> new Type(...))`. Constructor references give compile-time checking
  of column order against record components.
- **Queries are built from the generated tables, never from SQL strings.** No
  `dsl.execute("DELETE ...")`, `DSL.field("...")` or `DSL.condition("...")` —
  anything jOOQ marks `@PlainSQL` — in `src/main` or in test setup and cleanup.
  A string compiles against any schema; `OWNERS.LAST_NAME` does not.
  `ArchitectureTest.noPlainSql` checks it, and `TestLayerConventionsTest` reuses
  the rule for the test tree.
- **Nested records load via `row(...).mapping(Nested::new)`** inside the select
  list:
  ```java
  dsl.select(
          PETS.ID, PETS.NAME, PETS.BIRTH_DATE,
          row(TYPES.ID, TYPES.NAME).mapping(PetType::new),
          PETS.OWNER_ID)
     .from(PETS).join(TYPES).on(TYPES.ID.eq(PETS.TYPE_ID))
     .where(PETS.OWNER_ID.eq(ownerId))
     .orderBy(PETS.NAME.asc())
     .fetch(mapping(Pet::new));
  ```
- **Parent→children collections use `multiset(...).convertFrom(...)`** in one
  query to avoid N+1. Any repository feeding a grid with a to-many must do this
  — the vet directory with its specialties (UC-002) and the owner search results
  with their pet names (UC-004) both need it.
- **Lazy-loaded grids return `Stream<T>`** from a `findPage(int offset, int
  limit)` plus a paired `int count()`. The Vaadin view wires them as a callback
  data provider (NFR-001/002).
- **Domain records stay validation-free.** No Bean Validation annotations, no
  constructor checks — the form is the validation boundary (see below and
  [ADR-005](decisions/ADR-005-validation-in-the-form.md)).

## Persistence stereotype

Persistence classes are named `<Entity>Repository` and annotated `@Repository` —
not `*Queries`, `*Dao`, `*Store`. The ban on *Spring Data* does not extend to
the stereotype: `@Repository` is what enables
`PersistenceExceptionTranslationPostProcessor` to translate JDBC
`SQLException`s into Spring's `DataAccessException` hierarchy. Plain
`@Component` silently opts out.

## Transaction boundary

**The repository is the transaction boundary**
([ADR-009](decisions/ADR-009-repository-is-the-transaction-boundary.md)). Every
repository carries `@Transactional(readOnly = true)` at class level, and every
writing method overrides it with a plain `@Transactional`:

```java

@Repository
@Transactional(readOnly = true)
public class PetRepository {

    @Transactional
    public Integer insert(Pet pet) { …}
}
```

- **Never in a view.** A view method spans a user interaction, and a transaction
  that waits for a user is held far too long. A view calls repository methods one
  after the other; it does not wrap them.
- **`readOnly = true` on reads** is not decoration: it tells the driver and the
  database that no write will follow.
- **A use case needing two statements to succeed together** gets one
  `@Transactional` method in the feature's `domain` package that performs both —
  not two calls from the view. What that means at runtime is in
  [`process.md`](process.md#transaction-boundaries).
- **No self-invocation.** A repository never calls one of its own transactional
  methods — which, with the class-level annotation, is every public one. The
  call does not pass through the Spring proxy, so the callee's `@Transactional`
  is silently ignored: a write called from a read would run inside the read-only
  transaction. What needs both is one method.

## Vaadin view conventions

- **One view per use case, per route, inside the shell.** Every `@Route` declares
  `layout = MainLayout.class`, so the drawer and header stay usable on every
  screen (NFR-005); `ArchitectureTest.routesRenderInsideTheShell` checks it. Put
  the UC id in the class Javadoc so grep from a failing test lands on the right
  file.
- **A field only for what a later method reads.** A component the view never
  touches after its constructor — a heading, a button whose listener is a
  method reference — is a local there, not a field. Fields are for what
  `beforeEnter`, a listener, or a render method needs: the form, the grid, the
  paragraph that shows the loaded entity, the repository.
- **Route parameters centralized in a `*RouteParameters` holder.** It defines the
  parameter name constants and builder methods, so parameter names cannot drift
  between views. **Check for an existing holder that already names the
  parameter before adding a parameterized route** — `OwnerRouteParameters`
  serves every route under `/owners/…`, whichever feature owns the view.
- **Styling — Aura theme, never `component.getStyle().set(...)`.** The app
  shell loads `Aura.STYLESHEET` and `styles.css`
  (`src/main/resources/META-INF/resources/`). Give the component a semantic
  class name with `addClassNames("page-heading")` and put the rule in
  `styles.css`, built from Aura and base style properties (`--aura-*`,
  `--vaadin-*`) so light and dark color schemes keep working. Reuse an existing
  class before adding one. `LumoUtility` is not an option: its stylesheet is
  only for the Lumo theme, so the class names would silently do nothing.
  The brand — accent, background, font, radii — lives in
  `petclinic-theme.css`, imported by `styles.css`, and mirrors the Aura
  variables of the Figma file; change both together.
- **Main menu — `SideNav` + `SideNavItem` in the drawer.** Not `Tabs`, not
  hand-rolled `RouterLink`s in a `HorizontalLayout`. `new SideNavItem(label,
  ViewClass.class)` gives active-route highlighting and a11y semantics for free.
  The navbar holds only `DrawerToggle`, logo, and title.
- **Validation lives in the form, not the domain.** Every entity a use case
  writes has an `<Entity>Form` — shared where several use cases edit the same
  entity — that exposes `validateAndRead(...)`, which runs the use case's
  field-level rules and returns a populated domain record on success or surfaces
  field errors on failure. It also exposes helpers so a view can push a late
  error — one discovered only by a database lookup, such as a duplicate name —
  back onto the right field. A view calls the repository only after validation
  passes, and never validates by hand.
- **The form enforces the lengths of the entity model.** Every text column has a
  length in [`../entity_model.feature`](../entity_model.feature) and a matching `VARCHAR`
  in the migration; the form mirrors it with `setMaxLength`, a constraint the
  component validates on the server as well as in the browser, plus the error
  message through the field's `I18n` — it is empty by default, and an empty
  message is the whole difference between a field error and a puzzled user. An
  over-long value is then a field error rather than a constraint violation on
  the error page.
- **Injected repositories in a view are `transient`, domain records are
  `Serializable`.** A Vaadin view *is* session state — the component tree lives
  in the HTTP session — so every field it holds is asked whether it can be
  serialized. A record can and does (it is the data the user is working on); a
  repository holding a `DSLContext` cannot, and is marked `transient`. A lambda
  that captures a constructor parameter puts the repository into the tree just
  the same, so a view stores the repository in its transient field first and the
  listener reads the field — through a method, or as `this.repository`, never by
  the parameter's name inside the constructor, where the parameter shadows the
  field. Three ArchUnit rules hold this: the field is transient, a repository
  taken in a constructor is stored in a field, and every record under `domain`
  is `Serializable`. The shadowing case is the one they cannot see, because
  ArchUnit attributes a lambda body to its constructor. That is safe only
  because [`physical.md`](physical.md) rules out session replication: one
  instance, sticky sessions. Revisit this the day a second instance appears.
- **`NotFoundException` in `beforeEnter` for missing entities.** Throwing
  `com.vaadin.flow.router.NotFoundException` from `beforeEnter` — e.g. when a
  lookup by route parameter returns empty — is the canonical way to surface a
    404. The router routes to `NotFoundErrorView`, which wins over
         `ApplicationErrorView` because its generic parameter is narrower.
- **Error views render inside `MainLayout`.** The shell stays functional so the
  user is never stranded (NFR-005). `NotFoundErrorView` handles
  `HasErrorParameter<NotFoundException>` (HTTP 404), `ApplicationErrorView`
  handles `HasErrorParameter<Exception>` (HTTP 500), and
  `ViewDataUnavailableErrorView` handles
  `HasErrorParameter<ViewDataUnavailableException>` (HTTP 500) for a data read
  that fails after navigation — a lazy grid fetch catches the
  `DataAccessException`, wraps it, and redirects with `ErrorHandlerUtil`
  (see [`process.md`](process.md#failure-paths)). All delegate rendering to
  `ErrorPanel` through `ErrorShellView`.
- **The error page never shows internals (NFR-004, UC-010 BR-003).** Only a
  message the application wrote for the user is shown: the `NotFoundException`
  messages a view throws ("Owner not found", "Pet not found") and the `/oups`
  `DemonstrationException`. The router's own `NotFoundException` for a URL that
  matches no route carries framework text, so it is shown as "Page not found"
  instead. Everything else is
  rendered as a generic message and logged with its stack trace. A new
  user-facing failure needs its own exception type and an explicit
  `showMessage` — never pass an arbitrary exception's message to the browser.

## General coding rules

- **Constructor injection only, never field injection.** It keeps a class's
  dependencies visible in one place, and the `transient` repository rule above
  relies on the repository arriving through the constructor.
- **Never throw a generic `Exception`, `RuntimeException`, or `Throwable`.**
  Throw a type that says what went wrong, so a caller — or an error view — can
  tell one failure from another.
- **No `java.util.logging`.** Spring Boot routes logging through SLF4J.

## Flyway

- Production migrations: `src/main/resources/db/migration/V*.sql`. They
  reproduce [`../entity_model.feature`](../entity_model.feature) exactly (NFR-009) — the
  migrations effectively *are* the schema DSL.
- Test seed data: `src/test/resources/db/migration/` (test classpath only —
  Flyway picks both up when tests run).
- **After changing a migration**, run `./mvnw generate-sources` (or any later
  phase) to refresh the jOOQ classes.

## Build

```bash
./mvnw spring-boot:test-run     # run locally, Testcontainers supplies PostgreSQL
./mvnw generate-sources         # regenerate jOOQ after a migration change
./mvnw test                     # *Test: browserless views, ArchUnit, traceability sensors
./mvnw test -Dgroups=sensor     # only ArchUnit and the traceability sensors, no Docker
./mvnw verify                   # additionally *IT: Playwright, and the merged coverage report
```

What `verify` does, in order:

1. **`generate-sources`** — the `testcontainers-jooq-codegen` plugin starts
   `postgres:17-alpine`, runs the Flyway migrations against it, and generates
   jOOQ classes from the resulting schema. A migration change that is not
   followed by a code generation leaves stale classes behind.
2. **`build-frontend`** — the Vaadin production bundle.
3. **`test`** (Surefire) — every `*Test`, JaCoCo writing `jacoco-ut.exec`.
4. **`verify`** (Failsafe) — every `*IT`, JaCoCo writing `jacoco-it.exec`.
5. **`post-integration-test`** — the two exec files are merged into
   `target/site/jacoco-merged/jacoco.xml`, the report Sonar reads.

**Docker must be running** for `generate-sources`, `test` and `verify` (C-007).
The exception is `test -Dgroups=sensor`: the `sensors` profile it activates skips
code generation and JaCoCo and runs only the six classes tagged `sensor`, so it
needs no container once the generated sources exist.

CI is `.github/workflows/build.yml`: the hook smoke test, then `mvn -B verify`
plus the Sonar scanner, on every push to `main` and every pull request. `.github/workflows/aiup-generate.yml`
is the dispatch hook for AI Unified Process Studio and is not edited by hand.

## Agent guardrails

The traceability sensors and the ArchUnit rules are post-hoc — they catch drift
once somebody runs them. The Claude Code hooks in `.claude/hooks/`, wired up by
`.claude/settings.json`, cover what a test cannot reach: that the sensors ran in
this session, and that a `@status:` tag was audited before it was set
([ADR-010](decisions/ADR-010-hooks-guard-the-session.md),
[ADR-011](decisions/ADR-011-guards-read-state-and-demand-evidence.md)):

| Hook                       | Event                                  | What it does                                                                                                                                                                       |
|----------------------------|----------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `session-start.sh`         | `SessionStart`                         | records the commit the session started on and when, drops the previous session's markers, and takes a first reading of every `@status:` tag                                        |
| `guard-spec-status.sh`     | `PreToolUse` (Edit, Write)             | refuses an edit that sets a `@status:` to `Done`, `Tested` or `Automated` unless a coverage audit of that specification finished in this session after the last change under `src/` |
| `check-spec-status.sh`     | `PostToolUse` (every tool)             | rereads every `@status:` tag after each tool call and reports one that now asserts coverage without an audit behind it — whichever tool changed it, `sed` and heredocs included    |
| `record-coverage-check.sh` | `SubagentStop` (`uc-coverage-layered`) | records that `/use-case-coverage` or `/test-case-coverage` audited a UC or TC: the evidence the two guards above ask for                                                           |
| `record-sensor-run.sh`     | `PostToolUse` (Bash)                   | after a Maven `test` / `verify`, records the change set the sensors saw — if, and only if, every sensor's Surefire report is fresh and green                                       |
| `require-sensors.sh`       | `Stop`                                 | refuses to end a turn while `src/`, `docs/` or `pom.xml` changed and the sensors have not run since the newest change, or while a hook changed and `smoke.sh` has not              |

Two rules shape them. **A guard reads the repository, not the tool call**: the
status check compares the files with what it saw last, so it holds for an edit
made through Bash as much as for one made through Edit. **Evidence is
positive**: a sensor run counts because `target/surefire-reports/TEST-*.xml`
says every sensor ran and passed after the change, never because the console
showed no failure — so a run in the background, piped through `tail`, narrowed
with `-Dtest=`, or skipped leaves no marker. An audit counts because the
`uc-coverage-layered` agent finished, not because a status change said it did.

The run the Stop hook asks for is `./mvnw -q test -Dgroups=sensor`: the five
sensor classes carry the JUnit tag `sensor`, and the `sensors` profile that
`-Dgroups=sensor` activates skips jOOQ code generation and JaCoCo, so it takes
seconds and needs no Docker (the generated sources must exist, so build once in
full after a clone). A full `./mvnw test` or `verify` counts too.

`.claude/hooks/smoke.sh` exercises all of them against a throwaway repository,
records its own green run for the Stop hook, and runs in CI before the Maven
build; run it after changing one.

`.claude/settings.json` also allows the Maven build, the smoke test and
read-only git, so a fresh clone can satisfy the hooks without a permission
prompt, and denies edits under `target/`: generated jOOQ sources are
regenerated, never hand-edited. `.claude/settings.local.json` is gitignored, so
a clone gets the shared guardrails and none of the personal permission grants.

The rule for adding another: **if it can be checked by reading the repository, it
is a test, not a hook.** Hooks fire only inside a Claude Code session; an ArchUnit
rule binds CI, every editor, and every contributor.

## Coverage

Coverage is what the quality gate measures, and it spans **both** test layers
([ADR-006](decisions/ADR-006-two-test-layers-merged-coverage.md)). Because the two
JaCoCo reports are merged, a line reached only by a Playwright `*IT` counts as
covered — **do not add a browserless test just to cover something a journey test
already exercises.** Only `./mvnw verify` produces the merged report; `./mvnw
test` runs the agent but stops before the merge. Generated jOOQ sources are
excluded from analysis, so they neither help nor hurt the number. The gate wants
80 % on new code.

## Testing

The test conventions are the other half of this view and live in
[`testing.md`](testing.md): the two layers and what the class suffix decides,
`UC<NNN><Name>Test` naming, the `@UseCase` and `@TestCase` annotations, the
traceability sensors, the browserless API and locator patterns, and what you
must **not** do. Read it before writing or changing anything under
`src/test/java/`.

## Markers

Each layer skill keeps its own rows here: on every run it checks that the rows
for its layer match its marker reference and corrects them. Do not edit the rows
by hand; rerun the layer skill instead.

| Layer       | Skill                 | Kind | Marker to grep for |
|-------------|-----------------------|------|--------------------|
| All         | –                     | Code | `// UC-XXX BR-YYY:` directly above the method, query condition, or validator that enforces the rule |
| Migration   | flyway-schema         | Code | `-- UC-XXX BR-YYY:` directly above the `CHECK`, `UNIQUE`, index, or trigger that enforces the rule |
| Migration   | flyway-schema         | Name | `src/main/resources/db/migration/V*__*.sql`, named after the tables they change, never after a use case — search them by table and column |
| Persistence | jooq-persistence      | Code | `// UC-XXX BR-YYY:` directly above the jOOQ `.where(...)`/`.and(...)` condition or query that enforces the rule |
| Persistence | jooq-persistence      | Name | `<Aggregate>Repository` (`@Repository` with a `DSLContext`), named after the aggregate root, never a use case |
| Persistence | jooq-persistence-test | Test | `@UseCase(id = "UC-XXX", scenario = "…", businessRules = {"BR-YYY"})` on every repository test method |
| Persistence | jooq-persistence-test | Name | `UC<id><Name>RepositoryTest`, e.g. `UC001RegisterPersonRepositoryTest`; test data in `src/test/resources/db/testdata/R__uc<id>_<slug>.sql` |
| UI          | vaadin-flow-ui        | Code | `UC-XXX` in the view's class Javadoc (`/** UC-XXX <Use Case Name>. */`) |
| UI          | vaadin-flow-ui        | Code | `// UC-XXX BR-YYY:` directly above the `Binder` validator or UI guard that enforces the rule |
| UI          | vaadin-flow-ui        | Name | `@Route` view class `<Name>View` named after the use case (`ManagePersonsView` for "Manage Persons") |
| UI          | vaadin-flow-ui-test   | Test | `@UseCase(id = "UC-XXX", scenario = "…", businessRules = {"BR-YYY"})` on every Browserless test method |
| UI          | vaadin-flow-ui-test   | Name | `UC<id><Name>Test`, e.g. `UC001ManagePersonsTest`, extending `SpringBrowserlessTest` |
| E2E         | vaadin-e2e-test       | Test | `@DisplayName("UC-XXX: …")` on the class and one `@Nested` `@DisplayName("A<n>: …")` per alternative flow |
| E2E         | vaadin-e2e-test       | Test | `@TestCase(id = "TC-XXX", useCases = {…})` on the class, `@DisplayName("TC-XXX: …")`, and one `// Step <n>: <name>` comment per Flow row |
| E2E         | vaadin-e2e-test       | Name | `UC<id><Name>IT` for a use case, `TC<id><Name>IT` for a test case journey |

## Definition of done for a use case

1. The `UC-NNN-*.feature` specification is the input; where code and specification
   disagree, the specification wins (C-008).
2. The code follows the conventions above; `./mvnw test` passes, ArchUnit
   included.
3. At least one test per use case, each `@Test` carrying `@UseCase` (NFR-006).
4. `./mvnw verify` is green and coverage has not dropped.
5. The `@status:` tag is updated only after a coverage check.
6. If the change contradicts a view in this folder, the view changes with it —
   and a decision that could have gone the other way gets an [ADR](decisions).
