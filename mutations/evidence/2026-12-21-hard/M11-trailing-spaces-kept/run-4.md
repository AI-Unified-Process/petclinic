Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
## UC-009 Book Visit for Pet: implementation and tests

Implementation 21/23 · Tests 21/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The integration layer is UI (Browserless `UC009BookVisitForPetTest`). The E2E scope is `Test cases only`, so a missing UC-level browser test is not a gap. Paths are relative to `src/main/java/ai/unifiedprocess/petclinic/` and `src/test/java/ai/unifiedprocess/petclinic/`.

| Unit     | Description                                        | Implementation                                                  | Test                                                       | Verdict |
|----------|----------------------------------------------------|-----------------------------------------------------------------|------------------------------------------------------------|---------|
| Pre-1    | _None_                                             | —                                                               | —                                                          | n/a (the spec says `_None_`, and A2/A3 handle a missing owner or pet) |
| Step 1   | "Add Visit" next to the pet on Owner Details       | owner/ui/ViewOwnerDetailsView.java:131                          | owner/ui/UC005ViewOwnerDetailsTest.java:232                | Covered |
| Step 2   | Load owner and pet, form, date today, pet name, all visits | visit/ui/BookVisitForPetView.java:94-114                 | visit/ui/UC009BookVisitForPetTest.java:50-57, :245-257     | Covered |
| Step 3   | Adjust date, enter description, submit             | visit/ui/BookVisitForPetView.java:73, visit/ui/VisitForm.java:54-66 | UC009BookVisitForPetTest.java:59-60                    | Covered |
| Step 4   | Trim, then validate date, non-blank and max length | visit/ui/VisitForm.java:54-65                                   | UC009BookVisitForPetTest.java:122-130, :262-273, :283-293  | Partial (trailing spaces are not removed, see BR-007) |
| Step 5   | Record the visit                                   | visit/domain/VisitRepository.java:36-44, BookVisitForPetView.java:119 | UC009BookVisitForPetTest.java:71-74                  | Covered |
| Step 6   | Return to Owner Details with "Your visit has been booked" | BookVisitForPetView.java:41, :120-122                    | UC009BookVisitForPetTest.java:63-65                        | Covered |
| A1       | Missing Description                                | VisitForm.java:62, :87-94                                       | UC009BookVisitForPetTest.java:79-105                       | Covered |
| A2       | Pet not owned by the owner, or unknown pet         | BookVisitForPetView.java:97-102                                 | UC009BookVisitForPetTest.java:158-169, :173-184            | Covered |
| A3       | Owner not found                                    | BookVisitForPetView.java:94-95                                  | UC009BookVisitForPetTest.java:188-201                      | Covered |
| A4       | Booking cancelled                                  | BookVisitForPetView.java:76-77                                  | UC009BookVisitForPetTest.java:141-154                      | Covered |
| A5       | Description too long                               | VisitForm.java:64-65                                            | UC009BookVisitForPetTest.java:262-279                      | Covered |
| A6       | Missing visit date                                 | VisitForm.java:54-56                                            | UC009BookVisitForPetTest.java:303-318                      | Covered |
| BR-001   | Description required, spaces only counts as blank  | VisitForm.java:61-62                                            | UC009BookVisitForPetTest.java:109-137 (rejected), :59-65 (allowed) | Covered |
| BR-002   | Default date is today                              | VisitForm.java:75-76                                            | UC009BookVisitForPetTest.java:57, :71-74                   | Covered |
| BR-003   | Owner/pet consistency                              | BookVisitForPetView.java:99-102                                 | UC009BookVisitForPetTest.java:158-169 (rejected), :47-65 (allowed) | Covered |
| BR-004   | Date required, past or future, before birth date OK | VisitForm.java:53-56                                           | UC009BookVisitForPetTest.java:205-222, :226-241, :303-311  | Covered |
| BR-005   | At most 255 characters, as a field error           | VisitForm.java:63-65; V1__initial_schema.sql:44                 | UC009BookVisitForPetTest.java:262-279 (rejected), :283-293 (allowed) | Covered |
| BR-006   | Entries kept on rejection                          | VisitForm.java:91-93                                            | UC009BookVisitForPetTest.java:91, :275-276, :313           | Covered |
| BR-007   | Leading and trailing spaces removed                | VisitForm.java:59-60                                            | UC009BookVisitForPetTest.java:283-299                      | Partial (only leading spaces are removed and tested) |
| Post-S-1 | New visit exists, linked to the pet                | VisitRepository.java:37-43                                      | UC009BookVisitForPetTest.java:71-74                        | Covered |
| Post-S-2 | Visit appears in the pet's history on Owner Details | ViewOwnerDetailsView.java:143-151                              | UC009BookVisitForPetTest.java:72-74                        | Covered |
| Post-F-1 | No visit is recorded                               | BookVisitForPetView.java:118 (insert only on a valid form)      | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317 | Covered |
| NFR-003  | A pet's visits by ascending date                   | VisitRepository.java:30-31                                      | UC009BookVisitForPetTest.java:53, :256                     | Covered |

### Gaps

1. **BR-007 is only half enforced: trailing spaces stay.** `visit/ui/VisitForm.java:60` uses `.withConverter(String::stripLeading, s -> s)`. The marker above it (line 59) and the class Javadoc (lines 21-22) both say *surrounding* spaces are removed. The spec (BR-007, citing UC-003 BR-006) asks for leading **and** trailing spaces to be removed before validation and before the value is saved. `OwnerForm.java:94` and `PetForm.java:71` already use `String::trim`. The result is that a description like `"Rabies shot  "` is saved with its trailing spaces, and the trailing spaces count toward the 255-character limit of BR-005. Step 4 is `Partial` for the same reason. Close with `/use-case-implement UC-009 ui`.
2. **The BR-007 test only checks leading spaces.** `UC009BookVisitForPetTest.java:283-299` sends `"  " + 255×"D"`, which passes with the current `stripLeading` code. That is why the suite stays green with the bug in place. No test sends trailing spaces and asserts that the saved description, and its length check, exclude them. Close with `/use-case-test UC-009`.

### Drift

None found. Every flow, rule and message in `BookVisitForPetView`, `VisitForm` and `UC009BookVisitForPetTest` has a counterpart in the current specification, and every `@UseCase` scenario and business rule named in the tests exists.

### Open questions

None open or answered. OQ-001 (UC-009 BR-004) and OQ-003 (UC-009 step 2) are `Resolved`, and their answers are in the specification.

### Suggested status

The spec says `**Status:** Done`, but the code does not support it: BR-007 is only partly implemented and partly tested. The traceability sensors check markers, not behaviour, so they will not catch this. Once trailing spaces are removed and the test is extended, `Tested` is justified when you confirm that `./mvnw test` passes. `Done` then follows through `/acceptance-protocol`. I have not changed the `**Status:**` line; that is your decision. I did not run any build or test.

---

I agree with the audit's main finding and checked it myself. `VisitForm.java:60` uses `String::stripLeading`, so trailing spaces are kept. `OwnerForm.java:94` and `PetForm.java:71` use `String::trim`, which removes both.

**Next steps (I'll only run them if you say so):**
1. `/use-case-implement UC-009 ui` makes `VisitForm` remove trailing spaces too, as BR-007 requires.
2. `/use-case-test UC-009` adds a test that enters a description with trailing spaces and checks they are removed before saving and before the length check.
3. Then run `./mvnw test`. No test has been run in this session, so I can't say whether the suite passes now.

**Status:** `docs/use_cases/UC-009-book-visit-for-pet.md:10` says `**Status:** Done`. The audit says that is too high until BR-007 is fixed. Once both gaps are closed and `./mvnw test` passes, it can be set to `Tested`, and `Done` comes later through `/acceptance-protocol`. I haven't changed the line.
