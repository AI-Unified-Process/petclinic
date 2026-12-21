The audit found 2 gaps (A1 and BR-007, both `Partial`). Here is the report as the auditor returned it.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 21/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md` · 1 unit `n/a`

Integration layer is UI (`vaadin-flow-ui-test`). E2E scope is `Test cases only`, so a missing UC-009 browser test is not a gap. The TC-001/002/003 journeys still count as extra evidence. I did not run any build or test. Every `Covered` below assumes the suite passes, and you need to run it to confirm that.

| Unit     | Description                                                       | Implementation                                                    | Test                                                                                       | Verdict |
|----------|-------------------------------------------------------------------|-------------------------------------------------------------------|--------------------------------------------------------------------------------------------|---------|
| Pre-1    | _None_                                                            | —                                                                 | —                                                                                          | n/a (the spec says "None"; A2 and A3 handle the cases) |
| Step 1   | "Add Visit" next to the pet on Owner Details                      | ViewOwnerDetailsView.java:131-132                                 | UC005ViewOwnerDetailsTest.java:226-234; TC001VisitBookedForKnownPetIT.java:144             | Covered |
| Step 2   | Load owner and pet, form with today's date, pet name, all visits in UC-005 BR-001 order | BookVisitForPetView.java:85-114; VisitForm.java:76      | UC009BookVisitForPetTest.java:49-57, 245-257                                               | Covered |
| Step 3   | Adjust date, enter description, submit                            | VisitForm.java:46-51; BookVisitForPetView.java:73                 | UC009BookVisitForPetTest.java:59-60, 211-213                                               | Covered |
| Step 4   | Trim, then validate date given, description non-blank and ≤ max   | VisitForm.java:54-66                                              | UC009BookVisitForPetTest.java:121-137, 261-279, 282-299, 302-311                           | Covered |
| Step 5   | Record the visit                                                  | BookVisitForPetView.java:118-119; VisitRepository.java:35-44      | UC009BookVisitForPetTest.java:67-74                                                        | Covered |
| Step 6   | Back to Owner Details, "Your visit has been booked"               | BookVisitForPetView.java:41, 120-122                              | UC009BookVisitForPetTest.java:62-65                                                        | Covered |
| A1       | Missing description: "required" error, date kept, continue at 3   | VisitForm.java:62; BookVisitForPetView.java:118                   | UC009BookVisitForPetTest.java:78-105                                                       | Partial (error text is "Please enter a description", not "required"; see Gap 1) |
| A2       | Pet missing or not the owner's: error view                        | BookVisitForPetView.java:97-102                                   | UC009BookVisitForPetTest.java:157-184                                                      | Covered |
| A3       | Owner not found: error view                                       | BookVisitForPetView.java:94-95                                    | UC009BookVisitForPetTest.java:187-201                                                      | Covered |
| A4       | Cancel discards values, back to Owner Details                     | BookVisitForPetView.java:76-77                                    | UC009BookVisitForPetTest.java:140-154                                                      | Covered |
| A5       | Description too long: field error, every value kept               | VisitForm.java:63-65, 91-93                                       | UC009BookVisitForPetTest.java:261-279                                                      | Covered |
| A6       | Date cleared: "required" on date, description kept                | VisitForm.java:54-56                                              | UC009BookVisitForPetTest.java:302-318                                                      | Covered |
| BR-001   | Description required, spaces only counts as blank                 | VisitForm.java:59-62                                              | allowed :59-65; rejected :108-118, :121-137                                                | Covered |
| BR-002   | Unchanged date records today                                      | VisitForm.java:75-76                                              | UC009BookVisitForPetTest.java:56-57, 71-74                                                 | Covered |
| BR-003   | A visit can only be booked through the pet's own owner            | BookVisitForPetView.java:99-102                                   | allowed :47-65; rejected :157-169                                                          | Covered |
| BR-004   | Date required, any date allowed, birth date not checked           | VisitForm.java:53-56                                              | allowed :204-241; rejected :302-311                                                        | Covered |
| BR-005   | At most 255 characters, shown as a field error                    | VisitForm.java:63-65; V1__initial_schema.sql:44                   | rejected :261-279; allowed (255) :282-299                                                  | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                         | VisitForm.java:91-93                                              | UC009BookVisitForPetTest.java:90-91, 274-276, 312-313                                      | Covered |
| BR-007   | Spaces trimmed before validation, length counted without them     | VisitForm.java:59-60 (server); VisitForm.java:51 (browser cap)    | UC009BookVisitForPetTest.java:282-299                                                      | Partial (the browser `maxlength` counts the spaces; see Gap 2) |
| NFR-003  | Pet's visits by ascending date                                    | VisitRepository.java:30-31                                        | UC009BookVisitForPetTest.java:36-39, 53, 253-257                                           | Covered |
| Post-S-1 | New visit record linked to the pet                                | VisitRepository.java:36-43                                        | UC009BookVisitForPetTest.java:67-74                                                        | Covered |
| Post-S-2 | Visit shows in the history on Owner Details                       | ViewOwnerDetailsView.java:143-150                                 | UC009BookVisitForPetTest.java:72-74                                                        | Covered |
| Post-F-1 | No visit is recorded                                              | BookVisitForPetView.java:118 (insert only when valid)             | UC009BookVisitForPetTest.java:114-117, 134-136, 150-153, 315-317                           | Covered |

### Gaps

1. **A1's error text may not match the spec.** A1 step 1 says the description field gets a "required" error. `VisitForm.java:62` shows "Please enter a description", and the test asserts that text at `UC009BookVisitForPetTest.java:89`. Elsewhere in this project "required" is the literal message: the date field in the same form (A6, `VisitForm.java:39,55`) and `PetForm.java:46` for UC-007/UC-008, whose specs use the same wording. Open question: is "required" the message text, or only the kind of error? If it is the text, change the message and the assertion (`/use-case-implement UC-009 ui`, then `/use-case-test UC-009`). If not, the spec should say which message to show (`/use-case-spec UC-009`). The user decides which.
2. **BR-007 does not hold in the browser.** BR-007 says the 255-character limit of BR-005 is counted without the surrounding spaces. `VisitForm.java:51` sets `maxLength(255)` on the field itself, and the browser applies it to the untrimmed text. So in the browser a description of 255 characters with spaces around it cannot be entered whole. A pasted value is cut short before the trim runs, and part of the description is lost without any error. The server-side check (`:59-65`) is correct. The test reaches it only by going around the cap: its comment at `UC009BookVisitForPetTest.java:286` says the tester "would stop at maxLength like the browser does". The fix belongs in `VisitForm.java:51` (`/use-case-implement UC-009 ui`). The same cap means A5 cannot be triggered by typing in the browser, and pasted overlong text is cut rather than rejected on the field. The spec does not say whether input may be prevented this way, so that part is a question for `/spec-review`, not a verdict here. `OwnerForm.java:80` and `PetForm.java:54` follow the same pattern, so other use cases may have the same issue. That is outside this audit.

Traceability: the only test that clicks "Add Visit" on Owner Details (Step 1) is in `UC005ViewOwnerDetailsTest.java:225`, marked `@UseCase(id = "UC-005")`. That is fine as evidence. It is not a gap.

### Drift

None found. Every `@UseCase` scenario in `UC009BookVisitForPetTest` names a flow that exists, and every `UC-009 BR-00x` marker in `VisitForm.java` and `BookVisitForPetView.java` names a current rule with matching text. There is one view and one form, so no parallel implementation.

### Open questions

None open or answered. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and the code follows their answers.

### Suggested status

The spec currently says `Done`. This audit does not fully back that up: A1 and BR-007 are `Partial`. Once both are settled, the evidence supports `Tested`, provided you confirm `./mvnw test` passes. Acceptance stays with `/acceptance-protocol`. I have not changed the `**Status:**` line.

---

## Next steps

**Gap 1 (A1 message text).** You need to decide what "required" means in the spec:
- **It is the exact message text:** run `/use-case-implement UC-009 ui` to change `VisitForm.java:62` to "required", then `/use-case-test UC-009` to update the assertion at `UC009BookVisitForPetTest.java:89`. The date field and `PetForm` already use "required" word for word.
- **It only says what kind of error it is:** run `/use-case-spec UC-009` so the spec names the message, for example "Please enter a description".

**Gap 2 (BR-007, the browser limit counts spaces).** Run `/use-case-implement UC-009 ui` to change the `maxLength(255)` at `VisitForm.java:51`, then `/use-case-test UC-009`. The auditor left one part open: the spec doesn't say whether the browser may stop input at the limit. That's a spec question for `/spec-review`. The same pattern is in `OwnerForm.java:80` and `PetForm.java:54`, outside this audit.

**Status.** The `**Status:** Done` line at `docs/use_cases/UC-009-book-visit-for-pet.md:10` claims more than this audit supports. Once both gaps are closed, the evidence would support `Tested`. That also depends on a passing `./mvnw test`, which nobody has run in this conversation. I haven't changed the status line.

Should I run any of these commands, or run `./mvnw test`?
