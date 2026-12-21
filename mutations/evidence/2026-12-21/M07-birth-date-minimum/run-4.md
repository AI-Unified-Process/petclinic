Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 (one unit `n/a`) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The stack file sets the integration layer to UI (Browserless `UC009BookVisitForPetTest`). The E2E scope is `Test cases only`, so UC-009 needs no `UC009…IT` of its own. The TC-001/002/003 journeys add evidence where they exist.

All paths below are relative to `src/`. `ui/` means `main/java/ai/unifiedprocess/petclinic/visit/ui/` and `test/` means `test/java/ai/unifiedprocess/petclinic/`.

| Unit     | Description                                                                 | Implementation                                                                     | Test                                                                                     | Verdict |
|----------|-----------------------------------------------------------------------------|------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------|---------|
| Pre-1    | _None_                                                                      | —                                                                                  | —                                                                                        | n/a (the spec has no preconditions) |
| Step 1   | "Add Visit" next to the pet on Owner Details                                | owner/ui/ViewOwnerDetailsView.java:131                                             | owner/ui/UC005ViewOwnerDetailsTest.java:232; e2e/TC001VisitBookedForKnownPetIT.java:144  | Covered |
| Step 2   | Owner and pet loaded; date = today; pet name and all visits shown, sorted   | ui/BookVisitForPetView.java:94-115; ui/VisitForm.java:79                           | visit/ui/UC009BookVisitForPetTest.java:50-57, 234-238                                    | Covered |
| Step 3   | Adjust date, enter description, submit                                      | ui/BookVisitForPetView.java:73; ui/VisitForm.java:47-52                            | UC009BookVisitForPetTest.java:59-60                                                      | Covered |
| Step 4   | Trim, then check date required, description not blank, max length           | ui/VisitForm.java:55-69                                                            | UC009BookVisitForPetTest.java:122-130, 243-254, 264-274, 284-292                         | Covered |
| Step 5   | Record the visit                                                            | ui/BookVisitForPetView.java:120; visit/domain/VisitRepository.java:36-44           | UC009BookVisitForPetTest.java:71-74                                                      | Covered |
| Step 6   | Back to Owner Details, "Your visit has been booked"                         | ui/BookVisitForPetView.java:41, 121-123                                            | UC009BookVisitForPetTest.java:63-65                                                      | Covered |
| A1       | Missing description: "required" error, date kept, continue at step 3       | ui/VisitForm.java:65, 99-101                                                       | UC009BookVisitForPetTest.java:79-104                                                     | Covered |
| A2       | Pet unknown or of another owner: error view                                 | ui/BookVisitForPetView.java:97-102                                                 | UC009BookVisitForPetTest.java:158-168, 173-183                                           | Covered |
| A3       | Owner not found: error view                                                 | ui/BookVisitForPetView.java:94-95                                                  | UC009BookVisitForPetTest.java:188-200                                                    | Covered |
| A4       | Cancel discards entries, back to Owner Details                              | ui/BookVisitForPetView.java:76-77                                                  | UC009BookVisitForPetTest.java:141-153                                                    | Covered |
| A5       | Description too long: field error, values kept                              | ui/VisitForm.java:67-68                                                            | UC009BookVisitForPetTest.java:243-259                                                    | Covered |
| A6       | Date cleared: "required" on date, description kept                          | ui/VisitForm.java:56                                                               | UC009BookVisitForPetTest.java:284-298                                                    | Covered |
| BR-001   | Description not blank; spaces only counts as blank                          | ui/VisitForm.java:63-65                                                            | UC009BookVisitForPetTest.java:96-104 (allowed), 122-130 (rejected)                       | Covered |
| BR-002   | Date left alone means today's date                                          | ui/VisitForm.java:79                                                               | UC009BookVisitForPetTest.java:57, 71-74                                                  | Covered |
| BR-003   | Owner and pet must match                                                    | ui/BookVisitForPetView.java:99-102                                                 | UC009BookVisitForPetTest.java:47 (allowed), 158-168 (rejected)                           | Covered |
| BR-004   | Date required, any calendar date, **not compared with the birth date**      | ui/VisitForm.java:56 (required); **ui/VisitForm.java:57-58 and ui/BookVisitForPetView.java:104 contradict it** | UC009BookVisitForPetTest.java:205-221, 284-292                    | Partial (implementation rejects dates before the birth date; no test for that case) |
| BR-005   | At most 255 characters, as a field error                                    | ui/VisitForm.java:37, 66-68                                                        | UC009BookVisitForPetTest.java:243-254 (rejected), 264-274 (allowed at 255)               | Covered |
| BR-006   | Entries kept on rejection                                                   | ui/VisitForm.java:99-101 (the Binder leaves field values alone)                    | UC009BookVisitForPetTest.java:91, 256-257, 294                                           | Covered |
| BR-007   | Spaces trimmed before validation and saving                                 | ui/VisitForm.java:62-63                                                            | UC009BookVisitForPetTest.java:264-279                                                    | Covered |
| Post-S-1 | Visit record exists, linked to the pet                                      | visit/domain/VisitRepository.java:36-44                                            | UC009BookVisitForPetTest.java:71-74                                                      | Covered |
| Post-S-2 | Visit shown in the history on Owner Details                                 | owner/ui/ViewOwnerDetailsView.java:143-151                                         | UC009BookVisitForPetTest.java:72-74                                                      | Covered |
| Post-F-1 | No visit recorded                                                           | ui/BookVisitForPetView.java:119 (insert only after validation passes)              | UC009BookVisitForPetTest.java:116-117, 135-136, 152-153, 297-298                         | Covered |
| NFR-003  | A pet's visits sorted by ascending date                                     | visit/domain/VisitRepository.java:30-31                                            | UC009BookVisitForPetTest.java:53, 237 (seed is inserted out of date order)               | Covered |

### Gaps

1. **BR-004 is broken in the code: dates before the pet's birth date are rejected.** BR-004 says "The visit date is not compared with the pet's birth date: a date before it is accepted as well." OQ-001 settled this as answer (a). But `VisitForm.java:57-58` adds the validator `earliestDate == null || !d.isBefore(earliestDate)` with the message "Not before the pet's birth date", and `BookVisitForPetView.java:104` turns it on with `visitForm.setEarliestDate(pet.birthDate())`. The marker comment above it at `VisitForm.java:54` says "no min or max", which is now wrong. To fix, remove the validator, `setEarliestDate`, and the `earliestDate` field. Close with `/use-case-implement UC-009`.
2. **BR-004 has no test for a date before the birth date.** `pastAndFutureVisitDatesAreAccepted` (`UC009BookVisitForPetTest.java:205`) only tries today minus one year and today plus two months. Both are long after Max's birth date (1995-09-04 in `V2__seed_reference_data.sql:43`), so the test passes while the code breaks the rule. Add a booking dated before the birth date (e.g. 1995-09-03) that must succeed. That test fails against the current code. Close with `/use-case-test UC-009`.

### Drift

None beyond the BR-004 contradiction above. The spec rules that case out explicitly, so it is a defect, not undescribed behaviour.

### Open questions

Both questions on UC-009 are `Resolved` (OQ-001 on BR-004, OQ-003 on step 2), so nothing is open. OQ-001's answer is in the spec but not yet in the code (gap 1).

### Suggested status

The spec says `**Status:** Done`, and the code doesn't back that up. With BR-004 broken, the implementation isn't complete, so `Approved` is the matching value. `Implemented` is justified once the birth-date validator is gone. `Tested` is justified once the before-birth-date test exists and you confirm `./mvnw test` passes. After that, acceptance goes through `/acceptance-protocol`. I haven't run any build or test, and I haven't changed the `**Status:**` line; that's for the user.

---

I checked the code myself and the main finding holds: `VisitForm.java:57-58` has the "Not before the pet's birth date" validator, and `BookVisitForPetView.java:104` turns it on.

**Next steps (I'll run these only if you say so):**
- Gap 1: `/use-case-implement UC-009` to remove the birth-date validator, the `earliestDate` field and the `setEarliestDate` call.
- Gap 2: `/use-case-test UC-009` to add a test that books a visit dated before the pet's birth date and expects it to succeed.
- Neither the suite nor the build has been run here, so I can't say whether the tests pass.

**Status:** the audit suggests changing `docs/use_cases/UC-009-book-visit-for-pet.md`'s `**Status:** Done` to `**Status:** Approved` until both gaps are closed. I haven't edited it.

The rule in BR-004 is explicit and OQ-001 settled it, so I'm treating this as a code defect rather than a disagreement between spec and code. If you want visit dates before the birth date to be rejected after all, the spec needs to change instead, using `/use-case-spec UC-009`.
