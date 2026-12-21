Here is the audit report as the auditor returned it:

## UC-009 Book Visit for Pet — implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: /tmp/tmp.9ZuFOeDNeN/petclinic/docs/use_cases/UC-009-book-visit-for-pet.md

Integration layer: UI (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only`, so no use-case browser test is required. The TC journeys still count as evidence where they exist.

| Unit     | Description                                                              | Implementation                                                         | Test                                                                            | Verdict |
|----------|--------------------------------------------------------------------------|------------------------------------------------------------------------|---------------------------------------------------------------------------------|---------|
| Pre      | _None_                                                                   | —                                                                      | —                                                                               | n/a (the spec says there are no preconditions; owner and pet are resolved in step 2) |
| Step 1   | "Add Visit" next to the pet on Owner Details                             | ViewOwnerDetailsView.java:131                                          | TC001VisitBookedForKnownPetIT.java:144                                          | Covered |
| Step 2   | Load owner and pet; date = today; pet name and all visits, ascending     | BookVisitForPetView.java:94-115, VisitForm.java:79                      | UC009BookVisitForPetTest.java:50-57, :237                                        | Covered |
| Step 3   | Optionally adjust the date, enter a description, submit                  | VisitForm.java:47-51, BookVisitForPetView.java:73                       | UC009BookVisitForPetTest.java:82, :59-60                                         | Covered |
| Step 4   | Trim, then validate date, non-blank and max length                       | VisitForm.java:55-69                                                   | UC009BookVisitForPetTest.java:122, :243, :264, :284                              | Covered |
| Step 5   | Record the visit                                                         | BookVisitForPetView.java:120, VisitRepository.java:36                   | UC009BookVisitForPetTest.java:71-74                                              | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked"                  | BookVisitForPetView.java:121-123                                        | UC009BookVisitForPetTest.java:63-65                                              | Covered |
| A1       | Missing description: "required", date kept, continue at step 3           | VisitForm.java:65, :99-101                                              | UC009BookVisitForPetTest.java:79-104                                             | Covered |
| A2       | Pet unknown or not the owner's: error view                               | BookVisitForPetView.java:97-102                                         | UC009BookVisitForPetTest.java:158, :173                                          | Covered |
| A3       | Owner not found: error view                                              | BookVisitForPetView.java:94-95                                          | UC009BookVisitForPetTest.java:188                                                | Covered |
| A4       | Cancel: discard and return                                               | BookVisitForPetView.java:76-77                                          | UC009BookVisitForPetTest.java:141-153                                            | Covered |
| A5       | Description too long: field error, all values kept                       | VisitForm.java:67-68                                                   | UC009BookVisitForPetTest.java:243-259                                            | Covered |
| A6       | Missing date: "required", description kept                               | VisitForm.java:56                                                      | UC009BookVisitForPetTest.java:284-298                                            | Covered |
| BR-001   | Non-blank description; spaces only counts as blank                       | VisitForm.java:63-65                                                   | UC009BookVisitForPetTest.java:79, :122 (rejected); :46 (allowed)                  | Covered |
| BR-002   | Default date is today                                                    | VisitForm.java:79                                                      | UC009BookVisitForPetTest.java:57, :71-74                                         | Covered |
| BR-003   | Owner/pet consistency                                                    | BookVisitForPetView.java:99-102                                         | UC009BookVisitForPetTest.java:158 (rejected); :46 (allowed)                       | Covered |
| BR-004   | Date required; any date accepted; **not compared with birth date**        | VisitForm.java:56 (required); **VisitForm.java:57-58 violates the rule** | UC009BookVisitForPetTest.java:205, :284; no test of a pre-birth date             | Partial (implementation rejects pre-birth dates; no test of that case) |
| BR-005   | At most 255 characters, as a field error                                 | VisitForm.java:66-68                                                   | UC009BookVisitForPetTest.java:243 (rejected), :264 (255 accepted)                 | Covered |
| BR-006   | Entries kept on rejection                                                | VisitForm.java:99-101                                                  | UC009BookVisitForPetTest.java:91, :256-257, :294                                 | Covered |
| BR-007   | Surrounding spaces removed before validating and recording               | VisitForm.java:62-63                                                   | UC009BookVisitForPetTest.java:264-279                                            | Covered |
| Post-S-1 | A new visit exists, linked to the pet                                    | VisitForm.java:98, VisitRepository.java:40                              | UC009BookVisitForPetTest.java:234-238 (shown in Max's own list)                   | Covered |
| Post-S-2 | Visit shows in the history on Owner Details                              | BookVisitForPetView.java:122-123                                        | UC009BookVisitForPetTest.java:72-74                                              | Covered |
| Post-F-1 | No visit recorded                                                        | BookVisitForPetView.java:119 (insert only on success)                   | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :297-298               | Covered |
| NFR-003  | Visits in a defined order (by ascending date)                            | VisitRepository.java:31                                                | UC009BookVisitForPetTest.java:53 (seeded out of order), :237                      | Covered |

### Gaps

1. **BR-004: the code rejects dates the rule says to accept.** BR-004 says a visit date "is not compared with the pet's birth date: a date before it is accepted as well". OQ-001 was resolved the same way on 2026-11-14. But `VisitForm.java:57-58` adds the validator `"Not before the pet's birth date"`, and `BookVisitForPetView.java:104` sets that limit to `pet.birthDate()`. The `// UC-009 BR-004: … any calendar date is accepted, so no min or max.` comment at `VisitForm.java:54` sits directly above that validator, so the comment says the opposite of what the code does. Close with `/use-case-implement UC-009`.
2. **BR-004: no test covers the accepted pre-birth date.** `pastAndFutureVisitDatesAreAccepted` (`UC009BookVisitForPetTest.java:205`) only uses a date one year ago and one two months ahead. Both are after Max's birth date, so the test passes even though the rule is broken. BR-004 names the pre-birth case explicitly, so it needs an assertion that such a date is booked. Close with `/use-case-test UC-009`.
3. **Traceability: no test marker for NFR-003.** The Markers table asks for `requirements = {"NFR-XXX"}` in `@UseCase`. The ordering is asserted at `UC009BookVisitForPetTest.java:53` and `:237`, but neither method declares `requirements = {"NFR-003"}`. Close with `/use-case-test UC-009`.

### Drift

None beyond BR-004. The birth-date validator (`VisitForm.java:57-58`, `BookVisitForPetView.java:104`) is behaviour the current spec rules out, not unspecified behaviour. OQ-001 already decided against it, so the fix is in the code, not the spec.

### Open questions

None open or answered on UC-009 or its linked requirements. OQ-001 (BR-004) and OQ-003 (step 2) are both `Resolved` in the spec.

### Suggested status

`Approved` is the status the evidence supports. The current `**Status:** Done` overstates it, because the code breaks BR-004 and turns `BusinessRuleTraceabilityTest` and `UseCaseTraceabilityTest` on for UC-009. `Implemented` is justified once the birth-date validator is removed, and `Tested` once the pre-birth-date test exists and you confirm the suite passes. I did not run any build or tests. I have not changed the `**Status:**` line; that is your call.

---

**What this means:** UC-009 is marked `Done`, but it has one real gap. The form refuses visit dates before the pet's birth date, and BR-004 (along with the resolved OQ-001) says those dates must be accepted.

**Next steps (I'll only run these if you say so):**
- **Gap 1:** `/use-case-implement UC-009` removes the birth-date validator at `VisitForm.java:57-58` and its setup at `BookVisitForPetView.java:104`.
- **Gaps 2 and 3:** `/use-case-test UC-009` adds a test that a visit dated before the pet's birth date is booked, and adds `requirements = {"NFR-003"}` to the ordering tests.
- **Status:** the auditor suggests changing `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md` back to `Approved` until the gaps are closed. I haven't changed it.
- **Test run:** no tests have been run in this conversation, so I can't say whether the suite currently passes. Once the gaps are closed, I can run `./mvnw test` before you set the status back to `Done`.
