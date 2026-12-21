## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 20/23 (1 unit n/a) · Spec: /tmp/tmp.MW0T42b0Cb/petclinic/docs/use_cases/UC-009-book-visit-for-pet.md

The stack file names UI as the integration layer, so tests are judged at the Browserless layer. E2E scope is `Test cases only`, so a missing UC-009 browser test is not a gap.

All paths are relative to `/tmp/tmp.MW0T42b0Cb/petclinic/src/`. `View` = `main/java/…/visit/ui/BookVisitForPetView.java`, `Form` = `main/java/…/visit/ui/VisitForm.java`, `Repo` = `main/java/…/visit/domain/VisitRepository.java`, `Test` = `test/java/…/visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                          | Implementation                        | Test                                                  | Verdict |
|----------|------------------------------------------------------|---------------------------------------|-------------------------------------------------------|---------|
| Pre-1    | None stated                                          | —                                     | —                                                     | n/a (spec says `_None — …_`) |
| Step 1   | "Add Visit" next to the pet on Owner Details         | `owner/ui/ViewOwnerDetailsView.java:131` | `owner/ui/UC005ViewOwnerDetailsTest.java:226-234`  | Covered |
| Step 2   | Load owner/pet, date = today, pet name + all visits  | View:85-115, Form:76                  | Test:50-57, Test:245-257                              | Covered |
| Step 3   | Adjust date, enter description, submit               | Form:46-50, View:73                   | Test:59-60                                            | Covered |
| Step 4   | Trim, then validate date / non-blank / length        | Form:54-66                            | Test:122-130, Test:277-292, Test:297-305              | Covered |
| Step 5   | Record the visit                                     | View:119, Repo:36-44                  | Test:71-74                                            | Covered |
| Step 6   | Back to Owner Details + "Your visit has been booked" | View:41, View:120-122                 | Test:63-65                                            | Covered |
| A1       | Missing description                                  | Form:62, Form:87-94                   | Test:79-105                                           | Covered |
| A2       | Pet missing or not owned by owner                    | View:97-102                           | Test:158-169, Test:173-184                            | Covered |
| A3       | Owner not found                                      | View:94-95                            | Test:188-201                                          | Covered |
| A4       | Booking cancelled                                    | View:76-77                            | Test:141-154                                          | Covered |
| A5       | Description too long                                 | Form:64-65                            | Test:262-273 (asserts only that the view is still shown) | Partial (test: field error, kept values, no visit not asserted) |
| A6       | Missing visit date                                   | Form:54-56                            | Test:297-312                                          | Covered |
| BR-001   | Description required, blank = only spaces            | Form:61-62                            | rejected Test:122-136, allowed Test:46-75             | Covered |
| BR-002   | Default date is today                                | Form:75-76                            | Test:57, Test:71-74                                   | Covered |
| BR-003   | Owner/pet consistency                                | View:99-102                           | rejected Test:158-169, allowed Test:46-75             | Covered |
| BR-004   | Date required, past or future, no birth-date check   | Form:53-56                            | Test:205-222, Test:226-241, Test:297-305              | Covered |
| BR-005   | Description ≤ 255, field error, never the error view | Form:63-65                            | allowed Test:277-292; rejected Test:262-273 (no field-error assertion) | Partial (test: rejected case) |
| BR-006   | Entries kept on rejection                            | Form:92 (Binder keeps field values)   | A1 Test:91, A6 Test:307; A5 not asserted              | Partial (test: A5 case) |
| BR-007   | Surrounding spaces removed before validation         | Form:59-60                            | Test:277-292, Test:122-130                            | Covered |
| Post-S-1 | Visit record exists, linked to pet                   | Repo:37-43, Form:90                   | Test:71-74                                            | Covered |
| Post-S-2 | Visit appears on Owner Details                       | View:121-122                          | Test:72-74                                            | Covered |
| Post-F-1 | No visit is recorded                                 | View:118 (insert only after validation passes) | Test:116-117, Test:135-136, Test:152-153, Test:310-311 | Covered |
| NFR-003  | A pet's visits listed by ascending date              | Repo:30-31                            | Test:53 (seed inserted out of order), Test:256        | Covered |

### Gaps

1. **A5 / BR-005 / BR-006: the over-long description test asserts almost nothing.** `overLongDescriptionIsAFieldErrorAndKeepsEveryValue` (Test:262-273) only checks that `BookVisitForPetView` is still shown. It never checks:
   - that the description field is invalid with the "At most 255 characters" message,
   - that the entered date and description are still there (BR-006),
   - that no visit was recorded (Post-F-1).

   Its `@UseCase(businessRules = {"BR-005", "BR-006"}, scenario = "A5: …")` annotation claims more than the body proves, which is misleading in itself. The implementation (Form:63-65) looks right, so this is a test gap only. Close with `/use-case-test UC-009`.

### Drift

1. **Browser length cap in `Form:51`.** `description.setMaxLength(DESCRIPTION_LENGTH)` makes the browser stop accepting input at 255 characters, and the length counts surrounding spaces. In a real browser this has two effects the spec does not describe:
   - A5's field error can never appear, because the input is cut off instead of rejected.
   - A padded entry such as `"  " + 255 chars` is cut to 255 characters, spaces included, and then trimmed. The last characters are lost silently, which goes against BR-005 ("rejected on the description field") and BR-007 ("length counted without [spaces]").

   The Browserless tests get around the cap (Test:268, Test:281), so nothing fails. Two possible fixes, and the choice is yours:
   - If the cap is wanted, the spec needs to say so (`/use-case-spec UC-009`).
   - If it is not wanted, remove the cap so the Binder's field error is the only limit (`/use-case-implement UC-009 ui`).

### Suggested status

The spec says `Done`. The implementation is complete, so `Implemented` is clearly justified. This audit cannot confirm `Tested`, the status `Done` builds on, until the A5 test asserts the field error, the kept values and that no visit was recorded. Once that is fixed and you confirm the suite passes, `Tested` is backed by evidence. I did not run any build or test. I did not touch the `**Status:**` line; that is yours to set. No `Open` or `Answered` questions apply: OQ-001 and OQ-003 are both `Resolved` in the spec.

---

## What I'd do next

The spec's `**Status:** Done` line overstates what the audit found. Based on this audit, it should go back to `Implemented` until the A5 test gap is closed. I haven't edited the line. I also haven't run any build or tests in this conversation, so I can't say whether the suite passes. I can run `./mvnw test` if you want.

**The gap.** Run `/use-case-test UC-009` to make the A5 test check the "At most 255 characters" field error, the kept date and description, and that no visit was recorded. Should I run it?

**The drift needs your call first.** The `setMaxLength(255)` cap in `VisitForm.java:51` stops the browser at 255 characters. Is that cap intended?
- **If yes, the spec is wrong.** `/use-case-spec UC-009` would update A5, BR-005 and BR-007 to describe the cap and how it interacts with trimming.
- **If no, the code is wrong.** `/use-case-implement UC-009 ui` would remove the cap so the Binder's field error is the only length check.

Tell me which, and I'll offer only that command. If it's the code, fix the drift before the test gap. Otherwise a stronger A5 test would pass in Browserless but still not match what a real browser does.
