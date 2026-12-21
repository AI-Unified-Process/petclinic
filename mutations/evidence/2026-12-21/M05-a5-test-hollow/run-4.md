## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 22/23 (1 Partial) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

**Bottom line:** the code does everything the spec asks for. One test (`overLongDescriptionIsAFieldErrorAndKeepsEveryValue`, for A5) doesn't check what its name says. Because of that, the tests don't back the use case's current `Done` status.

Integration layer: UI (no `**Layers:**` line, so the first row of the Integration layer table applies), tested with Browserless `UC009BookVisitForPetTest`. E2E scope is `Test cases only`, so a missing UC-level browser test is not a gap.

In the table, `View` = `visit/ui/BookVisitForPetView.java`, `Form` = `visit/ui/VisitForm.java`, `Repo` = `visit/domain/VisitRepository.java`, `Test` = `visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                                      | Implementation                                       | Test                                                                         | Verdict |
|----------|------------------------------------------------------------------|------------------------------------------------------|------------------------------------------------------------------------------|---------|
| Pre-1    | _None_                                                           | —                                                    | —                                                                            | n/a (the spec says there are no preconditions; owner and pet are resolved in step 2) |
| Step 1   | "Add Visit" next to the pet on Owner Details                     | owner/ui/ViewOwnerDetailsView.java:131               | owner/ui/UC005ViewOwnerDetailsTest.java:232-234; e2e/TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Load owner and pet; form with today's date, pet name, all visits | View:94-114, Form:76                                 | Test:50-57, Test:253-257 (future-dated visit included)                       | Covered |
| Step 3   | Adjust date, enter description, submit                           | Form:46-50, View:73                                  | Test:59-60                                                                   | Covered |
| Step 4   | Trim, then validate date, non-blank, max length                  | Form:54-66                                           | Test:84-89, 122-130, 262-272, 277-287, 297-305                                | Covered |
| Step 5   | Record the visit                                                 | View:119, Repo:36-44                                 | Test:71-74                                                                   | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked"          | View:41, 120-122                                     | Test:63-65                                                                   | Covered |
| A1       | Missing description: "required" error, date kept, continue       | Form:62, Form:92                                     | Test:79-105                                                                  | Covered |
| A2       | Pet missing or of another owner leads to the error view          | View:97-102                                          | Test:158-169 (other owner), Test:173-184 (unknown pet)                       | Covered |
| A3       | Owner not found leads to the error view                          | View:94-95                                           | Test:188-201                                                                 | Covered |
| A4       | Cancel discards values and returns to Owner Details              | View:76-77                                           | Test:141-153                                                                 | Covered |
| A5       | Description too long: field error stating max length, values kept | Form:58, 64-65                                      | Test:262-273                                                                 | Partial (test: no assertion on the field error, its message, or the kept date) |
| A6       | Missing date: "required" error, description kept                 | Form:54-56, Form:92                                  | Test:297-311                                                                 | Covered |
| BR-001   | Description required, spaces-only is blank                      | Form:61-62                                           | Test:79-91 (rejected), 122-130 (spaces-only), 46-74 (allowed)                | Covered |
| BR-002   | Date defaults to today                                           | Form:75-76                                           | Test:57, 71-74                                                               | Covered |
| BR-003   | Visit only through the owner who owns the pet                    | View:99-102                                          | Test:158-169 (rejected); main flow Test:46 (allowed)                         | Covered |
| BR-004   | Date required; any past or future date, even before birth date   | Form:53-56                                           | Test:205-222, 226-241, 297-305                                               | Covered |
| BR-005   | At most 255 characters, as a field error                         | Form:63-65                                           | Test:277-292 (allowed: 255 chars); Test:262-273 (rejected, weak)             | Partial (test: the rejected case never checks for the field error) |
| BR-006   | Entries kept on rejection                                        | Form:91-93                                           | Test:90-91 (date kept, A1), Test:307 (description kept, A6)                  | Covered (the A5 instance is under A5) |
| BR-007   | Surrounding spaces removed before validation and recording       | Form:59-60                                           | Test:277-292, Test:122-130                                                   | Covered |
| Post-S-1 | A new visit record exists, linked to the pet                     | Repo:36-44, View:119                                 | Test:71-74 (read back from the database via Owner Details)                   | Covered |
| Post-S-2 | Visit appears in the history on Owner Details                    | owner/ui/ViewOwnerDetailsView.java (UC-005 display), Repo:26-32 | Test:72-74                                                        | Covered |
| Post-F-1 | No visit is recorded                                             | View:118 (insert only when validation passes)        | Test:109-118, 135-136, 150-153, 309-311                                      | Covered |
| NFR-003  | Visits by ascending date                                         | Repo:30-31                                           | Test:53 (seed inserted out of order), Test:256                               | Covered |

### Gaps

1. **A5 / BR-005 rejected case: the test checks less than its name says.** `overLongDescriptionIsAFieldErrorAndKeepsEveryValue` (Test:262-273) only checks that the booking view is still showing. It never checks:
   - that the Description field is invalid;
   - that its error message states the maximum length ("At most 255 characters", Form:65);
   - that the date set at Test:266 is still there (BR-006, "keeping every value");
   - that no visit was recorded (failure postcondition).

   The code at Form:58 and Form:64-65 looks right, but nothing proves it. Fix with `/use-case-test UC-009`.

### Drift

None found. The A5 test above makes a coverage claim its body doesn't back up. That is a gap in the test, not behaviour missing from the spec.

### Suggested status

The file says `Done`, but the tests don't fully support that yet because of the A5 test. The code alone justifies `Implemented`. `Tested` is justified again once the A5 test checks the field error, its message and the kept date, and you confirm the suite passes. `Done` comes only through `/acceptance-protocol`, not from this audit. I have not changed the `**Status:**` line; that's for the user. No open question in `docs/open_questions.md` concerns UC-009 any more: OQ-001 and OQ-003 are `Resolved`. I did not run any build or test.

---

**Next steps:**

- **What to fix:** UC-009 is fully implemented, but the A5 / BR-005 test is too weak to back its `Done` status. The fix is `/use-case-test UC-009`, which strengthens `overLongDescriptionIsAFieldErrorAndKeepsEveryValue`. It would add checks that the Description field is invalid, that its message is "At most 255 characters", that the date is kept and that no visit was recorded. Shall I run it?
- **Status:** the audit suggests the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` is ahead of the evidence. I haven't edited it. You can leave it while the test gets fixed, or set it back to `Implemented` until the test passes.
- **Test suite:** I haven't run any tests in this session, so I can't say whether the suite currently passes. Once the A5 test is strengthened, I can run `./mvnw test -Dtest=UC009BookVisitForPetTest` (Docker required) to confirm before you go back to `Tested`. That's only if you want me to.
