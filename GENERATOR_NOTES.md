# Generator notes

Built from `docs/`, `DERIVATION_NOTES.md`, and public library documentation only. The Spring PetClinic source was not opened, but the developer knows the sample in general.

Run: `./mvnw verify` (everything), `./mvnw spring-boot:test-run` (local application with a Testcontainers database), `./mvnw test -Dtest=FeaturesTest -Dcucumber.features=docs/features/book_visit.feature` (one feature). Java 25 (`JAVA_HOME`) and Docker are necessary. The browser scenarios use Playwright, which downloads its Chromium on the first run.

## 1. Decisions that the specification does not make

Structure and technology

1. The code has two features, `owner` (owners, pets, visits, pet types) and `vet`, plus `shared` (frame, welcome page, error pages, form helpers). `shared` also has `ui` and `domain`, so the rule of NFR-010 needs no exception. The generated jOOQ classes are in `jooq`.
2. Views call repositories directly, because NFR-010 forbids services.
3. ArchUnit enforces NFR-010, NFR-012, and parts of NFR-011 and C-004. "Write" means a call of a writing method of `DSLContext`.
4. Versions: Vaadin 25.2.15, jOOQ 3.21.10 (Spring Boot manages 3.21.7, the code generator uses 3.21.10).
5. The theme is Aura with a green accent colour, one small style sheet, and a picture of a dog and a cat that was drawn for this project.

Database

6. Tables are `owners`, `pets`, `visits`, `pet_types`, `vets`, `specialties`, `vet_specialties`. Columns are the details in snake_case, references end with `_id`.
7. Numbers are `BIGINT` identity columns that only the database can assign.
8. There are indexes for the order of owners, vets, and visits. The specification does not mention indexes.
9. Foreign keys have no cascade, because nothing is ever removed.
10. Names of pet types and specialties are unique with regard to case. Only pet names ignore it.
11. Alphabetical order is the order of the database after `lower()`. With the collation of the Alpine image, letters with accents come after z.

Search and lists

12. `/owners` does the search for every way in. One match forwards to the record, no match forwards to `/owners/find?lastName=…`, where the term and the message are shown. This also holds for an address that is opened directly.
13. `/owners` without a parameter lists all owners.
14. The name in the owner list is the link to the record. A click on another part of the row does nothing.
15. The lists use offset paging with the page size of the Vaadin grid (50) and a count query. Columns cannot be sorted by the user.

Forms

16. The Enter key saves from every text and date field, and searches from the search field. In the type selection it only opens the list and chooses an entry.
17. The first field of each form has the focus. On the visit form it is the description, because the date is pre-filled.
18. The calendar opens with its button only, so that a typed date can be left with one Tab.
19. The type selection has an empty entry, because a scenario demands that a type can be missing in a correction too.
20. "Description" of a visit is a field with one line.
21. Messages also appear when the user leaves a changed field, and not only after the save.
22. Text fields have no maximum length in the browser, because the browser would cut a pasted text off.
23. Length counts Java characters, so an emoji counts as two.
24. When two users take the same pet name at the same moment, the unique index refuses the second save and the form runs its own check again. So there is one implementation of the message (NFR-011).
25. "Today" is the date of the server.

Texts and presentation

26. Empty states: "No pets are recorded for this owner." and "No visits are recorded for this pet."
27. The welcome page has one sentence of introduction.
28. "Page not found" is the heading of its page, followed by "There is no page at this address."
29. A confirmation stays 5 seconds at the bottom centre, where it covers no heading and no field.
30. The browser titles of the screens.
31. Labels and values for reading only are a description list, each pet is a card, and the visits are an HTML table.

Failures

32. The error page shows the message of an exception only if its type says that the text was written for users (`UserMessageException`). Everything else gets the general text.
33. A failure on an open screen, for example while saving, shows the error page inside the frame too. The address stays and the entries of the form are lost.
34. A number in an address has 1 to 18 digits. A longer one is an address that does not exist.
35. The application waits 5 seconds for a database connection instead of 30.
36. "Error" stays the last menu entry in every installation, also in production.

## 2. Contradictions, ambiguities, and weak scenarios

- **Navigation, "Every screen offers the navigation menu", example `Owners`:** the scenario registers one owner only. By FR-008 the application then opens the record and never the list. The step registers a second owner to reach the screen.
- **Pet details, "A missing detail is rejected", correction without `Type`:** a user can only get there if the form lets a stored type be cleared. Without this scenario the selection would have no empty entry.
- **The same sentence as precondition and as result:** `"Max" has the visit … on …` is a Given in "Owner record" and "Update pet" and a Then in "Book visit". The step decides by whether the scenario has saved something.
- **Almost the same sentences with different meanings:** `owner "X" has the pet "Y"` registers the owner too, `"X" has the pet "Y"` needs the owner to exist.
- **NFR-009 wants zero deviations**, but no document names tables, columns, number types, or indexes. Any choice passes.
- **NFR-004** wants the message of the failure, but nobody says which messages are harmless. See decision 32.
- **C-003** fixes Vaadin 25.2. This version logs at every start that it is no longer maintained and gets no security fixes.
- **C-004 and C-005:** the free edition of jOOQ 3.21 logs that PostgreSQL 17 is older than the versions it supports. No problem was seen.
- **Test data that proves little:** in "Owner record" the visits of Samantha are recorded in exactly the reverse order of their dates, so an application that lists the newest record first also passes that scenario. Another scenario catches it. The pet types of the sample are loaded alphabetically, so only "snake, cat, dog, bird" proves the order.
- **Redundant:** the three tables in "Access and scope" and "Navigation" open nearly the same screens three times. Most "Wording" scenarios repeat the scenario before them with the exact text. The two scenarios of the welcome page check the same things.
- **Not specified, found while building:** the Enter key; a failure while saving; a failure while scrolling; `/owners?lastName=` with one or no match; what happens with entries after a failure; the order of letters with accents; HTTP status codes; focus; small screens.

## 3. Scenarios that do not pass, and scenarios that are checked only partly

No scenario fails and none is pending (253 of 253 test runs pass).

Most steps use the real views, repositories, and PostgreSQL on the server without a browser. A real Chromium is used for long lists, access without a login, the text "last spring", the selection of a type, and the data that is sent to the browser.

Checked only partly:

- **Cannot be removed, cannot be changed, no screens for reference data:** the steps compare all actions and fields of the screens with the ones that are specified. They cannot prove that no other way exists.
- **"The only message at the field":** a Vaadin field shows one message at a time. The step proves which message it is, not that no second rule failed.
- **No technical detail is sent to the browser:** checked for the demonstration only, and without the static program files.
- **A scroll step costs the same:** the step counts fetched rows. The cost of the count query and of a large offset still grows with the list. NFR-002 speaks only of rows.
- **The confirmation does not interrupt the work:** the step checks that a duration is set and that the next action works while the confirmation is open. That it disappears was seen in the browser only.
- **A visit or a pet without a date:** the test tool cannot clear a date field like a user, so the step clears it on the server. Clearing the visit date was done by hand in the browser.
- **A picture of pets:** the step checks the text alternative and that the address delivers an image.
- **Relations between the records:** the step checks the numbers and that no further relation exists. Words such as "belongs to" or "holds" are not in a database.
- **The database is not available:** the database refuses connections. A network that swallows packets was not tried.
- **Two users at the same moment:** a lock on the table holds both inserts until both forms have passed their check, so the collision happens in every run.

No automated test covers the Enter key (decision 16) and a failure on an open screen (decision 33). Both were checked by hand in the browser.
