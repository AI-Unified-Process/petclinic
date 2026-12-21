Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
UC-009 says `Done`, but the audit found that the visit form rejects a description one character too early: the limit in the code is 254, while the spec allows 255.

## UC-009 Book Visit for Pet — implementation and tests

Implementation 20/23 · Tests 20/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The spec's status is `Done`, but the code doesn't support it. The form caps the description at **254** characters, while BR-005, the entity model and the database all say **255**. The tests miss this because they take the limit from the same wrong constant.

Integration layer: UI (Browserless `UC009BookVisitForPetTest`). E2E scope is `Test cases only` (ADR-006), so having no `UC009…IT` is not a gap.

| Unit     | Description                                      | Implementation                                         | Test                                                              | Verdict                                       |
|----------|--------------------------------------------------|--------------------------------------------------------|-------------------------------------------------------------------|-----------------------------------------------|
| Pre      | _None_                                           | —                                                      | —                                                                 | n/a (spec says none; A2/A3 cover resolution)  |
| Step 1   | "Add Visit" next to the pet on Owner Details     | ViewOwnerDetailsView.java:131                          | UC005ViewOwnerDetailsTest.java:226; TC001VisitBookedForKnownPetIT.java:144 | Covered                              |
| Step 2   | Load owner/pet, today's date, pet name, all visits incl. future, UC-005 BR-001 order | BookVisitForPetView.java:94-114; VisitForm.java:76 | UC009BookVisitForPetTest.java:50-57, :245                          | Covered                                       |
| Step 3   | Adjust date, enter description, submit           | VisitForm.java:54-66; BookVisitForPetView.java:73      | UC009BookVisitForPetTest.java:59-60                               | Covered                                       |
| Step 4   | Trim, then validate date, non-blank, max length  | VisitForm.java:54-66                                   | UC009BookVisitForPetTest.java:122, :262, :283, :303               | Partial (length limit is 254, not 255; see gap 1) |
| Step 5   | Record the visit for the pet                     | BookVisitForPetView.java:119; VisitRepository.java:36-44 | UC009BookVisitForPetTest.java:71-74                             | Covered                                       |
| Step 6   | Back to Owner Details + "Your visit has been booked" | BookVisitForPetView.java:120-122                   | UC009BookVisitForPetTest.java:63-65                               | Covered                                       |
| A1       | Missing description                              | VisitForm.java:62; BookVisitForPetView.java:118        | UC009BookVisitForPetTest.java:79-105                              | Covered                                       |
| A2       | Pet missing or not owned by owner → error view   | BookVisitForPetView.java:97-102                        | UC009BookVisitForPetTest.java:158, :173                           | Covered                                       |
| A3       | Owner not found → error view                     | BookVisitForPetView.java:94-95                         | UC009BookVisitForPetTest.java:188                                 | Covered                                       |
| A4       | Cancel → discard, back to Owner Details          | BookVisitForPetView.java:76-77                         | UC009BookVisitForPetTest.java:141-154                             | Covered                                       |
| A5       | Description too long → field error stating max   | VisitForm.java:63-65                                   | UC009BookVisitForPetTest.java:262-279                             | Partial (fires at 255 chars and says "At most 254 characters"; see gap 1) |
| A6       | Missing visit date                               | VisitForm.java:54-56                                   | UC009BookVisitForPetTest.java:303-318                             | Covered                                       |
| BR-001   | Description required, spaces-only is blank       | VisitForm.java:60-62                                   | UC009BookVisitForPetTest.java:79 (rejected), :122 (spaces), :46 (allowed) | Covered                               |
| BR-002   | Default date is today                            | VisitForm.java:76                                      | UC009BookVisitForPetTest.java:57, :71                             | Covered                                       |
| BR-003   | Owner/pet consistency                            | BookVisitForPetView.java:99-102                        | UC009BookVisitForPetTest.java:158 (rejected), :46 (allowed)       | Covered                                       |
| BR-004   | Date required; past, future, before birth all accepted | VisitForm.java:53-56                             | UC009BookVisitForPetTest.java:205, :226, :303                     | Covered                                       |
| BR-005   | Description at most 255 characters, field error  | VisitForm.java:37 (`= 254`), :51, :63-65               | UC009BookVisitForPetTest.java:262, :283 (both use the constant)   | Partial (wrong limit in code; tests can't detect it) |
| BR-006   | Entries kept on rejection (UC-003 BR-005)        | VisitForm.java:91-93                                   | UC009BookVisitForPetTest.java:91, :275-276, :313                  | Covered                                       |
| BR-007   | Surrounding spaces removed before validation/recording | VisitForm.java:59-60                             | UC009BookVisitForPetTest.java:283-298, :122                       | Covered                                       |
| Post-S-1 | Visit record exists, linked to the pet           | VisitRepository.java:36-44                             | UC009BookVisitForPetTest.java:71-74                               | Covered                                       |
| Post-S-2 | Visit appears in history on Owner Details        | ViewOwnerDetailsView.java:143-151                      | UC009BookVisitForPetTest.java:72-74                               | Covered                                       |
| Post-F-1 | No visit recorded                                | BookVisitForPetView.java:118 (insert only on valid)    | UC009BookVisitForPetTest.java:116-117, :135-136, :153, :316-317   | Covered                                       |
| NFR-003  | Visits ordered by ascending date                 | VisitRepository.java:30-31                             | UC009BookVisitForPetTest.java:53 (seed inserted out of order), :256 | Covered (no `requirements` marker; see gap 2) |

### Gaps

1. **BR-005 limit is 254 instead of 255.** `VisitForm.java:37` sets `DESCRIPTION_LENGTH = 254`, but its own Javadoc says it follows `VISIT.description` in `docs/entity_model.md`. That is 255 there (line 63) and `VARCHAR(255)` in `V1__initial_schema.sql:44`.
   - **Effect:** a valid 255-character description is rejected. A5 fires one character early, its error text names the wrong maximum, and `setMaxLength` at `VisitForm.java:51` stops the browser at 254.
   - **Tests:** they take both the boundary and the expected message from the constant, so they pass at any value. Nothing asserts that 255 is accepted and 256 rejected. The comment at `UC009BookVisitForPetTest.java:290` ("the 255 remaining characters") doesn't match its own 254-character string.
   - **Fix:** `/use-case-implement UC-009` for the constant, then `/use-case-test UC-009` to pin the boundary to the spec's literal 255.
2. **NFR-003 has no requirement marker.** The ordering is asserted (`UC009BookVisitForPetTest.java:53`, `:256`), but no `UC-009` test method carries `requirements = "NFR-003"`, though the Markers table expects it and UC-005 does it (`UC005ViewOwnerDetailsTest.java:64`). This is a traceability gap, not missing behaviour. Close with `/use-case-test UC-009`.

### Drift

None found. The "(none)" placeholder for a pet with no visits (`BookVisitForPetView.java:109`) is presentation within step 2, not a new flow.

### Open questions

None open or answered on UC-009. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are in the specification.

### Suggested status

`Done` is not supported by the code: the implementation doesn't realize BR-005 as specified, so `Implemented` isn't justified either. This audit would put the use case at `Approved` until gap 1 is closed. After that, `Tested` becomes justified once gap 2 is closed and you confirm the suite (`./mvnw test`) passes. `Done` then goes through `/acceptance-protocol`. The auditor didn't change the `**Status:**` line and didn't run any build or test.

---

I checked gap 1 myself and it holds:
- `VisitForm.java:37` sets `DESCRIPTION_LENGTH = 254`.
- `V1__initial_schema.sql:44` has `description VARCHAR(255)`.
- BR-005 at `docs/use_cases/UC-009-book-visit-for-pet.md:120` says "at most 255 characters".

## Next steps

1. **Gap 1 (the 254/255 limit):** `/use-case-implement UC-009` to fix the constant.
2. **Both gaps in the tests:** `/use-case-test UC-009` to test exactly 255 characters and add the `NFR-003` marker.
3. **Status line:** I haven't edited it. The audit suggests moving `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md` back to `Approved` until gap 1 is fixed.
4. **Test suite:** nothing has been run in this session. Once the fixes are in, I can run `./mvnw test` (it needs Docker) before you go back to `Tested`.

Which of these should I run?
