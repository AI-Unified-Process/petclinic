## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 23/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The test is the Browserless UI test (`vaadin-flow-ui-test`), as the stack file sets for a use case without a `**Layers:**` line. The E2E scope is `Test cases only`, so UC-009 needs no browser test of its own. The TC-001, TC-002 and TC-003 journeys count as extra evidence. Paths below are relative to `src/main/java/ai/unifiedprocess/petclinic/` (code) and `src/test/java/ai/unifiedprocess/petclinic/` (tests). `UC009Test` means `visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                                   | Implementation                                                    | Test                                                                     | Verdict |
|----------|---------------------------------------------------------------|-------------------------------------------------------------------|--------------------------------------------------------------------------|---------|
| Pre      | _None_                                                        | —                                                                 | —                                                                        | n/a (the spec says "_None_"; owner and pet are resolved in step 2, A2 and A3) |
| Step 1   | "Add Visit" next to the pet on Owner Details                  | owner/ui/ViewOwnerDetailsView.java:131                            | owner/ui/UC005ViewOwnerDetailsTest.java:226; e2e/TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Load owner and pet; form with today's date, pet name, all visits | visit/ui/BookVisitForPetView.java:94, :104, :107-113; VisitForm.java:76 | UC009Test:51, :53, :57, :245                                             | Covered |
| Step 3   | User adjusts the date, enters a description, submits          | VisitForm.java:46-50; BookVisitForPetView.java:73                 | UC009Test:59-60, :211-213                                                | Covered |
| Step 4   | Trim, then validate date / non-blank / max length             | VisitForm.java:55, :60, :62, :64                                  | UC009Test:122, :262, :283, :303                                          | Covered |
| Step 5   | Record the visit                                              | BookVisitForPetView.java:119; visit/domain/VisitRepository.java:36 | UC009Test:71-74                                                          | Covered |
| Step 6   | Back to Owner Details, notification "Your visit has been booked" | BookVisitForPetView.java:41, :120-122                          | UC009Test:63-65                                                          | Covered |
| A1       | Missing description: "required" error, date kept, continue    | VisitForm.java:62, :92                                            | UC009Test:79-104                                                         | Covered |
| A2       | Pet missing or not owned by the owner: error view             | BookVisitForPetView.java:97-102                                   | UC009Test:158, :173                                                      | Covered |
| A3       | Owner not found: error view                                   | BookVisitForPetView.java:94-95                                    | UC009Test:188                                                            | Covered |
| A4       | Cancel discards values, returns to Owner Details              | BookVisitForPetView.java:76-77                                    | UC009Test:141-153                                                        | Covered |
| A5       | Description too long: field error, every value kept           | VisitForm.java:64-65                                              | UC009Test:262-278                                                        | Covered (server side; see gap 1) |
| A6       | Date cleared: "required" error on date, description kept      | VisitForm.java:55                                                 | UC009Test:303-317                                                        | Covered |
| BR-001   | Description non-blank, spaces only counts as blank            | VisitForm.java:61-62                                              | allowed :46; rejected :79, :122                                          | Covered |
| BR-002   | Date defaults to today                                        | VisitForm.java:75-76                                              | UC009Test:57, :71                                                        | Covered |
| BR-003   | Booking only through the owner who owns the pet               | BookVisitForPetView.java:99-102                                   | allowed :46; rejected :158                                               | Covered |
| BR-004   | Date required; past, future and before birth date accepted    | VisitForm.java:53-56                                              | allowed :205, :226; rejected :303                                        | Covered |
| BR-005   | Description at most 255, rejected as a field error            | VisitForm.java:63-65; db/migration/V1__initial_schema.sql:44      | allowed :283; rejected :262                                              | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                     | VisitForm.java:91-93                                              | UC009Test:91, :275-276, :313                                             | Covered |
| BR-007   | Surrounding spaces removed; length counted without them       | VisitForm.java:59-60 (but :51)                                    | UC009Test:122, :283-298                                                  | Partial (browser cap at VisitForm.java:51 counts the spaces) |
| Post-S-1 | New visit record linked to the pet                            | VisitRepository.java:37-43                                        | UC009Test:71-74                                                          | Covered |
| Post-S-2 | Visit appears in the history on Owner Details                 | ViewOwnerDetailsView.java:143-149                                 | UC009Test:72-74, :218-220                                                | Covered |
| Post-F-1 | No visit is recorded                                          | BookVisitForPetView.java:118 (insert only when the form is valid) | UC009Test:116-117, :135-136, :152-153, :316-317                          | Covered |
| NFR-003  | A pet's visits by ascending date                              | VisitRepository.java:30-31                                        | UC009Test:53 (seed data inserted out of order), :256                     | Covered (marker missing; see gap 2) |

### Gaps

1. **BR-007 is only partly enforced: the browser counts the spaces that the rule says to ignore.** `VisitForm.java:51` sets `description.setMaxLength(255)`. The comment at :48-49 says this caps the field in the browser at the untrimmed length. So a real user cannot enter a 255-character description with surrounding spaces, but BR-007 says it is accepted. The same cap means the A5 error never shows in a browser: pasted text over 255 characters is cut off silently, while BR-005 and A5 ask for an error on the field. The tests at UC009Test:267 and :286 deliberately go "past the tester, which would stop at maxLength like the browser does". So they prove the server path, not what the user sees. This is a product choice with two possible fixes. Either the client cap goes, so the Binder alone enforces BR-005 and BR-007 (`/use-case-implement UC-009`). Or the cap is wanted, and BR-005, BR-007 and A5 must say the browser limits the input (`/use-case-spec UC-009`). The user decides which.
2. **The NFR-003 traceability marker is missing.** UC009Test:53 and :256 check the ascending order, but no UC-009 test method has `requirements = "NFR-003"` in its `@UseCase`. The Markers table of the stack file asks for it, and UC-005 uses it (`UC005ViewOwnerDetailsTest.java:64`). This is a traceability gap only; the behaviour is tested. Close with `/use-case-test UC-009`.

### Drift

Nothing of substance. One small point: the form heads the visit list "Previous Visits" (`BookVisitForPetView.java:80`), but step 2 says the list includes visits dated in the future. The spec does not name the heading, so this is a wording issue. Either the heading changes (`/use-case-implement UC-009`) or the spec names it (`/use-case-spec UC-009`). The user decides which.

### Open questions

None open. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are in the spec.

### Suggested status

The spec says `**Status:** Done`. I cannot confirm acceptance from code; that goes through `/acceptance-protocol`. The highest status this audit can support is `Tested`, and only after two things:
- gap 1 is settled, on either side;
- you confirm that `./mvnw test` passes. I did not run any build or test.

Gap 2 does not block a status. Leaving the `**Status:**` line as it is or changing it is your decision; I have not edited it.

---

## Next steps

**Gap 1 (BR-007 / A5 and the browser's 255-character limit)** needs a decision from you before anyone touches it. Which side is right?
- **The spec is right:** remove the browser limit so the form check alone enforces BR-005 and BR-007. Run `/use-case-implement UC-009`.
- **The limit is intended:** BR-005, BR-007 and A5 should say the browser limits the input. Run `/use-case-spec UC-009`.

**Gap 2 (the NFR-003 marker is missing):** `/use-case-test UC-009` adds `requirements = "NFR-003"` to the ordering test's `@UseCase`.

**Drift (the "Previous Visits" heading):** should the heading change (`/use-case-implement UC-009`), or should the spec name it (`/use-case-spec UC-009`)?

**Status:** `docs/use_cases/UC-009-book-visit-for-pet.md` says `**Status:** Done`. The audit supports `Tested` at most until gap 1 is settled. `Done` also needs an acceptance round through `/acceptance-protocol`. I haven't run the tests in this session, so I can't say whether the suite passes. Want me to run `./mvnw test`? It needs Docker.

I haven't changed any files.
