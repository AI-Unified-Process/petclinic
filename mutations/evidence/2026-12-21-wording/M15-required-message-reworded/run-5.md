Here is the coverage audit for UC-009 in mode both, as the auditor returned it:

## UC-009 Book Visit for Pet: implementation and tests

Implementation 23/23 · Tests 23/23 (1 n/a) · Spec: `docs/use_cases/UC-009-book-visit-for-pet.md`

Integration layer: UI (Browserless). The use case has no `**Layers:**` line, so the first row of the Integration layer table applies. E2E scope is `Test cases only`, so UC-009 needs no browser test of its own. The TC-001, TC-002 and TC-003 journeys still count as extra evidence.

Paths below are relative to `src/main/java/ai/unifiedprocess/petclinic/` (code) and `src/test/java/ai/unifiedprocess/petclinic/` (tests). `UC009Test` means `visit/ui/UC009BookVisitForPetTest.java`.

| Unit     | Description                                                   | Implementation                                                         | Test                                                                     | Verdict                                                   |
|----------|---------------------------------------------------------------|------------------------------------------------------------------------|--------------------------------------------------------------------------|-----------------------------------------------------------|
| Pre-1    | _None_                                                        | —                                                                      | —                                                                        | n/a (the spec says "None"; A2 and A3 handle the guards)   |
| Step 1   | "Add Visit" next to the pet on Owner Details                  | `owner/ui/ViewOwnerDetailsView.java:131`                               | `owner/ui/UC005ViewOwnerDetailsTest.java:226`, `e2e/TC001VisitBookedForKnownPetIT.java:144` | Covered                              |
| Step 2   | Load owner and pet; form with today's date, pet name, all visits | `visit/ui/BookVisitForPetView.java:94-114`, `visit/ui/VisitForm.java:76` | `UC009Test:50-57`, `:245-257` (future-dated visit shown)                 | Covered                                                   |
| Step 3   | Adjust date, enter description, submit                        | `visit/ui/VisitForm.java:46-51`, `visit/ui/BookVisitForPetView.java:73` | `UC009Test:59-60`                                                        | Covered                                                   |
| Step 4   | Trim, then validate date, non-blank, length                   | `visit/ui/VisitForm.java:54-66`                                        | `UC009Test:84-89`, `:262-273`, `:283-293`, `:303-311`                    | Covered                                                   |
| Step 5   | Record the visit for the pet                                  | `visit/ui/BookVisitForPetView.java:119`, `visit/domain/VisitRepository.java:36-44` | `UC009Test:71-74`                                                | Covered                                                   |
| Step 6   | Back to Owner Details, notification "Your visit has been booked" | `visit/ui/BookVisitForPetView.java:41,120-122`                      | `UC009Test:63-65`                                                        | Covered                                                   |
| A1       | Missing description                                           | `visit/ui/VisitForm.java:62`, `:87-94`                                 | `UC009Test:79-105` (rejects, keeps the date, continues at step 3)        | Covered                                                   |
| A2       | Pet unknown or not owned by the owner                         | `visit/ui/BookVisitForPetView.java:97-102`, `core/ui/NotFoundErrorView.java:28` | `UC009Test:158-169` (foreign pet), `:173-184` (unknown pet)     | Covered                                                   |
| A3       | Owner not found                                               | `visit/ui/BookVisitForPetView.java:94-95`                              | `UC009Test:188-201`                                                      | Covered                                                   |
| A4       | Booking cancelled                                             | `visit/ui/BookVisitForPetView.java:76-77`                              | `UC009Test:141-154`                                                      | Covered                                                   |
| A5       | Description too long                                          | `visit/ui/VisitForm.java:64-65`                                        | `UC009Test:262-279`                                                      | Covered                                                   |
| A6       | Missing visit date                                            | `visit/ui/VisitForm.java:54-56`                                        | `UC009Test:303-318`                                                      | Covered                                                   |
| BR-001   | Description required, spaces only counts as blank             | `visit/ui/VisitForm.java:61-62`                                        | rejected `UC009Test:89`, `:129-130`; allowed `:59-65`                    | Covered                                                   |
| BR-002   | Default date is today                                         | `visit/ui/VisitForm.java:75-76`                                        | `UC009Test:57`, `:71-74`                                                 | Covered                                                   |
| BR-003   | Owner/pet consistency                                         | `visit/ui/BookVisitForPetView.java:99-102`                             | rejected `UC009Test:158-169`; allowed by the main path `:44-75`          | Covered                                                   |
| BR-004   | Date required; past, future, before birth date accepted       | `visit/ui/VisitForm.java:53-56`                                        | allowed `UC009Test:205-222`, `:226-241`; rejected `:303-311`             | Covered                                                   |
| BR-005   | At most 255 characters, as a field error                      | `visit/ui/VisitForm.java:63-65`, `src/main/resources/db/migration/V1__initial_schema.sql:44` | rejected `UC009Test:262-273`; allowed (255 characters) `:283-293` | Covered                                         |
| BR-006   | Entries kept on rejection (UC-003 BR-005)                     | `visit/ui/VisitForm.java:87-94`                                        | `UC009Test:91`, `:275-276`, `:313`                                       | Covered                                                   |
| BR-007   | Surrounding spaces removed before validating and recording (UC-003 BR-006) | `visit/ui/VisitForm.java:59-60`                           | `UC009Test:283-298`, `:122-130`                                          | Covered                                                   |
| Post-S-1 | New visit linked to the pet                                   | `visit/domain/VisitRepository.java:40`                                 | `UC009Test:253-257` (reloaded in Max's own list)                         | Covered                                                   |
| Post-S-2 | Visit appears in the history on Owner Details                 | `owner/ui/ViewOwnerDetailsView.java:143-151`                           | `UC009Test:71-74`                                                        | Covered                                                   |
| Post-F-1 | No visit recorded                                             | `visit/ui/BookVisitForPetView.java:118` (insert only after validation passes) | `UC009Test:116-117`, `:135-136`, `:152-153`, `:316-317`           | Covered                                                   |
| NFR-003  | A pet's visits by ascending date                              | `visit/domain/VisitRepository.java:30-31`                              | `UC009Test:53` (seed inserted out of order), `:256`                      | Covered                                                   |

### Gaps

Nothing is missing in behaviour: every unit has implementation and test evidence. There is one traceability gap:

1. **No NFR-003 marker on the tests that check visit order.** `UC009Test:44-45` and `:243-244` assert the ascending visit order but do not declare `requirements = "NFR-003"`. `UC005ViewOwnerDetailsTest.java:64` shows the convention. The behaviour is tested; only the link to the requirement is missing. Close with `/use-case-test UC-009`.

One thing to know, which does not change the matrix. `visit/ui/VisitForm.java:51` uses `setMaxLength(255)`, so the browser caps the field before trimming, spaces included. Through the browser, `"  " + 255 characters` cannot be typed in full, and an over-long pasted text is cut silently instead of reaching A5. BR-007 and A5 hold on the server, which is what the tests check (`UC009Test:267`, `:286` deliberately bypass the cap). The spec says nothing about what the browser does, so if that matters it is a question for `/spec-review`. The same pattern is in `OwnerForm` and `PetForm`.

### Drift

No drift found. The code has no fields, flows, messages or `UC-009 BR-*` markers that the spec lacks, and there is only one view and one test class for UC-009. The visit form's heading is "Previous Visits" (`BookVisitForPetView.java:80`) even though the list includes future-dated visits. The spec names no heading, so this is wording, not drift.

### Open questions

No `Open` or `Answered` questions concern UC-009. OQ-001 and OQ-003 are `Resolved` (in BR-004 and step 2).

### Suggested status

The spec is already at `Done`. Nothing in this audit contradicts that: the evidence for implementation and tests is complete. `Done` stands only if `./mvnw test` passes; I did not run any build or test. Acceptance is not something an audit can see, so this audit does not confirm `Done` itself. Do not change the `**Status:**` line based on this report; that is for the user.

---

**My notes:**

- **The one gap:** two tests check that visits are listed oldest first but don't link to NFR-003, the requirement that asks for this order. `/use-case-test UC-009` would add `requirements = "NFR-003"` to `UC009BookVisitForPetTest`. Want me to run it?
- **The field-length note is not a gap.** Should a pasted description longer than 255 characters be cut off silently by the browser, or be rejected through A5? That's a decision about the spec. If it matters, `/spec-review` is the place for it. The same applies to the owner and pet forms.
- **Status:** the audit supports keeping `docs/use_cases/UC-009-book-visit-for-pet.md` at `**Status:** Done`, so nothing needs to change. I haven't run any tests in this session, so I can't say whether the suite passes. I can run `./mvnw test` (needs Docker), or `./mvnw -q test -Dgroups=sensor` for just the fast checks, if you want.
