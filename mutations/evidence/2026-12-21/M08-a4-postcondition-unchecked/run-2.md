Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The stack file has no `**Layers:**` line for UC-009, so the use case is offered through the UI. Its tests belong in the UI layer (`vaadin-flow-ui-test`, Browserless). E2E scope is `Test cases only`, so no `UC009…IT` is needed. The TC-001, TC-002 and TC-003 journeys count only as extra evidence.

| Unit     | Description                                                              | Implementation                                                         | Test                                                                                         | Verdict                             |
|----------|--------------------------------------------------------------------------|------------------------------------------------------------------------|----------------------------------------------------------------------------------------------|-------------------------------------|
| Pre      | Preconditions                                                            | —                                                                      | —                                                                                            | n/a (spec says `_None_`; A2/A3 cover it) |
| Step 1   | "Add Visit" next to the pet on Owner Details                             | ViewOwnerDetailsView.java:131-132                                      | UC005ViewOwnerDetailsTest.java:226-234; TC001VisitBookedForKnownPetIT.java:144              | Covered                             |
| Step 2   | Load owner and pet; show the form with today's date, the pet's name and all its visits, future ones too | BookVisitForPetView.java:94-114; VisitForm.java:76                     | UC009BookVisitForPetTest.java:50-57, 240-252                                                 | Covered                             |
| Step 3   | Adjust date, enter description, submit                                   | VisitForm.java:46, 50; BookVisitForPetView.java:73                     | UC009BookVisitForPetTest.java:59-60                                                          | Covered                             |
| Step 4   | Trim, then validate date required, description non-blank and ≤ max       | VisitForm.java:54-66, 87-94                                            | UC009BookVisitForPetTest.java:122-130, 257-268, 278-288, 298-306                             | Covered                             |
| Step 5   | Record the visit for the pet                                             | BookVisitForPetView.java:118-119; VisitRepository.java:36-43           | UC009BookVisitForPetTest.java:71-74                                                          | Covered                             |
| Step 6   | Return to Owner Details with "Your visit has been booked"                | BookVisitForPetView.java:41, 120-122                                   | UC009BookVisitForPetTest.java:63-65                                                          | Covered                             |
| A1       | Missing description gives a "required" error, keeps the date, then continues | VisitForm.java:62, 91-93                                               | UC009BookVisitForPetTest.java:79-104                                                         | Covered                             |
| A2       | Pet missing or not the owner's pet goes to the error view                | BookVisitForPetView.java:97-102                                        | UC009BookVisitForPetTest.java:153-163, 168-178                                               | Covered                             |
| A3       | Owner not found goes to the error view                                   | BookVisitForPetView.java:94-95; NotFoundErrorView.java:28-29           | UC009BookVisitForPetTest.java:182-195                                                        | Covered                             |
| A4       | Cancel discards the entries and returns to Owner Details                 | BookVisitForPetView.java:76-77                                         | UC009BookVisitForPetTest.java:141-149                                                        | Partial (test does not check the discard) |
| A5       | Over-long description gives a field error and keeps every value          | VisitForm.java:64-65, 91-93                                            | UC009BookVisitForPetTest.java:257-273                                                        | Covered                             |
| A6       | Cleared date gives a "required" error and keeps the description          | VisitForm.java:54-56                                                   | UC009BookVisitForPetTest.java:298-308                                                        | Covered                             |
| BR-001   | Description required; spaces only counts as blank                        | VisitForm.java:61-62                                                   | allowed :59-74; rejected :88-89, :128-130                                                    | Covered                             |
| BR-002   | Date defaults to today                                                   | VisitForm.java:75-76                                                   | UC009BookVisitForPetTest.java:57, 71-74                                                      | Covered                             |
| BR-003   | Owner/pet consistency                                                    | BookVisitForPetView.java:99-102                                        | allowed :46-74; rejected :153-163                                                            | Covered                             |
| BR-004   | Date required; past, future and before birth all accepted                | VisitForm.java:53-56                                                   | :200-217, :221-236; rejected (empty) :298-306                                                | Covered                             |
| BR-005   | Description ≤ 255, rejected on the field                                 | VisitForm.java:37, 63-65; V1__initial_schema.sql:44                    | rejected :257-268; allowed at 255 :278-293                                                   | Covered                             |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                                | VisitForm.java:91-93                                                   | UC009BookVisitForPetTest.java:91, 270-271, 308                                               | Covered                             |
| BR-007   | Spaces trimmed before validating and recording (UC-003 BR-006)           | VisitForm.java:58-60                                                   | UC009BookVisitForPetTest.java:278-293                                                        | Covered                             |
| Post-S-1 | New visit record exists, linked to the pet                               | VisitRepository.java:37-40; VisitForm.java:90                          | UC009BookVisitForPetTest.java:71-74 (shown under Max on the details page)                    | Covered                             |
| Post-S-2 | Visit shows in the pet's history on Owner Details                        | ViewOwnerDetailsView.java:143-149                                      | UC009BookVisitForPetTest.java:72-74                                                          | Covered                             |
| Post-F-1 | No visit is recorded                                                     | BookVisitForPetView.java:118 (insert only when validation passes)      | UC009BookVisitForPetTest.java:109-117, 134-136, 310-312                                      | Covered                             |
| NFR-003  | A pet's visits listed by ascending date                                  | VisitRepository.java:30-31                                            | UC009BookVisitForPetTest.java:53-54, 248-252                                                 | Covered                             |

### Gaps

1. **A4's test checks only half the outcome.** A4 step 1 has two parts: discard the entered values, and return to Owner Details. `cancellingDiscardsEnteredValuesAndReturnsToDetails` (UC009BookVisitForPetTest.java:141-149) enters "Annual check-up", clicks Cancel and asserts only the path. Nothing checks that the value was dropped. The code is correct: Cancel only navigates (BookVisitForPetView.java:76-77). The missing piece is an assertion after Cancel, for example that Max's visit lines show no "Annual check-up" entry, or that reopening the form shows only the seeded visits and an empty description. Close with `/use-case-test UC-009`.
2. **Traceability: no test of this use case names NFR-003.** The ordering is asserted at UC009BookVisitForPetTest.java:53 and :251, but neither `@UseCase` has `requirements = "NFR-003"`. UC-002, UC-005 and UC-008 do add this marker for the same NFR (for example UC005ViewOwnerDetailsTest.java:77). The behaviour is covered; only the id link is missing. Close with `/use-case-test UC-009`.

### Drift

None found. The view, form and repository do only what UC-009 (and UC-005 for the read path) describe, and every `UC-009 BR-00x` marker in code still matches its rule.

The `description.setMaxLength(255)` browser cap (VisitForm.java:51) is how BR-005 is delivered, not a new behaviour. There is a single view and a single test class for this use case.

### Open questions

None are `Open` or `Answered`. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved` in the specification.

### Suggested status

The spec's `**Status:**` line says `Done`, which this audit can't confirm. Acceptance can't be seen in code, and the tests aren't complete because of gap 1.

- **Now:** `Implemented` is justified. Every unit has implementation evidence.
- **Next:** `Tested` becomes justified once A4's test checks the discard, and you have run `./mvnw test` and confirmed it passes. I did not run any build or test.
- **After that:** acceptance goes through `/acceptance-protocol`.

I have not changed the status line; that is your call.

---

**Next steps**

- Both gaps are in the UI test layer, and one command closes them: **`/use-case-test UC-009`**. It would add the discard assertion to A4's Cancel test and the `requirements = "NFR-003"` link to the `@UseCase` annotations. Should I run it?
- **Test run:** nothing has been built or tested in this session. If you want, I can run `./mvnw test`, which needs Docker. Until there is a green run, the suggestion stays at `Implemented`.
- **Status:** the spec's `**Status:**` line says `Done`, and the audit doesn't support that yet. Only the code is complete so far, so the audit's suggestion is `Implemented` for now, then `Tested` once gap 1 is closed and the suite passes. The final call is yours. I haven't changed the status line.
