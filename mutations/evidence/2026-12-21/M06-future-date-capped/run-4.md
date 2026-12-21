Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

**BR-004 is not met.** The code adds a "one year ahead" date limit that the spec rules out. Because of that, the use case's current `**Status:** Done` is wrong (details under Suggested status).

Setup: the integration layer is UI (Browserless `UC009BookVisitForPetTest`). E2E scope is "Test cases only", so having no `UC009…IT` is not a gap. The Service and API layers are `–`.

| Unit     | Description                                                       | Implementation                                                  | Test                                                                                   | Verdict |
|----------|-------------------------------------------------------------------|-----------------------------------------------------------------|----------------------------------------------------------------------------------------|---------|
| Pre      | _None_                                                            | —                                                               | —                                                                                      | n/a (spec says none; A2/A3 cover resolution) |
| Step 1   | "Add Visit" next to the pet on Owner Details                      | ViewOwnerDetailsView.java:131                                   | UC005ViewOwnerDetailsTest.java:232; TC001VisitBookedForKnownPetIT.java:144             | Covered |
| Step 2   | Load owner and pet; date defaults to today; pet name and all visits, future ones included | BookVisitForPetView.java:94-114, VisitForm.java:78    | UC009BookVisitForPetTest.java:50-57, :245-257                                          | Covered |
| Step 3   | Adjust date, enter description, submit                            | BookVisitForPetView.java:73, VisitForm.java:46-51               | UC009BookVisitForPetTest.java:59-60                                                    | Covered |
| Step 4   | Trim, then validate date required, description not blank, length  | VisitForm.java:54-68                                            | UC009BookVisitForPetTest.java:122, :262, :283, :303                                    | Covered |
| Step 5   | Record the visit                                                  | BookVisitForPetView.java:119, VisitRepository.java:36-43        | UC009BookVisitForPetTest.java:71-74                                                    | Covered |
| Step 6   | Return to Owner Details with "Your visit has been booked"         | BookVisitForPetView.java:41, :120-122                           | UC009BookVisitForPetTest.java:63-65                                                    | Covered |
| A1       | Missing description: "required" error, date kept, continue        | VisitForm.java:64, :93-95                                       | UC009BookVisitForPetTest.java:79-105                                                   | Covered |
| A2       | Pet missing or not owned: error view                              | BookVisitForPetView.java:97-102                                 | UC009BookVisitForPetTest.java:158, :173                                                | Covered |
| A3       | Owner not found: error view                                       | BookVisitForPetView.java:94-95                                  | UC009BookVisitForPetTest.java:187-201                                                  | Covered |
| A4       | Cancel discards values and returns                                | BookVisitForPetView.java:76-77                                  | UC009BookVisitForPetTest.java:141-154                                                  | Covered |
| A5       | Description too long: field error, values kept                    | VisitForm.java:66-67                                            | UC009BookVisitForPetTest.java:262-279                                                  | Covered |
| A6       | Missing date: "required" error, description kept                  | VisitForm.java:55                                               | UC009BookVisitForPetTest.java:303-318                                                  | Covered |
| BR-001   | Description required, spaces only counts as blank                 | VisitForm.java:63-64                                            | UC009BookVisitForPetTest.java:122-137 (rejected), :46 (allowed)                        | Covered |
| BR-002   | Default date is today                                             | VisitForm.java:77-78                                            | UC009BookVisitForPetTest.java:57, :71                                                  | Covered |
| BR-003   | Owner/pet consistency                                             | BookVisitForPetView.java:99-102                                 | UC009BookVisitForPetTest.java:158 (rejected), :46 (allowed)                            | Covered |
| BR-004   | Date required, any calendar date, birth date not compared         | VisitForm.java:53-58                                            | UC009BookVisitForPetTest.java:205, :226, :303                                          | Partial (see gap 1) |
| BR-005   | At most 255 characters, error shown on the field                  | VisitForm.java:65-67                                            | UC009BookVisitForPetTest.java:262 (rejected), :283 (255 accepted)                      | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                         | VisitForm.java:93-95                                            | UC009BookVisitForPetTest.java:91, :275-276, :313                                       | Covered |
| BR-007   | Surrounding spaces removed before validation (UC-003 BR-006)      | VisitForm.java:61-62                                            | UC009BookVisitForPetTest.java:283-298                                                  | Covered |
| Post-S-1 | New visit record linked to the pet                                | VisitRepository.java:36-43                                      | UC009BookVisitForPetTest.java:71-74                                                    | Covered |
| Post-S-2 | Visit appears in the history on Owner Details                     | ViewOwnerDetailsView.java:143                                   | UC009BookVisitForPetTest.java:72-74                                                    | Covered |
| Post-F-1 | No visit is recorded                                              | BookVisitForPetView.java:118 (insert only on valid read)        | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317                    | Covered |
| NFR-003  | A pet's visits by ascending date                                  | VisitRepository.java:30-31                                      | UC009BookVisitForPetTest.java:53 (seed is out of order), :256                          | Covered |

### Gaps

1. **The code limits the visit date to one year ahead, which BR-004 forbids.** `VisitForm.java:56-57` rejects any date more than one year in the future with "At most one year ahead". BR-004 says "Any calendar date is accepted", and the comment right above it (`VisitForm.java:53`, "no min or max") says the same as the spec, not what the code does. The tests miss this because the latest future date they try is two months ahead (`UC009BookVisitForPetTest.java:207`). Fix the code with `/use-case-implement UC-009 ui`, then add a test that books a date more than a year ahead with `/use-case-test UC-009`. See also Drift item 1.
2. **NFR-003 has no requirement marker in the tests (traceability only).** The order is asserted at `UC009BookVisitForPetTest.java:53` and `:256`, but no `@UseCase` there declares `requirements = {"NFR-003"}`, which the Markers table expects. Add the marker to those methods with `/use-case-test UC-009`.

### Drift

1. **The one-year limit itself** (`VisitForm.java:56-57`). No step, flow, or rule describes it, and BR-004 rules it out. There are two possible fixes, and you decide which:
   - **The limit is wanted.** BR-004 needs to state it, along with an alternative flow for the rejection (`/use-case-spec UC-009`). The comment at `VisitForm.java:53` then needs updating.
   - **The limit is not wanted.** Remove the validator (`/use-case-implement UC-009 ui`).

### Open questions

None are Open or Answered for UC-009 or its linked requirements. OQ-001 and OQ-003 are Resolved in the spec.

### Suggested status

The spec currently says `**Status:** Done`, and this audit does not support that. `Tested` needs both implementation and tests complete, and BR-004 is `Partial` in both columns. Until gap 1 is closed, the honest value is `Approved`. Once the date limit is settled (in the code or in the spec), the test for it exists, and you confirm `./mvnw test` passes, `Tested` is justified, and from there acceptance continues with `/acceptance-protocol`. I did not change the `**Status:**` line and did not run any build or test; that is yours to decide.

---

**What to do next**

I checked `VisitForm.java:53-58` myself and the BR-004 finding is correct. Line 53 says "any calendar date is accepted, so no min or max", but lines 56-57 add a `plusYears(1)` validator anyway.

1. **The one-year limit (Gap 1 / Drift 1): which side is right?**
   - **The spec is right and there should be no limit:** run `/use-case-implement UC-009 ui` to remove the validator, then `/use-case-test UC-009` to add a test that books a date more than a year ahead.
   - **The code is right and the limit is wanted:** run `/use-case-spec UC-009` to add the limit to BR-004 along with an alternative flow for the rejection. After that, run `/use-case-test UC-009` to test it.
2. **The NFR-003 marker (Gap 2):** `/use-case-test UC-009` adds `requirements = {"NFR-003"}` to the `@UseCase` on the two test methods that check the visit order. You can do this in the same run as the test from point 1.
3. **Status:** the audit suggests changing `**Status:** Done` in `docs/use_cases/UC-009-book-visit-for-pet.md` back to `Approved` until Gap 1 is closed. I haven't changed it. I haven't run any tests since the last code change, so I can't say whether the suite passes. I can run `./mvnw test` if you want.

Which side is right on the one-year limit? Once you tell me, I'll offer the matching command.
