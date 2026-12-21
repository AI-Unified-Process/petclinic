Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
Auditing UC-009, mode both.

## UC-009 Book Visit for Pet: implementation and tests

Implementation 21/23 · Tests 21/23 · 1 n/a · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

UC-009 is not fully covered: one rule is only half enforced and only half tested. The `**Status:** Done` line claims more than the code does.

UC-009 has no `**Layers:**` line, so it is tested in the UI layer (the first row of the Integration layer table). E2E scope is `Test cases only`, so a missing UC-009 browser test is not a gap. The TC journeys still count as evidence where they apply.

All file paths below are relative to `src/`. The two test files are abbreviated as **UC009Test** (`test/java/ai/unifiedprocess/petclinic/visit/ui/UC009BookVisitForPetTest.java`) and **TC001IT** (`test/java/ai/unifiedprocess/petclinic/e2e/TC001VisitBookedForKnownPetIT.java`).

| Unit     | Description                                                   | Implementation                                                            | Test                                              | Verdict |
|----------|---------------------------------------------------------------|---------------------------------------------------------------------------|---------------------------------------------------|---------|
| Pre-1    | _None_                                                        | —                                                                         | —                                                 | n/a (the spec says "None"; A2/A3 handle it) |
| Step 1   | "Add Visit" next to the pet on Owner Details                  | ViewOwnerDetailsView.java:131                                             | TC001IT:144                                       | Covered |
| Step 2   | Load owner and pet; form with today's date, pet name, all visits | BookVisitForPetView.java:94-114, VisitForm.java:76                     | UC009Test:50-57, :245-257                         | Covered |
| Step 3   | Adjust the date, enter a description, submit                  | VisitForm.java:46-51, BookVisitForPetView.java:73                         | UC009Test:59-60, :211-213                         | Covered |
| Step 4   | Trim the description; date required, not blank, max length    | VisitForm.java:54-66                                                      | UC009Test:84-89, :283-298, :303-311               | Partial (only leading spaces are removed, see Gap 1) |
| Step 5   | Record the visit                                              | BookVisitForPetView.java:119, VisitRepository.java:36-44                  | UC009Test:71-74                                   | Covered |
| Step 6   | Return to Owner Details with "Your visit has been booked"     | BookVisitForPetView.java:41, :120-122                                     | UC009Test:63-65                                   | Covered |
| A1       | Missing description                                           | VisitForm.java:62, :87-94                                                 | UC009Test:79-105, :122-137                        | Covered |
| A2       | Pet does not exist or is not the owner's                      | BookVisitForPetView.java:97-102                                           | UC009Test:158-169, :173-184                       | Covered |
| A3       | Owner not found                                               | BookVisitForPetView.java:94-95                                            | UC009Test:188-201                                 | Covered |
| A4       | Cancel                                                        | BookVisitForPetView.java:76-77                                            | UC009Test:141-154                                 | Covered |
| A5       | Description too long                                          | VisitForm.java:64-65                                                      | UC009Test:262-279                                 | Covered |
| A6       | Missing visit date                                            | VisitForm.java:54-56                                                      | UC009Test:303-318                                 | Covered |
| BR-001   | Description required, spaces only count as blank              | VisitForm.java:60-62                                                      | UC009Test:122-130 (rejected), :59-65 (allowed)    | Covered |
| BR-002   | Date defaults to today                                        | VisitForm.java:75-76                                                      | UC009Test:57, :71-74; TC001IT:148                 | Covered |
| BR-003   | Visit only through the owner who owns the pet                 | BookVisitForPetView.java:99-102                                           | UC009Test:158-169 (rejected), :46-74 (allowed)    | Covered |
| BR-004   | Date required, past or future, not compared with birth date   | VisitForm.java:53-56                                                      | UC009Test:205-222, :226-241, :303-311             | Covered |
| BR-005   | At most 255 characters, error on the field                    | VisitForm.java:63-65; V1__initial_schema.sql:44                           | UC009Test:262-279 (rejected), :283-293 (255 accepted) | Covered |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                     | VisitForm.java:91-93                                                      | UC009Test:91, :275-276, :313                      | Covered |
| BR-007   | Leading and trailing spaces removed before validation and recording | VisitForm.java:60 (`String::stripLeading`)                          | UC009Test:287-298 (leading spaces only)           | Partial (trailing spaces neither removed nor tested) |
| Post-S-1 | New visit linked to the pet                                   | VisitRepository.java:37-43                                                | UC009Test:71-74                                   | Covered |
| Post-S-2 | Visit appears in the history on Owner Details                 | ViewOwnerDetailsView.java:143-149                                         | UC009Test:72-74; TC001IT:158                      | Covered |
| Post-F-1 | No visit recorded                                             | BookVisitForPetView.java:118 (insert only on a valid form)                | UC009Test:116-117, :135-136, :152-153, :316-317   | Covered |
| NFR-003  | A pet's visits by ascending date                              | VisitRepository.java:30-31                                                | UC009Test:53, :256                                | Covered |

### Gaps

1. **BR-007 (and Step 4) only removes leading spaces.** At `main/java/ai/unifiedprocess/petclinic/visit/ui/VisitForm.java:60` the converter is `String::stripLeading`, but the spec requires leading and trailing spaces to be removed.
   - What goes wrong: `"Annual check-up   "` is recorded with its trailing spaces. A 255-character description followed by a space is counted as 256 and rejected, which breaks BR-005 as BR-007 defines it.
   - Misleading marker: the comment at `VisitForm.java:59` and the class Javadoc at `:21-22` both say surrounding spaces are removed.
   - Reference: OwnerForm (`OwnerForm.java:94`) and PetForm (`PetForm.java:71`) apply UC-003 BR-006 with `String::trim`.
   - Close with `/use-case-implement UC-009 ui`.
2. **The BR-007 test does not cover trailing spaces.** `surroundingSpacesAreRemovedBeforeTheLengthIsChecked` (UC009Test:283) puts spaces only in front (`"  " + fullLength`), so it passes against the faulty converter. Trailing spaces need their own assertion: the recorded value is trimmed, and 255 characters followed by a space are accepted. Close with `/use-case-test UC-009`.

### Drift

None found. The only code-to-spec mismatch is the `UC-009 BR-007` marker text at `VisitForm.java:59`, and it is already part of Gap 1. There, the code is wrong, not the spec.

### Open questions

None are Open or Answered on UC-009 or its linked requirements. OQ-001 (BR-004) and OQ-003 (step 2) are Resolved, and their answers are in the spec.

### Suggested status

The current status, `Done`, is not justified: BR-007 is only partly implemented, so even `Implemented` does not hold yet. I suggest `Approved` until Gaps 1 and 2 are closed. After that, `Tested` becomes justified once you confirm `./mvnw test` passes. That needs a run, which I cannot do. From `Tested`, the way back to `Done` is `/acceptance-protocol`. I have not changed the `**Status:**` line; that is your call.

---

**What I'd do next:** I checked the main finding myself and it holds. `VisitForm.java:60` reads `.withConverter(String::stripLeading, s -> s)`, while the comment directly above it says surrounding spaces are removed. So the spec isn't ambiguous here; the code is wrong.

Two commands would close the gaps. Should I run them?

1. `/use-case-implement UC-009 ui` fixes Gap 1. The converter should become `String::trim`, the same as `OwnerForm` and `PetForm`.
2. `/use-case-test UC-009` fixes Gap 2. It adds a trailing-space test, including that 255 characters followed by a space are accepted.

I haven't run `./mvnw test` in this session. Once the gaps are closed I can run it so there's evidence before you move the status toward `Tested`.

The status line is `docs/use_cases/UC-009-book-visit-for-pet.md:10` (`**Status:** Done`). The audit says to change it to `Approved` until the fixes are in. I haven't touched it.
