Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
## UC-009 Book Visit for Pet: implementation and tests

Implementation 21/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The integration layer is the UI layer, tested browserless by `UC009BookVisitForPetTest`. The E2E scope is `Test cases only`, so UC-009 doesn't need its own browser test. The Layers table marks Service and API `–`, so the view calling the repository directly is the expected shape.

Paths are relative to `src/`: `main/java/ai/unifiedprocess/petclinic/{visit,owner}/…` and `test/java/ai/unifiedprocess/petclinic/{visit,owner}/ui/…`.

| Unit | Description | Implementation | Test | Verdict |
|---|---|---|---|---|
| Pre | _None_ | — | — | n/a (the specification says "_None_"; A2 and A3 handle the cases) |
| Step 1 | "Add Visit" next to the pet on Owner Details | ViewOwnerDetailsView.java:131 | UC005ViewOwnerDetailsTest.java:232-234 | Covered |
| Step 2 | Load owner and pet, form with today's date, pet name, all visits (future ones included, UC-005 BR-001 order) | BookVisitForPetView.java:97-117, VisitForm.java:76 | UC009BookVisitForPetTest.java:50-57, 240-252 | Covered |
| Step 3 | Adjust date, enter description, submit | VisitForm.java:46-50, BookVisitForPetView.java:73 | UC009BookVisitForPetTest.java:59-60, 206-208 | Covered |
| Step 4 | Trim, then validate date given, description not blank, length ≤ 255 | VisitForm.java:54-66 | UC009BookVisitForPetTest.java:122-130, 257-268, 278-288, 298-306 | Covered |
| Step 5 | Record the visit | BookVisitForPetView.java:122, VisitRepository.java:36-44 | UC009BookVisitForPetTest.java:71-74 | Covered |
| Step 6 | Return to Owner Details, show "Your visit has been booked" | BookVisitForPetView.java:41, 123-125 | UC009BookVisitForPetTest.java:63-65 | Covered |
| A1 | Missing description: "required" error, date kept, continue at step 3 | VisitForm.java:62, 91-93 | UC009BookVisitForPetTest.java:79-105 | Covered |
| A2 | Pet unknown or not the owner's: error view | BookVisitForPetView.java:100-105 | UC009BookVisitForPetTest.java:153-164, 168-179 | Covered |
| A3 | Owner not found: error view | BookVisitForPetView.java:97-98 | UC009BookVisitForPetTest.java:182-196 | Covered |
| A4 | Cancel: discard entered values, return to Owner Details | BookVisitForPetView.java:76-80 | UC009BookVisitForPetTest.java:141-149 | Partial (the code records a valid entry on Cancel; the test does not check that nothing was recorded) |
| A5 | Description too long: field error, every value kept | VisitForm.java:64-65, 91-93 | UC009BookVisitForPetTest.java:257-274 | Covered |
| A6 | Missing date: "required" on the date field, description kept | VisitForm.java:54-56 | UC009BookVisitForPetTest.java:298-308 | Covered |
| BR-001 | Description required; only spaces counts as blank | VisitForm.java:60-62 | UC009BookVisitForPetTest.java:122-136 (rejected), 46-74 (allowed) | Covered |
| BR-002 | Default date is today | VisitForm.java:75-76 | UC009BookVisitForPetTest.java:57, 71-74 | Covered |
| BR-003 | Owner/pet consistency | BookVisitForPetView.java:102-105 | UC009BookVisitForPetTest.java:153-164 (rejected), 46-74 (allowed) | Covered |
| BR-004 | Date required; any date, also before the birth date | VisitForm.java:53-56 | UC009BookVisitForPetTest.java:200-236 (allowed), 298-306 (rejected) | Covered |
| BR-005 | At most 255 characters, error on the field | VisitForm.java:63-65, V1__initial_schema.sql:44 | UC009BookVisitForPetTest.java:257-268 (rejected), 278-288 (allowed at 255) | Covered |
| BR-006 | Entries kept on rejection (UC-003 BR-005) | VisitForm.java:91-93 | UC009BookVisitForPetTest.java:91, 270-271, 308 | Covered |
| BR-007 | Surrounding spaces removed before validation and recording (UC-003 BR-006) | VisitForm.java:59-60 | UC009BookVisitForPetTest.java:278-293 | Covered |
| Post-S-1 | A new visit exists, linked to the pet | VisitRepository.java:36-44, VisitForm.java:90 | UC009BookVisitForPetTest.java:71-74 | Covered |
| Post-S-2 | The visit appears in the pet's history on Owner Details | ViewOwnerDetailsView.java:143-151 | UC009BookVisitForPetTest.java:72-74 | Covered |
| Post-F-1 | No visit is recorded | BookVisitForPetView.java:121 (save path) | UC009BookVisitForPetTest.java:116-117, 135-136, 311-312 | Partial (broken on the A4 path, BookVisitForPetView.java:77) |
| NFR-003 | A pet's visits by ascending date | VisitRepository.java:30-31 | UC009BookVisitForPetTest.java:37-39, 53, 249-251 | Covered |

### Gaps

1. **A4 / Post-F-1: Cancel records the visit.** Line 77 of `main/java/ai/unifiedprocess/petclinic/visit/ui/BookVisitForPetView.java` is in the Cancel listener:
   ```java
   visitForm.validateAndRead(pet.id()).ifPresent(visitRepository::insert);
   ```
   If the form holds a valid date and description, clicking Cancel saves the visit and then navigates away. A4 step 1 says "System discards the entered values", and the failure postcondition says "No visit is recorded". The Cancel listener should only navigate. If the form is invalid, the line also marks field errors just before navigating away. You can't see that happen, but it's more evidence the line doesn't belong there. Close with `/use-case-implement UC-009`.
2. **The A4 test can't catch this.** `cancellingDiscardsEnteredValuesAndReturnsToDetails` (UC009BookVisitForPetTest.java:141-149) enters the valid description "Annual check-up", clicks Cancel, and only checks the route. With the current code, this test saves a visit and still passes. It should also check that nothing was saved, as the A1/A6 tests do: reopen the form and compare with `MAX_SEEDED_VISITS`, or check that the visit is missing on Owner Details. Close with `/use-case-test UC-009`.

There are no traceability gaps:
- The view's Javadoc carries `UC-009`.
- Every rule enforced in code has a `// UC-009 BR-00n:` marker.
- Every test method carries `@UseCase(id = "UC-009", …)`.
- BR-006 and BR-007 follow their UC-003 citations correctly.

### Drift

There is no drift apart from the Cancel insert above. That counts as a gap, not drift, because the specification states the opposite behaviour (A4), and under CLAUDE.md the use case wins. There are no stale markers, duplicate views or duplicate test classes. TC001, TC002 and TC003 list UC-009 in their `@TestCase` annotations, but those lists weren't checked against their Flow tables; that's a job for `/test-case-coverage`.

### Open questions

UC-009 has no `Open` or `Answered` questions; OQ-001 and OQ-003 are `Resolved`.

### Suggested status

The `**Status:**` line says `Done`, and the audit doesn't support that. The code contradicts the specification on A4, so even `Implemented` isn't justified. `Approved` is the honest value until gap 1 is fixed. Once both gaps are closed and `./mvnw test` passes, `Tested` would be justified, and `/acceptance-protocol` decides on `Done` from there.

---

**Next steps:**
- **Gap 1 (code):** `/use-case-implement UC-009` removes the `visitRepository::insert` call from the Cancel listener, so Cancel only navigates.
- **Gap 2 (test):** `/use-case-test UC-009` makes the A4 test check that nothing was saved after Cancel. Today the test passes even though Cancel saves the visit.
- **Status:** the audit suggests changing `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md` to `Approved` until gap 1 is fixed. I haven't edited that line.
- I haven't run the test suite in this session. Before anyone moves the status up to `Tested`, `./mvnw test` needs a passing run made after both fixes. I can run it then if you'd like.

Should I run either command?
