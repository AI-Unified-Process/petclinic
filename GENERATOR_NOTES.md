# Generator notes

The application was generated from the `.feature` files under `docs/` only.

Commands (Java 25 and Docker needed): `./mvnw test` runs all scenarios; `./mvnw spring-boot:test-run` starts the
application with a throwaway database; `./mvnw package` builds the production jar, which expects PostgreSQL at
`spring.datasource.*` (default `jdbc:postgresql://localhost:5432/petclinic`, user and password `petclinic`).

Result: 194 scenarios executed, 194 passed; 2 skipped (TC-010 and TC-011, `@status:Obsolete`). 6 plain JUnit tests
for the rules the features say are checked outside Gherkin also pass.

## Independence: what else was visible

- V1. The `CLAUDE.md` of the earlier implementation was in the generator's context. Its conventions were not applied on purpose, but they could not be unseen. It states, among other things, that there is no service layer, that the repository is the transaction boundary and that the database backs up the duplicate name check. The features state the same (NFR-010, NFR-012, NFR-011 and UC-007 A7). The class name `TestPetclinicApplication` also occurs there; it is the usual Spring Boot name.
- V2. During the browser check my application could not bind port 18080 because another PetClinic was already running there, and my script drove that one for a few seconds. I saw the text of its owner page and visit form (for example the heading "Owner Information", a column "Visit Date", and two visits of Samantha). Nothing was submitted or changed there as far as the output shows, its screenshots were deleted unseen, and nothing was taken over: all views and the data were already written, and were not changed afterwards to match. The check was repeated on a free port.
- V3. The generator knows the public Spring PetClinic from its training. Where C-009 ("parity with the original") was the only hint, this knowledge was used; those decisions are marked **(C-009)**.

## Decisions the features did not make

### Addresses and navigation
- D1. Given by the features: `/`, `vets`, `oups`, `owners/{id}`, `owners/{id}/edit`. Everything else was invented.
- D2. Find Owners is at `owners/find`, the new owner form at `owners/new` **(C-009)**.
- D3. The pet forms are at `owners/{id}/pets/new` and `owners/{id}/pets/{petId}/edit`, the visit form at `owners/{id}/pets/{petId}/visits/new` **(C-009)**.
- D4. Search form and owners list are one view; the list appears below the form. The features speak of a "Find Owners view" and an "Owners List" without saying whether they are two screens.
- D5. A search is not part of the address, so it is neither bookmarkable nor restored by the browser's back button.
- D6. An owner is opened by selecting the row (click or space key); there is no link in the row.
- D7. An identifier that is too large for an integer counts as "not found"; one that is not a number (`owners/abc`) is "Page not found".
- D8. When both owner and pet do not exist, "Owner not found" wins.

### Texts
- D9. Application title "AIUP PetClinic" in the header; page titles "<view> | AIUP PetClinic"; the headings of all views except the error view; the text "Welcome".
- D10. Button captions "Find Owner", "Update Owner", "Add Pet", "Update Pet", "Add Visit" and "Cancel"; only "Add Owner", "Edit Owner", "Add New Pet", "Edit Pet" and "Add Visit" on the details are specified. The submit button of the new owner form is also called "Add Owner".
- D11. Error text for an empty owner field: "required", taken from the pet and visit forms (UC-003 and UC-006 only say "rejected").
- D12. Error text for a telephone: "must be exactly 10 digits".
- D13. Error text for a length: "must not be longer than N characters" (only the number is specified).
- D14. Text that is not a date in a date field: "invalid date".
- D15. Pet and visit forms show no notification on rejection; only the owner forms have one specified.
- D16. Labels "Name", "Address", ..., "Owner", "Pet" on the details and above the forms; the headings "Pets and Visits" and "Previous Visits"; visit columns "Date" and "Description".

### Look and behaviour
- D17. Theme Aura, a drawer on the left, a header with a drawer toggle, icons in the navigation, all layout and spacing.
- D18. Logo and decorative picture were drawn for this project (SVG); the features describe neither. "Decorative" was read as: empty alternative text.
- D19. Dates are shown and typed as `yyyy-MM-dd` everywhere, independent of the browser's language; the features only use this format in tables.
- D20. Pets are shown as one panel each, with a table of visits; not as one grid.
- D21. Pet names in the owners list are separated by a space (UC-004 BR-004), specialties by a comma (UC-002).
- D22. The pet type is a select box, the description of a visit a one-line text field.
- D23. Enter submits a form from a text field only. Cancel does not ask for confirmation.
- D24. Notifications use the framework's defaults: bottom left, five seconds.
- D25. Fields are also validated when the user leaves them, not only on submit.
- D26. The maximum length is not enforced while typing, because longer input must be rejected with a message.
- D27. "Today" is the date of the server's time zone; the time zone of the browser is not asked for.
- D28. The visit form also shows the pet's birth date and type and the owner; only the pet's name is specified.

### Rules and failures
- D29. "Alphabetically" uses the ICU root collation (upper and lower case together, accents next to the base letter); equal names fall back to the identifier.
- D30. "Surrounding spaces" are Unicode white space (`String.strip`).
- D31. "10 digits" are ASCII digits.
- D32. Duplicate pet names are compared with the database's `lower()`.
- D33. Failures after navigation (the next rows cannot be loaded, a save fails) also lead to the error view with the generic message; UC-010 only covers failures while a view is prepared. Input is lost in that case.
- D34. The address bar keeps the address that failed.
- D35. Not-found messages and the demonstration are logged at INFO without stack trace, every other failure at ERROR with it.
- D36. HTTP status: the server answers the first request for any address with 200 and the error view appears afterwards, as is usual for Vaadin; the features do not mention status codes.
- D37. The veterinarians view counts the vets before it shows a grid, so an unreadable table leads to the error view and never to an empty list.
- D38. Updating an owner or pet that disappeared since the form was opened has no special treatment; the application cannot delete them.

### Data
- D39. The application ships with sample data in a migration: 6 vets, 3 specialties, 6 pet types, 10 owners, 13 pets, 2 visits. C-011 only says that reference data is loaded "directly into the database".
- D40. "The clinic's reference data" of the test cases must include owners and pets, because TC-001 to TC-013 rely on them; so the owners are part of the shipped data, in production as well.
- D41. Vets and owners were taken from UC-002 and UC-004; the order of the owners (and so Jean Coleman = 6, which fits `owners/6` in UC-010) follows the table in UC-004.
- D42. Birth date and type of most pets are scattered over UC-005, UC-007, UC-008 and the test cases. For Freddy, Lucky (Estaban) and Sly no feature states them; the values come from the original sample as I remember it **(C-009)**.
- D43. Visits were shipped only for Max, as in UC-005. The original also has visits of other pets, which the features never mention.
- D44. Identifiers are identity columns (backed by a sequence), starting at 1.
- D45. Names of constraints and indexes; an index on `visits.pet_id`; the unique index on `(owner_id, lower(name))`, whose first column also serves the owner's pets.
- D46. No index supports the search by last name. It is fast for a small clinic; the features give no numbers.
- D47. Foreign keys have no cascade.

### Technology and structure
- D48. Vaadin 25.2.15 and jOOQ 3.21.10 (the features give major and minor only). Spring Boot manages jOOQ 3.21.7; 3.21.10 was chosen so that generator and runtime agree.
- D49. Flyway, Testcontainers, PostgreSQL driver and JUnit versions are those of Spring Boot 4.1.1. Cucumber 8.1.0 and ArchUnit 1.5.1 are not specified. Vaadin 25.2.15 was built against Spring Boot 4.1.4; 4.1.1 as specified works.
- D50. jOOQ code is generated in every build by `testcontainers-jooq-codegen-maven-plugin` 0.0.5 into `target/`, package `ai.unifiedprocess.petclinic.database`.
- D51. Scenarios run with Vaadin's browserless test support (`browserless-test-spring` 1.1.2, the line built for 25.2), not in a real browser.
- D52. Two feature packages: `owner` (owners, pets and visits together) and `vet`. The features do not define what a feature is.
- D53. Layout, welcome page and error view are in a package `shell` that is not a feature package (see C1).
- D54. Records for owner, pet and visit are split into identifier and entered values (`Owner` / `ContactDetails`, `Pet` / `PetDetails`), so a form never handles an identifier (UC-003 BR-003).
- D55. Repositories are in `domain`; views call them directly (NFR-010 forbids services).
- D56. Each use case feature has its own Cucumber suite class `UC<NNN><Name>Test`; all other features share `SpecificationTest`.
- D57. Maven coordinates `ai.unifiedprocess:petclinic:1.0.0-SNAPSHOT`, database name and credentials, default port 8080.

### How steps were read
- D58. The database is reset to the shipped data before every scenario. "The owner X is on record" creates X, or gives the existing X these details.
- D59. "No data has changed" compares all seven tables with their state after the last "Given ... on record" step or the change by "another Clinic User".
- D60. "While another Clinic User records the pet": a second, uncommitted transaction holds the name; it commits only once the form's write is seen waiting. So both the form's check and the database constraint are really exercised.
- D61. "Cannot be read from the database": the table is renamed for the duration of the scenario.
- D62. "The user scrolls" and "one scroll step of N rows": the range of visible rows is moved as the browser would do it, and the rows jOOQ really read are counted.
- D63. "Searches for" first follows the navigation to Find Owners when another view is open.
- D64. "Nobody is logged in": the request has no user. As there is no login at all, this cannot fail.
- D65. "The application has no security library": no Spring Security, Shiro, Keycloak or pac4j on the class path.
- D66. "The code contains none of" searches `src/main/java`, not generated code or libraries.

## Contradictions, ambiguities, rules that could not be met

- C1. NFR-010 demands that every feature package contains exactly `ui` and `domain`. The welcome page (UC-001) and the error view (UC-010) have no domain. Resolved by not calling them a feature (D53).
- C2. NFR-006 demands `@UseCase` on each test method. Cucumber scenarios have no test methods, so the annotation is on the suite classes. NFR-006 and NFR-008 come from a time when the tests were not the features.
- C3. NFR-013 refers to hooks in `.claude/hooks` and to status audits. They belong to a way of working, not to the application, and no feature describes them. **Not delivered, not met.**
- C4. NFR-001 and two rules demand "no fixed page size", but Vaadin's grid always requests rows in pages of 50 internally. Met as far as the user can see: no page controls, and rows are fetched for the visible range only.
- C5. NFR-002 is met for the rows fetched. The total is counted with one extra query per list, whose cost does grow with the number of records; the features do not mention it.
- C6. NFR-011 says that the database never reports a rule to the user and that exactly one implementation does. UC-007 A7 and UC-008 A8 can only be detected by the database constraint. Resolved: the repository turns the violation into an exception and the form reports it with the same text; the form therefore has two places that can reject a name.
- C7. C-009 (parity with the original sample) has no automated check, and the original must not be looked at in this experiment. **Not verified.**
- C8. C-011 calls only vets, specialties and pet types reference data; the test cases use "the clinic's reference data" for owners and pets too (D40).
- C9. The search field is labelled "Last name" in UC-004, the form field "Last Name" in UC-003. Both were taken literally.
- C10. Pet names are separated by a comma in the background table of UC-004 and by a space in the list that is checked. The list was followed; names that contain spaces ("Basil II") are ambiguous there.
- C11. `vision.feature` refers to `use_cases.puml`, which is not there, and says that constraints live in `requirements.feature`; they are in `quality.feature`.
- C12. UC-010 BR-003 allows only three not-found messages, but says nothing about failures on saving (D33).
- C13. UC-008 BR-003 says the type "cannot be removed". The field offers no empty choice; a manipulated request could still send none and would be rejected as "required".
- C14. The column `telephone` holds 20 characters while only 10 digits are ever accepted. Followed literally.
- C15. `entity_model.feature` lists columns, keys and references, but the steps do not demand that no further index or constraint exists. The index on `visits.pet_id` was not seen as a deviation from NFR-009.
- C16. The vision demands speed "at the desk", and `quality.feature` says itself that no thresholds are given. Nothing was measured.
- C17. Rules marked "Checked outside Gherkin by ArchitectureTest / UseCaseTraceabilityTest" name tests without describing them. Both were written from the text of the rules.
- C18. The features describe no order of form fields except through the tables; the order of the tables was used.

## What the passing scenarios do not show

- The browserless tests do not run JavaScript, so layout, keyboard handling and the look are not covered. The application was checked once by hand-written script in Chrome (search, details, booking a visit, adding a pet, all error pages, failures while loading rows and while saving).
- That check found two defects the 194 green scenarios had not: Enter on "Cancel", in the date field or on the type would also have submitted the form, and a style meant for the pet panels hit the pet's name on the visit form. Both are fixed.
- To see whether the steps really check something, five faults were planted in a copy (wrong visit order, unhandled name conflict, exception message on the error view, missing birth date check, one row too many per scroll step). 18 scenarios failed, at least one for each fault.
