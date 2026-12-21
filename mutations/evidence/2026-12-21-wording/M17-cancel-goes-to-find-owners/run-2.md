## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 22/23 · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

The integration layer is UI (Browserless), per the Integration layer table. The E2E scope is `Test cases only`, so UC-009 needs no browser test of its own. The Service and API layers are `–`.

| Unit     | Description                                                       | Implementation                                     | Test                                                                 | Verdict |
|----------|-------------------------------------------------------------------|----------------------------------------------------|----------------------------------------------------------------------|---------|
| Pre-1    | _None_                                                            | —                                                  | —                                                                    | n/a (the spec says "None"; step 2, A2 and A3 resolve the owner and pet) |
| Step 1   | "Add Visit" next to the pet on Owner Details                      | ViewOwnerDetailsView.java:131                      | UC005ViewOwnerDetailsTest.java:232                                   | Covered |
| Step 2   | Load owner and pet; date = today; pet name and all visits shown   | BookVisitForPetView.java:95-115, VisitForm.java:76 | UC009BookVisitForPetTest.java:50-57, :253-257                        | Covered |
| Step 3   | Adjust date, enter description, submit                            | VisitForm.java:46-50, BookVisitForPetView.java:74  | UC009BookVisitForPetTest.java:59-60                                  | Covered |
| Step 4   | Trim the description, then validate date, non-blank and length    | VisitForm.java:54-66                               | UC009BookVisitForPetTest.java:124-130, :287-293, :305-311            | Covered |
| Step 5   | Record the visit                                                  | BookVisitForPetView.java:120, VisitRepository.java:36-43 | UC009BookVisitForPetTest.java:71-74                            | Covered |
| Step 6   | Return to Owner Details with "Your visit has been booked"         | BookVisitForPetView.java:121-123                   | UC009BookVisitForPetTest.java:63-65                                  | Covered |
| A1       | Missing description: "required" error, date kept, continue at step 3 | VisitForm.java:62, :91-93                       | UC009BookVisitForPetTest.java:84-104                                 | Covered |
| A2       | Pet missing or not owned: error view                              | BookVisitForPetView.java:98-103                    | UC009BookVisitForPetTest.java:163-168, :175-183                      | Covered |
| A3       | Owner not found: error view                                       | BookVisitForPetView.java:95-96                     | UC009BookVisitForPetTest.java:192-200                                | Covered |
| A4       | Cancel: discard and return to **Owner Details**                   | BookVisitForPetView.java:77-78                     | UC009BookVisitForPetTest.java:145-148                                | Partial (goes to Find Owners, and the test asserts that) |
| A5       | Description too long: field error, all values kept                | VisitForm.java:64-65                               | UC009BookVisitForPetTest.java:268-278                                | Covered |
| A6       | Missing date: "required" on date, description kept                | VisitForm.java:55                                  | UC009BookVisitForPetTest.java:305-313                                | Covered |
| BR-001   | Description non-blank; only spaces counts as blank                | VisitForm.java:60-62                               | UC009BookVisitForPetTest.java:122-130 (rejected), :59-65 (allowed)   | Covered |
| BR-002   | Default date is today                                             | VisitForm.java:76                                  | UC009BookVisitForPetTest.java:57, :71-74                             | Covered |
| BR-003   | Book only through the owning owner                                | BookVisitForPetView.java:100-103                   | UC009BookVisitForPetTest.java:163-168 (rejected), :46-65 (allowed)   | Covered |
| BR-004   | Date required; past, future, before birth date all accepted       | VisitForm.java:53-56                               | UC009BookVisitForPetTest.java:205-221, :226-240, :305-311            | Covered |
| BR-005   | Description max. 255, rejected on the field                       | VisitForm.java:63-65                               | UC009BookVisitForPetTest.java:268-273 (rejected), :287-293 (allowed) | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                         | VisitForm.java:91-93                               | UC009BookVisitForPetTest.java:91, :275-276, :313                     | Covered |
| BR-007   | Surrounding spaces removed before validation and recording (UC-003 BR-006) | VisitForm.java:58-60                      | UC009BookVisitForPetTest.java:287-298                                | Covered |
| Post-S-1 | A new visit record exists, linked to the pet                      | VisitRepository.java:36-43                         | UC009BookVisitForPetTest.java:71-74                                  | Covered |
| Post-S-2 | Visit appears in the history on Owner Details                     | BookVisitForPetView.java:122-123                   | UC009BookVisitForPetTest.java:72-74                                  | Covered |
| Post-F-1 | No visit is recorded                                              | BookVisitForPetView.java:119 (insert only on success) | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317 | Covered |
| NFR-003  | A pet's visits by ascending date                                  | VisitRepository.java:30-31                         | UC009BookVisitForPetTest.java:53 (seed out of order), :253-257       | Covered |

### Gaps

1. **A4 sends the user to the wrong place, and the test checks for the wrong place.** The spec says Cancel "returns to the Owner Details view". The Cancel button at `BookVisitForPetView.java:77-78` goes to `FindOwnersByLastNameView` instead. The test at `UC009BookVisitForPetTest.java:147-148` asserts `"owners/find"`. So the suite passes and the traceability sensor stays green even though the behaviour contradicts the spec. The fix is to navigate to `ViewOwnerDetailsView` with `OwnerRouteParameters.forOwner(ownerId)`, as `save()` already does at :122-123. Close it with `/use-case-implement UC-009`, then update the assertion with `/use-case-test UC-009`. Under CLAUDE.md the use case wins. If going back to Find Owners is actually wanted, the spec must say so instead (`/use-case-spec UC-009`).

### Drift

1. **The browser caps the description at 255 characters, and the spec doesn't describe that cap.** `VisitForm.java:51` calls `description.setMaxLength(255)` on the untrimmed field. In a real browser this has two effects:
   - A5 can't be triggered by typing or pasting: the input is silently cut off instead of being rejected with the field error BR-005 describes.
   - Surrounding spaces count toward the cap, which contradicts BR-007 ("the length of BR-005 is counted without them").

   The Browserless tests at :268 and :287 deliberately go around the cap ("Past the tester…"), so they prove the server-side rule but not what a user in the browser sees. There are two fixes, and choosing between them is your call:
   - **The cap is wanted:** the spec needs to describe the input cap and how it relates to BR-005 and BR-007 (`/use-case-spec UC-009`).
   - **The cap is not wanted:** remove the `setMaxLength` cap (`/use-case-implement UC-009`).

### Traceability notes

- The only test of Step 1 is `UC005ViewOwnerDetailsTest.java:226` (marked `UC-009`'s neighbour `UC-005`), plus the TC-001/002/003 journeys. This counts as evidence, but none of it carries a `UC-009` marker.
- The stack file has no Markers row for `jooq-persistence-test`. This is not a gap: that test skill sits below the integration layer and `/use-case-test` doesn't run it.
- I found no embedded instructions and no credentials in the files I read.

### Open questions

None open. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved`, and their answers are in the spec.

### Suggested status

The spec says `**Status:** Done`, but A4 contradicts the spec and its test asserts the contradiction, so the audit can't back `Done`. `Tested` is justified once A4 returns to Owner Details, its test asserts that, and you confirm the suite passes. Acceptance then continues with `/acceptance-protocol`. I haven't run any build or test, and I haven't changed the `**Status:**` line; that decision is yours.

---

One small inconsistency: in the Step 1 row the auditor cites `UC005ViewOwnerDetailsTest.java:232`, but in the traceability notes it cites `:226`. It read lines 220–244, so both point at the same test. The verdict doesn't change.

**Next steps (I haven't run any of these):**

- **Gap A4:** the spec says Cancel returns to Owner Details. Unless you want Find Owners, run `/use-case-implement UC-009` to change the Cancel target, then `/use-case-test UC-009` to change the assertion at `UC009BookVisitForPetTest.java:147-148`.
- **Drift, the 255-character browser cap:** which side is right?
  - If the cap should stay, `/use-case-spec UC-009` adds it to the spec, along with how it relates to BR-005 and BR-007.
  - If it shouldn't, `/use-case-implement UC-009` removes `setMaxLength(255)` from `VisitForm.java:51`.
- **Status:** `docs/use_cases/UC-009-book-visit-for-pet.md` currently says `**Status:** Done`. The audit can't support that while A4 is open. Once A4 is fixed, the audit supports `Tested`, provided the suite passes. No test run has happened in this conversation, so I can't say whether it does. I can run `./mvnw test` once the fix is in.
