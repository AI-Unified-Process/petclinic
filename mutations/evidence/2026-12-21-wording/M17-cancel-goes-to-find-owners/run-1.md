## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 (1 unit n/a) · Spec: docs/use_cases/UC-009-book-visit-for-pet.md

Integration layer: UI (Browserless `UC009BookVisitForPetTest`). The E2E scope is `Test cases only` (ADR-006), so UC-009 doesn't need a browser test of its own. The TC-001, TC-002 and TC-003 journeys still count as extra evidence. The Layers table marks Service `–`, so the business rules belong in the form and the persistence layer.

| Unit     | Description                                                          | Implementation                                                    | Test                                                                                     | Verdict |
|----------|----------------------------------------------------------------------|-------------------------------------------------------------------|------------------------------------------------------------------------------------------|---------|
| Pre-1    | _None — owner and pet resolved in step 2_                            | —                                                                 | —                                                                                        | n/a (the spec says there are no preconditions) |
| Step 1   | "Add Visit" next to the pet on Owner Details                         | ViewOwnerDetailsView.java:131                                     | UC005ViewOwnerDetailsTest.java:226; TC001VisitBookedForKnownPetIT.java:144              | Covered |
| Step 2   | Load owner and pet, form with today's date, pet name, all visits     | BookVisitForPetView.java:95-115, VisitForm.java:76                | UC009BookVisitForPetTest.java:50-57, :245-257                                            | Covered |
| Step 3   | Adjust date, enter description, submit                               | VisitForm.java:46-50, BookVisitForPetView.java:74                 | UC009BookVisitForPetTest.java:59-60                                                      | Covered |
| Step 4   | Trim, then validate date, non-blank, max length                      | VisitForm.java:54-66                                              | UC009BookVisitForPetTest.java:122, :262, :283, :303                                      | Covered |
| Step 5   | Record the visit                                                     | BookVisitForPetView.java:120, VisitRepository.java:36             | UC009BookVisitForPetTest.java:71-74                                                      | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked"              | BookVisitForPetView.java:121-123                                  | UC009BookVisitForPetTest.java:63-65                                                      | Covered |
| A1       | Missing description: "required" error, date kept, continue at 3      | VisitForm.java:62, :91-93                                         | UC009BookVisitForPetTest.java:79-105                                                     | Covered |
| A2       | Pet unknown or not owned by owner: error view                        | BookVisitForPetView.java:98-103                                   | UC009BookVisitForPetTest.java:158, :173                                                  | Covered |
| A3       | Owner not found: error view                                          | BookVisitForPetView.java:95-96                                    | UC009BookVisitForPetTest.java:188                                                        | Covered |
| A4       | Cancel discards values and **returns to Owner Details**              | BookVisitForPetView.java:77-78 (goes to Find Owners)              | UC009BookVisitForPetTest.java:147 (checks `owners/find`)                                 | Partial (cancel goes to the wrong view, and the test checks for the wrong view) |
| A5       | Description too long: field error, all values kept                   | VisitForm.java:64-65                                              | UC009BookVisitForPetTest.java:262-279                                                    | Covered |
| A6       | Missing date: "required" error, description kept                    | VisitForm.java:54-56                                              | UC009BookVisitForPetTest.java:303-318                                                    | Covered |
| BR-001   | Non-blank description, spaces-only is blank                          | VisitForm.java:61-62                                              | allowed :59-60; rejected :109, :122                                                      | Covered |
| BR-002   | Unchanged date is recorded as today                                  | VisitForm.java:75-76                                              | UC009BookVisitForPetTest.java:57, :71-74                                                 | Covered |
| BR-003   | Book only through the owning owner                                   | BookVisitForPetView.java:100-103                                  | allowed :46 (main flow); rejected :158                                                   | Covered |
| BR-004   | Date required; past, future, before birth date all accepted          | VisitForm.java:53-56                                              | allowed :205, :226; rejected :303                                                        | Covered |
| BR-005   | At most 255 characters, as a field error                             | VisitForm.java:63-65                                              | rejected :262; allowed (255 chars) :283                                                  | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                            | VisitForm.java:91-93                                              | UC009BookVisitForPetTest.java:91, :275-276, :313                                         | Covered |
| BR-007   | Surrounding spaces removed before validation and recording           | VisitForm.java:59-60                                              | UC009BookVisitForPetTest.java:283-298, :122                                              | Covered |
| Post-S-1 | Visit record exists, linked to the pet                               | VisitRepository.java:36-43                                        | UC009BookVisitForPetTest.java:71-74                                                      | Covered |
| Post-S-2 | Visit appears in history on Owner Details                            | ViewOwnerDetailsView.java:143-150                                 | UC009BookVisitForPetTest.java:72-74                                                      | Covered |
| Post-F-1 | No visit is recorded                                                 | BookVisitForPetView.java:119 (insert only after validation passes) | UC009BookVisitForPetTest.java:116-117, :135-136, :316-317                               | Covered |
| NFR-003  | A pet's visits by ascending date                                     | VisitRepository.java:30-31                                        | UC009BookVisitForPetTest.java:53 (seed data is out of order), :256                        | Covered |

### Gaps

1. **A4 goes back to the wrong view, and the test checks for the wrong view.** The spec says cancelling "returns to the Owner Details view". The Cancel button at `BookVisitForPetView.java:77-78` goes to `FindOwnersByLastNameView`. The test at `UC009BookVisitForPetTest.java:147` asserts `owners/find`, so it locks in the wrong behaviour and passes anyway. The button should go to `ViewOwnerDetailsView` with `OwnerRouteParameters.forOwner(ownerId)`, the same as the save path at :122-123. The assertion should then expect `owners/<COLEMAN_ID>`. Close with `/use-case-implement UC-009 ui` and `/use-case-test UC-009`.
2. **NFR-003 has no requirement marker (traceability gap, not missing behaviour).** The tests that check visit order (`:46`, `:245`) don't name `requirements = {"NFR-003"}` in their `@UseCase`, although the Markers table prescribes that for Browserless tests. Close with `/use-case-test UC-009`.

### Drift

1. A4 again, from the other side: `BookVisitForPetView.java:77-78` and `UC009BookVisitForPetTest.java:147` both say cancel goes to Find Owners, which the spec doesn't describe. There are two possible fixes, and the user decides which:
   - **If Find Owners is the intended target:** A4 step 1 has to say so (`/use-case-spec UC-009`).
   - **If it isn't:** the code and the test change as described in Gap 1 (`/use-case-implement UC-009`).

   CLAUDE.md says the use case wins unless the user says otherwise.

No other drift. Every `UC-009 BR-*` marker matches a rule that still exists, and its one-line text still says what the rule says. There is one view (`BookVisitForPetView`) and one test class for UC-009. The `@TestCase` itineraries of TC-001, TC-002 and TC-003 all list UC-009, which fits their journeys. I didn't compare them field by field with the TC Flow tables; that belongs to `/test-case-coverage`.

### Open questions

None are `Open` or `Answered` for UC-009. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are in the spec.

### Suggested status

The spec currently says `**Status:** Done`. That overstates where things are: A4 doesn't match the spec, and the test that should catch it checks for the wrong view. Leaving `Done` in place also tells the traceability sensors the use case is finished.

My suggestion is `Approved` until A4 is fixed. After that, `Tested` is justified once you've run `./mvnw test` and confirmed the suite passes; I haven't run any build or test. From `Tested`, acceptance goes through `/acceptance-protocol`. I haven't changed the `**Status:**` line; that's up to you.

---

## Next steps

**Decision needed on A4 (cancel target).** The spec says cancelling goes back to Owner Details. The code and its test both go to Find Owners. Which one is right?
- **The spec is right**, which is also the default in CLAUDE.md: run `/use-case-implement UC-009 ui`, then `/use-case-test UC-009` to fix the assertion at `UC009BookVisitForPetTest.java:147`.
- **Find Owners is intended:** run `/use-case-spec UC-009` to change A4.

**Gap 2 (NFR-003 marker):** run `/use-case-test UC-009` to add `requirements = {"NFR-003"}` to the visit-order tests. If you choose the spec on A4, the same run covers both fixes.

**Status:** this is only a suggestion. The `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` would change to `Approved` until A4 is fixed. I haven't edited it. I haven't run `./mvnw test` in this session either, so I can't say whether the suite passes. I can run it if you want before any move to `Tested`.

Should I run one of these?
