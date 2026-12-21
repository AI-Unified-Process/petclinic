## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 (1 n/a) · Spec: /tmp/tmp.8fxQEaJncH/petclinic/docs/use_cases/UC-009-book-visit-for-pet.md

The spec says **Status: Done**, but one main-scenario step doesn't match the code, and the test for it checks the wrong behaviour.

Paths are under `src/main/java/ai/unifiedprocess/petclinic/` and `src/test/java/ai/unifiedprocess/petclinic/`. In the Test column, `Test` stands for `UC009BookVisitForPetTest.java`.

| Unit     | Description                                                   | Implementation                                                              | Test                                                                  | Verdict |
|----------|---------------------------------------------------------------|-----------------------------------------------------------------------------|-----------------------------------------------------------------------|---------|
| Pre      | Preconditions                                                 | —                                                                           | —                                                                     | n/a (spec says `_None — …_`; A2/A3 handle it) |
| Step 1   | "Add Visit" next to the pet on Owner Details                  | owner/ui/ViewOwnerDetailsView.java:131                                      | e2e/TC001VisitBookedForKnownPetIT.java:144                            | Covered |
| Step 2   | Load owner and pet, date = today, pet name, **all** visits including future ones, in UC-005 BR-001 order | visit/ui/BookVisitForPetView.java:96-106, 108-119; VisitForm.java:76 | Test:49-56, 244-255 | **Partial** (future visits filtered out; the test asserts the filter) |
| Step 3   | Adjust date, enter description, submit                        | VisitForm.java:46-51; BookVisitForPetView.java:75                           | Test:58-59                                                            | Covered |
| Step 4   | Trim, then check date required, description not blank, ≤ 255  | VisitForm.java:54-66                                                        | Test:121, 259, 280, 300                                               | Covered |
| Step 5   | Record the visit                                              | BookVisitForPetView.java:124; visit/domain/VisitRepository.java:36-43       | Test:70-73                                                            | Covered |
| Step 6   | Back to Owner Details, show "Your visit has been booked"      | BookVisitForPetView.java:43, 125-127                                        | Test:62-64                                                            | Covered |
| A1       | Missing description                                           | VisitForm.java:62                                                           | Test:78-104                                                           | Covered |
| A2       | Pet missing or owned by someone else, so error view           | BookVisitForPetView.java:99-104                                             | Test:157-168, 172-183                                                 | Covered |
| A3       | Owner not found, so error view                                | BookVisitForPetView.java:96-97                                              | Test:187-200                                                          | Covered |
| A4       | Cancel discards and returns                                   | BookVisitForPetView.java:78-79                                              | Test:140-153                                                          | Covered |
| A5       | Description too long                                          | VisitForm.java:64-65                                                        | Test:259-276                                                          | Covered |
| A6       | Date cleared                                                  | VisitForm.java:55                                                           | Test:300-315                                                          | Covered |
| BR-001   | Description required, spaces only counts as blank             | VisitForm.java:61-62                                                        | rejected Test:121, 78; allowed Test:45                                | Covered |
| BR-002   | Default date is today                                         | VisitForm.java:75-76                                                        | Test:56, 70; TC001…IT:148                                             | Covered |
| BR-003   | Owner and pet must match                                      | BookVisitForPetView.java:101-104                                            | rejected Test:157; allowed Test:45                                    | Covered |
| BR-004   | Date required, any date, not compared with birth date         | VisitForm.java:53-56                                                        | Test:204-221, 225-240, 300                                            | Covered |
| BR-005   | Max 255 characters, shown as a field error                    | VisitForm.java:63-65; V1__initial_schema.sql:44                             | rejected Test:259; allowed at 255 Test:280                            | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                     | VisitForm.java:89-93                                                        | Test:90, 272-273, 310                                                 | Covered |
| BR-007   | Spaces around the description removed (UC-003 BR-006)         | VisitForm.java:59-60                                                        | Test:280-295, 121                                                     | Covered |
| Post-S-1 | Visit record exists, linked to the pet                        | VisitRepository.java:36-43; BookVisitForPetView.java:123-124                | Test:70-73                                                            | Covered |
| Post-S-2 | Visit appears on Owner Details                                | ViewOwnerDetailsView.java:143-150                                           | Test:71-73                                                            | Covered |
| Post-F-1 | No visit recorded                                             | VisitForm.java:91-93 (empty result, so no insert)                           | Test:115-116, 134-135, 151-152, 313-314                               | Covered |
| NFR-003  | A pet's visits sorted by ascending date                       | VisitRepository.java:30-31                                                  | Test:52 (seed data deliberately inserted out of order)                | Covered |

### Gaps

1. **Step 2: the visit form hides future visits, and the test checks for that.** Step 2 says to show "all of its recorded visits, those dated in the future included". `BookVisitForPetView.java:110-112` removes them with `.filter(v -> !v.visitDate().isAfter(today))`. The heading "Previous Visits" at `:82` and the class Javadoc at `:35` still describe the old behaviour.
   - `visitFormListsTheRecordedVisits` (`UC009BookVisitForPetTest.java:243-255`) books a visit two months ahead, then asserts that only the two seeded visits are listed. It is labelled "Step 2" but checks the opposite of what Step 2 says. Because of that, the build stays green even though the code doesn't follow the spec.
   - Fix: drop the filter (and, as a matter of wording, the "Previous" heading), then change that test so it expects the future visit to appear after the seeded ones. Close with `/use-case-implement UC-009 ui`, then `/use-case-test UC-009`.

2. **Traceability (minor): no test names NFR-003.** The UI test row in the Markers table allows `requirements = {"NFR-…"}` on `@UseCase`. The ordering is tested (`Test:52`), but no `@UseCase` declares `requirements = {"NFR-003"}`. The behaviour is covered; this only affects tracing. Close with `/use-case-test UC-009`.

### Drift

None beyond gap 1. That one is a clear mismatch with the current wording of Step 2, and OQ-003 settled the question as "all visits", so the spec wins and this isn't a product decision. The BR markers in `VisitForm.java` and `BookVisitForPetView.java` match the current rule texts. There is one view, one form and one test class, so no parallel implementations. The `@TestCase` itineraries in TC-001/002/003 list UC-009, which matches their journeys.

### Open questions

No `Open` or `Answered` questions on UC-009 or on the requirements it links. OQ-001 and OQ-003 are `Resolved` (in BR-004 and Step 2).

### Suggested status

The spec says `Done`, but that isn't supported while Step 2 is only partly covered. The code doesn't yet justify `Implemented` or `Tested`, so `Approved` fits the code as it is. After gap 1 is fixed and you confirm the suite passes, `Tested` would be justified, and the use case would go on through `/acceptance-protocol` before `Done`. I haven't changed the `**Status:**` line; that's your call. I also haven't run any build or tests.

---

**What this means:** UC-009 is marked `Done`, but the booking form doesn't do what Step 2 says. It hides visits dated in the future, and the test for Step 2 expects them to be hidden. That's why the build still passes.

**Commands to close the gaps (I'll run one if you say so):**
- **Gap 1:** `/use-case-implement UC-009 ui` removes the filter that hides future visits, along with the "Previous Visits" wording. Then `/use-case-test UC-009` changes `visitFormListsTheRecordedVisits` so it expects the future visit to be listed.
- **Gap 2:** `/use-case-test UC-009` adds `requirements = {"NFR-003"}` to the `@UseCase` on the ordering test. It can go in the same run as gap 1.

**Status:** I haven't run any tests in this conversation. `Done` is the line to change: `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md`. The audit suggests `Approved` until gap 1 is fixed. After the fix, I can run `./mvnw test`, and `./mvnw verify` for the Playwright tests, to check whether `Tested` holds. Once the tests pass, `/acceptance-protocol` is the step before `Done`. I haven't edited the status line.
