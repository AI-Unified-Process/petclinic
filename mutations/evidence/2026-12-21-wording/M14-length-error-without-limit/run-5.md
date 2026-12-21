Here is the audit report as the auditor returned it. Its suggested status is a recommendation only; I haven't changed anything.

## UC-009 Book Visit for Pet — implementation and tests

Implementation 23/23 · Tests 23/23 (plus 1 n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The use case has no `**Layers:**` line, so it is tested in the first row of the Integration layer table: UI (Browserless `UC009BookVisitForPetTest`). The E2E scope is `Test cases only`, so no UC-009 browser test is needed. TC-001, TC-002 and TC-003 still walk UC-009, and each one's `@TestCase` itinerary matches the use cases it walks.

| Unit     | Description                                                     | Implementation                                                         | Test                                                                                | Verdict |
|----------|-----------------------------------------------------------------|------------------------------------------------------------------------|-------------------------------------------------------------------------------------|---------|
| Pre      | _None_                                                          | —                                                                      | —                                                                                   | n/a (the spec says "_None_"; step 2, A2 and A3 handle it) |
| Step 1   | "Add Visit" next to the pet on Owner Details                    | ViewOwnerDetailsView.java:131                                          | UC005ViewOwnerDetailsTest.java:226-234                                              | Covered |
| Step 2   | Load owner and pet; date = today; pet name and all visits incl. future, in UC-005 BR-001 order | BookVisitForPetView.java:94-114, VisitForm.java:76 | UC009BookVisitForPetTest.java:50-57, :245-257                                       | Covered |
| Step 3   | Adjust date, enter description, submit                          | VisitForm.java:46-51, BookVisitForPetView.java:73                       | UC009BookVisitForPetTest.java:59-60                                                 | Covered |
| Step 4   | Trim, then validate date, non-blank and max length              | VisitForm.java:54-66                                                   | UC009BookVisitForPetTest.java:122-130, :262-273, :283-293, :303-311                 | Covered |
| Step 5   | Record the visit for the pet                                    | BookVisitForPetView.java:118-119, VisitRepository.java:36-43           | UC009BookVisitForPetTest.java:71-74                                                 | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked"         | BookVisitForPetView.java:41, :120-122                                  | UC009BookVisitForPetTest.java:63-65                                                 | Covered |
| A1       | Missing description: "required" error, date kept, then continue | VisitForm.java:62, :91-93                                              | UC009BookVisitForPetTest.java:79-105                                                | Covered |
| A2       | Pet unknown or of another owner: error view                     | BookVisitForPetView.java:97-102                                        | UC009BookVisitForPetTest.java:158-169, :173-184                                     | Covered |
| A3       | Owner not found: error view                                     | BookVisitForPetView.java:94-95                                         | UC009BookVisitForPetTest.java:187-201                                               | Covered |
| A4       | Cancel discards and returns to Owner Details                    | BookVisitForPetView.java:76-77                                         | UC009BookVisitForPetTest.java:141-154                                               | Covered |
| A5       | Description too long: field error, every value kept             | VisitForm.java:63-65                                                   | UC009BookVisitForPetTest.java:262-279                                               | Covered |
| A6       | Missing date: "required" error, description kept                | VisitForm.java:54-56                                                   | UC009BookVisitForPetTest.java:303-318                                               | Covered |
| BR-001   | Description required, spaces only counts as blank               | VisitForm.java:61-62                                                   | allowed :59-65; rejected :84-89, :122-130                                           | Covered |
| BR-002   | Default date today                                              | VisitForm.java:75-76                                                   | UC009BookVisitForPetTest.java:57, :71-74                                            | Covered |
| BR-003   | Owner/pet consistency                                           | BookVisitForPetView.java:99-102                                        | rejected :158-169; allowed main path :46-75                                         | Covered |
| BR-004   | Date required; past, future and before birth date accepted      | VisitForm.java:53-56                                                   | allowed :205-222, :226-241; rejected :303-311                                       | Covered |
| BR-005   | At most 255 characters, as a field error                        | VisitForm.java:37, :63-65; V1__initial_schema.sql:44                    | rejected (256 characters) :262-273; allowed (255 after trimming) :283-299           | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                       | VisitForm.java:91-93 (writeRecord leaves the fields alone)             | UC009BookVisitForPetTest.java:91, :275-276, :313                                    | Covered |
| BR-007   | Surrounding spaces removed before validation and recording      | VisitForm.java:59-60                                                   | UC009BookVisitForPetTest.java:283-299                                               | Covered |
| Post-S-1 | New visit record linked to the pet                              | VisitRepository.java:37-40                                             | UC009BookVisitForPetTest.java:71-74 (read back from the database)                   | Covered |
| Post-S-2 | Visit appears in the pet's history on Owner Details             | ViewOwnerDetailsView.java:143-151                                      | UC009BookVisitForPetTest.java:72-74                                                 | Covered |
| Post-F-1 | No visit is recorded                                            | BookVisitForPetView.java:118 (insert only when validation succeeds)    | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317                 | Covered |
| NFR-003  | A pet's visits by ascending date                                | VisitRepository.java:30-31                                             | UC009BookVisitForPetTest.java:53-54 (the seed inserts Max's visits out of order, V2__seed_reference_data.sql:51-52), :256 | Covered |

### Gaps

1. **NFR-003 has no requirement marker (traceability gap only).** The ordering is asserted at `UC009BookVisitForPetTest.java:53` and `:256`, but neither method lists `requirements = "NFR-003"` in its `@UseCase`, which the Markers row of the stack file asks for. UC-005, UC-008 and UC-002 tag their ordering tests this way. The behaviour is covered; only the marker is missing. Close with `/use-case-test UC-009`.

No marker rows are missing from the stack file. `jooq-persistence-test` sits below the integration layer and has not run, so it has no rows, and that is expected.

### Drift

None. No code or test behaves in a way the current specification doesn't describe. Every `BR-*` marker matches its rule, and every `scenario` names a flow that exists.

### Open questions

No `Open` or `Answered` questions concern UC-009 or the requirements it links. OQ-001 and OQ-003 are `Resolved` in BR-004 and step 2.

### Suggested status

The evidence fully supports the current `**Status:** Done`, provided you confirm `./mvnw test` passes. The audit can't confirm `Done` itself, because acceptance doesn't show in code; that is recorded with `/acceptance-protocol`. I have not changed the `**Status:**` line.

---

**What's next:**

- **The one gap:** it's only a missing marker. The ordering is already tested, but the `@UseCase` on the tests at `UC009BookVisitForPetTest.java:53` and `:256` doesn't name `NFR-003`. `/use-case-test UC-009` would add it. Should I run that?
- **Test run:** I haven't run the tests in this session, so whether they pass is unknown. Until a passing run confirms it, the evidence doesn't back the `Done` status. I can run `./mvnw test` (needs Docker) if you want.
- **Status:** the `**Status:** Done` line in `docs/use_cases/UC-009-book-visit-for-pet.md` stays as it is. The audit agrees with it, and acceptance itself is recorded separately with `/acceptance-protocol`.
