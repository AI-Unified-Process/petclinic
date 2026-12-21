## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 23/23 (1 unit n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The use case is offered through the UI only (no `**Layers:**` line), and the UI is the integration layer. Browserless `UC009BookVisitForPetTest` provides the test evidence. Because E2E scope is `Test cases only`, a missing `UC009…IT` is not a gap. There is no service or API layer (both are `–`).

Paths below are relative to `src/`. `View` = `main/java/.../visit/ui/BookVisitForPetView.java`, `Form` = `main/java/.../visit/ui/VisitForm.java`, `Repo` = `main/java/.../visit/domain/VisitRepository.java`, `T` = `test/java/.../visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                                            | Implementation                                       | Test                                                             | Verdict                                |
|----------|------------------------------------------------------------------------|------------------------------------------------------|------------------------------------------------------------------|----------------------------------------|
| Pre-1    | _None_                                                                 | —                                                    | —                                                                | n/a (the spec says "None", A2/A3 cover it) |
| Step 1   | "Add Visit" next to the pet on Owner Details                           | ViewOwnerDetailsView.java:131                        | UC005ViewOwnerDetailsTest.java:226-234, TC001VisitBookedForKnownPetIT.java:144 | Covered                                |
| Step 2   | Load owner and pet, date = today, pet name, all visits incl. future, ascending | View:94-114, Form:76                         | T:49-57, T:245-257                                               | Covered                                |
| Step 3   | Adjust date, enter description, submit                                 | Form:46-51, View:73                                  | T:59-60, T:211-213                                               | Covered                                |
| Step 4   | Trim, then validate date, non-blank and max length                     | Form:54-66                                           | T:122-130, T:262-273, T:283-293, T:303-311                       | Covered                                |
| Step 5   | Record the visit                                                       | View:119, Repo:35-44                                 | T:71-74                                                          | Covered                                |
| Step 6   | Back to Owner Details, "Your visit has been booked"                    | View:41, View:120-122                                | T:63-65                                                          | Covered                                |
| A1       | Missing description: "required" error, date kept, then continue        | Form:62, Form:91-93                                  | T:78-105                                                         | Covered                                |
| A2       | Pet unknown or of another owner: error view                            | View:97-102                                          | T:157-169 (foreign), T:172-184 (unknown)                         | Covered                                |
| A3       | Owner not found: error view                                            | View:94-95                                           | T:187-201                                                        | Covered                                |
| A4       | Cancel discards the input and returns                                  | View:76-77                                           | T:140-154                                                        | Covered                                |
| A5       | Description too long: field error, every value kept                    | Form:63-65                                           | T:261-279                                                        | Covered                                |
| A6       | Date cleared: "required" on date, description kept                     | Form:54-56                                           | T:302-318                                                        | Covered                                |
| BR-001   | Description not blank, spaces only counts as blank                     | Form:61-62                                           | rejected T:84-89, T:122-130; allowed T:59-74                     | Covered                                |
| BR-002   | Default date is today                                                  | Form:75-76                                           | T:56-57, T:71-74                                                 | Covered                                |
| BR-003   | Booking only through the owning owner                                  | View:99-102                                          | rejected T:157-169; allowed T:44-75                              | Covered                                |
| BR-004   | Date required, any date, not compared with birth date                  | Form:53-56; V1__initial_schema.sql:43                | T:204-222, T:224-241, rejected T:302-311                         | Covered                                |
| BR-005   | At most 255 characters, as a field error                               | Form:63-65; V1__initial_schema.sql:44                | rejected T:261-273; allowed (255) T:281-298                      | Covered                                |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                              | Form:91-93                                           | T:90-91, T:274-276, T:312-313                                    | Covered                                |
| BR-007   | Spaces trimmed before validation and recording (UC-003 BR-006)         | Form:59-60                                           | T:281-298, T:122-130                                             | Covered                                |
| Post-S-1 | A new visit record exists, linked to the pet                           | Repo:37-43                                           | T:71-74 (reloaded from the DB through Owner Details)             | Covered                                |
| Post-S-2 | The visit appears in the history on Owner Details                      | ViewOwnerDetailsView.java:143-151                    | T:71-74                                                          | Covered                                |
| Post-F-1 | No visit is recorded                                                   | View:118 (insert only on a valid form)               | T:114-117, T:134-136, T:150-153, T:315-317                       | Covered                                |
| NFR-003  | A pet's visits in ascending date order                                 | Repo:30-31                                           | T:36-39 and T:53 (seed is out of order), T:252-257               | Covered (see Gap 1)                    |

Every unit is covered.

### Gaps

1. **Traceability only: no UC-009 test names NFR-003.** `T:53` and `T:256` assert the ascending visit order, so the unit is covered. But neither `@UseCase` has `requirements = "NFR-003"`, which every other use case that links NFR-003 uses (for example `UC005ViewOwnerDetailsTest.java:77`, `UC008UpdatePetTest.java:558`). Add the attribute to the `@UseCase` of the tests at `T:44` and `T:243` with `/use-case-test UC-009`. This is a missing marker, not missing behaviour.

### Drift

1. The visit form shows the visit list under the heading "Previous Visits" (`View:80`), and the class Javadoc says the same (`View:33`). Step 2 asks for all recorded visits, future-dated ones included, and `T:245-257` confirms future visits appear under that heading. So the label contradicts what the step says is shown. The spec names no heading, so this is minor.
   - **If the label is wanted:** step 2 should name the heading (`/use-case-spec UC-009`).
   - **If not:** relabel it, for example "Visits" (`/use-case-implement UC-009`).

   This is your decision.

### Open questions

None are `Open` or `Answered` on UC-009. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are in the spec.

### Suggested status

The spec says `Done`. The audit supports `Tested`: implementation and tests are complete, assuming you confirm `./mvnw test` passes. I did not run it. I can't confirm `Done` from code, because acceptance comes from `/acceptance-protocol`. Nothing here contradicts the current status. Leave any change to the `**Status:**` line to the user.

---

**Next steps** (I haven't run any of these):

- **Gap 1 (NFR-003 marker):** `/use-case-test UC-009` would add `requirements = "NFR-003"` to the two `@UseCase` annotations. It doesn't change any behaviour; it just makes the traceability consistent with UC-005 and UC-008.
- **Drift ("Previous Visits" heading):** you decide which side is right.
  - If the heading should stay, run `/use-case-spec UC-009` so step 2 names it.
  - If it should change (to "Visits", say), run `/use-case-implement UC-009`.
- **Status:** the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` can stay, since nothing in the audit contradicts it. No test run has happened in this conversation, so I can't say whether the suite passes yet. Want me to run `./mvnw test`?
