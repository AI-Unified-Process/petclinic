## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 23/23 (1 unit n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

UC-009 has no `**Layers:**` line, so the use case is integrated in the UI layer and tested by the Browserless `UC009BookVisitForPetTest`. The E2E scope is `Test cases only`, so no `UC009…IT` is required. TC-001's journey still counts as evidence for Step 1. Paths are relative to `src/`.

| Unit     | Description                                                              | Implementation                                                    | Test                                                                                   | Verdict |
|----------|--------------------------------------------------------------------------|-------------------------------------------------------------------|----------------------------------------------------------------------------------------|---------|
| Pre-1    | _None_                                                                   | —                                                                 | —                                                                                      | n/a (the spec says "None"; step 2 and A2/A3 resolve owner and pet) |
| Step 1   | "Add Visit" next to the pet on Owner Details                             | main/…/owner/ui/ViewOwnerDetailsView.java:131                     | test/…/e2e/TC001VisitBookedForKnownPetIT.java:144                                      | Covered |
| Step 2   | Load owner and pet; date defaults to today; pet name and all visits shown | main/…/visit/ui/BookVisitForPetView.java:94-114, VisitForm.java:78 | test/…/visit/ui/UC009BookVisitForPetTest.java:50-57, :253-257                          | Covered |
| Step 3   | Adjust date, enter description, submit                                   | VisitForm.java:46,50; BookVisitForPetView.java:73                 | UC009BookVisitForPetTest.java:59-60, :82                                               | Covered |
| Step 4   | Trim, then validate date required, description non-blank, max length     | VisitForm.java:55, :62-67                                         | UC009BookVisitForPetTest.java:128-130, :287-293, :310-311                              | Covered |
| Step 5   | Record the visit for the pet                                             | BookVisitForPetView.java:119; main/…/visit/domain/VisitRepository.java:36-43 | UC009BookVisitForPetTest.java:71-74                                         | Covered |
| Step 6   | Return to Owner Details with "Your visit has been booked"                | BookVisitForPetView.java:41, :120-122                             | UC009BookVisitForPetTest.java:63-65                                                    | Covered |
| A1       | Missing description: "required" error, date kept, continue at step 3     | VisitForm.java:64; BookVisitForPetView.java:118                   | UC009BookVisitForPetTest.java:79-105                                                   | Covered |
| A2       | Pet unknown or not owned: error view, use case ends                      | BookVisitForPetView.java:97-102                                   | UC009BookVisitForPetTest.java:158-169, :173-184                                        | Covered |
| A3       | Owner not found: error view, use case ends                               | BookVisitForPetView.java:94-95                                    | UC009BookVisitForPetTest.java:188-201                                                  | Covered |
| A4       | Cancel discards values and returns to Owner Details                      | BookVisitForPetView.java:76-77                                    | UC009BookVisitForPetTest.java:141-154                                                  | Covered |
| A5       | Description too long: field error with max length, every value kept      | VisitForm.java:65-67                                              | UC009BookVisitForPetTest.java:262-279                                                  | Covered |
| A6       | Missing date: "required" on date, description kept                       | VisitForm.java:55                                                 | UC009BookVisitForPetTest.java:303-318                                                  | Covered |
| BR-001   | Description required, spaces-only is blank                               | VisitForm.java:63-64                                              | UC009BookVisitForPetTest.java:59-65 (allowed), :109-118, :122-137 (rejected)           | Covered |
| BR-002   | Default date is today                                                    | VisitForm.java:77-78                                              | UC009BookVisitForPetTest.java:57, :71-74                                               | Covered |
| BR-003   | Owner/pet consistency                                                    | BookVisitForPetView.java:99-102                                   | UC009BookVisitForPetTest.java:46-75 (allowed), :158-169 (rejected)                     | Covered |
| BR-004   | Date required; any calendar date accepted, no birth-date comparison      | VisitForm.java:53-58                                              | UC009BookVisitForPetTest.java:205-222, :226-241 (allowed), :303-318 (rejected)         | Partial (the code rejects dates more than one year ahead) |
| BR-005   | Description at most 255 characters, field error                          | VisitForm.java:65-67                                              | UC009BookVisitForPetTest.java:283-299 (255 allowed), :262-279 (256 rejected)           | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                                | VisitForm.java:93-95                                              | UC009BookVisitForPetTest.java:91, :275-276, :313                                       | Covered |
| BR-007   | Surrounding spaces removed before validation and recording               | VisitForm.java:61-62                                              | UC009BookVisitForPetTest.java:283-299                                                  | Covered |
| Post-S-1 | A new visit record exists, linked to the pet                             | VisitRepository.java:36-43                                        | UC009BookVisitForPetTest.java:71-74                                                    | Covered |
| Post-S-2 | Visit appears in the pet's history on Owner Details                      | ViewOwnerDetailsView.java:150                                     | UC009BookVisitForPetTest.java:72-74                                                    | Covered |
| Post-F-1 | No visit is recorded                                                     | BookVisitForPetView.java:118 (insert only on a valid form)        | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317                    | Covered |
| NFR-003  | A pet's visits listed by ascending date                                  | VisitRepository.java:30-31                                        | UC009BookVisitForPetTest.java:53, :256                                                 | Covered |

### Gaps

1. **BR-004 is broken in the implementation: dates more than a year ahead are rejected.** BR-004 says "Any calendar date is accepted". But `VisitForm.java:56-57` adds `.withValidator(d -> !d.isAfter(LocalDate.now(...).plusYears(1)), "At most one year ahead")`. So an appointment booked 13 months ahead fails with a field error the spec never mentions. The rule's own marker comment at `VisitForm.java:53` ("so no min or max") contradicts the line below it. Close with `/use-case-implement UC-009 ui`.
2. **The test suite cannot catch this.** The future-date case in `UC009BookVisitForPetTest.java:207` uses `plusMonths(2)`, which is inside the cap, so the suite stays green and the traceability sensor never sees the problem. The test column still counts as covered: per BR-004 it checks both an accepted case and a rejected one. A far-future date (for example `plusYears(2)`) in that test would make the contradiction visible. Close with `/use-case-test UC-009`.

### Drift

1. `VisitForm.java:56-57`: the "At most one year ahead" check (the same finding as Gap 1, seen from the other side). If a cap on future appointments is wanted, BR-004 and a new alternative flow need to say so (`/use-case-spec UC-009`). If not, the validator goes (`/use-case-implement UC-009 ui`). You decide which.

No other drift. There is one view (`BookVisitForPetView`), one form (`VisitForm`), one repository write path, and one Browserless test class. Every `@UseCase` scenario names a flow that still exists, and every `UC-009 BR-*` marker names a rule that still exists. The A2/A3 comments at `BookVisitForPetView.java:93/96` are plain comments, not rule markers.

### Open questions

None are `Open` or `Answered` on UC-009. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved` and written into the spec. OQ-001's answer, "any date is accepted", is the reading the one-year cap goes against.

### Suggested status

The `**Status:** Done` line is not backed by the code while BR-004 is broken. On this evidence the matching status is `Approved`. Once the cap is removed (or the spec changed to describe it), `Implemented` is justified, and `Tested` once you confirm the suite passes. From there acceptance goes on with `/acceptance-protocol`. I ran no build or tests. I have not changed the status line; that is your call.

---

I checked the main finding myself. `VisitForm.java:53` says "any calendar date is accepted, so no min or max", and lines 56–57 then reject any date more than a year ahead. So the audit is right that the comment and the code disagree.

**What you need to decide:** should visits be capped at one year ahead? BR-004 says no, and OQ-001 settled it the same way. I'll make whichever change you pick:
- **The spec is right** (no cap): `/use-case-implement UC-009 ui` removes the validator. Then `/use-case-test UC-009` adds a test with a date far in the future, so the cap can't come back without a test failing.
- **The code is right** (one-year cap is wanted): `/use-case-spec UC-009` adds the cap to BR-004, along with a new alternative flow and its error message.

**Status:** if the audit's suggestion is taken, `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md` would go back to `Approved`. I haven't changed it. No tests have been run in this session; I can run `./mvnw test` once the BR-004 question is settled, if you want.
