Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 (Pre is n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The integration layer is UI (Browserless `UC009BookVisitForPetTest`). The E2E scope is `Test cases only`, so UC-009 needs no browser test of its own. TC-001, TC-002 and TC-003 each walk it as a journey step.

| Unit     | Description                                                        | Implementation                                        | Test                                                  | Verdict |
|----------|--------------------------------------------------------------------|-------------------------------------------------------|-------------------------------------------------------|---------|
| Pre      | _None_                                                             | —                                                     | —                                                     | n/a (the spec says `_None_`; A2 and A3 handle a missing or foreign owner or pet) |
| Step 1   | "Add Visit" next to the pet on Owner Details                       | ViewOwnerDetailsView.java:131                          | UC005ViewOwnerDetailsTest.java:232                    | Covered |
| Step 2   | Load owner and pet; date defaults to today; pet name and all visits, future ones included, by UC-005 BR-001 | BookVisitForPetView.java:94-112, VisitForm.java:76 | UC009BookVisitForPetTest.java:50-57, :256 | Covered |
| Step 3   | Adjust date, enter description, submit                             | VisitForm.java:46-50, BookVisitForPetView.java:73      | UC009BookVisitForPetTest.java:59-60                   | Covered |
| Step 4   | Trim, then validate date, blank and length                         | VisitForm.java:54-66                                   | UC009BookVisitForPetTest.java:122, :262, :283, :303   | Covered |
| Step 5   | Record the visit                                                   | BookVisitForPetView.java:119, VisitRepository.java:36  | UC009BookVisitForPetTest.java:71-74                   | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked"            | BookVisitForPetView.java:41, :120-122                  | UC009BookVisitForPetTest.java:63-65                   | Covered |
| A1       | Missing description: "required" error, date kept, then continue    | VisitForm.java:62, :87-94                              | UC009BookVisitForPetTest.java:79-104                  | Covered |
| A2       | Pet unknown or owned by someone else: error view                   | BookVisitForPetView.java:97-102                        | UC009BookVisitForPetTest.java:158, :173               | Covered |
| A3       | Owner not found: error view                                        | BookVisitForPetView.java:94-95                         | UC009BookVisitForPetTest.java:188-200                 | Covered |
| A4       | Cancel: discard values, back to Owner Details                      | BookVisitForPetView.java:76-77                         | UC009BookVisitForPetTest.java:141-153                 | Covered |
| A5       | Description too long: field error **stating the maximum length**, values kept | VisitForm.java:64-65                        | UC009BookVisitForPetTest.java:262-278                 | Partial (the message does not state the length) |
| A6       | Date cleared: "required" error on date, description kept           | VisitForm.java:54-56                                   | UC009BookVisitForPetTest.java:303-317                 | Covered |
| BR-001   | Description not blank; spaces only counts as blank                 | VisitForm.java:60-62                                   | allowed :46; rejected :109, :122                      | Covered |
| BR-002   | Default date is today                                              | VisitForm.java:76                                      | UC009BookVisitForPetTest.java:57, :71-74              | Covered |
| BR-003   | Book only through the pet's owner                                  | BookVisitForPetView.java:99-102                        | allowed :46; rejected :158                            | Covered |
| BR-004   | Date required; past, future and before birth date all accepted     | VisitForm.java:53-56 (no min or max)                   | :205, :226; rejected :303                             | Covered |
| BR-005   | At most 255 characters, as a field error                           | VisitForm.java:64-65, V1__initial_schema.sql:44        | allowed :283 (exactly 255); rejected :262             | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                          | VisitForm.java:87-94                                   | UC009BookVisitForPetTest.java:91, :275-276, :313      | Covered |
| BR-007   | Spaces trimmed before validation and saving                        | VisitForm.java:59-60                                   | UC009BookVisitForPetTest.java:283-298, :122           | Covered |
| Post-S-1 | New visit exists, linked to the pet                                | VisitRepository.java:36-43                             | UC009BookVisitForPetTest.java:71-74                   | Covered |
| Post-S-2 | Visit shows in the history on Owner Details                        | ViewOwnerDetailsView.java:143-150                      | UC009BookVisitForPetTest.java:72-74                   | Covered |
| Post-F-1 | No visit is recorded                                               | BookVisitForPetView.java:118 (saves only on a valid form) | UC009BookVisitForPetTest.java:117, :136, :153, :317 | Covered |
| NFR-003  | A pet's visits by ascending date                                   | VisitRepository.java:30-31                             | UC009BookVisitForPetTest.java:53 (seed is out of order), :256 | Covered |

### Gaps

1. **A5 does not state the maximum length.** In A5, step 1 asks for "an error on the description field stating the maximum length". `VisitForm.java:65` shows `"Description is too long"`, which gives no limit, and `UC009BookVisitForPetTest.java:273` asserts that same text. So the test confirms the gap instead of catching it. The other forms follow the spec here (`OwnerForm.java:99` and `PetForm.java:76` say `"At most " + n + " characters"`). Close with `/use-case-implement UC-009 ui` and then `/use-case-test UC-009`, so the assertion checks for a message that names 255.

No traceability gaps. Every layer in the Layers table has its Markers rows. The `// UC-009 BR-00x:` markers sit above the code that enforces each rule. Every test method carries `@UseCase(id = "UC-009", …)`. Step 1 is tested in `UC005ViewOwnerDetailsTest`, which is enough evidence, because that test clicks the button and checks the route.

### Drift

1. **The browser stops input at 255 characters before BR-005 or BR-007 can act.** `VisitForm.java:51` sets `description.setMaxLength(DESCRIPTION_LENGTH)` on the field before trimming. In a browser, a longer description can't be typed or pasted, so A5 never happens for a real user. Also, a description with surrounding spaces gets cut at 255 characters including the spaces. BR-007 says the length is counted without them. The spec describes "rejected on the description field" and says nothing about limiting what can be typed. The tests only reach A5 by calling the component directly (`:268`, `:287`). There are two ways to fix this:
   - The input limit is wanted. The spec then has to describe it (`/use-case-spec UC-009`, BR-005 and BR-007).
   - It is not wanted. The `setMaxLength` call goes (`/use-case-implement UC-009 ui`).

   The user decides which.

### Open questions

No open questions in `docs/open_questions.md` apply: OQ-001 and OQ-003, on UC-009, are both `Resolved`.

### Suggested status

The spec is set to `Done`. The evidence does not yet support `Tested`, because A5 is `Partial` in both the code and the test. `Tested` is justified once A5 is closed, the test asserts the new message, and you have confirmed the suite passes. Whether `Done` stays then depends on `/acceptance-protocol`. I did not run any build or test. I have not touched the `**Status:**` line; that is up to you.

---

**My take:** UC-009 is done except for one gap and one drift item, and both are about the description length limit.

- **Gap (A5):** Run `/use-case-implement UC-009 ui` so the message names 255 characters, the same way `OwnerForm` and `PetForm` already do. Then run `/use-case-test UC-009` so the test asserts that new text. Should I run them?
- **Drift (`setMaxLength` on the description field):** I need you to decide which side is right:
  - **The input limit is wanted:** `/use-case-spec UC-009` adds it to BR-005 and BR-007.
  - **It isn't wanted:** `/use-case-implement UC-009 ui` removes the `setMaxLength` call.

  I'd settle this before fixing the gap, because if the cap stays, real users never see the A5 message at all.
- **Status:** The audit doesn't back the current `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` while A5 is `Partial`. I haven't run any tests in this conversation, so whether the suite passes is unknown. Once the gap is closed I can run `./mvnw test`, and then re-run this audit.
