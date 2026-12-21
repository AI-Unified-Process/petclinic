## UC-009 Book Visit for Pet: implementation and tests

Implementation 22/23 · Tests 23/23 (Pre-1 is n/a and not counted) · Spec: docs/use_cases/UC-009-book-visit-for-pet.md

The integration layer is UI (Browserless `UC009BookVisitForPetTest`), because the spec has no `**Layers:**` line. The E2E scope is `Test cases only`, so UC-009 does not need its own browser test. The TC-001, TC-002 and TC-003 journeys count as extra evidence.

| Unit | Description | Implementation | Test | Verdict |
|---|---|---|---|---|
| Pre-1 | Preconditions | — | — | n/a (spec says `_None — …_`, owner and pet are resolved in step 2) |
| Step 1 | "Add Visit" next to the pet on Owner Details | ViewOwnerDetailsView.java:131 | UC005ViewOwnerDetailsTest.java:226, TC001VisitBookedForKnownPetIT.java:144 | Covered |
| Step 2 | Load owner and pet; date defaults to today; pet name and every visit, future ones included, in UC-005 BR-001 order | BookVisitForPetView.java:94-114, VisitForm.java:78 | UC009BookVisitForPetTest.java:50-57, :245 | Covered |
| Step 3 | Adjust date, enter description, submit | VisitForm.java:46-50, BookVisitForPetView.java:73 | UC009BookVisitForPetTest.java:59-60, :211-213 | Covered |
| Step 4 | Trim, then validate date given, description non-blank, length | VisitForm.java:54-68 | UC009BookVisitForPetTest.java:79, :262, :283, :303 | Covered |
| Step 5 | Record the visit | BookVisitForPetView.java:119, VisitRepository.java:36 | UC009BookVisitForPetTest.java:71-74 | Covered |
| Step 6 | Return to Owner Details, show "Your visit has been booked" | BookVisitForPetView.java:120-122 | UC009BookVisitForPetTest.java:63-65 | Covered |
| A1 | Missing description: "required" error, date kept, continue at step 3 | VisitForm.java:64, :93-95 | UC009BookVisitForPetTest.java:79-105, :122 | Covered |
| A2 | Pet missing or owned by someone else: error view | BookVisitForPetView.java:97-102 | UC009BookVisitForPetTest.java:158, :173 | Covered |
| A3 | Owner not found: error view | BookVisitForPetView.java:94-95 | UC009BookVisitForPetTest.java:188 | Covered |
| A4 | Cancel: discard values, return to Owner Details | BookVisitForPetView.java:76-77 | UC009BookVisitForPetTest.java:141-153 | Covered |
| A5 | Description too long: field error, every value kept | VisitForm.java:66-67 | UC009BookVisitForPetTest.java:262-279 | Covered |
| A6 | Date cleared: "required" error, description kept | VisitForm.java:55 | UC009BookVisitForPetTest.java:303-318 | Covered |
| BR-001 | Description required, spaces-only counts as blank | VisitForm.java:62-64 | UC009BookVisitForPetTest.java:79 (rejected), :122 (rejected), :46 (allowed) | Covered |
| BR-002 | Date defaults to today | VisitForm.java:78 | UC009BookVisitForPetTest.java:57, :71 | Covered |
| BR-003 | Owner and pet must match | BookVisitForPetView.java:99-102 | UC009BookVisitForPetTest.java:158 (rejected), :46 (allowed) | Covered |
| BR-004 | Date required; any calendar date accepted, before birth date too | VisitForm.java:55 required, but VisitForm.java:56-57 rejects dates more than one year ahead | UC009BookVisitForPetTest.java:205, :226 (allowed), :303 (rejected) | Partial (implementation contradicts the rule) |
| BR-005 | Description at most 255 characters, error on the field | VisitForm.java:65-67, V1__initial_schema.sql:44 | UC009BookVisitForPetTest.java:262 (rejected), :283 (allowed at 255) | Covered |
| BR-006 | Entries kept on rejection (UC-003 BR-005) | VisitForm.java:93-95 | UC009BookVisitForPetTest.java:91, :275-276, :313 | Covered |
| BR-007 | Surrounding spaces removed before validating and saving | VisitForm.java:61-62 | UC009BookVisitForPetTest.java:283-298 | Covered |
| Post-S-1 | A new visit record exists, linked to the pet | VisitRepository.java:37-43, BookVisitForPetView.java:118 (`petId`) | UC009BookVisitForPetTest.java:71-74 | Covered |
| Post-S-2 | The visit shows in the pet's history on Owner Details | ViewOwnerDetailsView.java:143-150 | UC009BookVisitForPetTest.java:72-74 | Covered |
| Post-F-1 | No visit is recorded | BookVisitForPetView.java:118 (insert only after validation passes) | UC009BookVisitForPetTest.java:116-117, :135-136, :152-153, :316-317 | Covered |
| NFR-003 | A pet's visits sorted by ascending date | VisitRepository.java:31 | UC009BookVisitForPetTest.java:53 (seed data inserted out of order), :256 | Covered |

### Gaps

1. **BR-004 is broken: the form rejects visits more than one year ahead.**
   - `VisitForm.java:56-57` adds `.withValidator(d -> !d.isAfter(LocalDate.now(...).plusYears(1)), "At most one year ahead")`.
   - BR-004 says "Any calendar date is accepted … an appointment for a later day".
   - The rule's own marker at `VisitForm.java:53` says "no min or max", so the marker no longer matches the code under it.
   - The one-year cap appears nowhere in `docs/`.
   - `pastAndFutureVisitDatesAreAccepted` (`UC009BookVisitForPetTest.java:207`) only tries `+2 months`, so the suite does not catch this.

   The spec wins by default (CLAUDE.md). Remove the validator with `/use-case-implement UC-009 ui`. A date further than one year ahead in that test would then guard the rule.

   If the clinic does want a cap, that is a product decision. BR-004 and an alternative flow would then need to describe it, via `/use-case-spec UC-009`. The user decides which.

2. **Traceability (layer skill, not UC-009):** the stack file's Markers table has no row for the Migration layer (`flyway-schema`). The migrations do carry `-- UC-NNN BR-NNN:` markers (for example `V1__initial_schema.sql:35`), so only the table row is missing. Rerunning `flyway-schema` writes it.

### Drift

None beyond the one-year cap above, which is a direct contradiction of BR-004 and so is listed as a gap. I found no parallel view or test class, no stale `scenario` names, and no orphaned `UC-009 BR-*` markers. The six alternative flows and seven rules all match the spec.

### Open questions

None open or answered on UC-009 or its linked requirements. OQ-001 (BR-004) and OQ-003 (step 2) are `Resolved` and already written into the spec.

### Suggested status

The spec says `**Status:** Done`, but the implementation of BR-004 does not match the spec, so neither `Done` nor `Tested` is justified. `Approved` is correct until the cap is resolved.

Once BR-004 is fixed (or the spec is changed) and you have confirmed `./mvnw test` passes, `Tested` becomes justified. Acceptance then goes through `/acceptance-protocol` to get back to `Done`. I did not run any build or test, and I did not change the `**Status:**` line; that is up to the user.

---

**My check:** I agree with the BR-004 verdict. `VisitForm.java:56-57` has the one-year validator right under a marker that says "no min or max". BR-004 (`UC-009-book-visit-for-pet.md:112-115`) says any date is accepted.

**The status line:** `UC-009-book-visit-for-pet.md:10` says `**Status:** Done`, which the audit doesn't support. I haven't changed it.

**Test suite:** I haven't run the tests in this session, so whether they pass is unknown. I can run `./mvnw test` if you want.

**Next step:**
- **BR-004:** you need to decide which side is right.
  - If the spec is right (any date is allowed), `/use-case-implement UC-009 ui` removes the validator. A test with a date more than a year ahead should go with it.
  - If a one-year limit is what you want, `/use-case-spec UC-009` adds it to BR-004 along with an alternative flow for the rejection.
- **Migration row:** rerunning `/flyway-schema` adds the missing Migration-layer row to the Markers table in `docs/architecture/stack.md`.

Tell me which to run, or which side BR-004 should follow.
