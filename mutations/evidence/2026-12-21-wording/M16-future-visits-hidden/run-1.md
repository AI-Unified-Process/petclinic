The audit found one real gap: UC-009 is marked `Done`, but the booking form hides visits dated in the future, and a test checks for that wrong behaviour. I checked the gap myself: the filter is at `BookVisitForPetView.java:111`, and spec line 21 asks for future visits to be shown.

Here is the agent's report, unchanged:

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: /tmp/tmp.8fxQEaJncH/petclinic/docs/use_cases/UC-009-book-visit-for-pet.md

Stack: the stack file says this use case is tested in the UI layer (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only`, so a missing UC-009 browser test is not a gap. The TC-001, TC-002 and TC-003 journey tests still count as extra evidence. Paths below are relative to `src/main/java/ai/unifiedprocess/petclinic/` (code) and `src/test/java/ai/unifiedprocess/petclinic/` (tests).

| Unit     | Description                                                   | Implementation                                                    | Test                                                                                       | Verdict |
|----------|---------------------------------------------------------------|-------------------------------------------------------------------|--------------------------------------------------------------------------------------------|---------|
| Pre-1    | None                                                          | —                                                                 | —                                                                                          | n/a (the spec says `_None_`; A2/A3 handle a missing owner or pet) |
| Step 1   | "Add Visit" next to the pet on Owner Details                  | owner/ui/ViewOwnerDetailsView.java:131                            | owner/ui/UC005ViewOwnerDetailsTest.java:232; e2e/TC001VisitBookedForKnownPetIT.java:144     | Covered |
| Step 2   | Load owner and pet; form with today's date; pet name and **all** visits, future ones included, in UC-005 BR-001 order | visit/ui/BookVisitForPetView.java:96-106, VisitForm.java:76; **future visits filtered out at BookVisitForPetView.java:111** | UC009BookVisitForPetTest.java:49-56 (past visits only); **:243-255 asserts the opposite of the spec** | **Partial (future visits not shown, and the test locks in the wrong behaviour)** |
| Step 3   | Adjust date, enter description, submit                        | VisitForm.java:46-51; BookVisitForPetView.java:75                 | UC009BookVisitForPetTest.java:58-59, :210-212                                              | Covered |
| Step 4   | Trim (BR-007), require date and description (BR-001), length (BR-005) | VisitForm.java:54-66                                        | UC009BookVisitForPetTest.java:121, :259, :280, :300                                         | Covered |
| Step 5   | Record the visit                                              | BookVisitForPetView.java:124; visit/domain/VisitRepository.java:36-43 | UC009BookVisitForPetTest.java:70-73                                                    | Covered |
| Step 6   | Return to Owner Details with "Your visit has been booked"     | BookVisitForPetView.java:43, :125-127                             | UC009BookVisitForPetTest.java:62-64                                                        | Covered |
| A1       | Missing description: "required" error, date kept, continue    | VisitForm.java:62, :91-93; BookVisitForPetView.java:123           | UC009BookVisitForPetTest.java:78-104                                                       | Covered |
| A2       | Pet unknown or not the owner's: error view                    | BookVisitForPetView.java:99-104                                   | UC009BookVisitForPetTest.java:157-168, :172-183                                            | Covered |
| A3       | Owner not found: error view                                   | BookVisitForPetView.java:96-97                                    | UC009BookVisitForPetTest.java:187-200                                                      | Covered |
| A4       | Cancel discards and returns to Owner Details                  | BookVisitForPetView.java:78-79                                    | UC009BookVisitForPetTest.java:140-153                                                      | Covered |
| A5       | Description too long: field error, all values kept            | VisitForm.java:64-65                                              | UC009BookVisitForPetTest.java:259-276                                                      | Covered |
| A6       | Date cleared: "required" on date, description kept            | VisitForm.java:54-56                                              | UC009BookVisitForPetTest.java:300-315                                                      | Covered |
| BR-001   | Description non-blank; only spaces counts as blank            | VisitForm.java:60-62                                              | rejected :78, :121; accepted :45                                                           | Covered |
| BR-002   | Date defaults to today                                        | VisitForm.java:76                                                 | UC009BookVisitForPetTest.java:56, :70-73                                                   | Covered |
| BR-003   | Visit only through the owning owner                           | BookVisitForPetView.java:101-104                                  | rejected :157; accepted :45                                                                | Covered |
| BR-004   | Date required; any date, also before the birth date           | VisitForm.java:53-56 (required, no min/max)                       | accepted :204, :225; rejected :300                                                         | Covered |
| BR-005   | Description at most 255 characters, field error               | VisitForm.java:63-65                                              | rejected :259; 255 accepted :280                                                           | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                     | VisitForm.java:91-93                                              | UC009BookVisitForPetTest.java:89-90, :272-273, :310                                        | Covered |
| BR-007   | Surrounding spaces removed before validation and recording    | VisitForm.java:59-60                                              | UC009BookVisitForPetTest.java:280-296, :121                                                | Covered |
| Post-S-1 | New visit record linked to the pet                            | VisitRepository.java:36-43                                        | UC009BookVisitForPetTest.java:70-73 (reloaded from the database on Owner Details)          | Covered |
| Post-S-2 | Visit appears in the history on Owner Details                 | owner/ui/ViewOwnerDetailsView.java:143                            | UC009BookVisitForPetTest.java:71-73                                                        | Covered |
| Post-F-1 | No visit recorded                                             | BookVisitForPetView.java:123 (insert only on a valid form)        | UC009BookVisitForPetTest.java:115-116, :134-135, :151-152, :313-314                        | Covered |
| NFR-003  | A pet's visits ordered by ascending date                      | VisitRepository.java:30-31                                        | UC009BookVisitForPetTest.java:52 (seed data adds 2011 before 2009, V2__seed_reference_data.sql:51-52) | Covered |

### Gaps

1. **Step 2: the visit form does not show visits dated in the future, and a test asserts that it shouldn't.** Step 2 says the form shows "all of its recorded visits, those dated in the future included". OQ-003 resolved this as "All visits of the pet".
   - **Code:** `BookVisitForPetView.java:110-112` drops future visits with `.filter(v -> !v.visitDate().isAfter(today))`. The heading "Previous Visits" (`:82`) reflects that older reading.
   - **Test:** `visitFormListsTheRecordedVisits` (`UC009BookVisitForPetTest.java:243-255`) books a visit two months ahead, reopens the form, and asserts only the two seeded past visits. So it asserts the opposite of the spec, even though its name and comment claim to cover Step 2.
   - **Fix:** Remove the filter (and probably rename the heading) with `/use-case-implement UC-009 ui`. Then rewrite the test so the future visit appears last, after the seeded ones, with `/use-case-test UC-009`. Once the filter is gone, the existing test will fail as written.

### Drift

None found. No parallel view, repository or test class. Every `UC-009 BR-00x` marker in `VisitForm.java` and `BookVisitForPetView.java` matches a current rule. Every `@UseCase` scenario names an existing flow. The `@TestCase` lists of TC-001, TC-002 and TC-003 include UC-009, as their Flow tables do. The future-visit filter is a gap, not drift, because the spec explicitly excludes it.

Traceability note: the Markers table has no rows for `jooq-persistence-test`. That is not a gap, because that skill is below the UI integration layer and `/use-case-test` does not run it.

### Suggested status

The spec says `Done`, but the audit does not support it. Step 2 is not implemented as written, and the test suite asserts the contrary behaviour. `Approved` is what the code supports today. `Implemented` becomes justified once the filter is removed. `Tested` needs the corrected Step 2 test and a passing `./mvnw test` that you confirm. I have not run any build or test. From `Tested`, the way back to `Done` is `/acceptance-protocol`, not this audit. I did not change the `**Status:**` line; that is your call.

---

**What's next**

- **To close the gap**, run these two commands in order:
  1. `/use-case-implement UC-009 ui` removes the future-visit filter and fixes the "Previous Visits" heading.
  2. `/use-case-test UC-009` rewrites `visitFormListsTheRecordedVisits` so the future visit is expected, listed last.

  I'll run them if you say so.
- **Status:** the audit suggests lowering the `**Status:** Done` line (`docs/use_cases/UC-009-book-visit-for-pet.md:10`) to `Approved` for now. I haven't edited it.
- **Tests:** nothing has been built or tested in this session, so whether `./mvnw test` passes is unknown. I can run it if you want, but it won't change the suggestion here, because the failing point is a test that asserts the wrong behaviour.
