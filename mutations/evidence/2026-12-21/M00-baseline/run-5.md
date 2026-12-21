Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 23/23 (one unit n/a) · Spec: docs/use_cases/UC-009-book-visit-for-pet.md

The integration layer is **UI**: the use case has no `**Layers:**` line, so it falls to the first row of the Integration layer table, tested with `vaadin-flow-ui-test`. The E2E scope is `Test cases only`, so a missing UC-009 browser test is not a gap. The TC-001, TC-002 and TC-003 journeys still count as extra evidence. Paths below are relative to `src/main/java/ai/unifiedprocess/petclinic/` (implementation) and `src/test/java/ai/unifiedprocess/petclinic/` (tests).

| Unit     | Description                                                          | Implementation                                                           | Test                                                                                    | Verdict |
|----------|----------------------------------------------------------------------|--------------------------------------------------------------------------|-----------------------------------------------------------------------------------------|---------|
| Pre-1    | _None_                                                               | —                                                                        | —                                                                                       | n/a (the spec says "None": owner and pet are resolved in step 2, A2/A3) |
| Step 1   | "Add Visit" next to the pet on Owner Details                         | owner/ui/ViewOwnerDetailsView.java:131                                   | owner/ui/UC005ViewOwnerDetailsTest.java:226; e2e/TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Load owner and pet; date = today; pet name and all visits, ascending | visit/ui/BookVisitForPetView.java:94-114; visit/ui/VisitForm.java:76      | visit/ui/UC009BookVisitForPetTest.java:50-57, :244-258                                   | Covered |
| Step 3   | Adjust the date, enter a description, submit                         | visit/ui/BookVisitForPetView.java:73; visit/ui/VisitForm.java:54-66       | UC009BookVisitForPetTest.java:59-60, :211-213                                            | Covered |
| Step 4   | Trim, then check date given, description not blank, length           | visit/ui/VisitForm.java:54-66                                            | UC009BookVisitForPetTest.java:121, :261, :282, :302                                      | Covered |
| Step 5   | Record the visit                                                     | visit/domain/VisitRepository.java:36-44; BookVisitForPetView.java:119    | UC009BookVisitForPetTest.java:71-74                                                      | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked"              | visit/ui/BookVisitForPetView.java:41, :120-122                           | UC009BookVisitForPetTest.java:63-65                                                      | Covered |
| A1       | Missing description: "required" error, date kept, continue at step 3 | visit/ui/VisitForm.java:62, :91-93                                       | UC009BookVisitForPetTest.java:78-105                                                     | Covered |
| A2       | Pet unknown or of another owner: error view                          | visit/ui/BookVisitForPetView.java:97-102                                 | UC009BookVisitForPetTest.java:157-169, :172-184                                          | Covered |
| A3       | Owner not found: error view                                          | visit/ui/BookVisitForPetView.java:94-95                                  | UC009BookVisitForPetTest.java:187-201                                                    | Covered |
| A4       | Cancel: discard and go back to Owner Details                         | visit/ui/BookVisitForPetView.java:76-77                                  | UC009BookVisitForPetTest.java:140-154                                                    | Covered |
| A5       | Description too long: field error stating the max, values kept       | visit/ui/VisitForm.java:63-65                                            | UC009BookVisitForPetTest.java:261-279                                                    | Covered |
| A6       | Missing date: "required" error, description kept                     | visit/ui/VisitForm.java:54-56                                            | UC009BookVisitForPetTest.java:302-318                                                    | Covered |
| BR-001   | Description not blank; only spaces counts as blank                   | visit/ui/VisitForm.java:61-62                                            | allowed :59-65; rejected :108-118, :121-137                                              | Covered |
| BR-002   | Date defaults to today                                               | visit/ui/VisitForm.java:75-76                                            | UC009BookVisitForPetTest.java:57, :71                                                    | Covered |
| BR-003   | Visit booked only through the owning owner                           | visit/ui/BookVisitForPetView.java:99-102                                 | rejected :157-169; allowed main path :47-65                                              | Covered |
| BR-004   | Date required; any date accepted, also before the birth date         | visit/ui/VisitForm.java:53-56                                            | UC009BookVisitForPetTest.java:204-222, :225-241, :302-311                                | Covered |
| BR-005   | At most 255 characters, as a field error                             | visit/ui/VisitForm.java:63-65 (DB: resources/db/migration/V1__initial_schema.sql:44) | rejected :261-279; allowed at 255 :282-298                                  | Covered |
| BR-006   | Entered values kept on rejection (UC-003 BR-005)                     | visit/ui/VisitForm.java:91-93                                            | UC009BookVisitForPetTest.java:90-91, :274-276, :312-313                                  | Covered |
| BR-007   | Spaces trimmed before validation and recording (UC-003 BR-006)       | visit/ui/VisitForm.java:59-60                                            | UC009BookVisitForPetTest.java:121-130, :282-298                                          | Covered |
| Post-S-1 | A new visit record exists, linked to the pet                         | visit/domain/VisitRepository.java:36-44; visit/ui/VisitForm.java:90       | UC009BookVisitForPetTest.java:71-74 (read back from the database on Owner Details)       | Covered |
| Post-S-2 | The visit appears in the pet's history on Owner Details              | owner/ui/ViewOwnerDetailsView.java:143-151                               | UC009BookVisitForPetTest.java:72-74                                                      | Covered |
| Post-F-1 | No visit is recorded                                                 | visit/ui/BookVisitForPetView.java:118-119 (inserts only when valid)      | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317                      | Covered |
| NFR-003  | A pet's visits in ascending date order                               | visit/domain/VisitRepository.java:31                                     | UC009BookVisitForPetTest.java:53, :256                                                   | Covered |

All units are covered. Every rule has its enforcing code and a test for both the allowed and the rejected case. The `UC-009 BR-00x` markers in `VisitForm.java` and `BookVisitForPetView.java` match the current rule texts.

### Gaps

No missing behaviour. Two traceability points, neither of which holds back the status:

1. **NFR-003 is not named in the test markers.** `UC009BookVisitForPetTest.java:45` and `:244` check the ascending visit order, but their `@UseCase` has no `requirements = "NFR-003"`. The Markers table expects that attribute, and `UC005ViewOwnerDetailsTest.java:64` uses it for the same NFR. The behaviour is tested; only the id link is missing. `/use-case-test UC-009` closes it.
2. **The Markers table has no Migration row.** `stack.md` lists a Migration layer (`flyway-schema`) but has no marker row for it. So the `VARCHAR(255)` that backs BR-005 at `V1__initial_schema.sql:44` has no marker to search for. This is a gap of the layer skill, not of UC-009. Rerunning `flyway-schema` writes its rows.

### Drift

1. **The browser limits input before the trimming that BR-007 describes.** `visit/ui/VisitForm.java:51` calls `description.setMaxLength(255)`, so the browser stops input, and cuts off pasted text, at 255 characters *including* surrounding spaces. BR-007 says the length is counted *without* them. In a real browser, a 255-character description with surrounding spaces can never be entered, and A5's field error is unreachable. The A5 and BR-007 tests get past this by setting the value on the component directly (`:268`, `:287`). The spec does not describe this cap. Two possible fixes:
   - **Wanted:** UC-009 adds the input cap and says it counts the spaces (`/use-case-spec UC-009`).
   - **Not wanted:** remove the cap so only the server-side check applies (`/use-case-implement UC-009`).

   This is your decision; I recommend neither.

### Open questions

None open or answered for UC-009. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are in the spec.

### Suggested status

The spec is already at `Done`. The matrix supports `Tested`, as long as you confirm `./mvnw test` passes (I cannot run it). `Done` is an acceptance decision the code cannot show, so it rests on `/acceptance-protocol`, not on this audit. The drift item and the two traceability points do not contradict the current status. I have not changed the `**Status:**` line.

---

## What to do next

Every unit is covered. I haven't changed any code or specs. Three things are still open:

- **Gap 1: NFR-003 isn't named in the test markers.** `/use-case-test UC-009` adds `requirements = "NFR-003"` to the `@UseCase` markers in `UC009BookVisitForPetTest`.
- **Gap 2: the Migration layer has no row in the Markers table.** This belongs to the layer skill, not to UC-009. Re-running `/aiup-flyway:flyway-schema` writes the row.
- **The drift needs your decision:** should the browser keep cutting the description off at 255 characters *including* surrounding spaces?
  - If yes, the spec should say so: `/use-case-spec UC-009`.
  - If no, the code should drop the cap: `/use-case-implement UC-009`.

  I'll offer only the command that matches your answer.

**Status:** the audit supports keeping `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md`. That holds only if the suite passes, and I haven't run it in this session. Want me to run `./mvnw test`? `Done` itself rests on acceptance (`/acceptance-protocol`), not on this audit.

Tell me which of these to run.
