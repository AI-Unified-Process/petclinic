Warning: no stdin data received in 3s, proceeding without it. If piping from a slow command, redirect stdin explicitly: < /dev/null to skip, or wait longer.
## UC-009 Book Visit for Pet: implementation and tests

Implementation 21/23 · Tests 21/23 (one unit `n/a`) · Spec: /tmp/tmp.G9y4J7lq4M/petclinic/docs/use_cases/UC-009-book-visit-for-pet.md

The stack file has a Layers table, an Integration layer table and a Markers table. UC-009 has no `**Layers:**` line, so its integration layer is UI (Browserless `UC009BookVisitForPetTest`). The E2E scope is `Test cases only`, so a missing UC-009 browser test is not a gap. Paths below are relative to `/tmp/tmp.G9y4J7lq4M/petclinic/src/`: `main/java/ai/unifiedprocess/petclinic/` for code and `test/java/ai/unifiedprocess/petclinic/` for tests.

| Unit     | Description | Implementation | Test | Verdict |
|----------|-------------|----------------|------|---------|
| Pre-1    | _None_ | — | — | n/a (the spec says "None"; owner and pet are resolved in step 2) |
| Step 1   | "Add Visit" next to the pet on Owner Details | owner/ui/ViewOwnerDetailsView.java:131 | owner/ui/UC005ViewOwnerDetailsTest.java:226; e2e/TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2   | Load owner and pet, date defaults to today, pet name and all visits in UC-005 BR-001 order | visit/ui/BookVisitForPetView.java:95-117 | UC009BookVisitForPetTest.java:50-57, :245 | Partial (the same-date order contradicts UC-005 BR-001, and no test checks it) |
| Step 3   | Adjust date, enter description, submit | visit/ui/VisitForm.java:46-50; BookVisitForPetView.java:74 | UC009BookVisitForPetTest.java:59-60, :211-213 | Covered |
| Step 4   | Trim, then validate date required, description non-blank and length | VisitForm.java:54-66 | UC009BookVisitForPetTest.java:122, :262, :283, :303 | Covered |
| Step 5   | Record the visit | BookVisitForPetView.java:122; visit/domain/VisitRepository.java:36 | UC009BookVisitForPetTest.java:71-74 | Covered |
| Step 6   | Back to Owner Details with "Your visit has been booked" | BookVisitForPetView.java:42, :123-125 | UC009BookVisitForPetTest.java:63-65 | Covered |
| A1       | Missing description, "required", date kept, continue at step 3 | VisitForm.java:62, :91-93 | UC009BookVisitForPetTest.java:79-105 | Covered |
| A2       | Pet missing or belongs to another owner, error view | BookVisitForPetView.java:98-103 | UC009BookVisitForPetTest.java:158, :173 | Covered |
| A3       | Owner not found, error view | BookVisitForPetView.java:95-96 | UC009BookVisitForPetTest.java:188 | Covered |
| A4       | Cancel discards values, back to Owner Details | BookVisitForPetView.java:77-78 | UC009BookVisitForPetTest.java:141-154 | Covered |
| A5       | Description too long, field error, values kept | VisitForm.java:64-65 | UC009BookVisitForPetTest.java:262-279 | Covered |
| A6       | Date cleared, "required" on date, description kept | VisitForm.java:54-56 | UC009BookVisitForPetTest.java:303-318 | Covered |
| BR-001   | Description required, spaces only counts as blank | VisitForm.java:60-62 | UC009BookVisitForPetTest.java:79, :122 (rejected); :46 (allowed) | Covered |
| BR-002   | Date defaults to today | VisitForm.java:76 | UC009BookVisitForPetTest.java:57, :71 | Covered |
| BR-003   | Visit only through the owning owner | BookVisitForPetView.java:100-103 | UC009BookVisitForPetTest.java:158 (rejected); :46 (allowed) | Covered |
| BR-004   | Date required; past, future and before birth date accepted | VisitForm.java:53-56 | UC009BookVisitForPetTest.java:205, :226, :303 | Covered |
| BR-005   | Description at most 255 characters, as a field error | VisitForm.java:58, :63-65 | UC009BookVisitForPetTest.java:262 (rejected), :283 (255 accepted) | Covered |
| BR-006   | Entries kept when rejected (UC-003 BR-005) | VisitForm.java:91-93 | UC009BookVisitForPetTest.java:91, :275-276, :313 | Covered |
| BR-007   | Surrounding spaces removed before validation and recording | VisitForm.java:59-60 | UC009BookVisitForPetTest.java:283-299 | Covered |
| Post-S-1 | New visit record linked to the pet | VisitRepository.java:37-43 | UC009BookVisitForPetTest.java:71-74 | Covered |
| Post-S-2 | Visit shows in the history on Owner Details | ViewOwnerDetailsView.java:143-151 | UC009BookVisitForPetTest.java:72-74 | Covered |
| Post-F-1 | No visit recorded | BookVisitForPetView.java:121 (insert only on a valid read) | UC009BookVisitForPetTest.java:109-118, :153, :316-317 | Covered |
| NFR-003  | Fixed order: a pet's visits by ascending date, same-date in booking order | BookVisitForPetView.java:109 | UC009BookVisitForPetTest.java:53, :256 | Partial (same gap as Step 2) |

### Gaps

1. **Step 2 / NFR-003: the visit form ignores booking order for same-date visits (implementation).** `VisitRepository.findByPetId` already returns visits in the order of UC-005 BR-001 (`VisitRepository.java:30-31`: date, then id). But `BookVisitForPetView.java:109` sorts them again with `.thenComparing(Visit::description)`. Two visits on the same date therefore show alphabetically by description, not in the order they were booked, which breaks UC-005 BR-001 as step 2 cites it. The re-sort belongs out of the view, so it uses the repository's order the way `ViewOwnerDetailsView.java:143` does. Close with `/use-case-implement UC-009`.
2. **Step 2 / NFR-003: no test checks the same-date order (tests).** Both ordering assertions (`:53`, `:256`) use visits on different dates, so they pass with the wrong comparator. A test needs two visits for Max on the same date, booked in reverse alphabetical order of description (for example "Z…" then "A…"). It should then assert that the visit form lists them in booking order. Close with `/use-case-test UC-009`.
3. **Traceability (minor).** The sort in the view at `BookVisitForPetView.java:109` has no `// UC-005 BR-001:` marker, unlike the repository query. If the view keeps an ordering step after the fix, it needs the marker. If it doesn't, nothing is left to mark.

### Drift

None found. I walked `BookVisitForPetView`, `VisitForm`, `VisitRepository` (the insert path) and `UC009BookVisitForPetTest`. Every field, validation, message and `@UseCase` scenario matches a step, flow or rule of the current spec, and every `UC-009 BR-00x` marker still matches its rule. I found no second view or test class for UC-009. The journey tests TC-001, TC-002 and TC-003 list UC-009 in `@TestCase(useCases = …)`. I did not compare those lists with the test case Flow tables; `/test-case-coverage` does that.

### Open questions

None `Open` or `Answered`. OQ-001 (UC-009 BR-004) and OQ-003 (UC-009 step 2) are both `Resolved` in the spec.

### Suggested status

The `**Status:**` line says `Done`, and this audit does not support it. Step 2 and NFR-003 are only partly implemented and partly tested, so `Approved` is what the code and tests currently justify. After gap 1 is fixed, `Implemented` is justified. After gap 2 is closed and you confirm the suite passes, `Tested` is justified. From there, `Done` goes through `/acceptance-protocol`. I ran no build or test. I left the status line alone; changing it is your call.

---

**What this means:** UC-009 is marked `Done`, but the visit form lists two visits on the same date alphabetically by description instead of in the order they were booked. I checked the main gap myself. `BookVisitForPetView.java:109` re-sorts with `.thenComparing(Visit::description)`. Because of that, the order the repository already returns (`VISIT_DATE.asc(), VISITS.ID.asc()`, marked `UC-005 BR-001`) never reaches the screen. The tests miss this because their ordering checks only use visits on different dates.

**Next steps (I'll run them only if you say so):**
- Gap 1: `/use-case-implement UC-009` removes the re-sort in the view, which also takes care of gap 3.
- Gap 2: `/use-case-test UC-009` adds a test with two visits on the same date.
- Status: the suggestion is to move line 10 of `docs/use_cases/UC-009-book-visit-for-pet.md` (`**Status:** Done`) back to `Approved` for now. I haven't changed it. Even after both gaps are closed, I haven't run any tests in this session, so `Tested` should wait for a green `./mvnw test`. I can run it after the fixes.
