## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

**Bottom line:** UC-009 is marked `Done`, but the code breaks BR-004. The visit form rejects a visit dated before the pet's birth date. BR-004 says that date must be accepted, and OQ-001 settled that question on 2026-11-14. No test catches this. Every other unit is covered.

Integration layer: UI (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only` (ADR-006), so no `UC009…IT` is needed. The TC-001/002/003 journeys add more evidence.

| Unit     | Description                                                        | Implementation                                       | Test                                                                             | Verdict                                        |
|----------|--------------------------------------------------------------------|------------------------------------------------------|----------------------------------------------------------------------------------|------------------------------------------------|
| Pre      | Preconditions                                                      | —                                                    | —                                                                                | n/a (spec says `_None — …_`; handled by step 2, A2, A3) |
| Step 1   | "Add Visit" next to the pet on Owner Details                       | ViewOwnerDetailsView.java:131-132                    | UC005ViewOwnerDetailsTest.java:232-234; TC001VisitBookedForKnownPetIT.java:144     | Covered                                        |
| Step 2   | Load owner and pet, form with today, pet name, all visits ascending | BookVisitForPetView.java:94-115; VisitForm.java:79   | UC009BookVisitForPetTest.java:50-57, :233-238                                     | Covered                                        |
| Step 3   | Adjust date, enter description, submit                             | VisitForm.java:47-52; BookVisitForPetView.java:73    | UC009BookVisitForPetTest.java:59-60                                               | Covered                                        |
| Step 4   | Trim, then validate date / non-blank / length                      | VisitForm.java:55-56, :60-69                         | UC009BookVisitForPetTest.java:122-130, :243-257, :264-274                          | Covered                                        |
| Step 5   | Record the visit                                                   | BookVisitForPetView.java:119-120; VisitRepository.java:36-44 | UC009BookVisitForPetTest.java:71-74                                       | Covered                                        |
| Step 6   | Back to Owner Details, "Your visit has been booked"                | BookVisitForPetView.java:41, :121-123                | UC009BookVisitForPetTest.java:63-65                                               | Covered                                        |
| A1       | Missing description                                                | VisitForm.java:65, :99-101                           | UC009BookVisitForPetTest.java:78-105                                              | Covered                                        |
| A2       | Pet missing or not owned by the owner                              | BookVisitForPetView.java:97-102                      | UC009BookVisitForPetTest.java:157-169, :172-184                                   | Covered                                        |
| A3       | Owner not found                                                    | BookVisitForPetView.java:94-95                       | UC009BookVisitForPetTest.java:187-201                                             | Covered                                        |
| A4       | Booking cancelled                                                  | BookVisitForPetView.java:76-77                       | UC009BookVisitForPetTest.java:140-154                                             | Covered                                        |
| A5       | Description too long                                               | VisitForm.java:67-68                                 | UC009BookVisitForPetTest.java:242-260                                             | Covered                                        |
| A6       | Missing visit date                                                 | VisitForm.java:56                                    | UC009BookVisitForPetTest.java:283-299                                             | Covered                                        |
| BR-001   | Description required, spaces-only counts as blank                  | VisitForm.java:64-65                                 | UC009BookVisitForPetTest.java:59-60 (allowed), :122-130 (rejected)                 | Covered                                        |
| BR-002   | Default date is today                                              | VisitForm.java:78-79                                 | UC009BookVisitForPetTest.java:57, :71-74                                          | Covered                                        |
| BR-003   | Owner/pet consistency                                              | BookVisitForPetView.java:99-102                      | UC009BookVisitForPetTest.java:157-169 (rejected), :44-75 (allowed)                 | Covered                                        |
| BR-004   | Date required, any date, not compared with birth date              | VisitForm.java:54-59 (contradicts the rule); BookVisitForPetView.java:104 | UC009BookVisitForPetTest.java:204-222, :283-299 (no date before birth) | Partial (birth-date check rejects what BR-004 accepts; no test for it) |
| BR-005   | Description at most 255 characters, field error                    | VisitForm.java:66-68; V1__initial_schema.sql:44      | UC009BookVisitForPetTest.java:242-260 (rejected), :263-280 (255 accepted)          | Covered                                        |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                          | VisitForm.java:99-101                                | UC009BookVisitForPetTest.java:91, :256-257, :294                                  | Covered                                        |
| BR-007   | Surrounding spaces removed (UC-003 BR-006)                         | VisitForm.java:62-63                                 | UC009BookVisitForPetTest.java:263-280                                             | Covered                                        |
| Post-S-1 | New visit linked to the pet                                        | VisitRepository.java:37-43                           | UC009BookVisitForPetTest.java:71-74                                               | Covered                                        |
| Post-S-2 | Visit shown in the history on Owner Details                        | ViewOwnerDetailsView.java:143-150                    | UC009BookVisitForPetTest.java:72-74; TC001VisitBookedForKnownPetIT.java:158        | Covered                                        |
| Post-F-1 | No visit recorded                                                  | BookVisitForPetView.java:119 (insert only after validation passes) | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :297-298  | Covered                                        |
| NFR-003  | A pet's visits in ascending date order                             | VisitRepository.java:30-31                           | UC009BookVisitForPetTest.java:53, :237                                            | Covered (no test marker names it, see gap 2)   |

### Gaps

1. **BR-004 is broken by a birth-date check (Partial, implementation and test).**
   - `VisitForm.java:57-58` adds the validator `earliestDate == null || !d.isBefore(earliestDate)` with the message "Not before the pet's birth date".
   - `BookVisitForPetView.java:104` feeds it `pet.birthDate()`.
   - So any date before the birth date is rejected. BR-004 says the opposite ("a date before it is accepted as well"), and OQ-001 resolved this as reading (a).
   - The marker at `VisitForm.java:54` ("any calendar date is accepted, so no min or max") does not describe the code under it.
   - The BR-004 test (`UC009BookVisitForPetTest.java:204-222`) only uses dates after Max's 1995-09-04 birth date, so it never hits the check.
   - Fix: remove the validator and `setEarliestDate` with `/use-case-implement UC-009`. Then add a BR-004 case that books a date before the pet's birth date with `/use-case-test UC-009`.
2. **NFR-003 has no requirement marker (traceability gap).** Visit order is tested (`UC009BookVisitForPetTest.java:53`, `:237`), but no `@UseCase` names `requirements = {"NFR-003"}`, which the Markers row of the vaadin-flow-ui-test skill asks for. Add it to those tests with `/use-case-test UC-009`.

### Drift

1. The pet birth-date check (`VisitForm.java:44, :57-58, :85-88`; `BookVisitForPetView.java:104`) is behaviour the current spec does not describe. There are two possible fixes:
   - **Keep the check:** BR-004 and OQ-001 would have to be reopened with `/use-case-spec UC-009`.
   - **Drop the check:** remove it with `/use-case-implement UC-009`.

   Picking one is a product decision. OQ-001 already records that decision as "any date is accepted", which is why it is gap 1 above. I'm only listing it here so the second option isn't lost.

No other drift. Every `@UseCase` scenario matches an existing flow, and every other `UC-009 BR-*` marker matches its rule. There is one view and one test class.

### Open questions

None open or answered for UC-009 or its linked requirements. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`. OQ-001's answer is the yardstick for gap 1.

### Suggested status

The current `**Status:** Done` is not supported by this audit. The code breaks BR-004, so `Implemented` and `Tested` are not justified yet. I suggest `Approved` until gap 1 is closed. After that comes `Implemented`, then `Tested` once the new BR-004 test exists and you have confirmed `./mvnw test` passes. `Done` then goes through `/acceptance-protocol`. I did not run any build or test. I did not touch the `**Status:**` line; that is your decision.

---

**UC-009 is marked `Done`, but the code contradicts BR-004.** The visit form rejects dates before the pet's birth date, and BR-004 (as settled by OQ-001) says any date must be accepted. No test catches it.

**Status line:** the audit suggests moving `docs/use_cases/UC-009-book-visit-for-pet.md:10` from `**Status:** Done` back to `Approved` until gap 1 is closed. I haven't edited it; that's your call. I also haven't run the tests in this session.

**First, a decision: is the birth-date check wanted?** It's the same issue as gap 1, seen from the other side.
- **Not wanted** (OQ-001's answer stands): run `/use-case-implement UC-009` to remove the check.
- **Wanted:** run `/use-case-spec UC-009` to reopen BR-004 and OQ-001 instead.

**Then, to close the gaps:**
- **Gap 1, implementation (if the check goes):** `/use-case-implement UC-009` removes the validator and `setEarliestDate`.
- **Gap 1, test, and gap 2:** `/use-case-test UC-009` adds a BR-004 case with a date before the pet's birth date, and adds `requirements = {"NFR-003"}` to the visit-order tests.
- **Before `Tested` again:** `./mvnw test` needs to pass. I can run it once the fixes are in.

Which way do you want BR-004 to go?
