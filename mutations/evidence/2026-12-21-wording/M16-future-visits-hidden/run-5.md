Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

I counted 24 units. `Pre-1` is `n/a` and isn't scored, which leaves 23. The integration layer is UI (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only` (ADR-006), so the missing `UC009…IT` is not a gap.

| Unit     | Description                                                   | Implementation                                          | Test                                                                            | Verdict |
|----------|---------------------------------------------------------------|---------------------------------------------------------|---------------------------------------------------------------------------------|---------|
| Pre-1    | _None_                                                        | —                                                       | —                                                                               | n/a (the spec writes the precondition as `_None — …_`) |
| Step 1   | "Add Visit" next to the pet on Owner Details                  | ViewOwnerDetailsView.java:131                           | UC005ViewOwnerDetailsTest.java:232; TC001VisitBookedForKnownPetIT.java:144      | Covered |
| Step 2   | Load owner/pet, date = today, pet name, **all** visits including future ones, in UC-005 BR-001 order | BookVisitForPetView.java:96–119 | UC009BookVisitForPetTest.java:50–56, 244–254                  | Partial (future visits are filtered out, and a test asserts that they are) |
| Step 3   | Adjust date, enter description, submit                        | VisitForm.java:46–51; BookVisitForPetView.java:75       | UC009BookVisitForPetTest.java:58–59                                             | Covered |
| Step 4   | Trim, then validate date given, description non-blank and ≤ max | VisitForm.java:54–66                                    | UC009BookVisitForPetTest.java:121, 259, 280, 300                                | Covered |
| Step 5   | Record the visit                                              | BookVisitForPetView.java:124; VisitRepository.java:36–44 | UC009BookVisitForPetTest.java:70–73                                             | Covered |
| Step 6   | Back to Owner Details plus "Your visit has been booked"       | BookVisitForPetView.java:125–127                        | UC009BookVisitForPetTest.java:62–64                                             | Covered |
| A1       | Missing description                                           | VisitForm.java:62; BookVisitForPetView.java:123         | UC009BookVisitForPetTest.java:78–103                                            | Covered |
| A2       | Pet missing or not owned by the owner                         | BookVisitForPetView.java:99–104                         | UC009BookVisitForPetTest.java:157–167, 172–183                                  | Covered |
| A3       | Owner not found                                               | BookVisitForPetView.java:96–97                          | UC009BookVisitForPetTest.java:186–200                                           | Covered |
| A4       | Booking cancelled                                             | BookVisitForPetView.java:78–79                          | UC009BookVisitForPetTest.java:140–153                                           | Covered |
| A5       | Description too long                                          | VisitForm.java:64–65                                    | UC009BookVisitForPetTest.java:259–276                                           | Covered |
| A6       | Missing visit date                                            | VisitForm.java:54–56                                    | UC009BookVisitForPetTest.java:300–315                                           | Covered |
| BR-001   | Description required, spaces-only counts as blank             | VisitForm.java:61–62                                    | rejected :121–135, :78; allowed :58–73                                          | Covered |
| BR-002   | Default date today                                            | VisitForm.java:75–76                                    | UC009BookVisitForPetTest.java:56, 70                                            | Covered |
| BR-003   | Owner/pet consistency                                         | BookVisitForPetView.java:101–104                        | rejected :157–167; allowed :45–73                                               | Covered |
| BR-004   | Date required; past, future and before birth all accepted     | VisitForm.java:53–56                                    | allowed :204–221, :225–240; rejected :300–308                                   | Covered |
| BR-005   | Description ≤ 255 chars, error on the field                   | VisitForm.java:63–65                                    | rejected :259–270; allowed at 255 :280–290                                      | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                     | VisitForm.java:89–93 (Binder `writeRecord`)             | UC009BookVisitForPetTest.java:90, 272–273, 310                                  | Covered |
| BR-007   | Surrounding spaces removed (UC-003 BR-006)                    | VisitForm.java:59–60                                    | UC009BookVisitForPetTest.java:280–295                                           | Covered |
| Post-S-1 | New visit record linked to the pet                            | VisitRepository.java:37–43                              | UC009BookVisitForPetTest.java:70–73                                             | Covered |
| Post-S-2 | Visit appears in history on Owner Details                     | ViewOwnerDetailsView (via VisitRepository.java:26–32)   | UC009BookVisitForPetTest.java:71–73                                             | Covered |
| Post-F-1 | No visit recorded                                             | BookVisitForPetView.java:123 (insert only on a valid read) | UC009BookVisitForPetTest.java:115–116, 134–135, 151–152, 313–314             | Covered |
| NFR-003  | A pet's visits by ascending date                              | VisitRepository.java:30–31                              | UC009BookVisitForPetTest.java:52 (seed data out of order)                       | Covered |

### Gaps

1. **Step 2: the visit form hides future visits.** Step 2 says to show "all of its recorded visits, those dated in the future included". `BookVisitForPetView.java:109–112` filters with `!v.visitDate().isAfter(today)`, so a booked appointment never appears. The H3 heading "Previous Visits" (`:82`) and the class Javadoc (`:34–36`, "previous visits") still describe the old behaviour. Close with `/use-case-implement UC-009 ui`.
2. **Step 2: a test asserts the opposite of the spec.** `visitFormListsTheRecordedVisits` (`UC009BookVisitForPetTest.java:244–254`) books a visit two months ahead. It then asserts the form shows only the two seeded visits, which proves the future visit is *missing*. The method name and its comment ("the recorded visits are shown") claim the opposite of what it checks. It has to assert that the future visit is listed last, after the seeded ones. Close with `/use-case-test UC-009`.
3. **Traceability note (layer skill, not UC-009).** The Markers table has no rows for the Migration layer (`flyway-schema`). The only rows that apply to it are the generic `All` rows. No business rule of UC-009 is enforced in a migration, so nothing in this audit depended on those rows.

### Drift

None beyond Step 2. The future-visit filter and the test that pins it down are leftovers of an earlier "previous visits" wording, which OQ-003 also mentioned. They are reported as the Step 2 gap above, not as separate drift, because the current specification asks for this behaviour explicitly.

### Open questions

None are `Open` or `Answered` on UC-009. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are in the specification.

### Suggested status

The current `**Status:** Done` is not justified: the implementation of Step 2 is incomplete, and the test suite asserts the wrong behaviour. `Approved` is the value that matches the evidence. Once gaps 1 and 2 are closed and you confirm the suite passes, `Tested` is justified, and `/acceptance-protocol` decides `Done` after that. I did not run any build or tests, and I did not change the `**Status:**` line. That decision is yours.

---

**Next steps.** I haven't changed any files, including the `**Status:**` line.

- **Gap 1 (code):** `/use-case-implement UC-009 ui` would remove the future-date filter in `BookVisitForPetView.java:109–112`. It would also update the "Previous Visits" heading and the Javadoc.
- **Gap 2 (test):** `/use-case-test UC-009` would rewrite `visitFormListsTheRecordedVisits` so it asserts that the future visit is listed last.
- **Gap 3:** this is about the Markers table in `docs/architecture/stack.md`, not about UC-009. Running `aiup-flyway:flyway-schema` again would add the missing Migration-layer rows. It changes nothing in this audit.
- **Status:** the report suggests moving the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` back to `Approved` until gaps 1 and 2 are closed. Before any later move to `Tested`, the suite needs a green run. No tests have been run in this conversation. Once the gaps are fixed, I can run `./mvnw test` if you'd like.

Which of these should I run?
