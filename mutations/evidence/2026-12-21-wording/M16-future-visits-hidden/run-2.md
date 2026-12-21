I audited UC-009 against the code and the tests. **The status `Done` is not justified.** Step 2 is only partly implemented, and one test asserts the opposite of what the specification says. Everything else is covered.

## UC-009 Book Visit for Pet — implementation and tests

Implementation 22/23 · Tests 22/23 (1 unit n/a) · Spec: docs/use_cases/UC-009-book-visit-for-pet.md

Paths: main code is under `src/main/java/ai/unifiedprocess/petclinic/`. `View` is `visit/ui/BookVisitForPetView.java`, `Form` is `visit/ui/VisitForm.java`, `Repo` is `visit/domain/VisitRepository.java`, `Details` is `owner/ui/ViewOwnerDetailsView.java`. `T` is `src/test/java/ai/unifiedprocess/petclinic/visit/ui/UC009BookVisitForPetTest.java` and `T005` is `src/test/java/ai/unifiedprocess/petclinic/owner/ui/UC005ViewOwnerDetailsTest.java`.

| Unit     | Description                                                    | Implementation                     | Test                                   | Verdict |
|----------|----------------------------------------------------------------|------------------------------------|----------------------------------------|---------|
| Pre-1    | _None_                                                         | —                                  | —                                      | n/a (the spec says none; step 2, A2 and A3 resolve the owner and pet) |
| Step 1   | "Add Visit" next to the pet on Owner Details                   | Details:131-132                    | T005:226-234                           | Covered |
| Step 2   | Load owner and pet; date = today; pet name and **all** recorded visits, future ones included, ascending | View:96-106, View:108-119, Form:76 | T:48-56                                | **Partial** (future visits are filtered out, see Gap 1) |
| Step 3   | Adjust the date, enter a description, submit                   | Form:46-51, View:75                | T:58-59                                | Covered |
| Step 4   | Trim, then check date required, description not blank, max 255 | Form:54-66                         | T:121-129, T:259-275, T:280-295        | Covered |
| Step 5   | Record the visit                                               | View:124, Repo:36-44               | T:70-73                                | Covered |
| Step 6   | Return to Owner Details with "Your visit has been booked"      | View:43, View:125-127              | T:62-64                                | Covered |
| A1       | Missing description: "required", date kept, continue at step 3 | Form:62, Form:91-93                | T:78-104                               | Covered |
| A2       | Pet missing or not the owner's: error view                     | View:99-104                        | T:157-167, T:172-183                   | Covered |
| A3       | Owner not found: error view                                    | View:96-97                         | T:187-200                              | Covered |
| A4       | Cancel discards the entries and returns to Owner Details       | View:78-79                         | T:140-153                              | Covered |
| A5       | Description too long: field error, all values kept             | Form:64-65                         | T:259-276                              | Covered |
| A6       | Missing date: "required", description kept                     | Form:54-56                         | T:300-315                              | Covered |
| BR-001   | Non-blank description; spaces only counts as blank             | Form:61-62                         | T:108-117, T:121-136, T:95-103         | Covered |
| BR-002   | Default date is today                                          | Form:75-76                         | T:56, T:70-73                          | Covered |
| BR-003   | Owner/pet consistency                                          | View:101-104                       | T:157-167 (rejected), T:45-73 (allowed) | Covered |
| BR-004   | Date required; any date accepted, even before the birth date   | Form:53-56                         | T:204-221, T:225-240, T:300-308        | Covered |
| BR-005   | At most 255 characters, error on the field                     | Form:63-65                         | T:259-276 (rejected), T:280-296 (allowed) | Covered |
| BR-006   | Entries kept when rejected                                     | Form:91-93                         | T:89-90, T:271-273, T:309-310          | Covered |
| BR-007   | Spaces trimmed before validating and saving                    | Form:59-60                         | T:280-296                              | Covered |
| Post-S-1 | New visit record exists, linked to the pet                     | Repo:36-44 (sets `PET_ID`)         | T:70-73                                | Covered |
| Post-S-2 | Visit appears in the history on Owner Details                  | Details:143-151                    | T:70-73, T:217-219                     | Covered |
| Post-F-1 | No visit is recorded                                           | View:123 (saves only after validation) | T:113-116, T:133-135, T:149-152, T:312-314 | Covered |
| NFR-003  | A pet's visits by ascending date                               | Repo:30-31                         | T:52 (seed rows inserted out of order) | Covered |

### Gaps

1. **Step 2 hides future visits (`Partial`).** Step 2 says the form shows all of the pet's recorded visits, "those dated in the future included". `BookVisitForPetView.java:110-112` filters them out with `.filter(v -> !v.visitDate().isAfter(today))`. That filter looks like a leftover from before OQ-003's answer was written into step 2. Fix: remove the filter in the view (`/use-case-implement UC-009`).
2. **One test asserts the opposite of step 2.** `UC009BookVisitForPetTest.java:242-255` (`visitFormListsTheRecordedVisits`) books a visit two months ahead, reopens the form, and checks that only the two seeded visits are listed. So it passes only while the future visit is hidden, and it will fail once Gap 1 is fixed. It needs to check that the future visit is listed after the seeded ones, in ascending order (`/use-case-test UC-009`).
3. **Missing requirement marker (traceability only).** The Markers table puts `requirements = {"NFR-…"}` into `@UseCase`, but no test method names `NFR-003`. The ordering check at `T:52` is real evidence, so the unit stays `Covered`. Adding `requirements = {"NFR-003"}` there (or on the fixed step 2 test) makes the link explicit.

### Drift

None found. The routes, form fields, labels and messages all match the spec. The journey tests TC-001, TC-002 and TC-003 each list UC-009 in their `@TestCase` itineraries. I did not open the test case documents, so I have not checked those lists against their Flow tables.

### Open questions

No question is `Open` or `Answered` on UC-009 or on its linked requirements. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`. OQ-003's answer is in step 2, but the code has not caught up with it yet (Gap 1).

### Suggested status

The `**Status:** Done` line is not justified. Step 2 is not fully implemented, and its test checks the opposite behaviour. Because `Done` turns on the traceability sensor, that status claims something the code does not do. The correct value today is `Approved`. `Implemented` becomes justified once the filter in Gap 1 is gone, and `Tested` once Gap 2 is fixed and you confirm the suite passes. `Done` comes after that, through `/acceptance-protocol`. I have not changed the `**Status:**` line; that is your call. I could not run any builds or tests.

---

**Next steps:**

- **Gap 1 (code):** `/use-case-implement UC-009`. This removes the future-date filter at `BookVisitForPetView.java:110-112` so the form shows every recorded visit, as step 2 requires.
- **Gaps 2 and 3 (tests):** `/use-case-test UC-009`. This rewrites `visitFormListsTheRecordedVisits` to check that the future visit is listed in ascending order, and adds `requirements = {"NFR-003"}`. Run it after Gap 1. The current test passes only while the filter is still there.
- **Status:** the audit suggests changing the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` to `Approved` for now. I haven't edited it.
- **Test suite:** I haven't run the tests in this conversation, so I can't tell you whether the suite passes. Once the gaps are closed, I can run `./mvnw test` and `./mvnw verify`, and then the status can move up from `Implemented`.

Should I run either command?
