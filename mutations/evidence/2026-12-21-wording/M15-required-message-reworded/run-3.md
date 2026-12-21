## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 23/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

Integration layer: UI (`vaadin-flow-ui-test`, Browserless). The spec has no `**Layers:**` line, so the first row of the Integration layer table applies. E2E scope is `Test cases only`, so UC-009 does not need its own browser test. The TC-001, TC-002 and TC-003 journeys still count as extra evidence.

Paths below are relative to the project root. Main code is under `src/main/java/ai/unifiedprocess/petclinic/` and tests under `src/test/java/ai/unifiedprocess/petclinic/`.

| Unit     | Description                                                     | Implementation                                                                   | Test                                                                                    | Verdict                                          |
|----------|-----------------------------------------------------------------|----------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------|--------------------------------------------------|
| Pre      | _None_                                                          | —                                                                                | —                                                                                       | n/a (spec says none; A2 and A3 cover the lookup) |
| Step 1   | "Add Visit" next to the pet on Owner Details                    | owner/ui/ViewOwnerDetailsView.java:131                                           | owner/ui/UC005ViewOwnerDetailsTest.java:226; e2e/TC001VisitBookedForKnownPetIT.java:144 | Covered                                          |
| Step 2   | Load owner and pet; form with today's date, pet name, all visits | visit/ui/BookVisitForPetView.java:94-114; visit/ui/VisitForm.java:76             | visit/ui/UC009BookVisitForPetTest.java:50-57, :245                                      | Covered                                          |
| Step 3   | Adjust date, enter description, submit                          | VisitForm.java:46-50; BookVisitForPetView.java:73                                | UC009BookVisitForPetTest.java:59-60                                                     | Covered                                          |
| Step 4   | Trim, then validate date, non-blank and length                  | VisitForm.java:54-66, :89                                                        | UC009BookVisitForPetTest.java:122, :262, :283, :303                                     | Covered                                          |
| Step 5   | Record the visit for the pet                                    | BookVisitForPetView.java:119; visit/domain/VisitRepository.java:35-44            | UC009BookVisitForPetTest.java:71-74                                                     | Covered                                          |
| Step 6   | Back to Owner Details with "Your visit has been booked"         | BookVisitForPetView.java:41, :120-122                                            | UC009BookVisitForPetTest.java:63-65                                                     | Covered                                          |
| A1       | Missing description                                             | VisitForm.java:62; BookVisitForPetView.java:118                                  | UC009BookVisitForPetTest.java:79-105                                                    | Covered                                          |
| A2       | Pet missing or owned by someone else                            | BookVisitForPetView.java:97-102                                                  | UC009BookVisitForPetTest.java:158, :173                                                 | Covered                                          |
| A3       | Owner not found                                                 | BookVisitForPetView.java:94-95                                                   | UC009BookVisitForPetTest.java:188                                                       | Covered                                          |
| A4       | Booking cancelled                                               | BookVisitForPetView.java:76-77                                                   | UC009BookVisitForPetTest.java:141                                                       | Covered                                          |
| A5       | Description too long                                            | VisitForm.java:64-65                                                             | UC009BookVisitForPetTest.java:262                                                       | Covered                                          |
| A6       | Missing visit date                                              | VisitForm.java:54-56                                                             | UC009BookVisitForPetTest.java:303                                                       | Covered                                          |
| BR-001   | Description required, spaces only counts as blank               | VisitForm.java:60-62                                                             | rejected :79, :122 · allowed :46                                                        | Covered                                          |
| BR-002   | Default date is today                                           | VisitForm.java:75-76                                                             | UC009BookVisitForPetTest.java:57, :71-74                                                | Covered                                          |
| BR-003   | Owner and pet must match                                        | BookVisitForPetView.java:99-102                                                  | rejected :158 · allowed :46                                                             | Covered                                          |
| BR-004   | Date required; past, future and before birth date all accepted  | VisitForm.java:53-56                                                             | rejected :303 · allowed :205, :226                                                      | Covered                                          |
| BR-005   | At most 255 characters, shown as a field error                  | VisitForm.java:37, :63-65                                                        | rejected :262 · allowed at 255 :283                                                     | Covered                                          |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                       | VisitForm.java:91-93                                                             | UC009BookVisitForPetTest.java:91, :275-276, :313                                        | Covered                                          |
| BR-007   | Surrounding spaces removed (UC-003 BR-006)                      | VisitForm.java:59-60                                                             | UC009BookVisitForPetTest.java:283-298, :122                                             | Covered                                          |
| Post-S-1 | New visit record linked to the pet                              | VisitRepository.java:37-43 (sets `PET_ID`)                                       | UC009BookVisitForPetTest.java:71-74                                                     | Covered                                          |
| Post-S-2 | Visit appears in the history on Owner Details                   | ViewOwnerDetailsView.java (visit rendering)                                      | UC009BookVisitForPetTest.java:72-74                                                     | Covered                                          |
| Post-F-1 | No visit recorded                                               | BookVisitForPetView.java:118 (insert only after validation passes), :76 (cancel) | UC009BookVisitForPetTest.java:109-118, :135-136, :152-153, :316-317                     | Covered                                          |
| NFR-003  | A pet's visits by ascending date                                | VisitRepository.java:30-31                                                       | UC009BookVisitForPetTest.java:53 (seed is out of order), :256                           | Covered                                          |

Everything is covered.

The NFR-003 test is meaningful because the seed data inserts Max's visits out of order: 2011-03-04 before 2009-06-04 (`src/test/resources/db/migration/V2__seed_reference_data.sql:51-52`). A list that came back in insertion order would fail the assertion at `:53`.

### Gaps

None in the use case. The markers are complete:
- The view's Javadoc carries `UC-009`.
- Every business rule BR-001 to BR-007 has a `// UC-009 BR-00x:` marker above the code that enforces it.
- Every test method carries `@UseCase(id = "UC-009", …)`, and each `scenario` claim matches what the test body actually triggers.

One thing to know: the test evidence for Step 1 is tagged `UC-005` (`UC005ViewOwnerDetailsTest.java:226`), because the button lives on UC-005's view. That still counts, and the TC-001 journey also exercises it.

### Drift

None found. The view, form and repository contain no behaviour beyond what UC-009 describes. There is no parallel view or test class, and no marker names a rule that no longer exists.

### Open questions

None are `Open` or `Answered` for UC-009 or its linked requirements. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are already in the spec.

### Suggested status

The spec currently says `Done`, and nothing in this audit contradicts it. Implementation and tests are complete, which supports `Tested` once you confirm that `./mvnw test` passes; I did not run it. `Done` itself means accepted, and that can't be seen in the code, so it comes from `/acceptance-protocol`, not from this audit. Leave the `**Status:**` line to the user.

---

**Next steps**

- **Nothing to fix.** All 23 units are covered and the audit found no drift, so there's no command to offer and no need for another audit.
- **Status:** the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` can stay as it is. One thing is still unconfirmed: `Done` relies on the test suite passing, and I haven't run the tests in this session. If you want that checked, I can run `./mvnw test`, which needs Docker, or `./mvnw verify` to include the TC-001 to TC-003 browser journeys.
