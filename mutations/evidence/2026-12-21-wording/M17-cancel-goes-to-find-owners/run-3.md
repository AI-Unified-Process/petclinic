Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The integration layer is UI (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only`, so a UC-009 browser test is not required. There is no Service or API layer (both `–`), and the use case has no `**Layers:**` line.

| Unit     | Description                                                                 | Implementation                                     | Test                                                    | Verdict |
|----------|-----------------------------------------------------------------------------|----------------------------------------------------|---------------------------------------------------------|---------|
| Pre-1    | _None_                                                                      | —                                                  | —                                                       | n/a (written as `_None — …_`) |
| Step 1   | "Add Visit" next to the pet on Owner Details                                | ViewOwnerDetailsView.java:131                      | UC005ViewOwnerDetailsTest.java:226                      | Covered |
| Step 2   | Load owner and pet, show form, date = today, pet name, all visits in UC-005 BR-001 order | BookVisitForPetView.java:86-115, VisitForm.java:76 | UC009BookVisitForPetTest.java:49-57, :245               | Covered |
| Step 3   | Adjust date, enter description, submit                                      | BookVisitForPetView.java:74, VisitForm.java:46-50  | UC009BookVisitForPetTest.java:59-60                     | Covered |
| Step 4   | Trim, then validate date, non-blank and length                              | VisitForm.java:54-66                               | UC009BookVisitForPetTest.java:122, :262, :283, :303     | Covered |
| Step 5   | Record the visit                                                            | BookVisitForPetView.java:120, VisitRepository.java:36 | UC009BookVisitForPetTest.java:71-74                  | Covered |
| Step 6   | Back to Owner Details, notification "Your visit has been booked"            | BookVisitForPetView.java:121-123                   | UC009BookVisitForPetTest.java:63-65                     | Covered |
| A1       | Missing description                                                         | VisitForm.java:62                                  | UC009BookVisitForPetTest.java:79                        | Covered |
| A2       | Pet unknown or not owned by owner leads to the error view                   | BookVisitForPetView.java:98-103                    | UC009BookVisitForPetTest.java:158, :173                 | Covered |
| A3       | Owner not found leads to the error view                                     | BookVisitForPetView.java:95-96                     | UC009BookVisitForPetTest.java:188                       | Covered |
| A4       | Cancel discards and **returns to Owner Details**                            | BookVisitForPetView.java:77-78 (goes to Find Owners) | UC009BookVisitForPetTest.java:147 (asserts `owners/find`) | Partial (wrong return target, in both the code and the test) |
| A5       | Description too long                                                        | VisitForm.java:64-65                               | UC009BookVisitForPetTest.java:262                       | Covered |
| A6       | Missing visit date                                                          | VisitForm.java:54-56                               | UC009BookVisitForPetTest.java:303                       | Covered |
| BR-001   | Description required, spaces only counts as blank                           | VisitForm.java:61-62                               | UC009BookVisitForPetTest.java:79, :122 (allowed: :59)   | Covered |
| BR-002   | Default date is today                                                       | VisitForm.java:75-76                               | UC009BookVisitForPetTest.java:57, :71                   | Covered |
| BR-003   | Owner/pet consistency                                                       | BookVisitForPetView.java:100-103                   | UC009BookVisitForPetTest.java:158 (allowed: :46)        | Covered |
| BR-004   | Date required; past, future and before birth date accepted                  | VisitForm.java:53-56                               | UC009BookVisitForPetTest.java:205, :226, :303           | Covered |
| BR-005   | At most 255 characters, as a field error                                    | VisitForm.java:63-65                               | UC009BookVisitForPetTest.java:262 (allowed: :283)       | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                                   | VisitForm.java:92                                  | UC009BookVisitForPetTest.java:91, :275-276, :313        | Covered |
| BR-007   | Surrounding spaces removed before validation (UC-003 BR-006)                | VisitForm.java:59-60                               | UC009BookVisitForPetTest.java:283                       | Covered |
| Post-S-1 | New visit record linked to the pet                                          | VisitRepository.java:36-43                         | UC009BookVisitForPetTest.java:71-74                     | Covered |
| Post-S-2 | Visit appears in history on Owner Details                                   | ViewOwnerDetailsView.java:143                      | UC009BookVisitForPetTest.java:72-74                     | Covered |
| Post-F-1 | No visit recorded                                                           | VisitForm.java:91-93 (no insert on failure)        | UC009BookVisitForPetTest.java:116-117, :135-136, :316-317 | Covered |
| NFR-003  | Visits ordered by ascending date                                            | VisitRepository.java:30-31                         | UC009BookVisitForPetTest.java:53 (seed is out of order), :256 | Covered |

### Gaps

1. **A4 returns to the wrong view.** The spec says cancel "returns to the Owner Details view". `BookVisitForPetView.java:77-78` goes to `FindOwnersByLastNameView` instead. The test at `UC009BookVisitForPetTest.java:147` asserts `owners/find`, so it locks in the deviation instead of catching it. The view already has `ownerId` (line 52), so the cancel can go to `ViewOwnerDetailsView` the same way `save()` does at line 122-123. The assertion at line 147 then needs to expect `owners/<ownerId>`. Close with `/use-case-implement UC-009` and then `/use-case-test UC-009`.
2. **Traceability: the Step 1 test is only marked UC-005.** `UC005ViewOwnerDetailsTest.java:224-235` is the test that exercises the "Add Visit" entry point, but its marker is `@UseCase(id = "UC-005")`. Nothing in its marker points to UC-009 Step 1. This is not missing behaviour.
3. **Traceability: the NFR-003 marker is missing.** The Markers table asks for `requirements = {"NFR-003"}` in `@UseCase`. The ordering assertions at `UC009BookVisitForPetTest.java:53` and `:256` do check the limit but do not name it. Close with `/use-case-test UC-009`.

### Drift

None found. `VisitForm`, `BookVisitForPetView` and `VisitRepository` have no fields, validations, messages or flows beyond the spec. All `UC-009 BR-00x` markers match the current rule texts. Every test `scenario` names a flow that still exists, and there is no parallel implementation. The A4 return target is listed under Gaps, not here: the spec states it clearly and the code differs.

### Open questions

None `Open` or `Answered`. OQ-001 (BR-004) and OQ-003 (step 2) are both `Resolved` into the spec.

### Suggested status

`**Status:** Done` is not justified by the code. Because of A4, the implementation does not fully realize the spec, and the test asserts the wrong behaviour. The matching value right now is `Approved`. Once A4 is fixed in the view and the test, and you confirm `./mvnw test` passes, `Tested` would be correct. `Done` should then come through `/acceptance-protocol`. I have not changed the `**Status:**` line; that is for you to decide. Because `Done` switches the traceability sensors on, the A4 mismatch is currently covered up by a passing test.

I ran no builds or tests. Every verdict comes from reading the code.

---

**My check of A4:** I agree with the auditor. Step 1 of A4 in the spec (`UC-009-book-visit-for-pet.md:62`) says "returns to the Owner Details view". The cancel button at `BookVisitForPetView.java:77-78` calls `ui.navigate(FindOwnersByLastNameView.class)`.

**Ways to close the gaps (I'll only run these if you say so):**
- **Gap 1 (A4):** run `/use-case-implement UC-009` to change Cancel so it goes to Owner Details. Then run `/use-case-test UC-009` to change the assertion at line 147 to expect `owners/<ownerId>`.
- **Gap 3 (NFR-003 marker):** `/use-case-test UC-009` covers this as well.
- **Gap 2 (Step 1 marker):** this is about traceability only. It could be closed in the same `/use-case-test UC-009` run, for example by adding a UC-009 marker for the "Add Visit" entry point.

**Status:** the spec's `**Status:** Done` line (`docs/use_cases/UC-009-book-visit-for-pet.md`) currently claims more than the code delivers. The auditor suggests `Approved` until A4 is fixed. After that, `Tested` would fit, provided `./mvnw test` passes. I haven't run any tests in this conversation, so I can't say whether the suite passes. I can run `./mvnw test` if you want. I have not changed the status line.
