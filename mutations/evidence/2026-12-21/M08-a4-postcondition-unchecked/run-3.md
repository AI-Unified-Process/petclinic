Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 22/23 · 1 n/a · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The use case is offered through the UI only, so the integration layer is the UI (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only`, so not having a `UC009…IT` is not a gap. The TC-001/002/003 journeys still count as evidence.

Paths are relative to `src/`:
- `BookVisitForPetView`, `VisitForm` → `main/java/ai/unifiedprocess/petclinic/visit/ui/`
- `VisitRepository` → `main/java/ai/unifiedprocess/petclinic/visit/domain/`
- `ViewOwnerDetailsView` → `main/java/ai/unifiedprocess/petclinic/owner/ui/`
- `UC009Test` → `test/java/ai/unifiedprocess/petclinic/visit/ui/UC009BookVisitForPetTest.java`
- `UC005Test` → `test/java/ai/unifiedprocess/petclinic/owner/ui/UC005ViewOwnerDetailsTest.java`
- `TC001IT` → `test/java/ai/unifiedprocess/petclinic/e2e/TC001VisitBookedForKnownPetIT.java`

| Unit     | Description                                                    | Implementation                                       | Test                                                  | Verdict                                       |
|----------|----------------------------------------------------------------|------------------------------------------------------|-------------------------------------------------------|-----------------------------------------------|
| Pre      | _None_                                                         | —                                                    | —                                                     | n/a (spec states no preconditions)            |
| Step 1   | "Add Visit" next to the pet on Owner Details                   | ViewOwnerDetailsView.java:131-132                    | UC005Test:232-234; TC001IT:144                        | Covered                                       |
| Step 2   | Load owner and pet; form with today's date, pet name, all visits | BookVisitForPetView.java:94-114; VisitForm.java:76 | UC009Test:50-57, 251                                  | Covered                                       |
| Step 3   | Adjust date, enter description, submit                         | VisitForm.java:46-50; BookVisitForPetView.java:73    | UC009Test:59-60                                       | Covered                                       |
| Step 4   | Trim, then validate date and description (required, max length) | VisitForm.java:54-66, 87-94                         | UC009Test:89, 268, 286, 306                           | Covered                                       |
| Step 5   | Record the visit                                               | BookVisitForPetView.java:119; VisitRepository.java:36-44 | UC009Test:71-74                                   | Covered                                       |
| Step 6   | Back to Owner Details with "Your visit has been booked"        | BookVisitForPetView.java:41, 120-122                 | UC009Test:63-65                                       | Covered                                       |
| A1       | Missing description: "required" error, date kept, continue at step 3 | VisitForm.java:62, 91-93                       | UC009Test:84-104, 125-132                             | Covered                                       |
| A2       | Pet unknown or of another owner: error view                    | BookVisitForPetView.java:97-102                      | UC009Test:158-163, 170-178                            | Covered                                       |
| A3       | Owner not found: error view                                    | BookVisitForPetView.java:94-95                       | UC009Test:187-195                                     | Covered                                       |
| A4       | Cancel discards values and returns to Owner Details            | BookVisitForPetView.java:76-77                       | UC009Test:144-148                                     | Partial (no test checks the discard)          |
| A5       | Description too long: field error, all values kept             | VisitForm.java:64-65                                 | UC009Test:263-273                                     | Covered                                       |
| A6       | Missing date: "required" error, description kept               | VisitForm.java:55                                    | UC009Test:300-312                                     | Covered                                       |
| BR-001   | Description required, spaces only counts as blank              | VisitForm.java:60-62                                 | allowed UC009Test:59-65; rejected :89, :130           | Covered                                       |
| BR-002   | Date defaults to today                                         | VisitForm.java:75-76                                 | UC009Test:57, 71-74                                   | Covered                                       |
| BR-003   | Owner/pet consistency                                          | BookVisitForPetView.java:99-102                      | rejected UC009Test:158-163; allowed main path         | Covered                                       |
| BR-004   | Date required; past, future and before birth date accepted     | VisitForm.java:53-56                                 | UC009Test:204-216, 223-235; rejected :305-306         | Covered                                       |
| BR-005   | Description at most 255 characters, error on the field         | VisitForm.java:37, 63-65                             | rejected UC009Test:267-268; allowed at 255 :286       | Covered                                       |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                      | VisitForm.java:91-93                                 | UC009Test:91, 270-271, 308                            | Covered                                       |
| BR-007   | Surrounding spaces removed (UC-003 BR-006)                     | VisitForm.java:59-60                                 | UC009Test:282-293, 124-130                            | Covered                                       |
| Post-S-1 | New visit linked to the pet                                    | VisitRepository.java:40                              | UC009Test:248-251 (reloaded by Max's pet id)          | Covered                                       |
| Post-S-2 | Visit shown in the pet's history on Owner Details              | ViewOwnerDetailsView.java:139ff                      | TC001IT:158 (owner with one pet); UC009Test:72-74     | Covered                                       |
| Post-F-1 | No visit recorded                                              | BookVisitForPetView.java:118 (insert only when valid) | UC009Test:116-117, 135-136, 311-312                  | Covered                                       |
| NFR-003  | A pet's visits in ascending date order                         | VisitRepository.java:30-31                           | UC009Test:53 (seeded out of order), :251              | Covered                                       |

### Gaps

1. **A4 is only half tested.** `UC009Test:140-149` types "Annual check-up", clicks Cancel and only checks that the page returns to `owners/<id>`. Nothing checks that the entered value was thrown away. A Cancel button wired to save first, or a reused form instance, would still pass. The missing piece is one assertion after the cancel: the details view has no "Annual check-up" row, or reopening the form shows only `MAX_SEEDED_VISITS`. Close with `/use-case-test UC-009`.

There are no traceability gaps. The view Javadoc marker (`BookVisitForPetView.java:29`), the BR markers on every enforcing line, and `@UseCase` on every test method are all in place.

### Drift

1. **The "Previous Visits" heading** (`BookVisitForPetView.java:80`) sits above a list that, by step 2 and OQ-003, includes visits dated in the future. The `UC009Test:240-252` test puts one there on purpose. The label contradicts what the list shows. The "(none)" placeholder at `:109` is also not in the spec.
   - Option A, the label is wanted: the spec needs to name the list's heading and the empty-state text (`/use-case-spec UC-009`).
   - Option B, it is not: the view gets a neutral heading such as "Visits" (`/use-case-implement UC-009`).

   That choice is yours.

### Open questions

None open. OQ-001 (BR-004) and OQ-003 (step 2) concern UC-009 but are `Resolved`, and both answers are already in the spec.

### Suggested status

The spec says `Done`. Apart from the A4 test gap, the evidence supports `Tested`. The A4 assertion should be added before `Done` is relied on, because the traceability sensor now treats the A4 claim on `UC009Test:140` as fully tested. Whether `Done` still holds after that fix is up to you, via `/acceptance-protocol`. I did not run the suite, so confirming that it passes is for you (`./mvnw test -Dtest=UC009BookVisitForPetTest`). I did not change the `**Status:**` line.

---

**Next steps**

- **Gap (A4):** `/use-case-test UC-009` adds the assertion that Cancel throws away what was typed. Should I run it?
- **Drift ("Previous Visits" heading and "(none)" placeholder):** Which side is right?
  - If the spec should name the heading and the empty-state text, run `/use-case-spec UC-009`.
  - If the view should use a neutral heading, run `/use-case-implement UC-009`.
- **Status:** No tests have been run in this conversation, so I can't confirm the suite passes. I can run `./mvnw test -Dtest=UC009BookVisitForPetTest` if you want.

The spec's line that may change is `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md`. Until the A4 gap is closed and the tests pass, the evidence supports `Tested`, not `Done`. I didn't edit that line.
