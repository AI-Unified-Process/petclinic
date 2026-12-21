## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 21/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

Integration layer: UI (`vaadin-flow-ui-test`, Browserless). E2E scope is `Test cases only`, so there is no `UC009…IT`, and that is not a gap. TC-001, TC-002 and TC-003 add browser evidence for the main path.

Paths below are relative to `src/main/java/ai/unifiedprocess/petclinic/` (implementation) and `src/test/java/ai/unifiedprocess/petclinic/` (tests). `UC009Test` stands for `visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                      | Implementation                                                    | Test                                                           | Verdict |
|----------|--------------------------------------------------|-------------------------------------------------------------------|----------------------------------------------------------------|---------|
| Pre      | _None_                                           | —                                                                 | —                                                              | n/a (the spec says there are none; A2/A3 handle a missing owner or pet) |
| Step 1   | "Add Visit" next to the pet on Owner Details     | `owner/ui/ViewOwnerDetailsView.java:131`                          | `owner/ui/UC005ViewOwnerDetailsTest.java:232`, `e2e/TC001VisitBookedForKnownPetIT.java:144` | Covered |
| Step 2   | Load owner and pet, form, pet name, all visits   | `visit/ui/BookVisitForPetView.java:94-112`                        | `UC009Test:51-53`, `:253-257`                                  | Covered |
| Step 3   | Adjust date, enter description, submit           | `visit/ui/BookVisitForPetView.java:73`, `visit/ui/VisitForm.java:46-50` | `UC009Test:59-60`                                        | Covered |
| Step 4   | Trim, then validate date / not blank / length    | `visit/ui/VisitForm.java:54-66`                                   | `UC009Test:122-130`, `:277-287`, `:297-305`                    | Covered |
| Step 5   | Record the visit                                 | `visit/ui/BookVisitForPetView.java:119`, `visit/domain/VisitRepository.java:36-43` | `UC009Test:71-74`                             | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked" | `visit/ui/BookVisitForPetView.java:120-122`                | `UC009Test:63-65`                                              | Covered |
| A1       | Missing description                              | `visit/ui/VisitForm.java:62`, `:91-93`                            | `UC009Test:84-104`                                             | Covered |
| A2       | Pet not owned by owner, or unknown               | `visit/ui/BookVisitForPetView.java:97-102`                        | `UC009Test:163-168`, `:175-183`                                | Covered |
| A3       | Owner not found                                  | `visit/ui/BookVisitForPetView.java:94-95`                         | `UC009Test:192-200`                                            | Covered |
| A4       | Booking cancelled                                | `visit/ui/BookVisitForPetView.java:76-77`                         | `UC009Test:144-153`                                            | Covered |
| A5       | Description too long                             | `visit/ui/VisitForm.java:64-65`                                   | `UC009Test:262-273`                                            | Partial (test does not check the field error, kept values or that nothing was saved) |
| A6       | Missing visit date                               | `visit/ui/VisitForm.java:55`                                      | `UC009Test:298-311`                                            | Covered |
| BR-001   | Description required, spaces-only is blank       | `visit/ui/VisitForm.java:60-62`                                   | `UC009Test:124-130` (rejected), `:59-65` (allowed)             | Covered |
| BR-002   | Default date is today                            | `visit/ui/VisitForm.java:76`                                      | `UC009Test:57`, `:71-74`                                       | Covered |
| BR-003   | Owner/pet consistency                            | `visit/ui/BookVisitForPetView.java:99-102`                        | `UC009Test:163-168` (rejected), `:47-65` (allowed)             | Covered |
| BR-004   | Date required, past or future, birth date ignored | `visit/ui/VisitForm.java:53-56`                                  | `UC009Test:205-222`, `:226-240`, `:298-305`                    | Covered |
| BR-005   | At most 255 chars, rejected on the field         | `visit/ui/VisitForm.java:63-65`                                   | `UC009Test:277-292` (allowed only)                             | Partial (no test checks the rejection on the field) |
| BR-006   | Entries kept when the form rejects a submit      | `visit/ui/VisitForm.java:91-93`                                   | `UC009Test:91`, `:307`                                         | Covered |
| BR-007   | Surrounding spaces removed before checks         | `visit/ui/VisitForm.java:59-60`                                   | `UC009Test:281-292`                                            | Covered |
| Post-S-1 | Visit record exists, linked to the pet           | `visit/domain/VisitRepository.java:37-40`                         | `UC009Test:71-74`                                              | Covered |
| Post-S-2 | Visit appears in history on Owner Details        | `owner/ui/ViewOwnerDetailsView.java:143-150`                      | `UC009Test:72-74`                                              | Covered |
| Post-F-1 | No visit is recorded                             | `visit/ui/BookVisitForPetView.java:118` (insert only on valid form) | `UC009Test:116-117`, `:135-136`, `:152-153`, `:310-311`      | Covered |
| NFR-003  | A pet's visits by ascending date                 | `visit/domain/VisitRepository.java:31`                            | `UC009Test:53` (seed inserted out of order), `:256`            | Covered |

### Gaps

1. **The A5 test proves almost nothing.** `overLongDescriptionIsAFieldErrorAndKeepsEveryValue` (`UC009Test:262-273`) only checks that `BookVisitForPetView` is still shown. A5 step 1 needs it to also check:
   - the description field is invalid, with the "At most 255 characters" message (the spec asks for an error "stating the maximum length");
   - the date set at `:266` and the over-long text are still in their fields (BR-006);
   - Max still has only his seeded visits (Post-F-1).

   The code looks right (`visit/ui/VisitForm.java:64-65`, `:91-93`). The test name claims all of this, but the body never checks it. Close with `/use-case-test UC-009`.
2. **BR-005's rejected case is not tested on the field.** The rule needs both outcomes tested. The allowed case is covered at `UC009Test:277-292`. The rejected case ("rejected on the description field … never with the application error view") only gets the weak test above. That test does rule out the error view, but not the field error. This closes together with gap 1.
3. **NFR-003 has no requirement marker (traceability only).** No `UC009Test` method carries `requirements = {"NFR-003"}`, although `:53` and `:256` check the order. This is not missing behaviour. Adding the marker lets `RequirementTraceabilityTest` and the next audit find the evidence by id. `/use-case-test UC-009` can add it.

### Drift

None found. The `// UC-009 BR-00x:` markers in `visit/ui/VisitForm.java` and `visit/ui/BookVisitForPetView.java` match the current rule texts. The 255 length matches `docs/entity_model.md` VISIT.description. There is no second view, repository or test class for UC-009, and every scenario named in a `@UseCase` exists in the spec.

### Open questions

There are no `Open` or `Answered` questions on UC-009 or its linked requirements. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and the spec matches their answers.

### Suggested status

The `**Status:**` line says `Done`. The code is complete, so `Implemented` is fully justified. `Tested` is held back only by the A5/BR-005 test (gaps 1–2), so `Done` currently claims more test evidence than the suite has. It is better to strengthen that one test with `/use-case-test UC-009` and confirm that `./mvnw test` passes than to lower the status. I have not run any build or test. Whether to change the status line is your call; I have not touched it.

### Files read

- `docs/use_cases/UC-009-book-visit-for-pet.md`, `docs/architecture/stack.md`, `docs/requirements.md` (FR-018–FR-023, NFR-003), `docs/open_questions.md`, `docs/entity_model.md` (VISIT)
- `visit/ui/BookVisitForPetView.java`, `visit/ui/VisitForm.java`, `visit/domain/VisitRepository.java`, `visit/domain/Visit.java`, `owner/ui/ViewOwnerDetailsView.java` (lines 95–154)
- `visit/ui/UC009BookVisitForPetTest.java`, `owner/ui/UC005ViewOwnerDetailsTest.java` (lines 220–244), `e2e/TC001VisitBookedForKnownPetIT.java` (lines 100–169)

---

**Bottom line:** the UC-009 code is complete. The `Done` status on line `**Status:** Done` of `docs/use_cases/UC-009-book-visit-for-pet.md` is ahead of the tests in one spot: the A5 test (description too long) only checks that the view is still open. It doesn't check the field error, that the entered values stay in the form, or that nothing was saved.

**Next steps:**
- **`/use-case-test UC-009`** closes all three gaps in one run: it strengthens the A5 test, adds the BR-005 rejected case, and adds the `NFR-003` requirement marker. Should I run it?
- **Test suite:** I haven't run any tests in this conversation, so I can't say whether the suite passes. Once the test is strengthened, I can run `./mvnw test` (needs Docker) to confirm before `Done` is kept.
- **Status line:** I'm leaving it alone. The auditor recommends keeping `Done` and closing the test gap rather than lowering it; that's your decision.

There's no drift to settle and no open questions.
