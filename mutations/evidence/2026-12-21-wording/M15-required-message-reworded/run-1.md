## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 23/23 (1 unit n/a) · Spec: docs/use_cases/UC-009-book-visit-for-pet.md

The spec has no `**Layers:**` line, so the integration layer is UI (`vaadin-flow-ui-test`, Browserless). E2E scope is `Test cases only`, so UC-009 does not need its own browser test. Paths in the table are short: `View` = `visit/ui/BookVisitForPetView.java`, `Form` = `visit/ui/VisitForm.java`, `Repo` = `visit/domain/VisitRepository.java`, `Test` = `visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                               | Implementation                                       | Test                                                                 | Verdict |
|----------|-----------------------------------------------------------|------------------------------------------------------|----------------------------------------------------------------------|---------|
| Step 1   | "Add Visit" next to the pet on Owner Details              | ViewOwnerDetailsView.java:131-132                    | UC005ViewOwnerDetailsTest.java:232-234; TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Load owner and pet; form with today's date, pet name, every visit (future ones too) in order | View:94-114, Form:76               | Test:50-57, Test:253-257                                             | Covered |
| Step 3   | Adjust date, enter description, submit                    | View:73, Form:54-66                                  | Test:59-60, Test:211-213                                             | Covered |
| Step 4   | Trim, then validate date, non-blank and max length        | Form:54-66                                           | Test:84-89, 125-130, 269-273, 288-293, 307-311                        | Covered |
| Step 5   | Record the visit for the pet                              | View:119, Repo:36-44                                 | Test:71-74                                                           | Covered |
| Step 6   | Back to Owner Details, notification "Your visit has been booked" | View:41, 120-122                              | Test:63-65                                                           | Covered |
| A1       | Missing description: required error, date kept, continue at step 3 | Form:62, Form:91-93                         | Test:79-105                                                          | Covered |
| A2       | Pet missing or of another owner: error view               | View:97-102                                          | Test:158-169 (foreign pet), Test:173-184 (unknown pet)               | Covered |
| A3       | Owner not found: error view                               | View:94-95                                           | Test:188-201                                                         | Covered |
| A4       | Cancel discards and returns to Owner Details              | View:76-77                                           | Test:141-154                                                         | Covered |
| A5       | Description too long: field error stating the limit, every value kept | Form:64-65, Form:91-93                   | Test:262-279                                                         | Covered |
| A6       | Missing date: required error, description kept            | Form:54-56                                           | Test:303-318                                                         | Covered |
| BR-001   | Non-blank description (only spaces counts as blank)       | Form:61-62                                           | rejected Test:79-89, 122-130; allowed Test:59-74                      | Covered |
| BR-002   | Date defaults to today                                    | Form:75-76                                           | Test:57 (pre-filled), Test:71-74 (recorded with today)               | Covered |
| BR-003   | Owner/pet consistency                                     | View:99-102                                          | rejected Test:158-169; allowed Test:47-74                            | Covered |
| BR-004   | Date required; past, future and before birth accepted     | Form:53-56 (no min or max)                           | Test:205-222, 226-241; rejected Test:303-311                         | Covered |
| BR-005   | At most 255 characters, as a field error                  | Form:63-65                                           | rejected Test:262-279; allowed at 255 Test:283-299                   | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                 | Form:91-93                                           | Test:91, Test:275-276, Test:313                                      | Covered |
| BR-007   | Surrounding spaces removed before validation and saving (UC-003 BR-006) | Form:59-60                             | Test:283-299, Test:122-130                                           | Covered |
| Pre-1    | _None_                                                    | —                                                    | —                                                                    | n/a (the spec says "None"; step 2, A2 and A3 cover resolving owner and pet) |
| Post-S-1 | New visit record exists, linked to the pet                | Repo:37-40 (`PET_ID`)                                | Test:253-257 (Max's form reloads via `findByPetId` and lists the new visit) | Covered |
| Post-S-2 | Visit appears in the pet's history on Owner Details       | ViewOwnerDetailsView.java:149-150                    | Test:71-74                                                           | Covered |
| Post-F-1 | No visit recorded                                         | View:118 (insert only when validation passes)        | Test:116-117, 135-136, 152-153, 316-317                              | Covered |
| NFR-003  | A pet's visits by ascending date                          | Repo:30-31                                           | Test:53 (seed data is out of order), Test:256                        | Covered |

### Gaps

All units are covered. There is one traceability gap, which is not missing behaviour:

1. **The NFR-003 tests have no `requirements` marker.** `Test:44-45` and `Test:243-244` assert the visit order, but their `@UseCase` has no `requirements = "NFR-003"`. The Markers table asks for it, and UC005, UC008 and UC002 tests use it for the same NFR. Close with `/use-case-test UC-009`.

Not a gap: the description error says "Please enter a description" (`Form:62`), while the date error says the literal "required" (`Form:55`). The spec uses `a "required" error` for both A1 and A6 but does not fix the message text. If the wording should be the same, that is a question for `/spec-review`.

### Drift

1. **The browser caps the description before trimming.** `Form:51` sets `description.setMaxLength(255)` on the untrimmed value; the comment at `Form:48-49` admits this. In a real browser this means:
   - A5's field error can never appear, because longer input is blocked or cut off when pasted, not rejected on the field as BR-005 says.
   - A pasted value of 255 characters plus surrounding spaces gets silently cut, which contradicts BR-007 ("the length of BR-005 is counted without them").
   - `Test:268` and `Test:287` call `setValue` directly to get around the cap, so the tests never see this.

   Two fixes, and the choice is yours. If the cap is wanted, the spec should describe it (`/use-case-spec UC-009`). If not, remove the client-side `setMaxLength` (`/use-case-implement UC-009 ui`).

No duplicate view, test class or stale `BR` marker found. All `UC-009 BR-00n` markers in `Form` and `View` match the current rule text. The TC-001/002/003 itineraries list UC-009, which is consistent.

### Open questions

None open or answered. The two questions on UC-009 (BR-004 and step 2) are `Resolved`, and their resolutions are already in the spec.

### Suggested status

The spec already says `Done`. This audit finds nothing against it: implementation and tests cover every unit. I did not run the build or the tests. `Tested` holds only if `./mvnw test` passes, and `Done` also depends on the acceptance protocol, which the code can't show. If the drift above is settled by changing the code, run the audit again before you rely on the status. I did not change the `**Status:**` line.

---

## What I'd do next

**The status can stay at `Done`, but one thing needs your decision first.** The `**Status:**` line in `docs/use_cases/UC-009-book-visit-for-pet.md` would not change.

- **Decide the drift (the 255-character cap in the browser).** Both sides are possible, so I won't choose for you:
  - **The cap is wanted:** run `/use-case-spec UC-009` so the spec describes it.
  - **The cap is not wanted:** run `/use-case-implement UC-009 ui` to remove `setMaxLength` from `VisitForm`. A5 and BR-007 would then work in a real browser as the spec says.
- **Close the gap (the missing `NFR-003` marker):** run `/use-case-test UC-009`.
- **Check the tests pass:** I haven't run the suite in this session, so whether it passes is unknown. I can run `./mvnw test` (needs Docker) if you want. Until it passes, `Tested`/`Done` is not confirmed by a run.

Tell me which of these to run.
