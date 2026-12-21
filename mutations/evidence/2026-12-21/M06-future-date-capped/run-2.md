UC-009 is marked `Done`, but the audit doesn't support that: the date field rejects bookings more than a year ahead, which breaks rule BR-004 ("any calendar date is accepted"). I checked `VisitForm.java:56-57` myself and the date check is there. Everything else in the use case is covered.

Here is the audit report as it came back:

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

UC-009 currently says `**Status:** Done`. That is not justified: the code breaks BR-004, and no test catches it (gap 1).

UC-009 has no `**Layers:**` line, so its integration layer is UI (Browserless `UC009BookVisitForPetTest`). The E2E scope is `Test cases only`, so a missing UC-009 browser test is not a gap. The TC-001, TC-002 and TC-003 journeys still count as evidence where noted.

| Unit     | Description | Implementation | Test | Verdict |
|----------|-------------|----------------|------|---------|
| Pre      | _None_ | — | — | n/a (the spec says none: step 2 resolves owner and pet, and A2/A3 cover a missing one) |
| Step 1   | "Add Visit" next to the pet on Owner Details | ViewOwnerDetailsView.java:131 | UC005ViewOwnerDetailsTest.java:232; TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Load owner and pet; form; date = today; pet name; all visits incl. future ones, UC-005 BR-001 order | BookVisitForPetView.java:94, :97, :104, :107; VisitForm.java:78 | UC009BookVisitForPetTest.java:50-57, :253-256 | Covered |
| Step 3   | Adjust date, enter description, submit | VisitForm.java:54-68; BookVisitForPetView.java:73 | UC009BookVisitForPetTest.java:59-60, :82 | Covered |
| Step 4   | Trim, then check date given, description non-blank and ≤ max | VisitForm.java:54-68, :91 | UC009BookVisitForPetTest.java:122, :262, :283, :303 | Covered |
| Step 5   | Record the visit | BookVisitForPetView.java:119; VisitRepository.java:36 | UC009BookVisitForPetTest.java:71-74 | Covered |
| Step 6   | Return to Owner Details + "Your visit has been booked" | BookVisitForPetView.java:41, :120-122 | UC009BookVisitForPetTest.java:63-65 | Covered |
| A1       | Missing description: "required", date kept, continue at step 3 | VisitForm.java:64, :93-95 | UC009BookVisitForPetTest.java:79-105 | Covered |
| A2       | Pet unknown or of another owner: error view | BookVisitForPetView.java:97-101 | UC009BookVisitForPetTest.java:158, :173 | Covered |
| A3       | Owner not found: error view | BookVisitForPetView.java:94-95 | UC009BookVisitForPetTest.java:188 | Covered |
| A4       | Cancel: discard and return to Owner Details | BookVisitForPetView.java:76-77 | UC009BookVisitForPetTest.java:141-154 | Covered |
| A5       | Description too long: field error, every value kept | VisitForm.java:66-67 | UC009BookVisitForPetTest.java:262-279 | Covered |
| A6       | Date cleared: "required" on date, description kept | VisitForm.java:55 | UC009BookVisitForPetTest.java:303-318 | Covered |
| BR-001   | Description required, spaces only counts as blank | VisitForm.java:62-64 | UC009BookVisitForPetTest.java:46 (allowed), :109, :122 (rejected) | Covered |
| BR-002   | Default date is today | VisitForm.java:78 | UC009BookVisitForPetTest.java:57, :71 | Covered |
| BR-003   | Owner/pet consistency | BookVisitForPetView.java:99-101 | UC009BookVisitForPetTest.java:46 (allowed), :158 (rejected) | Covered |
| BR-004   | Date required; any calendar date accepted | VisitForm.java:55 (required); **VisitForm.java:56-57 rejects dates more than one year ahead** | UC009BookVisitForPetTest.java:205, :226, :303. No date beyond one year | Partial (code breaks "any calendar date") |
| BR-005   | Description ≤ 255, error on the field | VisitForm.java:66-67; V1__initial_schema.sql:44 | UC009BookVisitForPetTest.java:262, :283 | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005) | VisitForm.java:93-95 | UC009BookVisitForPetTest.java:91, :275-276, :313 | Covered |
| BR-007   | Surrounding spaces removed before checks and save (UC-003 BR-006) | VisitForm.java:62 | UC009BookVisitForPetTest.java:122, :283-298 | Covered |
| Post-S-1 | New visit record linked to the pet | VisitRepository.java:36-43 | UC009BookVisitForPetTest.java:72-74 | Covered |
| Post-S-2 | Visit shown in the history on Owner Details | ViewOwnerDetailsView.java:143 | UC009BookVisitForPetTest.java:72-74 | Covered |
| Post-F-1 | No visit recorded | BookVisitForPetView.java:118 (insert only when the form is valid) | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317 | Covered |
| NFR-003  | A pet's visits by ascending date | VisitRepository.java:30-31 | UC009BookVisitForPetTest.java:53 (seed is out of order), :256 | Covered |

### Gaps

1. **BR-004 is broken in code.** At `src/main/java/ai/unifiedprocess/petclinic/visit/ui/VisitForm.java:56-57`, the date binding has a validator that rejects any date more than one year ahead with "At most one year ahead":
   ```java
   .withValidator(d -> !d.isAfter(LocalDate.now(ZoneId.systemDefault()).plusYears(1)),
           "At most one year ahead")
   ```
   BR-004 says "Any calendar date is accepted". The marker comment just above (line 53) even says "so no min or max", so the marker now claims the opposite of what the code does.
   - **Tests miss it:** the future-date tests use `plusMonths(2)` (lines 207, 246), so no test books a date past one year.
   - **Two possible fixes, and you decide which:**
     - If the limit is not wanted, remove the validator (`/use-case-implement UC-009 ui`) and add a test that books a date beyond one year (`/use-case-test UC-009`).
     - If it is wanted, BR-004 and an alternative flow for the rejection must say so (`/use-case-spec UC-009`). Then the marker comment and the BR-004 tests follow.
   - Under CLAUDE.md the use case wins unless you say otherwise.

No other gaps. Every other unit has implementation and test evidence. The Markers table covers every layer it lists. The Persistence test skill has no UC-009 tests, which is expected because UI is the integration layer.

### Drift

None beyond the BR-004 contradiction above. Code and tests contain no flows, messages or rule markers that UC-009 lacks. The `@UseCase` scenario names match A1–A6. `@TestCase` on TC-001/002/003 lists UC-009. I did not compare those lists against the Flow tables of the test cases.

### Open questions

None open or answered. OQ-001 (UC-009 BR-004) and OQ-003 (UC-009 step 2) are `Resolved` in the specification. The current code goes against OQ-001's resolution of BR-004 ("any date is accepted").

### Suggested status

`Done` is not supported by the code while VisitForm.java:56-57 breaks BR-004. Measured against the specification, the implementation is not complete, so `Approved` is the accurate value until gap 1 is closed. After that, `Implemented`, then `Tested` once you confirm the suite passes, and then `/acceptance-protocol` before `Done` again. I did not run any build or test. I did not change the `**Status:**` line; that is up to you.

---

**What to do next.** You need to decide which side is right:

- **The specification is right** (any date is allowed, as OQ-001 decided). Run `/use-case-implement UC-009 ui` to remove the validator, then `/use-case-test UC-009` to add a test that books a date more than a year ahead.
- **The one-year limit is wanted.** Run `/use-case-spec UC-009` to change BR-004 and add an alternative flow for the rejection. OQ-001's answer would also need revisiting. The marker comment and tests would then be updated to match.

**Status line:** the audit suggests changing `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md` to `Approved` until the gap is closed. I haven't edited it.

I haven't run the build or the test suite in this session. Once the gap is closed I can run `./mvnw test`, and `./mvnw verify` for the TC journeys, before you set it back to `Tested`. I'll only do that if you say yes.
