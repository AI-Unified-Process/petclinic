I audited UC-009 in mode both. The auditor's report is below exactly as it came back.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

One gap: step 2 is not built as the spec says, and a test checks for the wrong behaviour. Everything else is covered. The spec file says `**Status:** Done`, and this audit does not support that.

Integration layer: UI (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only`, so no `UC009…IT` is needed. The TC-001 journey still counts as evidence for step 1.

| Unit     | Description                                                       | Implementation                                                           | Test                                                                                              | Verdict |
|----------|-------------------------------------------------------------------|--------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------|---------|
| Pre      | _None_                                                            | —                                                                        | —                                                                                                 | n/a (spec says none; A2/A3 handle missing owner/pet) |
| Step 1   | "Add Visit" next to the pet on Owner Details                      | ViewOwnerDetailsView.java:131-132                                        | TC001VisitBookedForKnownPetIT.java:144                                                            | Covered |
| Step 2   | Load owner/pet; date = today; pet name and **all** recorded visits, future ones included, in UC-005 BR-001 order | BookVisitForPetView.java:96-119, VisitForm.java:76; **filter at BookVisitForPetView.java:111 drops future visits** | UC009BookVisitForPetTest.java:49-56; **:243-254 asserts that the future visit is absent** | Partial (future visits hidden; test checks for the wrong behaviour) |
| Step 3   | Adjust date, enter description, submit                            | VisitForm.java:46-51, BookVisitForPetView.java:75                        | UC009BookVisitForPetTest.java:58-59                                                               | Covered |
| Step 4   | Trim, then validate date / not blank / length                     | VisitForm.java:54-66                                                     | UC009BookVisitForPetTest.java:121-136, :258-296, :299-308                                         | Covered |
| Step 5   | Record the visit                                                  | BookVisitForPetView.java:124, VisitRepository.java:36-44                 | UC009BookVisitForPetTest.java:70-73                                                               | Covered |
| Step 6   | Back to Owner Details + "Your visit has been booked"              | BookVisitForPetView.java:43, :125-127                                    | UC009BookVisitForPetTest.java:62-64                                                               | Covered |
| A1       | Missing description: "required", date kept, continue at step 3    | VisitForm.java:62, :91-93                                                | UC009BookVisitForPetTest.java:77-104                                                              | Covered |
| A2       | Pet unknown or not owned: error view, ends                        | BookVisitForPetView.java:99-104                                          | UC009BookVisitForPetTest.java:156-168, :171-183                                                   | Covered |
| A3       | Owner not found: error view, ends                                 | BookVisitForPetView.java:96-97                                           | UC009BookVisitForPetTest.java:186-200                                                             | Covered |
| A4       | Cancel discards and returns to Owner Details                      | BookVisitForPetView.java:78-79                                           | UC009BookVisitForPetTest.java:139-153                                                             | Covered |
| A5       | Description too long: field error, all values kept                | VisitForm.java:64-65                                                     | UC009BookVisitForPetTest.java:258-276                                                             | Covered |
| A6       | Missing date: "required", description kept                        | VisitForm.java:55                                                        | UC009BookVisitForPetTest.java:299-310                                                             | Covered |
| BR-001   | Description non-blank                                             | VisitForm.java:61-62                                                     | rejected :107-136, allowed :58-73                                                                 | Covered |
| BR-002   | Date defaults to today                                            | VisitForm.java:75-76                                                     | UC009BookVisitForPetTest.java:56, :70                                                             | Covered |
| BR-003   | Owner/pet consistency                                             | BookVisitForPetView.java:101-104                                         | rejected :156-168, allowed :43-74                                                                 | Covered |
| BR-004   | Date required, any date, birth date not compared                  | VisitForm.java:53-56                                                     | allowed :203-240, rejected :299-308                                                               | Covered |
| BR-005   | At most 255 chars, field error                                    | VisitForm.java:63-65                                                     | rejected :258-276, boundary allowed :279-296                                                      | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                         | VisitForm.java:89-93 (Binder `writeRecord` leaves fields untouched)      | UC009BookVisitForPetTest.java:90, :272-273, :310                                                  | Covered |
| BR-007   | Surrounding spaces removed before validation (UC-003 BR-006)      | VisitForm.java:59-60                                                     | UC009BookVisitForPetTest.java:121-129, :279-296                                                   | Covered |
| Post-S-1 | Visit record exists, linked to the pet                            | VisitRepository.java:36-44                                               | UC009BookVisitForPetTest.java:70-73                                                               | Covered |
| Post-S-2 | Visit appears on Owner Details                                    | ViewOwnerDetailsView.java:143-150                                        | UC009BookVisitForPetTest.java:71-73                                                               | Covered |
| Post-F-1 | No visit recorded                                                 | BookVisitForPetView.java:123 (insert only on a valid form)               | UC009BookVisitForPetTest.java:113-116, :133-135, :149-152, :312-314                               | Covered |
| NFR-003  | A pet's visits by ascending date                                  | VisitRepository.java:30-31                                               | UC009BookVisitForPetTest.java:35-38, :52 (the seed data is inserted out of order, so the order check is meaningful) | Covered |

### Gaps

1. **Step 2 hides future visits on the visit form.**
   - **Code:** `BookVisitForPetView.java:110-112` filters with `!v.visitDate().isAfter(today)`. Step 2 says "all of its recorded visits, those dated in the future included". The heading "Previous Visits" (`:82`) and the class Javadoc (`:35`) describe the same filtered view.
   - **Fix:** the form should show the full result of `visitRepository.findByPetId(...)`, which is already sorted per UC-005 BR-001. Close with `/use-case-implement UC-009`.
2. **`visitFormListsTheRecordedVisits` checks for the wrong behaviour.**
   - **What the test does:** `UC009BookVisitForPetTest.java:243-254` books a visit two months ahead, reopens the form, and asserts that only the two seeded visits appear. The comment says it checks "the recorded visits … by ascending date". In fact the assertion passes only while the future visit is hidden.
   - **Effect:** the defect in gap 1 currently passes as a green test. After the code fix, this assertion must expect the future visit as the last line.
   - **Fix:** close with `/use-case-test UC-009`.

### Drift

No drift beyond gap 1. The spec states plainly that future visits are included, so gap 1 is treated as a gap against the spec. If the clinic really wants only past visits on this form, step 2 has to change instead (`/use-case-spec UC-009`). That is the user's decision.

### Open questions

None open or answered. OQ-001 and OQ-003 are about UC-009 and both are `Resolved`; their answers are already in BR-004 and step 2.

### Suggested status

- **`Done` is not supported:** step 2 is not implemented as specified, and the suite has a test confirming the deviation.
- **Until gap 1 is fixed, `Approved` fits.** Once both gaps are closed and you confirm the suite passes, `Tested` is justified. From there, acceptance goes through `/acceptance-protocol`.
- **The sensors will not catch this:** `UseCaseTraceabilityTest` only checks that the annotations are present, and the misleading test passes today.
- I have not changed the `**Status:**` line; that is your decision. I did not run any build or tests.

---

**What happens next depends on one decision.** Both gaps come from the same question: should the Book Visit form list future visits?

- **The spec is right, so future visits should appear.** Run `/use-case-implement UC-009` to remove the filter at `BookVisitForPetView.java:110-112` and rename the "Previous Visits" heading. Then run `/use-case-test UC-009` so `visitFormListsTheRecordedVisits` expects the future visit as the last line.
- **The code is right, so only past visits should appear.** Run `/use-case-spec UC-009` to change step 2. Step 2 currently records the resolved answer to OQ-003, so changing it means reopening that decision. The test would then already match.

Which side is right? I'll offer only the matching command.

**Status line:** the line that would change is `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md`. The auditor suggests `Approved` until the gaps are closed. I haven't changed it. No build or test run has happened in this conversation, so before any `Tested` I can run `./mvnw test` once the gaps are closed.
