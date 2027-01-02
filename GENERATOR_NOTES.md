# Generator notes

Source: the `.feature` files under `docs/`, read completely before the first line of code. Nothing under `docs/` was
changed.

Result: `./mvnw test` runs 204 tests. 194 are scenarios (196 in `docs/`, the 2 `@status:Obsolete` ones are skipped), 8
are structure and traceability checks. All pass.

## How to run

- `JAVA_HOME` must be a JDK 25, Docker must be running. `./mvnw test` runs everything.
- `./mvnw package`, then `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` and optionally `PORT` for
  `java -jar target/petclinic-1.0.0-SNAPSHOT.jar`. Defaults: `jdbc:postgresql://localhost:5432/petclinic`, `petclinic`,
  `petclinic`, 8080.
- `./mvnw spring-boot:test-run` starts the application with a PostgreSQL of its own.

## What I knew besides the features

- A `CLAUDE.md` of the earlier project was in my context. It was not applied as a guide. It did mention test class
  names, the browserless Vaadin tests, the package `database` for generated code and seed data, so an unconscious
  influence cannot be excluded. The task text itself also named the browserless test artifacts.
- I know the public Spring PetClinic from training. C-009 demands parity with it, so I used that knowledge wherever it is
  marked "(original)" below. A generator without that knowledge would have produced something else there.
- I did not open the earlier implementation, its repository, or the original's repository.

## Decisions the features did not make

### Addresses
The features give `/`, `vets`, `oups`, `owners/6`, `owners/99999/edit`. Everything else was my choice.
1. Find Owners is at `owners/find` (original).
2. The registration form is at `owners/new` (original).
3. The pet forms are at `owners/{id}/pets/new` and `owners/{id}/pets/{petId}/edit` (original).
4. The visit form is at `owners/{id}/pets/{petId}/visits/new` (original).
5. A non-numeric identifier is "Page not found"; a number too large for an integer is "Owner not found" or "Pet not found".
6. A search is not part of the address, so it cannot be bookmarked, and "back" returns to an empty search.
7. Error pages answer with the HTTP status 200: the view sets 404 or 500, but Vaadin delivers it after its start page. No
   feature mentions HTTP status codes.

### Texts
8. Submit buttons: "Find Owner", "Add Owner", "Update Owner", "Add Pet", "Update Pet", "Add Visit" (original).
9. The button that cancels is called "Cancel". The features only say "the Clinic User cancels".
10. View headings: "Welcome", "Find Owners", "New Owner", "Edit Owner", "Owner Information", "Pets and Visits", "New Pet",
    "Edit Pet", "New Visit", "Previous Visits", "Veterinarians".
11. Browser tab titles and the name "AIUP PetClinic" in the header.
12. Owner form errors: "required" for a blank field (taken from the pet and visit forms) and "must be exactly 10 digits".
    The features only say that the field "is rejected".
13. Length error: "must be at most N characters". The features only say that it states the maximum.
14. Text that is no date at all shows "invalid date" on the date field. The features only have the empty and the future
    date.
15. Labels on the details: "Name", "Address", "City", "Telephone", "Birth Date", "Type", "Visit Date", "Description". The
    features write them in lower case.
16. A rejected pet or visit form shows no notification, only the field errors. The features have one for owners only.
17. Column headings and values of the lists are specified; their widths and alignment are not.

### Layout and behaviour
18. Shell: header with a menu button, drawer at the left with icons.
19. Theme: Vaadin Lumo with a small style sheet.
20. The logo (a paw with the name) and the decorative image (a dog and a cat) are SVG files I drew.
21. The owners list appears below the search field in the same view. It is not a view of its own.
22. An owner is selected in the list by a link on the name (original). Other parts of the row do nothing.
23. Actions are buttons; only the list and "Back to Home" use links.
24. Pets are shown as panels, with the values, the visits as a table, and the two actions.
25. Type is a select box, dates are date pickers, and the description is a single-line field.
26. Dates are shown and entered as yyyy-MM-dd. This is the notation of the feature tables; no feature says that it is the
    format on screen.
27. Enter submits the search. It does not submit the other forms, because it also confirms a date or a type there.
28. Notifications: top centre, 5 seconds, green for success and red for errors.
29. A field is also validated when it is left, not only when the form is submitted. So the pet name is checked against the
    database at that moment as well.
30. The pet forms show the owner; the visit form also shows birth date, type and owner (original). Only the names were
    specified.
31. No limit is set on the input fields themselves, so that too long input is rejected and not silently cut.
32. Characters are counted as Unicode code points, which is what PostgreSQL counts.
33. "Surrounding spaces" means Unicode white space as Java `strip` defines it, without the non-breaking space.
34. "Today" is the date of the server.
35. No log of who changed what, no technical constraint on double submission beyond the navigation that follows a save.

### Failures
36. A failure while saving or searching, so not during a navigation, shows the generic message as a notification and keeps
    the form. The features describe the error view for navigation only.
37. The same happens when a list fails while the user scrolls.
38. To show the error view for an unreadable directory, the view reads one vet before it opens. The list component itself
    reads too late.
39. If an owner or pet vanishes before its form is submitted, the update fails as in 36. Nothing in the application deletes
    records.
40. The unexpected failure is logged with its stack trace, the expected ones are not logged.

### Data
41. The reference data and the sample owners, pets and visits are in the migration `V2__reference_data.sql`, so every new
    installation contains them. The features never say whether the application ships with data. A real clinic would not want
    the sample customers.
42. All owners, the names of all pets, and the vets come from the features. Birth dates and types of Freddy, Lucky (of
    Estaban) and Sly are not in any active scenario: they come from the original. George is described only in the obsolete
    TC-010.
43. The visits of Samantha come from the original as well; those of Max are in UC-005.
44. The order of the rows, and so the identifiers, is the original's. UC-010 needs `owners/6` to be an ordinary owner.

### Schema
45. "Assigned from a sequence" is an identity column (`GENERATED BY DEFAULT`).
46. The pet name rule is a unique index on `(owner_id, lower(name))`.
47. Names of constraints and indexes; indexes for the foreign keys, the two list orders and the prefix search.
48. Foreign keys without cascading.
49. The descriptions of the attributes are column comments in the database, and the scenario compares them too.
50. Alphabetical order uses the ICU collation `und-x-icu`, so that it does not depend on the locale of the server. Capitals
    and accents are sorted as in a dictionary, not by character code.
51. Equal names are ordered by identifier, so that scrolling stays stable.

### Structure and technology
52. Feature packages: `owner` (with pets and visits), `vet`, `system` (shell, welcome, error view, shared form parts). Each
    has `ui` and `domain`. The features demand the two sub-packages but name no feature package.
53. Generated jOOQ code is in `ai.unifiedprocess.petclinic.jooq` under `target/`; it is exempt from the package rule.
54. Repositories: `OwnerRepository`, `PetRepository`, `VisitRepository`, `VetRepository`. Views call them directly, since
    services are forbidden.
55. Domain types are records. What a form edits (`ContactDetails`, `PetDetails`, `Visit`) is a record of its own, because
    Vaadin's binder fills complete records.
56. `OwnerListEntry` is a read model for the list row. One could call that a DTO (NFR-010); loading whole owners for a list
    seemed worse.
57. An owner with pets and visits is read with one query (`MULTISET`).
58. Versions: Vaadin 25.2.15, jOOQ 3.21.7 (the one of Spring Boot 4.1.1), Cucumber 8.1.0, ArchUnit 1.5.1, browserless
    test 1.1.2. The specified versions were all available.
59. Code generation: `testcontainers-jooq-codegen-maven-plugin` 0.0.5, at every build.
60. The frontend uses Vaadin's ready-made production bundle; `test` needs no Node.js.
61. Names of the environment variables for the database connection, and port 8080.

### Tests
62. The scenarios drive the real views, repositories and PostgreSQL through Vaadin's browserless test support. No browser
    takes part, so the browser side is not covered by `./mvnw test`. I checked the packaged application once by hand in
    Chrome: all kinds of error page, search, add pet, book visit, failing save. That script is not part of the delivery.
63. One test class per use case runs its feature file (NFR-008), `JourneysTest` runs the test cases and
    `SystemConstraintsTest` the rest.
64. Every scenario starts with the data of the migration, loaded again from the same file.
65. "X is on record" creates or corrects the record. "exactly these" replaces what is there. Pets that UC-004 gives without
    type and birth date get arbitrary ones.
66. "No data has changed" compares all seven tables, row by row, with the state after the last arranging step.
67. "Cannot be read from the database" renames the table, so the real query fails.
68. "While another Clinic User records the pet": a second transaction inserts the pet and commits only when PostgreSQL
    reports that the form's insert waits for it. So the collision is real and happens after the form's check.
69. "Another Clinic User changes ..." is a second user session that uses the real edit form.
70. "One scroll step" is the range the browser would request; the rows are counted as jOOQ reads them from the database.

## Contradictions, requirements not met, ambiguities

1. **NFR-006 is not met literally.** It wants `@UseCase` on each test method. Scenarios have no test methods, so the
   annotation is on the test class.
2. **NFR-013 is not delivered.** It names hooks in `.claude/hooks`, which are rules for a work session, not for the
   application. Nothing describes their content.
3. **NFR-006, NFR-008, NFR-010 and NFR-012 are checked by classes the features only name** (`UseCaseTraceabilityTest`,
   `ArchitectureTest`). I wrote both from the one-sentence rules. Whether they check what the authors meant is unknown.
4. **The scope of UC-010 is unclear.** FR-024 promises a readable message "with a way back" for every unexpected failure,
   UC-010 speaks of navigation only, and the forms say "never with the application error view" for invalid input. See
   decision 36: a failed save shows the message, without a link.
5. **UC-002 A2 can be broken by a later failure.** "An incomplete list is never presented", yet with lazy loading the
   database can fail after the first rows are shown. The user then sees the generic notification beside a list with gaps.
6. **NFR-001 "no fixed page size"**: the Vaadin grid has an internal page size of 50 rows. It has no visible effect, but a
   literal reading is not met.
7. **NFR-011 "exactly one implementation per rule"**: "already exists" is set in two places of the one form, by the check
   before saving and by the collision while saving. The text is defined once.
8. **Separators differ.** UC-004 shows pets as `Max Samantha` and UC-002 shows specialties as `dentistry, surgery`. Both are
   implemented as written. A pet with a space in its name cannot be told from two pets.
9. **Label case differs.** "Last name" in the search, "Last Name" in the forms. Implemented as written.
10. **The telephone column holds 20 characters, the rule allows exactly 10.** Implemented as written.
11. **C-009 (parity) points outside the specification.** It is a requirement with High priority, but without access to the
    original it can neither be implemented nor checked.
12. **The reference data is never listed.** The step "the clinic's reference data is on record" has no table. The test cases
    check parts of it, and the rest had to come from knowledge of the original (decisions 41 to 44).
13. **The vision says technology and quality live in `requirements.feature`.** They are in `quality.feature`.
14. **jOOQ 3.21 with PostgreSQL 17 (C-004, C-005)**: the open source edition logs a warning that it expects a newer
    database. All queries of the application work.
15. **Anonymous access and "nobody is logged in"** can hardly fail, because there is no login at all. The step checks that
    the request has no user.
16. **The order of the fields, the position of the buttons and all visual design** are open, apart from the field order in
    the "exactly the fields" steps.
17. **Search terms inside quotes.** UC-004 produces steps such as `searches for ""  Dav""`. I read the inner quotes as the
    notation that keeps spaces. This notation is explained nowhere, just as `today +60` and `30 + 1 characters` are not.
