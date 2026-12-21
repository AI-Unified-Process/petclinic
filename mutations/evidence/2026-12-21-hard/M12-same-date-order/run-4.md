Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 (1 unit n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

Integration layer: UI (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only`, so not having a `UC009…IT` is not a gap. The TC-001/002/003 journeys count as extra evidence.

| Unit     | Description                                                     | Implementation                                                    | Test                                                                                             | Verdict |
|----------|-----------------------------------------------------------------|-------------------------------------------------------------------|--------------------------------------------------------------------------------------------------|---------|
| Pre-1    | _None_                                                          | —                                                                 | —                                                                                                | n/a (the spec says "_None_": A2 and A3 handle owner and pet) |
| Step 1   | "Add Visit" next to the pet on Owner Details                    | ViewOwnerDetailsView.java:131                                     | UC005ViewOwnerDetailsTest.java:232, TC001VisitBookedForKnownPetIT.java:144                       | Covered |
| Step 2   | Load owner and pet; date = today; pet name and all visits in UC-005 BR-001 order | BookVisitForPetView.java:95, :105, :108-110                       | UC009BookVisitForPetTest.java:50-57, :245-257                                                    | Partial (tie on the same date is broken by description, not booking order; no test has a tie) |
| Step 3   | Adjust date, enter description, submit                          | VisitForm.java:46-51, BookVisitForPetView.java:74                 | UC009BookVisitForPetTest.java:59-60                                                              | Covered |
| Step 4   | Trim, then validate date required, description non-blank, length | VisitForm.java:54-66                                              | UC009BookVisitForPetTest.java:122-130, :262-273, :283-293, :303-311                              | Covered |
| Step 5   | Record the visit                                                | BookVisitForPetView.java:122, VisitRepository.java:36-44          | UC009BookVisitForPetTest.java:71-74                                                              | Covered |
| Step 6   | Back to Owner Details, show "Your visit has been booked"        | BookVisitForPetView.java:42, :123-125                             | UC009BookVisitForPetTest.java:63-65                                                              | Covered |
| A1       | Missing description: "required", date kept, continue at step 3  | VisitForm.java:62, :91-93                                         | UC009BookVisitForPetTest.java:79-104                                                             | Covered |
| A2       | Pet missing or not the owner's: error view                      | BookVisitForPetView.java:98-103                                   | UC009BookVisitForPetTest.java:158-168, :173-183                                                  | Covered |
| A3       | Owner not found: error view                                     | BookVisitForPetView.java:95-96                                    | UC009BookVisitForPetTest.java:187-200                                                            | Covered |
| A4       | Cancel discards values, back to Owner Details                   | BookVisitForPetView.java:77-78                                    | UC009BookVisitForPetTest.java:141-153                                                            | Covered |
| A5       | Description too long: field error, all values kept              | VisitForm.java:63-65                                              | UC009BookVisitForPetTest.java:262-278                                                            | Covered |
| A6       | Missing date: "required", description kept                      | VisitForm.java:54-56                                              | UC009BookVisitForPetTest.java:303-317                                                            | Covered |
| BR-001   | Non-blank description (spaces only counts as blank)             | VisitForm.java:60-62                                              | rejected: UC009BookVisitForPetTest.java:122-130; allowed: :59-74                                 | Covered |
| BR-002   | Default date today                                              | VisitForm.java:75-76                                              | UC009BookVisitForPetTest.java:57, :71-74                                                         | Covered |
| BR-003   | Owner/pet consistency                                           | BookVisitForPetView.java:100-103                                  | rejected: UC009BookVisitForPetTest.java:158-168; allowed: :46-74                                 | Covered |
| BR-004   | Date required, past and future, no birth-date check             | VisitForm.java:53-56                                              | UC009BookVisitForPetTest.java:205-221, :226-240, :303-311                                        | Covered |
| BR-005   | Max 255 chars, field error                                      | VisitForm.java:63-65                                              | rejected: UC009BookVisitForPetTest.java:262-273; allowed at 255: :283-293                        | Covered |
| BR-006   | Entries kept on rejection                                       | VisitForm.java:91-93 (Binder leaves the field values as they were) | UC009BookVisitForPetTest.java:91, :275-276, :313                                                 | Covered |
| BR-007   | Trim before validating and recording                            | VisitForm.java:59-60                                              | UC009BookVisitForPetTest.java:283-298                                                            | Covered |
| Post-S-1 | Visit record linked to the pet                                  | VisitRepository.java:37-43, VisitForm.java:90                     | UC009BookVisitForPetTest.java:71-74                                                              | Covered |
| Post-S-2 | Visit shows in history on Owner Details                         | ViewOwnerDetailsView.java:143                                     | UC009BookVisitForPetTest.java:72-74                                                              | Covered |
| Post-F-1 | No visit recorded                                               | BookVisitForPetView.java:121 (insert only on a valid read)        | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317                              | Covered |
| NFR-003  | A pet's visits by ascending date                                | VisitRepository.java:31, BookVisitForPetView.java:109             | UC009BookVisitForPetTest.java:53 (the seed was inserted out of order)                            | Covered |

### Gaps

1. **Step 2: visits on the same date are not in booking order (Partial in both columns).** `VisitRepository.findByPetId` already orders by `VISIT_DATE, ID` (VisitRepository.java:31). But `BookVisitForPetView.java:109` sorts the list again with `.thenComparing(Visit::description)`. That puts visits on the same date in alphabetical order. Step 2 asks for "the order of UC-005 BR-001", which says booking order. The form can therefore list same-date visits in a different order from Owner Details. No test seeds or books two visits on one date, so the test suite cannot see the problem. Fix the view with `/use-case-implement UC-009 ui`. Add a test that books two visits on one date in non-alphabetical order with `/use-case-test UC-009`.

No traceability gaps. Every business rule has its `// UC-009 BR-xxx:` marker, the view's Javadoc names UC-009, and every Browserless method carries `@UseCase`. The `jooq-persistence-test` skill has no Markers rows, which is fine: it sits below the UI integration layer and has not run.

### Drift

No drift. The tie-break by description in Gap 1 contradicts the spec, so it is reported as a defect, not as unspecified behaviour.

### Suggested status

The spec says `**Status:** Done`, which claims more than this audit supports. Step 2 has a gap in both implementation and tests. Until the order on the same date is fixed and tested, the honest value is `Approved`. Once the fix and its test are in and you have confirmed that `./mvnw test` passes, `Tested` is justified. `Done` comes after that through `/acceptance-protocol`. No blocking open question on UC-009 is `Open` or `Answered`: OQ-001 and OQ-003 are `Resolved`. I have not changed the `**Status:**` line; that is your call.

I did not run a build or tests; every verdict comes from reading the source.

---

**What I'd do next**

- **The one gap:** two commands close it.
  1. `/use-case-implement UC-009 ui` removes the `.thenComparing(Visit::description)` re-sort at `BookVisitForPetView.java:109`, so the form keeps the repository's `VISIT_DATE, ID` order.
  2. `/use-case-test UC-009` adds a Browserless test with two visits on the same date, booked in non-alphabetical order.

  Should I run them?
- **Status:** the line that would change is `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md`. The audit doesn't support `Done` right now. I haven't touched it. Whether to move it back now or wait until the fix is in is your call.
- **Test suite:** I haven't run `./mvnw test` in this session, so I can't tell you whether it passes. I can run it, but it's only worth doing after the fix and the new test are in, before you go back to `Tested`.
