# Testing

Read this **before writing or modifying any test** under `src/test/java/`.

## Two test layers — the class suffix picks the Maven phase

| Layer                 | Suffix  | Runs in         | Framework                                              | Skill                               |
|-----------------------|---------|-----------------|--------------------------------------------------------|-------------------------------------|
| Server-side view test | `*Test` | `./mvnw test`   | Vaadin Browserless (`SpringBrowserlessTest`)           | `aiup-vaadin:vaadin-flow-ui-test`   |
| Browser test          | `*IT`   | `./mvnw verify` | Playwright + Drama Finder (`AbstractBasePlaywrightIT`) | `aiup-vaadin:vaadin-e2e-test`       |

Surefire picks up `*Test`, Failsafe picks up `*IT` (both configured via `spring-boot-starter-parent`; the failsafe
plugin is declared in `pom.xml`). A browserless test named `*IT` or a Playwright test named `*Test` runs in the wrong
phase, and `TestLayerConventionsTest` fails the build when one does. The rule is worth enforcing because the
failure is otherwise silent: nothing errors, the wrong Maven plugin simply never picks the class up, and a test
that never runs reports as passing. Browserless is the default for use cases; Playwright is for test cases (`TC-*`) and
anything that genuinely needs a browser (client-side rendering, keyboard focus, scrolling).

## Framework

- **Vaadin Browserless Testing** (`browserless-test-junit6` + `browserless-test-spring`) is the default for Vaadin view
  tests — server-side, no
  browser, no servlet container.
  Reference: https://vaadin.com/docs/latest/flow/testing/browserless/getting-started
- View tests extend `PetClinicTestBase` (or `SpringBrowserlessTest` directly for tests that don't touch the DB, in
  which case add `@SpringBootTest` and `@Import(TestcontainersConfiguration.class)` yourself).
  They run inside a Spring context and use the same Testcontainers Postgres as the rest of the tests.
- **Use the `aiup-vaadin:vaadin-flow-ui-test` skill** to scaffold a browserless test for a use case. Prefer it over
  hand-rolling — it knows the conventions in this file (locators, `@UseCase`, naming, etc.).
- **Karibu is gone.** Any `com.github.mvysny.kaributesting.*` import is a mistake — the project is all
  `SpringBrowserlessTest` / `ComponentQuery` now. The `karibu-test` skill is obsolete.

## Test class naming — `UC<NNN><UseCaseName>Test`

Tests that verify a use case are named after the use case, **not** the view. Format:
`UC<NNN><UseCaseNameInPascalCase>Test`, e.g `UC001ViewWelcomePageTest`, `UC004FindOwnersByLastNameTest`,
`UC007AddPetToOwnerTest`. The `NNN` matches the `UC-NNN-*.feature` file in `docs/use_cases/`.

If a view is touched by multiple use cases, write one `UC<NNN>…Test` class per use case rather than one `XxxViewTest`
covering all of them. Keep the test file in the **same package as the view under test** and name the class after the UC.

**Exception — cross-cutting tests.** `ArchitectureTest` (the ArchUnit rules behind
[`development.md`](development.md)) and `PetclinicApplicationTests` verify no single use case, so they sit in the
root package under their own names. Everything that *does* verify a use case follows the format above.

## `@UseCase` on every test method

Every `@Test` method that verifies UC behaviour must carry `ai.unifiedprocess.petclinic.UseCase` **on the method**
(never on the class — the annotation is `@Target(METHOD)` and cannot go on a class):

```java
@Test
@UseCase(id = "UC-004", scenario = "A2: Exactly One Match", businessRules = "BR-001")
void exactlyOneMatchNavigatesDirectlyToOwnerDetails() { ... }
```

- `id` — required, matches a `docs/use_cases/UC-NNN-*.feature` file.
- `scenario` — optional, defaults to `"Main Success Scenario"`. Set it for alternative flows (`"A1: Validation Errors"`,
  `"A2: Owner not found"`).
- `businessRules` — optional array of BR IDs. One rule as `businessRules = "BR-001"`, several as
  `businessRules = {"BR-001", "BR-002"}` — **never** as one comma-separated string `"BR-001, BR-002"`.
  `UseCaseTraceabilityTest` rejects anything that is not a bare `BR-NNN` identifier.

- **Placement** — `@UseCase` belongs on a method of a `UC<NNN><Name>Test` or, for a use case that needs a browser, a
  `UC<NNN><Name>IT`, and nowhere else; the `NNN` in the class name must match the `id` it annotates. A journey test does not borrow it to claim one of the use cases it walks through;
  that is what `@TestCase` is for. `UseCaseTraceabilityTest` enforces both halves.

This is the machine-readable spec → test link. `docs/` is the source of truth, so every test points at the exact spec
element it covers.

## `@TestCase` on every journey test

Every `TC<NNN><Name>IT` class must carry `ai.unifiedprocess.petclinic.TestCase` **on the class** (never on a method —
the annotation is `@Target(TYPE)`), because a test case has exactly one coverage unit: the journey.

```java
@TestCase(id = "TC-003", useCases = {"UC-003", "UC-004", "UC-007", "UC-009"})
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class TC003VisitBookedForNewCustomerIT extends AbstractBasePlaywrightIT { ... }
```

- `id` — required, matches a `docs/test_cases/TC-NNN-*.feature` file, and must agree with the `NNN` in the class name.
- `useCases` — required, the journey's itinerary: exactly the use cases the feature names in its `@walks:UC-NNN` tags, no more
  and no fewer. This is the part the class name cannot express, and it is what the annotation is for — add a tag
  without adding it here and `TestCaseTraceabilityTest` says so.

The two annotations split cleanly: `@UseCase` on a method of a `UC<NNN>…Test`, `@TestCase` on a `TC<NNN>…IT` class.
Each sensor rejects its own annotation anywhere else.

## `@ArchitectureDecision` on every rule an ADR decides

An architecture test that enforces a decision names it with `ai.unifiedprocess.petclinic.ArchitectureDecision`, on the
rule:

```java
@ArchTest
@ArchitectureDecision("ADR-005")
static final ArchRule domainRecordsAreValidationFree =
        noClasses()
                ...
                .because("ADR-005, development.md: the Vaadin form is the validation boundary");
```

- **The value** is the id of an `Accepted` ADR in [`decisions/`](decisions), several as `{"ADR-001", "ADR-004"}`. The
  same ids start the `because` text, so a failed build names the decision too.
- **Only what the ADR's Decision section states.** A rule that comes from [`development.md`](development.md) alone,
  such as `noInlineStyles`, carries no annotation.
- **On the class** when the whole class enforces one ADR: `UseCaseTraceabilityTest` and `TestCaseTraceabilityTest`
  carry `ADR-007`.
- **When an ADR is superseded**, its rules get the new id or go.

The AI Unified Process Navigator for IntelliJ and VS Code links the annotation and the title of the ADR in both
directions. `aiup-core:architecture-test` writes such rules, and without an id lists which ADRs have a test.

## The traceability sensors

`docs/` is the source of truth, and four sensors make that claim checkable. All run in `./mvnw test`, all read the
documents from disk rather than trusting a summary, and all list every violation at once so the failure reads as a
work list:

| Sensor                         | Reads                                        | Links the two sides by         |
|--------------------------------|----------------------------------------------|--------------------------------|
| `UseCaseTraceabilityTest`      | `docs/use_cases/` ↔ `@UseCase` methods       | the `@UseCase` annotation      |
| `TestCaseTraceabilityTest`     | `docs/test_cases/` ↔ `TC<NNN>…IT` classes    | the class name and `@TestCase` |
| `BusinessRuleTraceabilityTest` | `docs/use_cases/` ↔ `docs/use_cases/`        | the `UC-NNN BR-NNN` citation   |
| `RequirementTraceabilityTest`  | `docs/{requirements,quality}.feature` ↔ `docs/use_cases/` | the requirement tags |

The shared reading of the features (the Gherkin parser, the tag and naming conventions, the violation report) lives in
`SpecDocuments`, so the document format is described in one place.

All six sensor classes — these four and the two ArchUnit classes, `ArchitectureTest` and `TestLayerConventionsTest` —
carry the JUnit tag `sensor`. `./mvnw -q test -Dgroups=sensor` runs them alone, in seconds and without Docker: the
`sensors` profile in the POM skips jOOQ code generation and JaCoCo for that run. It is the run the Stop hook asks for
(ADR-011); the full suite remains the definition of done.

### Use cases — `UseCaseTraceabilityTest`

It reads
every `docs/use_cases/*.feature` and every `@UseCase` annotation on the test classpath and compares the two, in both
directions.

**Referential integrity** — applies to every use case, whatever its status. An annotation may not point at something
that does not exist:

- every `id` resolves to a `docs/use_cases/UC-NNN-*.feature` file,
- every `scenario` is either the main success scenario or the name of a scenario in that file, up to the ` - ` before its variant,
- every `businessRules` entry is a `BR-NNN` identifier and a `Rule: BR-NNN: …` in that file.

So renaming an alternative flow in a spec breaks the build until the annotations follow. That is the point.

**Coverage** — applies only to a use case whose `@status:` is `Done` or `Tested`. Such a use case must have a test for
its main success scenario, for *every* alternative flow, and for *every* business rule. Any other status (`Draft`,
`Specified`, …) is exempt, because this project writes the specification before the code and an unimplemented use case
is a normal intermediate state, not a defect.

The consequence is that **the `@status:` tag is an assertion, not a label**. Setting it to `Done` switches the sensor
on for that use case; if the tests are not there, `./mvnw test` says so and names each gap. Use
`aiup-core:use-case-coverage` (`aiup-core:test-case-coverage` for a test case) before you change a status tag.

When the sensor fails, the honest fixes are to write the missing test or to correct the status — never to weaken the
check.

### Business rules — `BusinessRuleTraceabilityTest`

This one links the use cases to each other rather than a document and a test. Business rules are numbered per use
case, so `BR-001` means nothing outside its own file. A rule several use cases share is stated once, in the use case
that introduced it, and the others cite it qualified — `UC-007 BR-001` — adding only what differs for them. A rule
that follows from a requirement names it; the requirement is the project-wide id the rule is traced by. Gherkin
enforces none of this. What the sensor checks:

- every `UC-NNN BR-NNN` a use case cites is a `Rule: BR-NNN: …` in that use case — so a rule cannot be
  renumbered without the use cases citing it following along,
- every requirement a business rule names is a tag of its use case, so the trace from requirement
  to use case never depends on reading the rules,
- no two use cases carry the same rule text: the second one cites the first instead — the check `aiup-core:spec-review`
  reports as `BR_DUPLICATE`.

### Requirements — `RequirementTraceabilityTest`

The first arrow of `Requirement → Use Case → … → Test`. Every use case carries the requirements it realizes as tags
(`@FR-014 @FR-015 @C-011`). The tag is the only copy of the link. What the sensor checks:

- every requirement tag is a `Rule:` of [`../requirements.feature`](../requirements.feature) or
  [`../quality.feature`](../quality.feature),
- every `FR-NNN` is realized by at least one use case, and every use case realizes at least one `FR-NNN`. An `NFR-NNN`
  or `C-NNN` may stand without one: it constrains how the system is built or tested, and the architecture answers for
  it, not a use case.

### Test cases — `TestCaseTraceabilityTest`

A test case has one coverage unit — the journey — realized by one class named `TC<NNN><Name>IT` and carrying
`@TestCase`. The name and the annotation are both links, and the sensor makes them agree rather than letting either
drift: the id is checked against the class name, and `useCases` against the `@walks` tags. That itinerary is the
annotation's
reason to exist — without it the annotation would only restate the class name, which is a second place for the same fact
to go wrong. What the sensor checks:

- every `@status:` is one of `Draft`, `Reviewed`, `Approved`, `Automated`, `Obsolete`,
- every `@walks:UC-NNN` tag names a use case that really exists,
- a test case whose status is `Automated` has a `TC<NNN>…IT` class on the test classpath,
- every `TC<NNN>…IT` class has a test case document behind it — no orphan journeys,
- every `TC<NNN>…IT` class carries `@TestCase`, and nothing else does,
- the annotated `id` agrees with the class name,
- the annotated `useCases` are real use cases and are exactly the ones the `@walks` tags name,
- an `Automated` test case only walks through use cases that are themselves `Done` or `Tested`; a green end-to-end test
  standing on a `Draft` use case means one of the two status tags is lying.

As with use cases, `Automated` is the assertion that switches the sensor on. Everything below it is exempt, because
this project writes the test case before the test.

## The features — `FeaturesTest`

`FeaturesTest` runs every scenario under `docs/` with Cucumber, except those tagged `@status:Obsolete`. The step
definitions are in the test package `features`:

- `ClinicSteps` — the use cases and the test cases, on the server-side views, without a browser. Every scenario runs in
  a transaction that is rolled back,
- `QualitySteps` — the entity model and the constraints, read from the schema, the POM, and the code,
- `ClinicData` — what is on record before and after a scenario,
- `Values` — the notation inside table cells. Gherkin trims every cell, so `"  Dav"` in quotes keeps its spaces, and
  `today +1` is tomorrow.

`FeaturesTest` is no sensor: it needs the database, so `-Dgroups=sensor` leaves it out.

## Test base class

Extend `ai.unifiedprocess.petclinic.PetClinicTestBase`:

- Extends `SpringBrowserlessTest`, carries `@SpringBootTest`, `@Import(TestcontainersConfiguration.class)` and
  `@Transactional` for per-test rollback — subclasses declare none of these; the base class is the one place.
- Exposes canonical seed-data IDs as constants (`OWNER_FRANKLIN_ID`, `OWNER_COLEMAN_ID`, `PET_SAMANTHA_ID`,
  `PET_MAX_ID`, …) that match
  `src/test/resources/db/migration/V2__seed_reference_data.sql`. Add a constant there when a new test needs another
  seed row — never hard-code a numeric ID in a test.
- For not-found / error flows navigate by location string, `UI.getCurrent().navigate("owners/999999")`, because the
  typed `navigate(View.class, params)` asserts the resulting view type and throws when the router rerouted.
- Tests that don't need the DB (`UC001ViewWelcomePageTest`) can still extend `SpringBrowserlessTest` directly.

Test seed data lives **only** on the test classpath (`src/test/resources/db/migration/V2__seed_reference_data.sql`). Do
**not** put seed data under `src/main/resources/db/migration/`.

## Core browserless API

- `navigate(MyView.class)` — routes to the view and returns the view instance (useful as a `from(view)` scope).
  `navigate(MyView.class, Map.of(OwnerRouteParameters.OWNER_ID, "6"))` for parameterized routes.
- `test(component).setValue(...)` / `test(component).click()` / `test(combo).selectItem(...)` — wrap a component to
  simulate user interaction. Prefer this over calling setters/listeners directly.
- `find(Type.class)` — query the current UI tree by type. Chainable matchers:
    - `withPropertyValue(Type::getter, value)` — type-safe, preferred.
    - `withAttribute("name", "value")` — only when no getter exists.
    - `withId(...)`, `withText(...)`, `withValue(...)`, `withClassName(...)`,
      `withCondition(...)`, `withCaption(...)`.
      Terminators: `single()` (exactly one) or `atIndex(int)`. **`first()` is deprecated.**
- `find(Type.class).from(parent)` — scope the query to a sub-tree rooted at `parent`.
- `fireShortcut(Key.ENTER)` / `fireShortcut(Key.KEY_S, KeyModifier.CONTROL)`
  — simulate keyboard shortcuts.

## No direct field access — use locators

All component fields on views and forms are **private**. Tests must **never** access view fields directly. Use `find()`
locators to find components in the live UI tree. This decouples the test from the view's internal layout and exercises
the render path end-to-end.

- Find input components by caption (label): `find(TextField.class).withCaption("Last name").single()`
- Find buttons by text: `find(Button.class).withText("Find Owner").single()`
- Find a grid (usually one per view): `find(Grid.class).single()`
- Scope to a parent: `find(H3.class).from(details).all()`
- Verify rendered text: `assertDoesNotThrow(() -> find(Paragraph.class).withText("Jane Doe").single(), "message")`

Interact through the tester wrapper:

```java
test(find(TextField.class).withCaption("First Name").single()).setValue("Jane");
test(find(Button.class).withText("Add Owner").single()).click();
test(find(ComboBox.class).withCaption("Type").single()).selectItem("dog");
```

Check validation state via the locator:

```java
assertTrue(find(TextField.class).withCaption("Telephone").single().isInvalid());
assertEquals("not found", find(TextField.class).withCaption("Last name").single().getErrorMessage());
```

## Scoping with `from()` vs. global `find()`

Use `find(Type.class).from(parent)` when the view contains multiple instances of the same component type (e.g. two `H3`
elements, or fields with the same label in different forms). Global `find()` is fine when the component type or
caption is unique in the view.

## Positive vs. negative locator assertions

**Component should exist** — wrap the locator in `assertDoesNotThrow`:

```java
assertDoesNotThrow(
        () -> find(Image.class).withPropertyValue(Image::getSrc, "images/pets.png").single(),
        "Expected exactly one decorative pets image");
```

**Component should NOT exist** — invisible components are excluded from `find()` queries, so verify the query returns
nothing:

```java
assertTrue(find(Grid.class).all().isEmpty(), "Expected results grid to be hidden");
```

## No public test-only getters

Do **not** add public getters to view classes so tests can reach private fields (`getForm()`, `getResultsGrid()`,
`getLastNameField()`, etc.). All component fields are private. Tests use locators.

## Assertions

- **Never `assertNotNull` on a component reference.** A component created in the constructor cannot be null — the
  assertion is vacuous and proves nothing about rendering. Use a locator to verify the component is in the tree.
- **Always wrap locator calls in `assertDoesNotThrow`** with a message:
  ```java
  assertDoesNotThrow(
          () -> find(Image.class).withPropertyValue(Image::getSrc, "images/pets.png").single(),
          "Expected exactly one decorative pets image");
  assertDoesNotThrow(
          () -> navigate(ViewWelcomePageView.class),
          "Expected root route to resolve to ViewWelcomePageView");
  ```
  `find(…).single()` throws `NoSuchElementException` on its own, but a bare call reads as a dead statement and the CI
  failure is uninformative.
- **Never `.all().stream().anyMatch(...)`.** Chain the locator matchers instead — it's type-safe and the failure message
  is informative.
- **Rendered-state assertions** go through `find(Paragraph.class)`, `find(H3.class)`, etc. and assert on `.getText()` so
  the
  render path is exercised end-to-end.
- **Navigation assertions** check
  `UI.getCurrent().getInternals().getActiveViewLocation().getPath()`, not domain state pulled back out of the view.

## Integration test configuration

`TestcontainersConfiguration` (under `src/test/java/ai/unifiedprocess/petclinic/`) provides the Postgres 17-alpine
container via `@ServiceConnection`. `PetClinicTestBase` composes this automatically — you don't need to import it
yourself. `TestPetclinicApplication` reuses it for `./mvnw spring-boot:test-run`.

## Playwright `*IT` tests

Browser tests are the second layer, not a replacement for browserless tests. Rules that differ from the above:

- Class name `UC<NNN><UseCaseName>IT` for a use case, `TC<NNN><TestCaseName>IT` for a test case document under
  `docs/test_cases/` (e.g. `TC003VisitBookedForNewCustomerIT`). Same package as the view under test; journey tests go in
  `ai.unifiedprocess.petclinic.e2e`. `UseCaseTraceabilityTest` accepts `@UseCase` on either suffix, so a use case
  test that needs a browser carries the same annotations as a browserless one.
- Extend `org.vaadin.addons.dramafinder.AbstractBasePlaywrightIT`, annotate
  `@SpringBootTest(webEnvironment = RANDOM_PORT)` + `@Import(TestcontainersConfiguration.class)`, inject
  `@LocalServerPort`. Drama Finder (`org.vaadin.addons:dramafinder`, test scope) is already in `pom.xml`;
  `TestLayerConventionsTest` depends on its base class, so it stays even on a branch with no `*IT` yet.
- Locate elements through Drama Finder element wrappers (`ButtonElement.getByText`, `TextFieldElement.getByLabel`, …)
  — never raw `page.locator(...)`, never `Thread.sleep`.
- No `@Transactional` rollback across a real HTTP round-trip: data a test creates is cleaned up in `@AfterEach`
  (through the UI or targeted deletes, idempotent). A test case's **Postconditions** section is the cleanup contract.
- `@UseCase` on every test method applies here too.
- Run with `./mvnw verify` (all) or `./mvnw verify -Dit.test=TC003VisitBookedForNewCustomerIT`;
  add `-Dheadless=false` to watch the browser.
