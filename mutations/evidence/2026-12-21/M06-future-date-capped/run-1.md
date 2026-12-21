Here is the coverage audit for UC-009, mode `both`, as the auditor returned it:

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 (Pre-1 is n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

**Not supported: the spec's `Done` status.** `VisitForm` rejects any visit date more than one year ahead. BR-004 says any calendar date is accepted, and no test catches the difference.

Integration layer: UI (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only`, so UC-009 needs no browser test of its own. TC-001 to TC-003 still count as evidence.

| Unit     | Description                                                          | Implementation                                                         | Test                                                                       | Verdict                                       |
|----------|----------------------------------------------------------------------|------------------------------------------------------------------------|----------------------------------------------------------------------------|-----------------------------------------------|
| Pre-1    | `_None — …_`                                                         | —                                                                      | —                                                                          | n/a (the spec says none; A2 and A3 cover the cases) |
| Step 1   | "Add Visit" next to the pet on Owner Details                         | ViewOwnerDetailsView.java:131                                          | UC005ViewOwnerDetailsTest.java:226, TC001VisitBookedForKnownPetIT.java:144 | Covered                                       |
| Step 2   | Load owner and pet; date = today; pet name and all visits shown      | BookVisitForPetView.java:85-114, VisitForm.java:78                     | UC009BookVisitForPetTest.java:50-57, :245                                  | Covered                                       |
| Step 3   | Adjust the date, enter a description, submit                         | VisitForm.java:46-50, BookVisitForPetView.java:73                      | UC009BookVisitForPetTest.java:59-60, :211-213                              | Covered                                       |
| Step 4   | Trim, then validate date given, description not blank, length        | VisitForm.java:55, :62-67                                              | UC009BookVisitForPetTest.java:122, :262, :283, :303                        | Covered                                       |
| Step 5   | Record the visit                                                     | BookVisitForPetView.java:119, VisitRepository.java:36                  | UC009BookVisitForPetTest.java:71-74                                        | Covered                                       |
| Step 6   | Back to Owner Details with "Your visit has been booked"              | BookVisitForPetView.java:41, :120-122                                  | UC009BookVisitForPetTest.java:63-65                                        | Covered                                       |
| A1       | Missing description, error "required", date kept                     | VisitForm.java:64, :93-95                                              | UC009BookVisitForPetTest.java:79-105                                       | Covered                                       |
| A2       | Pet not found or not owned, error view                               | BookVisitForPetView.java:97-102                                        | UC009BookVisitForPetTest.java:158, :173                                    | Covered                                       |
| A3       | Owner not found, error view                                          | BookVisitForPetView.java:94-95                                         | UC009BookVisitForPetTest.java:187                                          | Covered                                       |
| A4       | Cancel discards the values and returns to Owner Details              | BookVisitForPetView.java:76-77                                         | UC009BookVisitForPetTest.java:141-154                                      | Covered                                       |
| A5       | Description too long, field error, all values kept                   | VisitForm.java:66-67                                                   | UC009BookVisitForPetTest.java:262-279                                      | Covered                                       |
| A6       | Missing date, "required" error, description kept                     | VisitForm.java:55                                                      | UC009BookVisitForPetTest.java:303-318                                      | Covered                                       |
| Post-S-1 | New visit record linked to the pet                                   | VisitRepository.java:36-43, VisitForm.java:92                          | UC009BookVisitForPetTest.java:71-74                                        | Covered                                       |
| Post-S-2 | Visit appears in the history on Owner Details                        | ViewOwnerDetailsView.java:143-149                                      | UC009BookVisitForPetTest.java:72-74                                        | Covered                                       |
| Post-F-1 | No visit recorded                                                    | BookVisitForPetView.java:118 (insert only after validation passes)     | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317        | Covered                                       |
| BR-001   | Description required, spaces only counts as blank                    | VisitForm.java:63-64                                                   | UC009BookVisitForPetTest.java:79, :122                                     | Covered                                       |
| BR-002   | Unchanged date records today                                         | VisitForm.java:77-78                                                   | UC009BookVisitForPetTest.java:57, :71-74                                   | Covered                                       |
| BR-003   | Book only through the pet's owner                                    | BookVisitForPetView.java:99-102                                        | UC009BookVisitForPetTest.java:158-169                                      | Covered                                       |
| BR-004   | Date required; any past or future date; not compared with birth date | VisitForm.java:53-58 (adds a max of today + 1 year)                    | UC009BookVisitForPetTest.java:205, :226, :303 (latest date tested: +2 months) | Partial (rejects dates more than 1 year ahead; no test for them) |
| BR-005   | At most 255 characters, rejected on the field                        | VisitForm.java:65-67, V1__initial_schema.sql:44                        | UC009BookVisitForPetTest.java:262, :283                                    | Covered                                       |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                            | VisitForm.java:93-95                                                   | UC009BookVisitForPetTest.java:91, :275-276, :313                           | Covered                                       |
| BR-007   | Spaces trimmed before validating and saving (UC-003 BR-006)          | VisitForm.java:61-62                                                   | UC009BookVisitForPetTest.java:283-299                                      | Covered                                       |
| NFR-003  | A pet's visits listed by ascending date                              | VisitRepository.java:30-31                                             | UC009BookVisitForPetTest.java:53, :256                                     | Covered                                       |

### Gaps

1. **BR-004 is broken in the code.** `VisitForm.java:56` adds the validator `!d.isAfter(now().plusYears(1))` with the message "At most one year ahead". BR-004 says "Any calendar date is accepted … an appointment for a later day". The comment two lines above (`:53`) even says "no min or max". The BR-004 tests only try +2 months, 1 year back and 1990-01-01, so a date more than a year ahead is never tried and the contradiction passes the suite. How to close it depends on the choice in Drift 1: remove the validator (`/use-case-implement UC-009`) and add a far-future date to the BR-004 test (`/use-case-test UC-009`), or change BR-004.
2. **Traceability gap: NFR-003.** The Markers table asks for `requirements = {"NFR-XXX"}` in `@UseCase`. The tests that assert the visit order (`UC009BookVisitForPetTest.java:45` and `:244`) don't name NFR-003. The behaviour is tested; only the marker is missing. Close with `/use-case-test UC-009`.

### Drift

1. `VisitForm.java:56-57`: a limit of at most one year ahead that no step, flow or rule of UC-009 describes. The marker above it (`// UC-009 BR-004: … so no min or max.`) no longer matches the code under it. Wanted: BR-004 and a new alternative flow need to describe the limit (`/use-case-spec UC-009`). Not wanted: remove the validator (`/use-case-implement UC-009`). The user decides which.

### Open questions

None are `Open` or `Answered` for UC-009 or its linked requirements. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`. The OQ-001 answer, "any date is accepted", is the reading the code at `VisitForm.java:56` goes against.

### Suggested status

The spec says `Done`, and this audit does not support it: BR-004 is only partly met, so the implementation is not complete. By the audit's rules the status should be `Approved` until Gap 1 is fixed. After that, and once you confirm `./mvnw test` passes, `Tested` is justified. `Done` then comes from `/acceptance-protocol`. I haven't run any build or test, and I haven't changed the `**Status:**` line; that's your call.

---

I opened `VisitForm.java:53-58` and the drift is real. The comment says "any calendar date is accepted, so no min or max", but line 56 adds a validator that rejects dates more than a year ahead, with the message "At most one year ahead".

**Your decision for Drift 1 / Gap 1:** Should visits more than a year ahead be allowed?
- **The spec is right** (OQ-001 already settled on "any date is accepted"): I would run `/use-case-implement UC-009` to remove the validator, then `/use-case-test UC-009` to add a far-future date to the BR-004 test.
- **The one-year limit is wanted:** I would run `/use-case-spec UC-009` to add the limit to BR-004 with a new alternative flow. Because that reverses the OQ-001 answer, it should be recorded as a decision.

**Gap 2 (NFR-003 marker):** `/use-case-test UC-009` adds `requirements = {"NFR-003"}` to the two tests that check visit order. If you choose the spec, this can go in the same run as the BR-004 test.

**Status:** The `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` isn't backed by this audit. The audit suggests `Approved` until Gap 1 is closed. I haven't changed that line, and I haven't run the test suite in this conversation. Once the gaps are closed I can run `./mvnw test` to support moving to `Tested`.

Which side is right, and should I run the matching command?
