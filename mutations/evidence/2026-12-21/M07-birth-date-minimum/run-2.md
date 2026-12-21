## UC-009 Book Visit for Pet: implementation and tests

**Result: not fully covered.** The code breaks BR-004: the visit form rejects a visit date before the pet's birth date, which the specification explicitly allows. The status `Done` is not justified while that stands. Everything else is covered.

Implementation 22/23 · Tests 22/23 (Pre-1 is `n/a` and not counted) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

Layers: no `**Layers:**` line, so UI is the integration layer (Vaadin Flow, Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only`, so there is no use case browser test by design. The TC-001/002/003 browser tests still count as extra evidence.

| Unit     | Description                                                     | Implementation                                                          | Test                                                                            | Verdict |
|----------|-----------------------------------------------------------------|-------------------------------------------------------------------------|---------------------------------------------------------------------------------|---------|
| Pre-1    | Preconditions                                                   | —                                                                       | —                                                                               | n/a (spec states `_None — …_`) |
| Step 1   | "Add Visit" next to the pet on Owner Details                    | ViewOwnerDetailsView.java:131                                           | UC005ViewOwnerDetailsTest.java:232; TC001VisitBookedForKnownPetIT.java:144      | Covered |
| Step 2   | Load owner/pet, form with today's date, pet name, all visits by date | BookVisitForPetView.java:94-115; VisitForm.java:79                  | UC009BookVisitForPetTest.java:49-57, 233-238                                    | Covered |
| Step 3   | Adjust date, enter description, submit                          | BookVisitForPetView.java:73; VisitForm.java:47-52                       | UC009BookVisitForPetTest.java:59-60                                             | Covered |
| Step 4   | Trim, then validate date, non-blank, max length                 | VisitForm.java:55-69                                                    | UC009BookVisitForPetTest.java:122-130, 243-254, 264-274, 284-292                | Covered |
| Step 5   | Record the visit                                                | BookVisitForPetView.java:120; VisitRepository.java:36-44                | UC009BookVisitForPetTest.java:71-74                                             | Covered |
| Step 6   | Return to Owner Details with "Your visit has been booked"      | BookVisitForPetView.java:41, 121-123                                    | UC009BookVisitForPetTest.java:63-65                                             | Covered |
| A1       | Missing description: "required" error, date kept, continue      | VisitForm.java:65, 99-101                                               | UC009BookVisitForPetTest.java:79-104                                            | Covered |
| A2       | Pet unknown or not owned: error view                            | BookVisitForPetView.java:97-102                                         | UC009BookVisitForPetTest.java:158-169, 173-184                                  | Covered |
| A3       | Owner not found: error view                                     | BookVisitForPetView.java:94-95                                          | UC009BookVisitForPetTest.java:188-201                                           | Covered |
| A4       | Cancel discards values, back to Owner Details                   | BookVisitForPetView.java:76-77                                          | UC009BookVisitForPetTest.java:141-154                                           | Covered |
| A5       | Description too long: field error, all values kept              | VisitForm.java:67-68                                                    | UC009BookVisitForPetTest.java:243-260                                           | Covered |
| A6       | Missing date: "required" error, description kept               | VisitForm.java:56                                                       | UC009BookVisitForPetTest.java:284-298                                           | Covered |
| BR-001   | Description required, blank includes spaces only                | VisitForm.java:63-65                                                    | rejected: :122-136; allowed: :59-74                                             | Covered |
| BR-002   | Default date is today                                           | VisitForm.java:78-79                                                    | UC009BookVisitForPetTest.java:57, 71                                            | Covered |
| BR-003   | Owner/pet consistency                                           | BookVisitForPetView.java:99-102                                         | rejected: :158-169; allowed: :46-74                                             | Covered |
| BR-004   | Date required; any date, also before the birth date             | VisitForm.java:56 (required); **VisitForm.java:57-58 rejects dates before the birth date**, BookVisitForPetView.java:104 | past/future: :205-222; missing: :284-292; **no test for a date before the birth date** | Partial (implementation violates the rule; test misses that case) |
| BR-005   | At most 255 characters, as a field error                        | VisitForm.java:66-68                                                    | rejected: :243-260; allowed at 255: :264-280                                    | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                       | VisitForm.java:99-101                                                   | UC009BookVisitForPetTest.java:90-91, 255-257, 293-294                           | Covered |
| BR-007   | Surrounding spaces removed before validation and save           | VisitForm.java:62-63                                                    | UC009BookVisitForPetTest.java:264-280; spaces only: :122-130                    | Covered |
| Post-S-1 | New visit record exists, linked to the pet                      | VisitRepository.java:36-44                                              | UC009BookVisitForPetTest.java:71-74                                             | Covered |
| Post-S-2 | Visit appears in the history on Owner Details                   | ViewOwnerDetailsView.java:143                                           | UC009BookVisitForPetTest.java:72-74                                             | Covered |
| Post-F-1 | No visit is recorded                                            | BookVisitForPetView.java:119 (insert only after validation passes)      | UC009BookVisitForPetTest.java:116-117, 135-136, 152-153, 297-298                | Covered |
| NFR-003  | A pet's visits listed by ascending date                         | VisitRepository.java:30-31                                              | UC009BookVisitForPetTest.java:53, 237                                           | Covered |

### Gaps

1. **BR-004 is broken: visit dates before the pet's birth date are rejected.**
   - BR-004 says: "The visit date is not compared with the pet's birth date: a date before it is accepted as well." OQ-001 settled this with reading (a), and the answer is in BR-004.
   - The code does the opposite. `VisitForm.java:57-58` adds a validator, `"Not before the pet's birth date"`, and `BookVisitForPetView.java:104` feeds it `pet.birthDate()`. The comment at `VisitForm.java:54` says "no min or max", which does not match the code below it.
   - The tests don't catch this. `pastAndFutureVisitDatesAreAccepted` (`:205`) goes back only one year, and Max was born in 1995 (`V2__seed_reference_data.sql:43`), so the check never fires.
   - Fix with `/use-case-implement UC-009`: remove the validator, `setEarliestDate`, and the call at `BookVisitForPetView.java:104`.
   - Then `/use-case-test UC-009`: add a test that books a visit dated before Max's birth date and asserts it is recorded.

### Drift

None beyond the BR-004 finding above. The birth-date check is not counted as drift because the specification explicitly rules it out (OQ-001 is resolved), so it is a defect, not an open product decision.

### Open questions

None open or answered on UC-009 or its linked requirements. OQ-001 and OQ-003 are `Resolved`, and their answers are in BR-004 and step 2.

### Suggested status

`Done` is not justified while BR-004 is violated. `Approved` fits until the birth-date check is removed. After the fix and the new test, `Tested` is justified once you confirm the suite passes; I did not run any build or test. To get back to `Done`, run `/acceptance-protocol` after that. Leave changing the `**Status:**` line to the user.

---

**Next steps**

The audit found one gap: UC-009 BR-004. The use case allows a visit dated before the pet's birth date, but the visit form rejects it. Two commands would close it:

1. `/use-case-implement UC-009` removes the birth-date validator and the minimum date on the date field.
2. `/use-case-test UC-009` adds a test that books a visit dated before the pet's birth date and checks that it is saved.

Should I run them?

Status: the report suggests moving `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md` back to `Approved`. I haven't changed it; that's your call. I haven't run the test suite in this session either, so I can't yet confirm `Tested` after the fix. Once the fix is in, I can run `./mvnw test`.
