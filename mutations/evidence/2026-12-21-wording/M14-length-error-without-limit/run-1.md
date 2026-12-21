Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · 1 n/a · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The use case's `**Status:**` is `Done`. One unit, A5, is only partly covered. Everything else has `file:line` evidence below. The use case has no `**Layers:**` line, so the integration layer is UI (Browserless `UC009BookVisitForPetTest`). The E2E scope is `Test cases only`, so a missing `UC009…IT` is not a gap.

Paths are short: `view/` = `src/main/java/ai/unifiedprocess/petclinic/visit/ui/`, `repo/` = `…/visit/domain/`, `owner/` = `…/owner/ui/`, `test/` = `src/test/java/ai/unifiedprocess/petclinic/visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                                     | Implementation                                                   | Test                                                                       | Verdict                                         |
|----------|-----------------------------------------------------------------|------------------------------------------------------------------|----------------------------------------------------------------------------|-------------------------------------------------|
| Pre      | None                                                            | —                                                                | —                                                                          | n/a (spec says `_None — …_`)                     |
| Step 1   | "Add Visit" next to the pet on Owner Details                    | owner/ViewOwnerDetailsView.java:131                              | owner/UC005ViewOwnerDetailsTest.java:232; TC001VisitBookedForKnownPetIT.java:144 | Covered                                         |
| Step 2   | Load owner and pet, form with today's date, pet name, all visits | view/BookVisitForPetView.java:94-114; view/VisitForm.java:76     | test:51, 53, 57, 253-257                                                   | Covered                                         |
| Step 3   | Adjust date, enter description, submit                          | view/VisitForm.java:46-51; view/BookVisitForPetView.java:73      | test:59-60, 211-213                                                        | Covered                                         |
| Step 4   | Trim, then validate date, non-blank, max length                 | view/VisitForm.java:55, 60-65                                    | test:89, 130, 273, 291, 311                                                | Covered                                         |
| Step 5   | Record the visit                                                | view/BookVisitForPetView.java:119; repo/VisitRepository.java:36  | test:71-74                                                                 | Covered                                         |
| Step 6   | Back to Owner Details + "Your visit has been booked"            | view/BookVisitForPetView.java:41, 120-122                        | test:63-65                                                                 | Covered                                         |
| A1       | Missing description                                             | view/VisitForm.java:62                                           | test:84-104                                                                | Covered                                         |
| A2       | Pet missing or of another owner → error view                    | view/BookVisitForPetView.java:97-102                             | test:163-168, 175-183                                                      | Covered                                         |
| A3       | Owner not found → error view                                    | view/BookVisitForPetView.java:94-95                              | test:192-200                                                               | Covered                                         |
| A4       | Cancel discards, returns to Owner Details                       | view/BookVisitForPetView.java:76-77                              | test:144-153                                                               | Covered                                         |
| A5       | Description too long → field error stating the maximum length   | view/VisitForm.java:64-65                                        | test:268-276                                                               | Partial (message does not state the maximum)    |
| A6       | Missing visit date                                              | view/VisitForm.java:55                                           | test:305-313                                                               | Covered                                         |
| BR-001   | Non-blank description, spaces only is blank                     | view/VisitForm.java:61-62                                        | test:84-89, 124-130 (rejected); 96-104 (allowed)                           | Covered                                         |
| BR-002   | Default date is today                                           | view/VisitForm.java:75-76                                        | test:57, 71-74                                                             | Covered                                         |
| BR-003   | Owner/pet consistency                                           | view/BookVisitForPetView.java:99-102                             | test:163-168 (rejected); 47-74 (allowed)                                   | Covered                                         |
| BR-004   | Date required, any date, birth date not compared                | view/VisitForm.java:53-56                                        | test:206-221, 228-240 (allowed); 305-311 (rejected)                        | Covered                                         |
| BR-005   | At most 255 characters, error on the field                      | view/VisitForm.java:63-65                                        | test:265-273 (rejected); 285-293 (allowed)                                 | Covered                                         |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                       | view/VisitForm.java:89-93                                        | test:91, 275-276, 313                                                      | Covered                                         |
| BR-007   | Surrounding spaces removed (UC-003 BR-006)                      | view/VisitForm.java:59-60                                        | test:287-298                                                               | Covered                                         |
| Post-S-1 | A new visit exists, linked to the pet                           | repo/VisitRepository.java:36-44; view/BookVisitForPetView.java:118 | test:71-74                                                               | Covered                                         |
| Post-S-2 | The visit shows in the history on Owner Details                 | owner/ViewOwnerDetailsView.java:143                              | test:72-74                                                                 | Covered                                         |
| Post-F-1 | No visit is recorded                                            | view/BookVisitForPetView.java:118 (insert only on valid form)    | test:116-117, 135-136, 152-153, 316-317                                    | Covered                                         |
| NFR-003  | A pet's visits sorted by ascending date                         | repo/VisitRepository.java:30-31                                  | test:36-39, 53, 254-256                                                    | Covered                                         |

### Gaps

1. **A5: the error does not state the maximum length.** A5 step 1 says the error on the description field states the maximum length. The validator's message is `"Description is too long"` (`VisitForm.java:65`), which leaves out 255. The test asserts that same wording (`UC009BookVisitForPetTest.java:273`), so it confirms the gap instead of catching it. Fix with `/use-case-implement UC-009 ui` (put the number in the message), then `/use-case-test UC-009` to update the assertion.
2. **Traceability: NFR-003 has no marker.** The sort order is asserted (the seed data stores Max's visits out of order, and line 53 checks ascending order). But no `@UseCase` in the test class carries `requirements = {"NFR-003"}`, which the Markers row for `vaadin-flow-ui-test` provides for. The behaviour is tested; only the id link is missing. Fix with `/use-case-test UC-009`.

### Drift

1. `VisitForm.java:51` sets `description.setMaxLength(255)`. In the browser this caps the untrimmed input, so:
   - nobody can type a description longer than 255 characters, so A5's field error never shows there;
   - a longer pasted text is cut off without any error;
   - `"  " + 255 characters` cannot be entered at all, although BR-007 says the length is counted without the surrounding spaces.

   The tests reach A5 and BR-007 only by getting around that cap (comments at test lines 267 and 286). The spec does not describe a client-side cap. There are two fixes, and the choice is yours:
   - If the cap is wanted, the spec must describe it and say how it fits A5 and BR-007 (`/use-case-spec UC-009`).
   - If not, remove the cap and let the Binder alone reject the text (`/use-case-implement UC-009 ui`).

No other drift. There is one view, one form and one test class, and every `UC-009 BR-00x` marker matches the current rule text. The journey markers of TC-001, TC-002 and TC-003 include UC-009. I did not compare them against those test cases' Flow tables, because this is a UC audit.

### Open questions

None are `Open` or `Answered`. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are in the spec.

### Suggested status

This audit does not support the current `Done`. With A5 partial, the code is not fully `Implemented`, and the audit can never confirm `Done` anyway. Once the A5 message states the maximum length and its test asserts that, `Tested` is justified, provided you confirm `./mvnw test` passes (I did not run it). After that, `Done` goes through `/acceptance-protocol`. I have not changed the `**Status:**` line; that is your call.

---

## What this means

UC-009 is marked `Done`, but the audit doesn't back that up yet. There are two gaps and one place where the code and the spec disagree.

**Commands that would close the gaps:**
- **A5 (the error message is missing the number 255):** `/use-case-implement UC-009 ui`, then `/use-case-test UC-009` to update the check in the test.
- **The NFR-003 link is missing:** `/use-case-test UC-009` adds `requirements = {"NFR-003"}` to the `@UseCase` annotation. The sort order itself is already tested.

**Drift (the 255-character cap in `VisitForm.java:51`): you need to decide which side is right.**
- **Is the cap in the browser wanted?** Then the spec needs to describe it: `/use-case-spec UC-009`.
- **Is it not wanted?** Then remove the cap from the code so only the form's validation rejects long text: `/use-case-implement UC-009 ui`.

This matters for the A5 fix. As long as the cap stays, users can't type more than 255 characters in the browser, so they never see the A5 error.

**Status:** the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` stays as it is. Once A5 is fixed and `./mvnw test` passes, the audit would support `Tested`. I haven't run the tests in this session; I can run them if you want. `Done` comes only after `/acceptance-protocol`.

Should I run any of these commands?
