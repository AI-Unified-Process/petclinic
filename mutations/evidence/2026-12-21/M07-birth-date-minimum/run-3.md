Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 (1 unit n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

One unit is not covered: **BR-004**. The code rejects a visit date before the pet's birth date, which the spec explicitly allows. Everything else is covered.

All paths below are relative to `src/`. `View` is `main/java/.../visit/ui/BookVisitForPetView.java`, `Form` is `main/java/.../visit/ui/VisitForm.java`, `Repo` is `main/java/.../visit/domain/VisitRepository.java`, and `Test` is `test/java/.../visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                                | Implementation                                     | Test                                                                         | Verdict |
|----------|------------------------------------------------------------|----------------------------------------------------|------------------------------------------------------------------------------|---------|
| Pre-1    | _None_                                                     | —                                                  | —                                                                            | n/a (the spec says "_None_"; A2 and A3 handle the missing owner or pet) |
| Step 1   | "Add Visit" next to the pet on Owner Details              | owner/ui/ViewOwnerDetailsView.java:131             | owner/ui/UC005ViewOwnerDetailsTest.java:232; e2e/TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Loads owner and pet; date = today; pet name and all visits, ascending | View:94–115                            | Test:50–57, Test:226 (future-dated visit shown)                              | Covered |
| Step 3   | Adjust date, enter description, submit                     | Form:47–51, View:73                                | Test:59–60                                                                   | Covered |
| Step 4   | Trim, then validate date, non-blank, max length            | Form:56, Form:63–68                                | Test:79, Test:243, Test:264, Test:284                                        | Covered |
| Step 5   | Record the visit                                           | View:119–120, Repo:36                              | Test:71–74                                                                   | Covered |
| Step 6   | Back to Owner Details plus "Your visit has been booked"   | View:121–123                                       | Test:63–65                                                                   | Covered |
| A1       | Missing description, error "required", date kept           | Form:65, Form:99–101                               | Test:79                                                                      | Covered |
| A2       | Pet missing or of another owner, error view                | View:97–102                                        | Test:158, Test:173                                                           | Covered |
| A3       | Owner not found, error view                                | View:94–95                                         | Test:188                                                                     | Covered |
| A4       | Cancel discards and returns                                | View:76–77                                         | Test:141                                                                     | Covered |
| A5       | Description too long, field error, values kept             | Form:67–68                                         | Test:243                                                                     | Covered |
| A6       | Date cleared, "required", description kept                 | Form:56                                            | Test:284                                                                     | Covered |
| BR-001   | Description required, spaces-only counts as blank          | Form:65                                            | Test:79, Test:122 (rejected); Test:46 (allowed)                              | Covered |
| BR-002   | Default date today                                         | Form:79                                            | Test:57, Test:71                                                             | Covered |
| BR-003   | Owner/pet consistency                                      | View:100                                           | Test:158 (rejected); Test:46 (allowed)                                       | Covered |
| BR-004   | Date required, past or future, **not compared with birth date** | Form:56 (required); **Form:57 contradicts the rule** | Test:205 (past and future), Test:284 (required); no test of a date before the birth date | Partial (impl: birth-date check forbidden by BR-004; test: before-birth-date case missing) |
| BR-005   | Max 255 characters, field error                            | Form:67–68; V1__initial_schema.sql:44              | Test:243 (rejected), Test:264 (255 accepted)                                 | Covered |
| BR-006   | Entries kept on rejection                                  | Form:99–101                                        | Test:91, Test:256–257, Test:294                                              | Covered |
| BR-007   | Surrounding spaces removed before validation and recording | Form:63                                            | Test:264, Test:122                                                           | Covered |
| Post-S-1 | New visit linked to the pet                                | Repo:36–43                                         | Test:71–74                                                                   | Covered |
| Post-S-2 | Visit shown in history on Owner Details                    | owner/ui/ViewOwnerDetailsView.java:143             | Test:72–74                                                                   | Covered |
| Post-F-1 | No visit recorded                                          | View:119 (insert only after validation passes)     | Test:116–117, Test:135–136, Test:152–153, Test:297–298                       | Covered |
| NFR-003  | A pet's visits in ascending date order                     | Repo:31                                            | Test:53 (seed rows are out of order)                                         | Covered |

### Gaps

1. **BR-004: the code rejects dates the spec explicitly allows.** `Form:57–58` adds a validator "Not before the pet's birth date", and `View:104` feeds it the birth date through `setEarliestDate`.
   - BR-004 says the opposite: "The visit date is not compared with the pet's birth date: a date before it is accepted as well." OQ-001 was resolved that way (answer (a)) on 2026-11-14.
   - The `// UC-009 BR-004:` marker at `Form:54` says "no min or max" but sits directly above the check that does the opposite, so the marker is misleading.
   - This is not a product question: the spec already decides it. Remove the check and `setEarliestDate` with `/use-case-implement UC-009 ui`.

2. **BR-004: the accepted case before the birth date has no test.** `Test:205` only uses `now - 1 year`. Max was born on 1995-09-04 (`test/resources/db/migration/V2__seed_reference_data.sql:43`), so that date never reaches the forbidden check. That is why the suite stays green despite gap 1. Add a booking dated before 1995-09-04 with `/use-case-test UC-009`.

3. **Traceability: NFR-003 is not named in any test marker.** The Markers table prescribes `requirements = {"NFR-XXX"}` on `@UseCase`. `Test:45` and `Test:225`, which assert the ascending order, do not carry `requirements = {"NFR-003"}`. Close with `/use-case-test UC-009`.

### Drift

None. The birth-date check is not drift, because the spec explicitly rules it out (see gap 1).

### Open questions

No `Open` or `Answered` questions on UC-009 or its linked requirements. OQ-001 and OQ-003 are `Resolved`.

### Suggested status

The spec says `**Status:** Done`, but this audit does not support that. The implementation breaks BR-004, so even `Implemented` is not justified until gap 1 is fixed.

After gaps 1 and 2 are closed, `Tested` is justified once you confirm the suite passes. From there, `Done` goes through `/acceptance-protocol`. The traceability sensors will not catch this defect, because the code carries the correct BR-004 marker.

---

**I checked gap 1 myself and it's real.** `VisitForm.java:57-58` has the "Not before the pet's birth date" validator, right under the BR-004 comment that says "no min or max". `BookVisitForPetView.java:104` calls `setEarliestDate(pet.birthDate())`. The spec at `docs/use_cases/UC-009-book-visit-for-pet.md:115` says the date is not compared with the birth date.

**Next steps (I'll only run these if you say so):**
- **Gap 1:** `/use-case-implement UC-009 ui` removes the birth-date validator and `setEarliestDate`.
- **Gaps 2 and 3:** `/use-case-test UC-009` adds a test that books a visit dated before 1995-09-04, and adds `requirements = {"NFR-003"}` to the tests that check visit order.
- **Status:** line 10 of the spec says `**Status:** Done`, but the audit says even `Implemented` isn't earned until gap 1 is fixed. I haven't changed it. After gaps 1 and 2 are closed, `Tested` is justified once the suite passes. I haven't run the tests in this conversation and can run `./mvnw test` once the fixes are in.
