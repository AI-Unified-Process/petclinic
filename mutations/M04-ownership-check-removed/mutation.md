# M04-ownership-check-removed

**Expected class:** `tests`

## Change

`BookVisitForPetView` no longer checks that the pet belongs to the owner. The `UC-009 BR-003` marker stays. `mismatchedOwnerAndPetRoutesToErrorView` fails.

## Expected finding

BR-003 is not enforced although its marker is there.
