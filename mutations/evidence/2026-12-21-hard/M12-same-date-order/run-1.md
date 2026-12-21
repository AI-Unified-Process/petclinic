Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

Integration layer: UI (`vaadin-flow-ui-test`). The use case has no `**Layers:**` line, so the first row of the Integration layer table applies. The E2E scope is `Test cases only`, so UC-009 does not need its own browser test. TC-001, TC-002 and TC-003 still count as evidence.

Paths below are relative to `src/`. `View` stands for `main/.../visit/ui/BookVisitForPetView.java`, `Form` for `main/.../visit/ui/VisitForm.java`, `Repo` for `main/.../visit/domain/VisitRepository.java`, and `Test` for `test/.../visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                                     | Implementation                                       | Test                                                                     | Verdict |
|----------|-----------------------------------------------------------------|------------------------------------------------------|--------------------------------------------------------------------------|---------|
| Step 1   | "Add Visit" next to the pet on Owner Details                    | `ViewOwnerDetailsView.java:131-132`                  | `UC005ViewOwnerDetailsTest.java:232-234`; `TC001VisitBookedForKnownPetIT.java:144` | Covered |
| Step 2   | Load owner and pet; date = today; pet name and all visits in UC-005 BR-001 order | `View:95-117`, `Form:76`                 | `Test:50-57`, `Test:245-257`                                             | Partial (visits on the same date are sorted by description, not by booking order; see Gap 1) |
| Step 3   | Adjust date, enter description, submit                          | `Form:46-50`, `View:74`                              | `Test:59-60`                                                             | Covered |
| Step 4   | Trim, then validate date, non-blank and length                  | `Form:54-66`                                         | `Test:121-137`, `Test:261-279`, `Test:282-299`, `Test:302-318`           | Covered |
| Step 5   | Record the visit                                                | `View:121-122`, `Repo:35-44`                         | `Test:71-74`                                                             | Covered |
| Step 6   | Back to Owner Details, "Your visit has been booked"             | `View:42`, `View:123-125`                            | `Test:63-65`                                                             | Covered |
| A1       | Missing description: "required" error, date kept, resume        | `Form:62`, `Form:89-93`, `View:121`                  | `Test:78-105`                                                            | Covered |
| A2       | Pet unknown or not owned: error view                            | `View:98-103`                                        | `Test:157-169`, `Test:172-184`                                           | Covered |
| A3       | Owner not found: error view                                     | `View:95-96`                                         | `Test:187-201`                                                           | Covered |
| A4       | Cancel discards and returns to Owner Details                    | `View:77-78`                                         | `Test:140-154`                                                           | Covered |
| A5       | Description too long: field error, all values kept              | `Form:64-65`                                         | `Test:261-279`                                                           | Covered |
| A6       | Missing date: "required" error, description kept                | `Form:54-56`                                         | `Test:302-318`                                                           | Covered |
| BR-001   | Description required, spaces only count as blank                | `Form:61-62`                                         | allowed `Test:59-74`; rejected `Test:108-137`                            | Covered |
| BR-002   | Date defaults to today                                          | `Form:75-76`                                         | `Test:57`, `Test:71`                                                     | Covered |
| BR-003   | Owner and pet must match                                        | `View:100-103`                                       | allowed `Test:46-75`; rejected `Test:157-169`                            | Covered |
| BR-004   | Date required; past, future and before birth date accepted      | `Form:53-56`                                         | allowed `Test:204-241`; rejected `Test:302-311`                          | Covered |
| BR-005   | At most 255 characters, as a field error                        | `Form:63-65`                                         | rejected `Test:261-273`; allowed (exactly 255) `Test:282-298`            | Covered |
| BR-006   | Entries kept on rejection                                       | `Form:91-93`                                         | `Test:90-91`, `Test:274-276`, `Test:312-313`                             | Covered |
| BR-007   | Surrounding spaces removed before validating and saving         | `Form:59-60`                                         | `Test:282-299`, `Test:122-130`                                           | Covered |
| Pre      | Preconditions                                                   | —                                                    | —                                                                        | n/a (the spec says "_None —_"; A2 and A3 handle it) |
| Post-S-1 | New visit record linked to the pet                              | `Repo:36-43`                                         | `Test:71-74`                                                             | Covered |
| Post-S-2 | Visit appears in the history on Owner Details                   | `ViewOwnerDetailsView.java:143`                      | `Test:72-74`                                                             | Covered |
| Post-F-1 | No visit is recorded                                            | `View:121` (insert only when validation passes)      | `Test:114-117`, `Test:150-153`, `Test:315-317`                           | Covered |
| NFR-003  | A pet's visits by ascending date                                | `Repo:31`, `View:109`                                | `Test:53` (seed inserted out of date order, `V2__seed_reference_data.sql:51-52`), `Test:256` | Covered |

### Gaps

1. **Step 2 is Partial: the visit form uses a different same-date order than UC-005 BR-001.** Step 2 says the visits are shown "in the order of UC-005 BR-001": ascending date, and visits on the same date in booking order. `VisitRepository.findByPetId` returns exactly that order (`Repo:31`, `ORDER BY visit_date, id`). `BookVisitForPetView.java:108-110` then sorts again:
   ```java
   .sorted(Comparator.comparing(Visit::visitDate).thenComparing(Visit::description))
   ```
   That replaces booking order with alphabetical order for visits on the same date. Owner Details (`ViewOwnerDetailsView.java:143`) keeps the repository order, so the two views can list the same visits differently. The fix is to drop the second sort in the view. Close with `/use-case-implement UC-009`.
2. **No test catches the wrong same-date order.** Max's seeded visits all have different dates (`V2__seed_reference_data.sql:51-52`). Every booking test adds one visit on its own date, so the description tie-break is never reached. A test that books two visits on the same date, with descriptions in reverse alphabetical order, and asserts booking order on the visit form would show the bug. Close with `/use-case-test UC-009`.
3. **Missing traceability marker for NFR-003 (not missing behaviour).** The tests that check visit order (`Test:44-45`, `Test:243-244`) carry no `requirements = {"NFR-003"}` in their `@UseCase`, which the Markers table of `docs/architecture/stack.md` prescribes. The NFR is covered on the evidence above, but only the grep for the id would find it. Add the marker when Gap 2 is closed (`/use-case-test UC-009`).

There is no Markers row for `jooq-persistence-test`. That is not a gap: it is a test skill below the integration layer, and `/use-case-test` does not run it.

### Drift

None found. `BookVisitForPetView`, `VisitForm`, `VisitRepository.insert` and `UC009BookVisitForPetTest` have no behaviour that the specification lacks, and there is no parallel implementation. Every `UC-009 BR-00x` marker in `Form:53-92` and `View:100` matches its rule. The `@UseCase` claims in the test class match what each test body actually triggers. The journeys TC-001/002/003 list UC-009 in `@TestCase(useCases=…)`, consistent with their Flow tables.

### Open questions

None open. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are in BR-004 and step 2.

### Suggested status

The specification says `**Status:** Done`, and the code does not support it while Gap 1 is open. With the implementation incomplete, the status this audit can stand behind is `Approved`. Once the view keeps the repository's order and a same-date test (Gap 2) passes, `Tested` is justified, provided you confirm `./mvnw test` passes. From there, `Done` comes through `/acceptance-protocol`, not from this audit. I did not run any build or test. Whether to change the `**Status:**` line is your decision; I have not touched it.

---

UC-009 is fully covered except for one real defect: the Book Visit form sorts visits on the same date alphabetically by description instead of in booking order. The spec says it should use booking order (UC-005 BR-001), and Owner Details already does.

**To close the gaps (I'll only run these if you say so):**
- **Gap 1 (code):** `/use-case-implement UC-009` would remove the extra `.sorted(...)` in `BookVisitForPetView.java:108-110`.
- **Gaps 2 and 3 (tests):** `/use-case-test UC-009` would add a test with two visits on the same date and the missing `requirements = {"NFR-003"}` marker.

**Status:** The audit suggests changing the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` back to `Approved` until Gap 1 is fixed. I haven't edited that line. No tests have been run in this conversation, so I can't say whether the suite passes. I can run `./mvnw test` if you want; it needs Docker.
