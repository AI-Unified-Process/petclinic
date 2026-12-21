## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 (1 unit n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

Stack file present. The use case has no `**Layers:**` line, so its integration layer is UI (Vaadin Browserless `UC009BookVisitForPetTest`). The E2E scope is `Test cases only`, so no `UC009…IT` is required.

| Unit     | Description                                                      | Implementation                                          | Test                                                          | Verdict |
|----------|------------------------------------------------------------------|---------------------------------------------------------|---------------------------------------------------------------|---------|
| Pre-1    | None                                                             | —                                                       | —                                                             | n/a (the spec says `_None — …_`; owner and pet are resolved in step 2) |
| Step 1   | "Add Visit" next to the pet on Owner Details                     | ViewOwnerDetailsView.java:131                           | UC005ViewOwnerDetailsTest.java:226                            | Covered |
| Step 2   | Load owner and pet; form with today's date, pet name, all visits | BookVisitForPetView.java:95, :98, :105, :108; VisitForm.java:76 | UC009BookVisitForPetTest.java:50, :53, :57, :245            | Covered |
| Step 3   | Adjust date, enter description, submit                           | VisitForm.java:46, :50; BookVisitForPetView.java:74     | UC009BookVisitForPetTest.java:59–60                           | Covered |
| Step 4   | Trim, then validate date, blank and length                       | VisitForm.java:54–66                                    | UC009BookVisitForPetTest.java:79, :262, :283, :303            | Covered |
| Step 5   | Record the visit                                                 | BookVisitForPetView.java:120; VisitRepository.java:36   | UC009BookVisitForPetTest.java:71–74                           | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked"          | BookVisitForPetView.java:121–123                        | UC009BookVisitForPetTest.java:63–65                           | Covered |
| A1       | Missing description                                              | VisitForm.java:62, :91–93                               | UC009BookVisitForPetTest.java:79                              | Covered |
| A2       | Pet missing or owned by someone else, error view                 | BookVisitForPetView.java:98–103                         | UC009BookVisitForPetTest.java:158, :173                       | Covered |
| A3       | Owner not found, error view                                      | BookVisitForPetView.java:95–96                          | UC009BookVisitForPetTest.java:188                             | Covered |
| A4       | Cancel: discard and return to **Owner Details**                  | BookVisitForPetView.java:77–78 (goes to Find Owners)    | UC009BookVisitForPetTest.java:147 (asserts `owners/find`)     | Partial (wrong destination, and the test asserts that wrong destination) |
| A5       | Description too long                                             | VisitForm.java:64–65                                    | UC009BookVisitForPetTest.java:262                             | Covered |
| A6       | Missing visit date                                               | VisitForm.java:54–56                                    | UC009BookVisitForPetTest.java:303                             | Covered |
| BR-001   | Description required; spaces only counts as blank                | VisitForm.java:61–62                                    | allowed :46 · rejected :79, :122                              | Covered |
| BR-002   | Default date is today                                            | VisitForm.java:75–76                                    | UC009BookVisitForPetTest.java:57, :71–74                      | Covered |
| BR-003   | Book only through the owning owner                               | BookVisitForPetView.java:100–103                        | allowed :46 · rejected :158                                   | Covered |
| BR-004   | Date required; any date, birth date ignored                      | VisitForm.java:53–56                                    | allowed :205, :226 · rejected :303                            | Covered |
| BR-005   | At most 255 characters, error on the field                       | VisitForm.java:63–65                                    | allowed :283 · rejected :262                                  | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                        | VisitForm.java:89–93                                    | UC009BookVisitForPetTest.java:91, :275–276, :313              | Covered |
| BR-007   | Surrounding spaces removed (UC-003 BR-006)                       | VisitForm.java:59–60                                    | UC009BookVisitForPetTest.java:283, :122                       | Covered |
| Post-S-1 | Visit record exists, linked to the pet                           | VisitRepository.java:36–43                              | UC009BookVisitForPetTest.java:71–74                           | Covered |
| Post-S-2 | Visit appears in the history on Owner Details                    | ViewOwnerDetailsView (visit rendering)                  | UC009BookVisitForPetTest.java:72–74                           | Covered |
| Post-F-1 | No visit recorded                                                | BookVisitForPetView.java:119 (insert only on valid form) | UC009BookVisitForPetTest.java:116–117, :135–136, :152–153, :316–317 | Covered |
| NFR-003  | A pet's visits sorted by ascending date                          | VisitRepository.java:30–31                              | UC009BookVisitForPetTest.java:53 (seeded out of order), :256  | Covered |

### Gaps

1. **A4 goes to the wrong view.** The spec says cancelling "returns to the Owner Details view". The Cancel button at `BookVisitForPetView.java:77–78` goes to `FindOwnersByLastNameView` instead, even though `ownerId` is available, as `save()` at :122–123 shows. Close with `/use-case-implement UC-009` (UI layer).
2. **The A4 test checks the wrong destination.** `cancellingDiscardsEnteredValuesAndReturnsToDetails` (`UC009BookVisitForPetTest.java:141`) asserts `owners/find` at :147. Its own name says "ReturnsToDetails", but the assertion passes for the behaviour the spec rules out. Once the view is fixed this test fails, so it has to assert `owners/<COLEMAN>` instead. Close with `/use-case-test UC-009`. The "discards the entered values" half (no visit recorded, :152–153) is fine.

No traceability gaps:
- The view's class Javadoc carries `UC-009` (`BookVisitForPetView.java:30`).
- Every business rule has a `// UC-009 BR-00x:` marker.
- Every test method has `@UseCase(id = "UC-009", …)`.
- The journey itineraries of TC-001/002/003 list UC-009, matching their Flow tables.

### Drift

None found. The A4 mismatch is listed under Gaps, not here: the spec states the destination outright, and per CLAUDE.md the use case wins. If the team actually wants the Find Owners destination, the alternative fix is `/use-case-spec UC-009` to change A4.

### Open questions

None `Open` or `Answered` on UC-009. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved` in the spec.

### Suggested status

The `**Status:**` line says `Done`, but the code contradicts A4. Based on this audit, `Approved` is the correct value until the Cancel destination is fixed. After both gaps are closed and you confirm the suite passes (I did not run any build or test), `Tested` is justified, and `/acceptance-protocol` decides whether it goes back to `Done`. I have not changed the status line; that's your call.

---

**What this means:** UC-009 is complete except for one problem. Cancel goes to Find Owners, but the spec says it should return to Owner Details, and the test checks for the wrong destination, so it passes anyway.

**To fix it:**
- `/use-case-implement UC-009` (UI layer) makes Cancel go to `owners/{ownerId}`.
- `/use-case-test UC-009` changes the A4 test to check for Owner Details instead of `owners/find`.

Run the implementation fix first. The current test will fail once Cancel is fixed, until the test is updated too.

If Find Owners is actually where your team wants Cancel to go, the fix is in the spec instead: `/use-case-spec UC-009` changes A4. Tell me which one is right.

**Status:** the auditor suggests changing the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` to `Approved` until A4 is fixed. I haven't edited that line. I also haven't run any tests in this conversation, so I can't say whether the suite passes. Before the status goes back to `Tested`, I can run `./mvnw test` if you want.

Should I run either fix?
