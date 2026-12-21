Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 23/23 (plus 1 n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The integration layer is UI (Browserless `UC<NNN><Name>Test`). The E2E scope is `Test cases only`, so UC-009 doesn't need its own `*IT`. The TC-001/002/003 journeys add more evidence.

| Unit     | Description                                                     | Implementation                                     | Test                                                              | Verdict |
|----------|-----------------------------------------------------------------|----------------------------------------------------|-------------------------------------------------------------------|---------|
| Pre-1    | _None_                                                          | —                                                  | —                                                                 | n/a (the spec says "None"; A2/A3 handle resolution) |
| Step 1   | "Add Visit" next to the pet on Owner Details                    | ViewOwnerDetailsView.java:131-132                  | UC005ViewOwnerDetailsTest.java:232-234; TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Load owner and pet, form with today's date, pet name, all visits | BookVisitForPetView.java:94-114; VisitForm.java:76 | UC009BookVisitForPetTest.java:50-57, 245-257                       | Covered |
| Step 3   | Adjust date, enter description, submit                          | VisitForm.java:46-50; BookVisitForPetView.java:73  | UC009BookVisitForPetTest.java:59-60, 211-213                       | Covered |
| Step 4   | Trim, then validate date, non-blank, max length                 | VisitForm.java:54-66                               | UC009BookVisitForPetTest.java:122-130, 262-273, 283-293, 303-311   | Covered |
| Step 5   | Record the visit                                                | BookVisitForPetView.java:119; VisitRepository.java:36-44 | UC009BookVisitForPetTest.java:71-74                          | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked"         | BookVisitForPetView.java:41, 120-122               | UC009BookVisitForPetTest.java:63-65                                | Covered |
| A1       | Missing description                                             | VisitForm.java:62; BookVisitForPetView.java:118    | UC009BookVisitForPetTest.java:79-105                               | Covered |
| A2       | Pet not found or not owned by owner                             | BookVisitForPetView.java:97-102                    | UC009BookVisitForPetTest.java:158-169, 173-184                     | Covered |
| A3       | Owner not found                                                 | BookVisitForPetView.java:94-95                     | UC009BookVisitForPetTest.java:188-201                              | Covered |
| A4       | Cancel discards values, returns to Owner Details                | BookVisitForPetView.java:76-77                     | UC009BookVisitForPetTest.java:141-154                              | Covered |
| A5       | Description too long                                            | VisitForm.java:63-65                               | UC009BookVisitForPetTest.java:262-279                              | Covered |
| A6       | Missing visit date                                              | VisitForm.java:54-56                               | UC009BookVisitForPetTest.java:303-318                              | Covered |
| BR-001   | Description required, spaces only counts as blank               | VisitForm.java:61-62                               | Rejected: :109-117, :122-130 · Allowed: :59-74                     | Covered |
| BR-002   | Default date is today                                           | VisitForm.java:75-76                               | UC009BookVisitForPetTest.java:57, 71-74                            | Covered |
| BR-003   | Owner/pet consistency                                           | BookVisitForPetView.java:99-102                    | Rejected: :158-169 · Allowed: :46-75                               | Covered |
| BR-004   | Date required, past, future and before-birth all accepted       | VisitForm.java:53-56                               | Accepted: :205-222, :226-241 · Rejected (empty): :303-311          | Covered |
| BR-005   | At most 255 characters, error shown on the field                | VisitForm.java:63-65; V1__initial_schema.sql:44    | Rejected: :262-279 · Allowed at 255: :283-299                      | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                       | VisitForm.java:87-93 (Binder `writeRecord` leaves fields as entered) | UC009BookVisitForPetTest.java:91, 275-276, 313    | Covered |
| BR-007   | Surrounding spaces removed before validation and recording      | VisitForm.java:59-60                               | UC009BookVisitForPetTest.java:283-299, 122-130                     | Covered |
| Post-S-1 | New visit record linked to the pet                              | VisitRepository.java:36-44                         | UC009BookVisitForPetTest.java:71-74                                | Covered |
| Post-S-2 | Visit shows in history on Owner Details                         | ViewOwnerDetailsView.java:143-150                  | UC009BookVisitForPetTest.java:72-74                                | Covered |
| Post-F-1 | No visit recorded                                               | BookVisitForPetView.java:118 (insert only when validation passes) | UC009BookVisitForPetTest.java:116-117, 135-136, 152-153, 316-317 | Covered |
| NFR-003  | A pet's visits sorted by ascending date                         | VisitRepository.java:30-31                         | UC009BookVisitForPetTest.java:53-54 (seed data out of order), 253-257 | Covered |

### Gaps

Every unit is covered. There is one traceability gap; it doesn't change any verdict.

1. **NFR-003 has no requirement marker in the UC-009 tests.** Two tests assert the ascending visit order: `bookingVisitPersistsAndReturnsToOwnerDetails` (UC009BookVisitForPetTest.java:45) and `visitFormShowsFutureDatedVisitsToo` (:244). Neither of their `@UseCase` annotations has `requirements = "NFR-003"`. The Markers table expects that element, and the UC-005, UC-008 and UC-002 tests already use it for NFR-003. The unit is covered by its assertions, but you can't find it by grepping the marker. Close with `/use-case-test UC-009`.

### Drift

None found. I checked the view, form and repository Javadoc and the `// UC-009 BR-00x:` markers against the current rule texts, and every `@UseCase` scenario and businessRules claim against the spec. All of them match. There is only one view and one test class for UC-009.

### Open questions

None open or answered. OQ-001 (UC-009 BR-004) and OQ-003 (UC-009 step 2) are `Resolved`, and their answers are now in the spec.

### Suggested status

The spec currently says `**Status:** Done`. This audit can't confirm `Done`, because acceptance doesn't show up in code; that comes from `/acceptance-protocol`. The audit does back `Tested`: the implementation and the tests are complete for every unit, as long as you confirm that `./mvnw test` passes. I did not run any build or test. I haven't changed the `**Status:**` line; whether to keep it is your call.

---

**Next steps**

- **The one gap:** the two UC-009 tests that check visit order don't have the `requirements = "NFR-003"` marker. `/use-case-test UC-009` would add it. Should I run it?
- **Test run:** I haven't run any tests in this session. Should I run `./mvnw test` (it needs Docker) so the status has a real result behind it? Until it passes, this audit only supports `Tested` on the condition that the suite is green.
- **Status:** the spec says `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md`. The audit supports `Tested` but can't confirm `Done`, because acceptance comes from `/acceptance-protocol`. I haven't changed the line.
