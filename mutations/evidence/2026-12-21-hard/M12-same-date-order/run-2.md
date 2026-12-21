Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
## UC-009 Book Visit for Pet: implementation and tests

Implementation 21/23 · Tests 21/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

How this was audited: there is no Service or API layer and no `**Layers:**` line, so the integration layer is UI (`vaadin-flow-ui-test`). E2E scope is `Test cases only`, so a missing UC-009 browser test is not a gap. Files below are relative to `src/main/java/ai/unifiedprocess/petclinic/` or `src/test/java/ai/unifiedprocess/petclinic/`.

| Unit     | Description                                                                 | Implementation                                                      | Test                                                                                                  | Verdict                     |
|----------|-----------------------------------------------------------------------------|---------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|-----------------------------|
| Pre      | _None_                                                                      | —                                                                   | —                                                                                                     | n/a (the spec says "None")  |
| Step 1   | "Add Visit" next to the pet on Owner Details                                | owner/ui/ViewOwnerDetailsView.java:131                              | owner/ui/UC005ViewOwnerDetailsTest.java:232; e2e/TC001VisitBookedForKnownPetIT.java:144              | Covered                     |
| Step 2   | Load owner and pet, date = today, pet name and all visits in UC-005 BR-001 order | visit/ui/BookVisitForPetView.java:95-117, VisitForm.java:76         | visit/ui/UC009BookVisitForPetTest.java:50-57, :245-257                                                | Partial (same-date order wrong, see Gap 1) |
| Step 3   | Adjust date, enter description, submit                                      | VisitForm.java:46-51, BookVisitForPetView.java:74                   | UC009BookVisitForPetTest.java:59-60                                                                   | Covered                     |
| Step 4   | Trim, then validate date given, description not blank, length               | VisitForm.java:54-66                                                | UC009BookVisitForPetTest.java:59-60 (plus the BR tests)                                               | Covered                     |
| Step 5   | Record the visit for the pet                                                | BookVisitForPetView.java:122, visit/domain/VisitRepository.java:36-43 | UC009BookVisitForPetTest.java:71-74                                                                   | Covered                     |
| Step 6   | Back to Owner Details, "Your visit has been booked"                         | BookVisitForPetView.java:123-125                                    | UC009BookVisitForPetTest.java:63-65                                                                   | Covered                     |
| A1       | Missing description: "required", date kept, continue at step 3             | VisitForm.java:62, :91-93                                           | UC009BookVisitForPetTest.java:78-105                                                                  | Covered                     |
| A2       | Pet unknown or not the owner's pet: error view                              | BookVisitForPetView.java:98-103                                     | UC009BookVisitForPetTest.java:158-169, :173-184                                                       | Covered                     |
| A3       | Owner not found: error view                                                 | BookVisitForPetView.java:95-96                                      | UC009BookVisitForPetTest.java:187-201                                                                 | Covered                     |
| A4       | Cancel: discard, back to Owner Details                                      | BookVisitForPetView.java:77-78                                      | UC009BookVisitForPetTest.java:140-154                                                                 | Covered                     |
| A5       | Description too long: field error states the maximum, every value kept      | VisitForm.java:63-65                                                | UC009BookVisitForPetTest.java:261-279                                                                 | Covered                     |
| A6       | Date cleared: "required" on date, description kept                          | VisitForm.java:55                                                   | UC009BookVisitForPetTest.java:302-318                                                                 | Covered                     |
| BR-001   | Description required, spaces only counts as blank                           | VisitForm.java:61-62                                                | rejected :107-137, allowed :59-60                                                                     | Covered                     |
| BR-002   | Default date is today                                                       | VisitForm.java:75-76                                                | UC009BookVisitForPetTest.java:57, :71                                                                 | Covered                     |
| BR-003   | Owner/pet consistency                                                       | BookVisitForPetView.java:100-103                                    | rejected :156-169, allowed main path :44-75                                                           | Covered                     |
| BR-004   | Date required, past, future, before birth date all accepted                 | VisitForm.java:53-56                                                | accepted :203-241, rejected when empty :302-311                                                       | Covered                     |
| BR-005   | At most 255 characters, as a field error                                    | VisitForm.java:63-65                                                | rejected :261-279, allowed at 255 :281-299                                                            | Covered                     |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                                   | VisitForm.java:91-93                                                | UC009BookVisitForPetTest.java:90-91, :275-276, :313                                                   | Covered                     |
| BR-007   | Surrounding spaces removed before validation and recording                  | VisitForm.java:59-60                                                | UC009BookVisitForPetTest.java:122-130, :283-299                                                       | Covered                     |
| Post-S-1 | New visit exists, linked to the pet                                         | VisitRepository.java:36-43, BookVisitForPetView.java:121-122        | UC009BookVisitForPetTest.java:253-257 (reloads Max's own list)                                        | Covered                     |
| Post-S-2 | Visit appears in history on Owner Details                                   | ViewOwnerDetailsView.java:143-150                                   | UC009BookVisitForPetTest.java:72-74                                                                   | Covered                     |
| Post-F-1 | No visit recorded                                                           | BookVisitForPetView.java:121 (insert only after validation passes)  | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317                                   | Covered                     |
| NFR-003  | Deterministic ordering: a pet's visits by ascending date                    | BookVisitForPetView.java:108-110                                    | UC009BookVisitForPetTest.java:53, :256 (dates only)                                                   | Partial (see Gap 1)         |

### Gaps

1. **Step 2 / NFR-003: the visit form shows visits on the same day in the wrong order.** Step 2 requires the order from UC-005 BR-001: ascending by date, and visits on the same date in the order they were booked. `VisitRepository.findByPetId` already returns that order (`VisitRepository.java:31`, `VISIT_DATE.asc(), ID.asc()`). The view then sorts the list again at `BookVisitForPetView.java:109`, and it breaks ties by description:
   ```java
   .sorted(Comparator.comparing(Visit::visitDate).thenComparing(Visit::description))
   ```
   As a result, two visits on the same day appear in alphabetical order instead of booking order. The Owner Details view keeps the repository's order (`ViewOwnerDetailsView.java:143`), so the two screens can show different orders. The fix belongs in the view: remove the second sort, or sort by date and then by id. Close with `/use-case-implement UC-009 ui`.
2. **Step 2 / NFR-003: no test checks the order of visits on the same day.** Max's seed data (`src/test/resources/db/migration/V2__seed_reference_data.sql:51-52`) has no two visits on the same date, and the tests at :53 and :256 only compare visits on different dates. That is why Gap 1 went unnoticed. The test needs two visits on the same date, booked so that booking order and alphabetical order differ, and must assert booking order on the visit form. Close with `/use-case-test UC-009`.
3. **NFR-003 traceability marker (no missing behaviour).** The Markers table requires `requirements = {"NFR-XXX"}` in `@UseCase`. No UC-009 test has `requirements = {"NFR-003"}`, so no test is marked as evidence for this requirement. The test from Gap 2 should carry it. Close with `/use-case-test UC-009`.

### Drift

1. `BookVisitForPetView.java:111-112` shows "(none)" when the pet has no visits. UC-009 step 2 doesn't say what an empty history shows. The Owner Details view uses different text for the same case: "(no visits yet)" (UC-005 step 3, `ViewOwnerDetailsView.java:145`). There are two ways to resolve it:
   - If "(none)" is what you want, step 2 needs to say what an empty history shows (`/use-case-spec UC-009`).
   - If not, the view should use the text the specification defines (`/use-case-implement UC-009 ui`).

   You decide which.

No code markers point to rules that no longer exist, and there is no second view or test class for UC-009. Every scenario named in an `@UseCase` exists in the specification, and each of those tests sets up its trigger.

### Open questions

None are `Open` or `Answered` for UC-009 or its linked requirements. OQ-001 and OQ-003 are `Resolved`, and their answers are in BR-004 and step 2.

### Suggested status

The `**Status:**` line says `Done`, but this audit doesn't support that: Step 2 and NFR-003 are `Partial` in both the code and the tests. Once Gaps 1 and 2 are closed and you confirm the suite passes (`./mvnw test`; I haven't run any build or test), `Tested` would be justified. Acceptance then continues with `/acceptance-protocol`. I haven't changed the status line; that's your call.

---

**My note:** I opened the code to check Gap 1, and it is real. `BookVisitForPetView.java:109` sorts the list again with `thenComparing(Visit::description)`. That overrides the repository's `VISIT_DATE.asc(), ID.asc()` order, which carries the `UC-005 BR-001` marker.

**Next steps (I'll run them only if you say so):**
- **Gap 1:** `/use-case-implement UC-009 ui`
- **Gaps 2 and 3:** `/use-case-test UC-009`. This adds a test with two visits on the same day, marked with `requirements = {"NFR-003"}`.
- **Drift:** which should win, "(none)" or the specification? If "(none)" stays, the command is `/use-case-spec UC-009`. If the view should match the specification, it's `/use-case-implement UC-009 ui`.
- **Status:** if the audit holds, the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` overstates the state. I haven't changed it. Nothing has been run in this conversation, so I can't say whether the suite passes. Once the gaps are closed, I can run `./mvnw test`.
