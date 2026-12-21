Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · 1 unit n/a · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

`stack.md` is present. The integration layer is UI, tested with Browserless `UC009BookVisitForPetTest`. E2E scope is `Test cases only`, so no `UC009…IT` is needed.

| Unit     | Description                                                        | Implementation                                                    | Test                                                                     | Verdict |
|----------|--------------------------------------------------------------------|-------------------------------------------------------------------|--------------------------------------------------------------------------|---------|
| Pre-1    | None, by the spec                                                  | —                                                                 | —                                                                        | n/a (spec says `_None — …_`; A2 and A3 cover missing data) |
| Step 1   | "Add Visit" next to the pet on Owner Details                       | ViewOwnerDetailsView.java:131                                     | UC005ViewOwnerDetailsTest.java:232                                       | Covered |
| Step 2   | Load owner and pet, date = today, pet name and all visits in UC-005 BR-001 order | BookVisitForPetView.java:94-114, VisitForm.java:76      | UC009BookVisitForPetTest.java:50-57, :240-252                            | Covered |
| Step 3   | Adjust date, enter description, submit                             | VisitForm.java:46-50, BookVisitForPetView.java:73                 | UC009BookVisitForPetTest.java:59-60, :206-208                            | Covered |
| Step 4   | Trim, then validate date, required and length                      | VisitForm.java:54-66, :87-94                                      | UC009BookVisitForPetTest.java:84-89, :264-268, :302-306                  | Covered |
| Step 5   | Record the visit                                                   | BookVisitForPetView.java:119, VisitRepository.java:36-44          | UC009BookVisitForPetTest.java:71-74                                      | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked"            | BookVisitForPetView.java:41, :120-122                             | UC009BookVisitForPetTest.java:63-65                                      | Covered |
| A1       | Missing description: "required" error, date kept, then continue    | VisitForm.java:62, :91-93                                         | UC009BookVisitForPetTest.java:78-105                                     | Covered |
| A2       | Pet missing or owned by someone else: error view                   | BookVisitForPetView.java:97-102                                   | UC009BookVisitForPetTest.java:152-164, :167-179                          | Covered |
| A3       | Owner not found: error view                                        | BookVisitForPetView.java:94-95                                    | UC009BookVisitForPetTest.java:182-196                                    | Covered |
| A4       | Cancel discards the values and returns                             | BookVisitForPetView.java:76-77                                    | UC009BookVisitForPetTest.java:140-149                                    | Partial (test asserts the return, not the discard) |
| A5       | Description too long: field error, all values kept                 | VisitForm.java:64-65                                              | UC009BookVisitForPetTest.java:256-274                                    | Covered |
| A6       | Missing date: "required" error, description kept                   | VisitForm.java:54-56                                              | UC009BookVisitForPetTest.java:297-313                                    | Covered |
| Post-S-1 | New visit record linked to the pet                                 | VisitRepository.java:37-40                                        | UC009BookVisitForPetTest.java:71-74                                      | Covered |
| Post-S-2 | Visit shows in history on Owner Details                            | ViewOwnerDetailsView.java:143-150                                 | UC009BookVisitForPetTest.java:72-74                                      | Covered |
| Post-F-1 | No visit is recorded                                               | BookVisitForPetView.java:118 (insert only on valid read)          | UC009BookVisitForPetTest.java:116-117, :135-136, :311-312                | Covered |
| BR-001   | Description required, spaces only counts as blank                 | VisitForm.java:61-62                                              | UC009BookVisitForPetTest.java:122-136 (rejected), :59-65 (allowed)       | Covered |
| BR-002   | Date defaults to today                                             | VisitForm.java:75-76                                              | UC009BookVisitForPetTest.java:57, :71-74                                 | Covered |
| BR-003   | Owner and pet must match                                           | BookVisitForPetView.java:99-102                                   | UC009BookVisitForPetTest.java:152-164 (rejected), :46-65 (allowed)       | Covered |
| BR-004   | Date required; past, future and before birth all accepted          | VisitForm.java:53-56                                              | UC009BookVisitForPetTest.java:199-236 (allowed), :297-306 (rejected)     | Covered |
| BR-005   | At most 255 characters, shown as a field error                     | VisitForm.java:63-65                                              | UC009BookVisitForPetTest.java:256-268 (rejected), :277-288 (allowed)     | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                          | VisitForm.java:91-93                                              | UC009BookVisitForPetTest.java:90-91, :269-271, :307-308                  | Covered |
| BR-007   | Spaces trimmed before validating, length counted without them (UC-003 BR-006) | VisitForm.java:59-60; but VisitForm.java:51                | UC009BookVisitForPetTest.java:277-294, :122-130                          | Partial (browser cap counts the spaces) |
| NFR-003  | A pet's visits sorted by ascending date                            | VisitRepository.java:30-31                                        | UC009BookVisitForPetTest.java:36-39, :53, :251                           | Covered |

### Gaps

1. **BR-007: the browser cap still counts surrounding spaces (implementation Partial).** `VisitForm.java:51` sets `setMaxLength(255)` on the description field, so the browser cuts input at 255 characters *with* the spaces. That breaks "the length of BR-005 is counted without them": if someone pastes `"  " + 255 characters + "  "`, the browser cuts it to 253 characters after trimming, and the visit is saved shorter than entered with no error. The server side does it correctly (`VisitForm.java:59-65`). The test at `UC009BookVisitForPetTest.java:281-282` calls `setValue` directly to skip the cap ("Past the tester, which would stop at maxLength like the browser does"), so it proves only the server path. The cause is a project-wide rule (`docs/architecture/development.md:261-268`, also used by `OwnerForm` and `PetForm`), so there are two ways to fix it, and you decide which:
   - drop or raise the browser cap so it allows for the spaces (`/use-case-implement UC-009`, and update the convention to match), or
   - change BR-007 / UC-003 BR-006 to accept the browser cap (`/use-case-spec UC-009`).
2. **A4: the test doesn't check that the entered values were thrown away (test Partial).** `UC009BookVisitForPetTest.java:140-149` types "Annual check-up", clicks Cancel and checks only the path. Nothing checks that no visit "Annual check-up" appears in the Owner Details view it lands on. Fix it with `/use-case-test UC-009`.

There is also a small traceability point, not a coverage gap. Step 1 is tested only by `UC005ViewOwnerDetailsTest.java:224-235`, which is marked `@UseCase(id = "UC-005")`. It does exercise the step, but searching for UC-009 markers won't find it.

### Drift

None. The "(none)" placeholder for a pet with no visits (`BookVisitForPetView.java:108-109`) is just a display detail of step 2, not new behaviour.

### Open questions

None are `Open` or `Answered`. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are already in the spec.

### Suggested status

The spec says `**Status:** Done`. An audit can't confirm `Done`: acceptance doesn't show in code, so that comes from `/acceptance-protocol`. On the code and test side, the evidence supports `Tested`, assuming you confirm `./mvnw test` passes (I didn't run anything). Two Partials are left: BR-007, which needs a decision on code vs. spec, and the missing A4 check. Neither is a blocking question. I'd close both before treating the status as fully earned. I haven't changed the `**Status:**` line; that's your call.

---

**Next steps (I haven't changed anything):**

- **BR-007 needs a decision from you first.** Should the spec win, so the browser cap has to allow for surrounding spaces (`/use-case-implement UC-009`, plus updating the convention in `development.md`, which also covers `OwnerForm` and `PetForm`)? Or should the cap stay and the rule change to accept it (`/use-case-spec UC-009`, which also reaches UC-003 BR-006)? Tell me which and I'll offer only the matching command.
- **A4 gap:** `/use-case-test UC-009` would add the missing check that nothing was saved after Cancel. Want me to run it?
- **Status:** `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md` is the line in question. I haven't run the test suite in this session, so whether it passes is unknown. That keeps the suggestion at `Implemented` until a green `./mvnw test` backs up `Tested`. I can run it if you want, and `Done` itself would need `/acceptance-protocol`.
