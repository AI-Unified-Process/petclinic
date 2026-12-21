## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 23/23 (1 unit n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

Every unit is covered in both columns. There is one drift item: the browser caps the description at 255 characters, which the spec does not describe.

Integration layer: UI (Browserless `UC009BookVisitForPetTest`), because UC-009 has no `**Layers:**` line. The E2E scope is `Test cases only`, so UC-009 needs no browser test of its own. Paths below are relative to `src/main/java/ai/unifiedprocess/petclinic/` and `src/test/java/ai/unifiedprocess/petclinic/`.

| Unit     | Description                                          | Implementation                                              | Test                                                                                   | Verdict |
|----------|------------------------------------------------------|-------------------------------------------------------------|----------------------------------------------------------------------------------------|---------|
| Pre-1    | _None_                                               | —                                                           | —                                                                                      | n/a (spec says "None"; A2/A3 handle resolution) |
| Step 1   | "Add Visit" next to the pet on Owner Details         | owner/ui/ViewOwnerDetailsView.java:131                      | owner/ui/UC005ViewOwnerDetailsTest.java:226; e2e/TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Load owner+pet; date = today; pet name + all visits  | visit/ui/BookVisitForPetView.java:85-114; VisitForm.java:76 | UC009BookVisitForPetTest.java:50-57, :245-257                                          | Covered |
| Step 3   | Adjust date, enter description, submit               | VisitForm.java:46-51; BookVisitForPetView.java:73           | UC009BookVisitForPetTest.java:59-60, :211-213                                          | Covered |
| Step 4   | Trim, then validate date / non-blank / max length    | VisitForm.java:54-66                                        | UC009BookVisitForPetTest.java:84-89, :283-293, :303-311                                | Covered |
| Step 5   | Record the visit for the pet                         | BookVisitForPetView.java:119; visit/domain/VisitRepository.java:36 | UC009BookVisitForPetTest.java:71-74                                             | Covered |
| Step 6   | Return to Owner Details + "Your visit has been booked" | BookVisitForPetView.java:41, :120-122                     | UC009BookVisitForPetTest.java:63-65                                                    | Covered |
| A1       | Missing description: "required", date kept, continue | VisitForm.java:62, :91-93                                   | UC009BookVisitForPetTest.java:79-105                                                   | Covered |
| A2       | Pet unknown or not owned: error view                 | BookVisitForPetView.java:97-102                             | UC009BookVisitForPetTest.java:158-169, :173-184                                        | Covered |
| A3       | Owner not found: error view                          | BookVisitForPetView.java:94-95                              | UC009BookVisitForPetTest.java:188-201                                                  | Covered |
| A4       | Cancel: discard and return to Owner Details          | BookVisitForPetView.java:76-77                              | UC009BookVisitForPetTest.java:141-154                                                  | Covered |
| A5       | Description too long: field error, all values kept   | VisitForm.java:64-65, :91-93                                | UC009BookVisitForPetTest.java:262-279                                                  | Covered |
| A6       | Date cleared: "required" on date, description kept   | VisitForm.java:54-56                                        | UC009BookVisitForPetTest.java:303-318                                                  | Covered |
| BR-001   | Description required, only spaces counts as blank    | VisitForm.java:61-62                                        | UC009BookVisitForPetTest.java:122-137 (rejected), :46-75 (allowed)                     | Covered |
| BR-002   | Unchanged date is recorded as today                  | VisitForm.java:75-76                                        | UC009BookVisitForPetTest.java:57, :71-74                                               | Covered |
| BR-003   | Book only through the owning owner                   | BookVisitForPetView.java:99-102                             | UC009BookVisitForPetTest.java:158-169 (rejected), :46 (allowed)                        | Covered |
| BR-004   | Date required; past, future, before birth accepted   | VisitForm.java:53-56                                        | UC009BookVisitForPetTest.java:205-222, :226-241, :303-311                              | Covered |
| BR-005   | At most 255 chars, rejected on the field             | VisitForm.java:63-65; V1__initial_schema.sql:44             | UC009BookVisitForPetTest.java:262-279 (rejected), :283-299 (255 allowed)               | Covered |
| BR-006   | Entries kept on rejection (cites UC-003 BR-005)      | VisitForm.java:91-93                                        | UC009BookVisitForPetTest.java:90-91, :274-276, :312-313                                | Covered |
| BR-007   | Trim before validating and recording (cites UC-003 BR-006) | VisitForm.java:59-60                                  | UC009BookVisitForPetTest.java:283-299, :122-130                                        | Covered |
| Post-S-1 | New visit record linked to the pet                   | VisitRepository.java:37-43; VisitForm.java:90               | UC009BookVisitForPetTest.java:71-74                                                    | Covered |
| Post-S-2 | Visit appears in history on Owner Details            | owner/ui/ViewOwnerDetailsView.java:143-149                  | UC009BookVisitForPetTest.java:72-74                                                    | Covered |
| Post-F-1 | No visit is recorded                                 | BookVisitForPetView.java:118 (insert only on valid form)    | UC009BookVisitForPetTest.java:114-117, :134-136, :150-153, :315-317                    | Covered |
| NFR-003  | A pet's visits in ascending date order               | VisitRepository.java:30-31                                  | UC009BookVisitForPetTest.java:36-39, :53 (seed V2:51-52 is out of order), :252-257     | Covered |

### Gaps

UC-009 has no coverage gaps. One traceability note about the stack file, not about this use case:

1. **The Migration layer has no row in the Markers table.** `docs/architecture/stack.md` lists Flyway (`flyway-schema`) in the Layers table, and that skill has run (`V1__initial_schema.sql`), but the Markers table has no Migration row. Only the generic "All" row covers markers in migrations. Rerun `flyway-schema` so it writes its own rows. This does not affect any UC-009 verdict.

### Drift

1. **The browser caps the description at 255 characters, which the spec does not describe** (`VisitForm.java:48-51`, `description.setMaxLength(DESCRIPTION_LENGTH)`). Two spec rules don't hold in a real browser:
   - **BR-005 / A5:** the spec says a longer description is "rejected on the description field". In the browser it can't be entered at all, and pasted text is cut off without any message.
   - **BR-007:** the spec says length is counted without surrounding spaces. The browser counts the raw input, spaces included. So "  " plus 255 characters, which the test at `UC009BookVisitForPetTest.java:283-299` accepts, cannot be typed. A paste loses its last characters instead.

   The tests bypass the cap on purpose (comments at `:267` and `:286`), so the server-side checks pass, but the user never gets the behaviour the spec describes. There are two possible fixes:
   - **The cap is wanted:** BR-005 and A5 need to describe it (`/use-case-spec UC-009`).
   - **It is not wanted:** remove `setMaxLength` so the field error from `VisitForm.java:64` is what the user sees (`/use-case-implement UC-009`).

   You decide which.

### Open questions

No `Open` or `Answered` questions apply to UC-009. OQ-001 and OQ-003 are `Resolved`, and their answers are already in BR-004 and step 2.

### Suggested status

The file currently says `**Status:** Done`. The highest status this audit can back is `Tested`: implementation and tests are complete, but I did not run the suite, so that depends on you confirming `./mvnw test` passes. `Done` depends on acceptance, which code doesn't show (`/acceptance-protocol`). The audit is no reason to lower it, but the drift item above should be decided first, because it touches BR-005, BR-007 and A5. I have not changed the status line.

---

**What you need to decide:**

- **The 255-character cap (drift):** should the browser block a description longer than 255 characters?
  - **Yes, keep the cap:** I'll run `/use-case-spec UC-009` so BR-005, BR-007 and A5 describe it.
  - **No:** I'll run `/use-case-implement UC-009` to remove `setMaxLength`. Users then get the field error the spec describes.
- **Status:** the audit gives no reason to change `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md`. Its `Tested` part depends on a passing test run, and I haven't run the tests in this session. Want me to run `./mvnw test`? It needs Docker.
- **Stack file (not a UC-009 issue):** `docs/architecture/stack.md` has no Markers row for the Migration layer. Rerunning `/flyway-schema` adds it. Want me to run it?
