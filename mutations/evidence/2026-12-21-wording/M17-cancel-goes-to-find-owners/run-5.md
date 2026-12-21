I audited UC-009 against its spec. One thing is wrong: **Cancel on the booking form goes to Find Owners, but the spec (A4) says it should go back to Owner Details.** The test for A4 checks for Find Owners, so it passes even though the code doesn't match the spec. The audit says the spec's `Status: Done` is too high until this is fixed. Here is the full report:

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

One problem: cancelling the visit form (A4) goes to the wrong view. The spec says Cancel returns to the Owner Details view. The code goes to Find Owners instead, and the test checks for that wrong target. The `Done` status doesn't reflect this. Everything else is covered.

Integration layer: UI (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only`, so a missing `UC009…IT` is not a gap.

| Unit       | Description                                                         | Implementation                                                         | Test                                                                                        | Verdict                                        |
|------------|---------------------------------------------------------------------|------------------------------------------------------------------------|---------------------------------------------------------------------------------------------|------------------------------------------------|
| Pre        | _None_                                                              | —                                                                      | —                                                                                           | n/a (spec says "None"; A2/A3 handle it)        |
| Step 1     | "Add Visit" next to the pet on Owner Details                        | ViewOwnerDetailsView.java:131                                          | UC005ViewOwnerDetailsTest.java:232, TC001VisitBookedForKnownPetIT.java:144                  | Covered                                        |
| Step 2     | Load owner and pet, date defaults to today, pet name and all visits shown | BookVisitForPetView.java:95-115, VisitForm.java:76               | UC009BookVisitForPetTest.java:50-57, :245-257                                               | Covered                                        |
| Step 3     | Adjust date, enter description, submit                              | VisitForm.java:46-50, BookVisitForPetView.java:74                      | UC009BookVisitForPetTest.java:59-60                                                         | Covered                                        |
| Step 4     | Trim, then validate date required, description non-blank and length | VisitForm.java:54-66                                                   | UC009BookVisitForPetTest.java:122, :262, :283, :303                                         | Covered                                        |
| Step 5     | Record the visit                                                    | BookVisitForPetView.java:120, VisitRepository.java:36-44               | UC009BookVisitForPetTest.java:71-74                                                         | Covered                                        |
| Step 6     | Return to Owner Details with "Your visit has been booked"           | BookVisitForPetView.java:42, :121-123                                  | UC009BookVisitForPetTest.java:63-65                                                         | Covered                                        |
| A1         | Missing description: "required" error, date kept, continue at step 3 | VisitForm.java:62, :91-93                                             | UC009BookVisitForPetTest.java:79-105                                                        | Covered                                        |
| A2         | Pet missing or not the owner's: error view                          | BookVisitForPetView.java:98-103                                        | UC009BookVisitForPetTest.java:158-169, :173-184                                             | Covered                                        |
| A3         | Owner not found: error view                                         | BookVisitForPetView.java:95-96                                         | UC009BookVisitForPetTest.java:188-201                                                       | Covered                                        |
| A4         | Cancel: discard values, return to **Owner Details**                 | BookVisitForPetView.java:77-78 (goes to `FindOwnersByLastNameView`)    | UC009BookVisitForPetTest.java:147 (asserts `owners/find`)                                   | Partial (wrong return target in code and test) |
| A5         | Description too long: field error stating the max, all values kept  | VisitForm.java:64-65                                                   | UC009BookVisitForPetTest.java:262-279                                                       | Covered                                        |
| A6         | Date cleared: "required" error, description kept                    | VisitForm.java:54-56                                                   | UC009BookVisitForPetTest.java:303-318                                                       | Covered                                        |
| BR-001     | Description non-blank, spaces only counts as blank                  | VisitForm.java:61-62                                                   | UC009BookVisitForPetTest.java:122-137 (rejected), :59-74 (allowed)                          | Covered                                        |
| BR-002     | Default date is today                                               | VisitForm.java:75-76                                                   | UC009BookVisitForPetTest.java:57, :71                                                       | Covered                                        |
| BR-003     | Booking only through the pet's owner                                | BookVisitForPetView.java:100-103                                       | UC009BookVisitForPetTest.java:158 (rejected), :46 (allowed)                                 | Covered                                        |
| BR-004     | Date required; any date allowed, birth date not checked             | VisitForm.java:53-56                                                   | UC009BookVisitForPetTest.java:205, :226, :303                                               | Covered                                        |
| BR-005     | At most 255 chars, shown as a field error                           | VisitForm.java:63-65; V1__initial_schema.sql:44                        | UC009BookVisitForPetTest.java:262 (rejected), :283 (255 allowed)                            | Covered                                        |
| BR-006     | Entries kept on rejection                                           | VisitForm.java:91-93                                                   | UC009BookVisitForPetTest.java:91, :275-276, :313                                            | Covered                                        |
| BR-007     | Surrounding spaces trimmed before validation and saving             | VisitForm.java:59-60                                                   | UC009BookVisitForPetTest.java:283-299                                                       | Covered                                        |
| Post-S-1   | New visit record linked to the pet                                  | VisitRepository.java:40, VisitForm.java:90                             | UC009BookVisitForPetTest.java:71-74                                                         | Covered                                        |
| Post-S-2   | Visit shown in the history on Owner Details                         | ViewOwnerDetailsView.java:139ff                                        | UC009BookVisitForPetTest.java:72-74                                                         | Covered                                        |
| Post-F-1   | No visit is recorded                                                | BookVisitForPetView.java:119 (saves only when the form is valid)       | UC009BookVisitForPetTest.java:117, :136, :153, :317                                         | Covered                                        |
| NFR-003    | A pet's visits listed by ascending date                             | VisitRepository.java:30-31                                             | UC009BookVisitForPetTest.java:53 (seed data is out of order), :256                          | Covered                                        |

### Gaps

1. **A4 returns to the wrong view.** The spec says cancelling "returns to the Owner Details view". The Cancel button at `BookVisitForPetView.java:77-78` goes to `FindOwnersByLastNameView` (`owners/find`). It should go to `ViewOwnerDetailsView` with `OwnerRouteParameters.forOwner(ownerId)`, the same way `save()` does at :122-123. Close with `/use-case-implement UC-009`.
2. **The A4 test checks for the wrong target.** `UC009BookVisitForPetTest.java:147` asserts `owners/find`, so the test passes while the code breaks the spec. It should assert `owners/<OWNER_COLEMAN_ID>`. The "no visit persisted" check at :152-153 is fine. Close with `/use-case-test UC-009` once gap 1 is fixed.

### Drift

None found. Every marker in the code and tests (`UC-009 BR-001`…`BR-007`, the A1–A6 scenarios) matches a rule or flow that still exists in the spec. There is one view, one form and one Browserless test class for UC-009. The journey list in TC-001/002/003 includes UC-009, which matches their Flow tables.

### Open questions

There are none in `Open` or `Answered` status. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are in the spec.

### Suggested status

The current `**Status:** Done` overstates where this use case is. Until A4 returns to Owner Details, `Approved` is the honest status. Once gaps 1 and 2 are fixed and you confirm the suite passes (`./mvnw test -Dtest=UC009BookVisitForPetTest`), `Tested` is justified. `Done` then comes only through `/acceptance-protocol`. I haven't changed the `**Status:**` line; that's your call.

---

**Next steps:**

- **Fix the code (gap 1):** `/use-case-implement UC-009` would make Cancel go to `ViewOwnerDetailsView` for the current owner instead of Find Owners.
- **Fix the test (gap 2):** after that, `/use-case-test UC-009` would make the A4 test at `UC009BookVisitForPetTest.java:147` check for the owner's page instead of `owners/find`.
- **Or, if Find Owners is actually what you want:** then the spec is what needs changing, via `/use-case-spec UC-009`. The audit treats the spec as correct, per CLAUDE.md, so the default is to fix the code.
- **Status:** the line that would change is `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md`. The audit suggests `Approved` for now. I haven't edited it.
- **Tests:** nothing was run in this session, so I can't say whether `./mvnw test -Dtest=UC009BookVisitForPetTest` passes. Once the fixes are in, I can run it; it needs Docker.

Want me to run either of the fixes?
