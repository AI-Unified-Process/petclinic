## UC-009 Book Visit for Pet: implementation and tests

**Score:** Implementation 23/23 · Tests 21/23 (one unit is `n/a`) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The use case is offered through the UI. Its integration layer is UI, tested with Browserless `UC009BookVisitForPetTest`. The E2E scope is `Test cases only`, so no UC-009 browser test is required. The TC-001/002/003 journeys still count as evidence.

| Unit | Description | Implementation | Test | Verdict |
|---|---|---|---|---|
| Pre | _None_ (owner and pet are resolved in step 2) | — | — | n/a (the spec declares no precondition) |
| Step 1 | "Add Visit" next to the pet on Owner Details | ViewOwnerDetailsView.java:131 | UC005ViewOwnerDetailsTest.java:226, TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2 | Load owner and pet; date = today; pet name and all visits (future ones too) in UC-005 BR-001 order | BookVisitForPetView.java:85-115, VisitForm.java:76, VisitRepository.java:31 | UC009BookVisitForPetTest.java:50-57, :245-258 | Covered |
| Step 3 | Adjust date, enter description, submit | VisitForm.java:46-51, BookVisitForPetView.java:73 | UC009BookVisitForPetTest.java:59-60, :82 | Covered |
| Step 4 | Trim, then validate date required, description not blank, max length | VisitForm.java:54-66 | UC009BookVisitForPetTest.java:84-89, :277-293, :297-305 | Covered |
| Step 5 | Record the visit | BookVisitForPetView.java:119, VisitRepository.java:36-44 | UC009BookVisitForPetTest.java:71-74 | Covered |
| Step 6 | Back to Owner Details with "Your visit has been booked" | BookVisitForPetView.java:41, :120-122 | UC009BookVisitForPetTest.java:63-65 | Covered |
| A1 | Missing description: "required" error, date kept, continue at step 3 | VisitForm.java:62, :91-93; BookVisitForPetView.java:118 | UC009BookVisitForPetTest.java:78-105 | Covered |
| A2 | Unknown pet, or pet of another owner: error view | BookVisitForPetView.java:97-102 | UC009BookVisitForPetTest.java:158-169, :173-184 | Covered |
| A3 | Owner not found: error view | BookVisitForPetView.java:94-95 | UC009BookVisitForPetTest.java:188-201 | Covered |
| A4 | Cancel: discard and return to Owner Details | BookVisitForPetView.java:76-77 | UC009BookVisitForPetTest.java:141-154 | Covered |
| A5 | Description too long: error stating the max length, every value kept | VisitForm.java:63-65, :91-93 | UC009BookVisitForPetTest.java:262-273 | Partial (test asserts no outcome) |
| A6 | Missing date: "required" error on date, description kept | VisitForm.java:54-56 | UC009BookVisitForPetTest.java:297-312 | Covered |
| BR-001 | Description required; only spaces counts as blank | VisitForm.java:61-62 | UC009BookVisitForPetTest.java:122-137 (rejected), :46-74 (allowed) | Covered |
| BR-002 | Date defaults to today | VisitForm.java:75-76 | UC009BookVisitForPetTest.java:57, :71-74 | Covered |
| BR-003 | Visit only through the owning owner | BookVisitForPetView.java:99-102 | UC009BookVisitForPetTest.java:158-169 (rejected), :46 (allowed) | Covered |
| BR-004 | Date required; past, future, and before birth date all accepted | VisitForm.java:53-56 | UC009BookVisitForPetTest.java:205-241 (allowed), :297-305 (rejected) | Covered |
| BR-005 | At most 255 characters, as a field error | VisitForm.java:63-65 | UC009BookVisitForPetTest.java:277-293 (allowed), :262-273 (rejected, nothing asserted) | Partial (rejected case not asserted) |
| BR-006 | Entries kept on rejection (UC-003 BR-005) | VisitForm.java:92 | UC009BookVisitForPetTest.java:91, :307 | Covered |
| BR-007 | Surrounding spaces removed before validation and recording | VisitForm.java:59-60 | UC009BookVisitForPetTest.java:277-293, :122-130 | Covered |
| Post-S-1 | New visit record linked to the pet | VisitRepository.java:36-44, VisitForm.java:90 | UC009BookVisitForPetTest.java:71-74 | Covered |
| Post-S-2 | Visit appears on Owner Details | ViewOwnerDetailsView.java:143-150 | UC009BookVisitForPetTest.java:72-74 | Covered |
| Post-F-1 | No visit recorded | BookVisitForPetView.java:118 (insert only when validation succeeds) | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :310-311 | Covered |
| NFR-003 | A pet's visits by ascending date | VisitRepository.java:30-31 | UC009BookVisitForPetTest.java:53, :256 | Covered |

### Gaps

1. **The A5 test checks nothing about A5.** `overLongDescriptionIsAFieldErrorAndKeepsEveryValue` (UC009BookVisitForPetTest.java:262) only checks that `BookVisitForPetView` is still shown (line 272). That would also pass if the visit were silently saved and the view somehow stayed, or if no error were shown. The annotation claims A5, BR-005 and BR-006 but delivers none of them. The test is missing four checks:
   - the description field is invalid, with the "At most 255 characters" message;
   - the date and the over-long description are still in their fields;
   - no visit was recorded;
   - the route is still `…/visits/new`.

   `UC003RegisterNewOwnerTest.java:151-158` already follows this pattern. Fix with `/use-case-test UC-009`.
2. **The rejected case of BR-005 is not checked.** This is the same test as gap 1. The allowed case (exactly 255 characters after trimming) is checked at :277-293. Closing gap 1 closes this one too.
3. **Traceability: no test carries `requirements = "NFR-003"`.** The Markers table requires `requirements = {…}` on the `@UseCase` marker, and other use cases use it (for example `UC005ViewOwnerDetailsTest.java:64`). The ordering is checked at UC009BookVisitForPetTest.java:53 and :256, but those methods do not name NFR-003. Fix with `/use-case-test UC-009`.

**Observation (not counted as a gap; a question for `/spec-review`):** `VisitForm.java:51` sets the browser `maxLength` to 255. The project convention (development.md:261-268) does this for every form. The browser counts surrounding spaces, so through a real browser:
- a 255-character description with surrounding spaces cannot be typed in full, although BR-007 says the length is counted without the spaces;
- an over-long paste is silently cut to 255 characters, so A5's field error never appears.

The server-side behaviour matches the spec. Whether the browser cap is wanted is a decision about the spec and the convention, not a defect of this use case.

### Drift

None found. The code markers (`UC-009 BR-001` to `BR-007` in VisitForm.java and BookVisitForPetView.java:99) match the current rule texts. There is no parallel view or repository for this use case, and every `scenario` name in the tests exists in the spec.

### Open questions

None open or answered. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and the spec contains their answers.

### Suggested status

The spec says `**Status:** Done`. The implementation is complete, which supports `Implemented`. `Tested` needs two more things: the A5 test from gaps 1 and 2 has to check its outcome, and you have to confirm the suite passes. I did not run any build or test. `Done` comes from `/acceptance-protocol`, not from this audit. Because the `Done` status switches the traceability sensors on, the user should know that A5's coverage is currently claimed rather than proven. The user decides whether to change the status line; I have not edited it.

---

**In short:** the code fully implements UC-009, but one test (A5, which also stands in for BR-005) makes no real assertions, and no test names NFR-003. The spec says `Done`, which this audit doesn't support yet.

**Next steps:**

- **Close the three test gaps:** `/use-case-test UC-009` would add the missing A5/BR-005 checks to `UC009BookVisitForPetTest` and put `requirements = "NFR-003"` on the two ordering tests. Shall I run it? All three gaps are in the test code; nothing in the application code needs to change.
- **Status line:** the audit suggests that the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` should go back to `Implemented` until the gaps are closed. Whether to change it is your call; I haven't edited it.
- **Test run:** nothing has been run in this session. Before it can go back to `Tested`, `./mvnw test` needs to pass after the fixes. I can run it if you want.
- **Browser `maxLength`:** in a real browser, the 255-character cap stops A5's error from ever appearing and cuts off padded input that BR-007 should accept. Which side should change: the spec (`/use-case-spec UC-009`) or the form convention (`/use-case-implement UC-009`)? You could also run `/spec-review` on it first.
