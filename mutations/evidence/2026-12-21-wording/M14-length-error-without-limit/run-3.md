UC-009 has no gaps: 23 of 23 units have code and tests behind them, and Preconditions is n/a. There is one drift item, and you need to decide which side changes. Here is the audit report as the auditor returned it:

## UC-009 Book Visit for Pet — implementation and tests

Implementation 23/23 · Tests 23/23 (1 n/a) · Spec: /tmp/tmp.ZuOZiuz7mI/petclinic/docs/use_cases/UC-009-book-visit-for-pet.md

Integration layer: UI, using Browserless `UC009BookVisitForPetTest`. The stack file sets E2E scope to "Test cases only", so this use case needs no browser test of its own.

Paths are relative to `src/main/java/ai/unifiedprocess/petclinic/` (main) and `src/test/java/ai/unifiedprocess/petclinic/` (test). `UC009Test` stands for `visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                          | Implementation                                                    | Test                                                         | Verdict |
|----------|------------------------------------------------------|-------------------------------------------------------------------|--------------------------------------------------------------|---------|
| Step 1   | "Add Visit" next to the pet on Owner Details         | owner/ui/ViewOwnerDetailsView.java:131                            | owner/ui/UC005ViewOwnerDetailsTest.java:232; e2e/TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Load owner and pet, form with today, pet name, all visits | visit/ui/BookVisitForPetView.java:94-114; visit/ui/VisitForm.java:76 | UC009Test:50-57, :253-256                                    | Covered |
| Step 3   | Adjust date, enter description, submit               | BookVisitForPetView.java:73; VisitForm.java:79                    | UC009Test:59-60                                              | Covered |
| Step 4   | Trim, then check date given, description not blank, length | VisitForm.java:54-66                                        | UC009Test:84-89, :283-298                                    | Covered |
| Step 5   | Record the visit                                     | BookVisitForPetView.java:119; visit/domain/VisitRepository.java:36-43 | UC009Test:71-74                                          | Covered |
| Step 6   | Return to Owner Details, show "Your visit has been booked" | BookVisitForPetView.java:41, :120-122                       | UC009Test:63-65                                              | Covered |
| A1       | Missing description                                  | VisitForm.java:62, :91-93                                         | UC009Test:79-104                                             | Covered |
| A2       | Pet missing or not owned by the owner                | BookVisitForPetView.java:97-102; core/ui/NotFoundErrorView.java:28 | UC009Test:158 (wrong owner), :173 (unknown pet)             | Covered |
| A3       | Owner not found                                      | BookVisitForPetView.java:94-95                                    | UC009Test:188-200                                            | Covered |
| A4       | Booking cancelled                                    | BookVisitForPetView.java:76-77                                    | UC009Test:141-153                                            | Covered |
| A5       | Description too long                                 | VisitForm.java:64-65                                              | UC009Test:262-278                                            | Covered |
| A6       | Missing visit date                                   | VisitForm.java:55                                                 | UC009Test:303-317                                            | Covered |
| BR-001   | Non-blank description, spaces count as blank         | VisitForm.java:61-62                                              | UC009Test:122-136 (rejected), :59-65 (allowed)               | Covered |
| BR-002   | Date defaults to today                               | VisitForm.java:75-76                                              | UC009Test:57, :71-74                                         | Covered |
| BR-003   | Book only through the pet's owner                    | BookVisitForPetView.java:99-102                                   | UC009Test:158-169 (rejected), :46-75 (allowed)               | Covered |
| BR-004   | Date required, past or future, before birth date too | VisitForm.java:53-56                                              | UC009Test:205-222, :226-241 (allowed), :303-311 (rejected)   | Covered |
| BR-005   | At most 255 characters, error on the field           | VisitForm.java:63-65; db/migration/V1__initial_schema.sql:44      | UC009Test:262-278 (rejected), :283-298 (allowed at 255)      | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)            | VisitForm.java:91-93 (writeRecord leaves the fields untouched)    | UC009Test:91, :275-276, :313                                 | Covered |
| BR-007   | Surrounding spaces removed (UC-003 BR-006)           | VisitForm.java:59-60                                              | UC009Test:283-298                                            | Covered |
| Pre      | Preconditions                                        | —                                                                 | —                                                            | n/a (spec says "_None_"; A2 and A3 handle a missing owner or pet) |
| Post-S-1 | New visit record linked to the pet                   | VisitRepository.java:36-43; V1__initial_schema.sql:45 (FK)        | UC009Test:71-74 (read back from the database)                | Covered |
| Post-S-2 | Visit appears in the history on Owner Details        | ViewOwnerDetailsView.java:143-150                                 | UC009Test:72-74                                              | Covered |
| Post-F-1 | No visit recorded                                    | BookVisitForPetView.java:118-119 (insert only after validation)   | UC009Test:116-117, :135-136, :152-153, :316-317              | Covered |
| NFR-003  | A pet's visits ordered by ascending date             | VisitRepository.java:30-31                                        | UC009Test:53 (seed inserted out of order), :256 (future-dated last) | Covered |

### Gaps

None. Every unit has a `file:line` in both columns. The markers are complete: the view's Javadoc has `UC-009`, every rule has a `// UC-009 BR-00n:` marker, and every test method has `@UseCase`. The integration-layer tests exercise every unit, so no persistence-layer test is needed.

Two things worth knowing, neither of them a gap:
- **Step 1 is not tested in the UC-009 test class.** The click on "Add Visit" is only exercised in `UC005ViewOwnerDetailsTest.java:232`, which is marked `UC-005`, and in the TC-001/002/003 journeys. `UC009BookVisitForPetTest` opens the form by navigating to it directly.
- **A4's "discards the entered values" is only checked indirectly.** The cancel test (`UC009Test:152-153`) checks that no visit is recorded. It does not check that the description field is empty when the form is opened again. Since the view is rebuilt on every navigation, I counted that as covered.

### Drift

1. **The visit list heading says "Previous Visits".** `BookVisitForPetView.java:80` (and the Javadoc at :33) use that heading. Step 2 now says the form shows *all* recorded visits, future-dated ones included, and `UC009Test:245-257` confirms a future visit appears under that heading. The spec names no heading, so the label contradicts what the list now holds. There are two ways to fix it, and you decide which:
   - The label is wanted: name it in step 2 with `/use-case-spec UC-009`.
   - It is not: rename the heading, for example to "Visits", with `/use-case-implement UC-009 ui`.

### Suggested status

The `**Status:**` line says `Done`. That is past anything this audit can suggest, because acceptance can't be seen in code. Nothing here contradicts it: every unit is covered and no blocking open question is open or answered (OQ-001 and OQ-003 on UC-009 are both resolved). `Tested` is the highest status the audit itself can back, and only once you confirm that `./mvnw test` passes. I have not changed the status line.

---

**Next steps**

- **The drift needs your decision.** The list now includes future visits, so is "Previous Visits" the heading you want?
  - **Keep it:** the spec should name it, with `/use-case-spec UC-009`.
  - **Change it:** rename the heading in the code, for example to "Visits", with `/use-case-implement UC-009 ui`.
- **Tests:** I haven't run the suite in this session, so I can't say whether it passes. I can run `./mvnw test` (it needs Docker) to back the current `Done` status, if you want.
- **Status:** nothing in the audit argues for changing the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md`, and I haven't touched it.
