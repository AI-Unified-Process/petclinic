The coverage audit of UC-009 is below, exactly as the auditor returned it. In short: one unit, A5, is only partly covered, so the spec's `Status: Done` isn't supported until it's fixed.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

UC-009 has no `**Layers:**` line, so it's tested in the UI layer, the first row of the Integration layer table (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only`, so a missing use-case browser test is not a gap. The TC-001 journey still counts as evidence where it exercises a unit. All paths below are relative to `src/main/java/ai/unifiedprocess/petclinic/` for code and `src/test/java/ai/unifiedprocess/petclinic/` for tests.

| Unit     | Description                                                      | Implementation                                                     | Test                                                                 | Verdict                                       |
|----------|------------------------------------------------------------------|--------------------------------------------------------------------|----------------------------------------------------------------------|-----------------------------------------------|
| Pre-1    | _None_                                                           | —                                                                  | —                                                                    | n/a (spec says "None")                        |
| Step 1   | "Add Visit" next to the pet on Owner Details                     | owner/ui/ViewOwnerDetailsView.java:131-132                         | e2e/TC001VisitBookedForKnownPetIT.java:144                           | Covered                                       |
| Step 2   | Load owner and pet; form with today's date, pet name, all visits | visit/ui/BookVisitForPetView.java:94-114, visit/ui/VisitForm.java:76 | visit/ui/UC009BookVisitForPetTest.java:50-57, :253-257              | Covered                                       |
| Step 3   | Adjust date, enter description, submit                           | BookVisitForPetView.java:73, VisitForm.java:46-51                  | UC009BookVisitForPetTest.java:59-60                                  | Covered                                       |
| Step 4   | Trim, then validate date, non-blank and length                   | VisitForm.java:54-66                                               | UC009BookVisitForPetTest.java:84-89, :283-298, :303-311              | Covered                                       |
| Step 5   | Record the visit                                                 | BookVisitForPetView.java:119, visit/domain/VisitRepository.java:36-43 | UC009BookVisitForPetTest.java:71-74                               | Covered                                       |
| Step 6   | Return to Owner Details with "Your visit has been booked"        | BookVisitForPetView.java:41, :120-122                              | UC009BookVisitForPetTest.java:63-65                                  | Covered                                       |
| A1       | Missing description                                              | VisitForm.java:62, :91-93                                          | UC009BookVisitForPetTest.java:79-105, :122-132                       | Covered                                       |
| A2       | Pet missing or not owned by owner                                | BookVisitForPetView.java:97-102                                    | UC009BookVisitForPetTest.java:158-169, :174-184                      | Covered                                       |
| A3       | Owner not found                                                  | BookVisitForPetView.java:94-95                                     | UC009BookVisitForPetTest.java:188-201                                | Covered                                       |
| A4       | Booking cancelled                                                | BookVisitForPetView.java:76-77                                     | UC009BookVisitForPetTest.java:141-154                                | Covered                                       |
| A5       | Description too long, error states the maximum length            | VisitForm.java:64-65                                               | UC009BookVisitForPetTest.java:262-279                                | Partial (message lacks the maximum length)    |
| A6       | Missing visit date                                               | VisitForm.java:54-56                                               | UC009BookVisitForPetTest.java:303-318                                | Covered                                       |
| BR-001   | Description required, spaces only counts as blank                | VisitForm.java:60-62                                               | allowed :59-60; rejected :84-89, :124-130                            | Covered                                       |
| BR-002   | Default date is today                                            | VisitForm.java:75-76                                               | UC009BookVisitForPetTest.java:57, :71-74                             | Covered                                       |
| BR-003   | Owner/pet consistency                                            | BookVisitForPetView.java:99-102                                    | allowed :47-74; rejected :158-169                                    | Covered                                       |
| BR-004   | Date required, any date accepted, even before birth              | VisitForm.java:53-56 (no min/max)                                  | :205-222, :226-241; rejected :303-311                                | Covered                                       |
| BR-005   | At most 255 characters, error shown on the field                 | VisitForm.java:63-65, V1__initial_schema.sql:44                    | allowed :283-298; rejected :262-273                                  | Covered                                       |
| BR-006   | Entries kept after a rejected submit                             | VisitForm.java:88-93                                               | UC009BookVisitForPetTest.java:91, :275-276, :313                     | Covered                                       |
| BR-007   | Surrounding spaces removed before validation and save            | VisitForm.java:59-60                                               | UC009BookVisitForPetTest.java:283-298                                | Covered                                       |
| Post-S-1 | New visit record linked to the pet                               | VisitRepository.java:37-40                                         | UC009BookVisitForPetTest.java:71-74                                  | Covered                                       |
| Post-S-2 | Visit appears in history on Owner Details                        | (UC-005 view) VisitRepository.java:26-32                           | UC009BookVisitForPetTest.java:72-74                                  | Covered                                       |
| Post-F-1 | No visit is recorded                                             | BookVisitForPetView.java:118 (insert only when validation passes)  | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317  | Covered                                       |
| NFR-003  | A pet's visits sorted by ascending date                          | VisitRepository.java:30-31                                         | UC009BookVisitForPetTest.java:53, :256                               | Covered                                       |

### Gaps

1. **A5: the error message doesn't state the maximum length.** A5 step 1 requires "an error on the description field stating the maximum length". `VisitForm.java:65` uses `"Description is too long"`, which does not mention 255. The sibling forms do state it: `OwnerForm.java:99` and `PetForm.java:76` use `"At most " + n + " characters"`. Close with `/use-case-implement UC-009 ui`.
2. **The A5 test asserts the wrong message.** `UC009BookVisitForPetTest.java:273` asserts exactly `"Description is too long"`, so it confirms the deviation instead of catching it. Once the message is fixed, the assertion has to check for the maximum length. Close with `/use-case-test UC-009`.

No traceability gaps: the view Javadoc marker, all the `// UC-009 BR-00x:` markers (BR-001 to BR-007), the view and test class names, and `@UseCase` on every test method are present. The Markers table has no rows for `jooq-persistence-test`, but that's expected because it is a test skill below the integration layer.

### Drift

1. **The "Previous Visits" heading** (`BookVisitForPetView.java:80`, also in the class Javadoc at :33) labels a list that step 2 says includes all recorded visits, future-dated ones too. The test at :245-258 shows future visits do appear under it, so this is a label/spec mismatch, not missing behaviour. There are two fixes:
   - If the label is wanted, step 2 should name it (`/use-case-spec UC-009`).
   - If it isn't, the heading should be renamed, for example to "Visits" (`/use-case-implement UC-009 ui`).

   That choice is yours.

No other drift found. No parallel view or test class, no stale `@UseCase` scenarios, and every BR marker matches a current rule.

### Open questions

None open or answered on UC-009. OQ-001 (BR-004) and OQ-003 (step 2) are both `Resolved`, and the spec contains their answers.

### Suggested status

The spec says `Done`, but one unit (A5) is `Partial` in both the code and the test, so this audit doesn't support `Implemented` or above. Until A5 is fixed, the status this audit supports is `Approved`. After the message states the maximum length and the A5 test asserts it, `Tested` is justified once you confirm the suite passes. I did not run it. From there, `Done` needs `/acceptance-protocol` again. I haven't changed the `**Status:**` line; that's up to you.

---

**What to do next:**

1. **Fix the A5 gaps:**
   - `/use-case-implement UC-009 ui` changes the message in `VisitForm.java:65` so it states the 255-character limit.
   - `/use-case-test UC-009` then changes the assertion at `UC009BookVisitForPetTest.java:273` to check for that limit.

   Want me to run them?
2. **Decide on the "Previous Visits" heading:**
   - If the heading is right, `/use-case-spec UC-009` adds that label to step 2 of the spec.
   - If the spec is right, `/use-case-implement UC-009 ui` renames the heading, for example to "Visits".
3. **Status:** the audit suggests moving the `**Status:**` line in `docs/use_cases/UC-009-book-visit-for-pet.md` from `Done` back to `Approved` until A5 is fixed. I haven't changed it.
4. **Tests:** I haven't run the test suite in this conversation, so whether it passes is unknown. Before any `Tested` status, I can run `./mvnw test` (and `./mvnw verify` for TC-001) if you want.
