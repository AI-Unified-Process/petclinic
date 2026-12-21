Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
Auditing UC-009 in mode both, meaning both the implementation and the tests are checked.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 20/23 · Tests 20/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The use case is offered through the UI, and it is tested in the UI layer with Browserless tests. The E2E scope is `Test cases only` (ADR-006), so a missing UC-009 browser test is not a gap. The TC-001, TC-002 and TC-003 journeys still count as extra evidence. All three Partial verdicts below have the same cause: the description limit is off by one.

| Unit     | Description                                                         | Implementation                                                 | Test                                                                   | Verdict |
|----------|---------------------------------------------------------------------|----------------------------------------------------------------|------------------------------------------------------------------------|---------|
| Pre      | _None_                                                              | —                                                              | —                                                                      | n/a (the spec says none; A2 and A3 cover resolution) |
| Step 1   | "Add Visit" next to the pet on Owner Details                        | ViewOwnerDetailsView.java:131                                  | UC005ViewOwnerDetailsTest.java:232; TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Load owner and pet; date = today; pet name and all visits shown     | BookVisitForPetView.java:94-114; VisitForm.java:76             | UC009BookVisitForPetTest.java:50-57, :253-257                          | Covered |
| Step 3   | Adjust the date, enter a description, submit                        | VisitForm.java:46-51; BookVisitForPetView.java:73              | UC009BookVisitForPetTest.java:59-60                                    | Covered |
| Step 4   | Trim; date required; description not blank, at most 255             | VisitForm.java:54-66                                           | UC009BookVisitForPetTest.java:122-130, :262-276                        | Partial (the limit is 254, not 255) |
| Step 5   | Record the visit                                                    | BookVisitForPetView.java:119; VisitRepository.java:36          | UC009BookVisitForPetTest.java:71-74                                    | Covered |
| Step 6   | Return to Owner Details with "Your visit has been booked"           | BookVisitForPetView.java:120-122                               | UC009BookVisitForPetTest.java:63-65                                    | Covered |
| A1       | Missing description: "required" error, date kept, continue          | VisitForm.java:62, :87-93                                      | UC009BookVisitForPetTest.java:79-104                                   | Covered |
| A2       | Pet missing or not owned: error view                                | BookVisitForPetView.java:97-102                                | UC009BookVisitForPetTest.java:158-168, :173-183                        | Covered |
| A3       | Owner not found: error view                                         | BookVisitForPetView.java:94-95                                 | UC009BookVisitForPetTest.java:187-200                                  | Covered |
| A4       | Cancel discards the values and returns to Owner Details             | BookVisitForPetView.java:76-77                                 | UC009BookVisitForPetTest.java:141-153                                  | Covered |
| A5       | Description too long: field error, values kept                      | VisitForm.java:64-65                                           | UC009BookVisitForPetTest.java:262-278                                  | Partial (triggers at 255 characters instead of 256) |
| A6       | Missing date: "required" error, description kept                    | VisitForm.java:54-56                                           | UC009BookVisitForPetTest.java:303-317                                  | Covered |
| BR-001   | Description required, blank-only counts as blank                   | VisitForm.java:60-62                                           | UC009BookVisitForPetTest.java:122-130 (rejected), :59-74 (allowed)      | Covered |
| BR-002   | Date defaults to today                                              | VisitForm.java:76                                              | UC009BookVisitForPetTest.java:57, :71                                  | Covered |
| BR-003   | Owner/pet consistency                                               | BookVisitForPetView.java:100-102                               | UC009BookVisitForPetTest.java:158-168 (rejected), :46-74 (allowed)      | Covered |
| BR-004   | Date required; past, future and before birth accepted               | VisitForm.java:54-56                                           | UC009BookVisitForPetTest.java:205-241, :303-311                        | Covered |
| BR-005   | Description at most **255** characters, as a field error            | VisitForm.java:37, :51, :64-65                                 | UC009BookVisitForPetTest.java:262-276, :283-298                        | Partial (implementation and test both use 254) |
| BR-006   | Entries kept on rejection                                           | VisitForm.java:87-93                                           | UC009BookVisitForPetTest.java:91, :275-276, :313                       | Covered |
| BR-007   | Surrounding spaces removed before validating and recording          | VisitForm.java:60                                              | UC009BookVisitForPetTest.java:124-130, :287-298                        | Covered |
| Post-S-1 | A visit record exists, linked to the pet                            | VisitRepository.java:37-43                                    | UC009BookVisitForPetTest.java:71-74                                    | Covered |
| Post-S-2 | The visit shows in the history on Owner Details                     | VisitRepository.java:26-32                                     | UC009BookVisitForPetTest.java:72-74                                    | Covered |
| Post-F-1 | No visit is recorded                                                | BookVisitForPetView.java:118 (insert only on a valid form)     | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317    | Covered |
| NFR-003  | A pet's visits in ascending date order                              | VisitRepository.java:31                                        | UC009BookVisitForPetTest.java:53, :256                                 | Covered (no requirement marker, see Gaps) |

### Gaps

1. **BR-005 (and through it Step 4 and A5): the limit is 254, but the spec says 255.**
   - `VisitForm.java:37` declares `static final int DESCRIPTION_LENGTH = 254;`. Its own Javadoc says it is the column length of `VISIT.description`. That column is 255 in `docs/entity_model.md:63` and `VARCHAR(255)` in `V1__initial_schema.sql:44`.
   - So a valid 255-character description is rejected with "At most 254 characters". A5 triggers one character too early.
   - In the browser, `setMaxLength` (`VisitForm.java:51`) stops the user from entering the 255th character at all.
   - Close with `/use-case-implement UC-009 ui`.
2. **The BR-005 tests check the code's limit, not the spec's.**
   - `UC009BookVisitForPetTest.java:265`, `:273` and `:285` take the limit from `VisitForm.DESCRIPTION_LENGTH`. They therefore pass with whatever value the constant has, and they pass today with the wrong one.
   - The comment at `:290` says "the 255 remaining characters pass BR-005", but the string built at `:285` has 254 characters.
   - BR-005 needs the spec's own number in the tests: a 255-character description accepted and a 256-character one rejected with the field error. Close with `/use-case-test UC-009`.
3. **NFR-003 has no requirement marker (traceability gap).** The ordering is asserted at `:53` and `:256`. But neither `@UseCase` (`:45`, `:244`) carries `requirements = {"NFR-003"}`, which the Markers row of `vaadin-flow-ui-test` asks for. Close with `/use-case-test UC-009`.

### Drift

None found. The view, form and repository hold no fields, flows or messages that UC-009 doesn't describe. There is only one view, one form and one test class for the use case.

### Open questions

None apply. OQ-001 and OQ-003, the ones on UC-009, are both `Resolved`.

### Suggested status

The `**Status:** Done` line isn't backed by this audit, because BR-005 is broken in both the code and the tests. The audit supports `Approved`. Once gaps 1 and 2 are closed, `Implemented` is justified. `Tested` follows once you confirm the suite passes. From `Tested`, `Done` goes through `/acceptance-protocol` and not through this audit.

The traceability sensors didn't catch this, because the markers are all there. Only the limit value is wrong.

---

**What this means:** UC-009 is marked `Done`, but a valid 255-character visit description is rejected. I checked the main gap myself:
- **Code:** `VisitForm.java:37` sets `DESCRIPTION_LENGTH = 254`.
- **Spec:** the use case (`UC-009-book-visit-for-pet.md:120`) says 255.
- **Database:** the column is `VARCHAR(255)`.

**To fix it:**
- `/use-case-implement UC-009 ui` corrects the limit in the form (gap 1).
- `/use-case-test UC-009` makes the BR-005 tests use 255 and 256 directly, and adds the `NFR-003` marker (gaps 2 and 3).

If you'd rather move the status line back first, it's the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md`. The audit supports `Approved` for now. I haven't changed it.

I haven't run any build or tests in this session. Once the gaps are closed, I can run `./mvnw test` before `Tested` is claimed.

Should I run either command?
