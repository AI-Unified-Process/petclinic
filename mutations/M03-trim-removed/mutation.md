# M03-trim-removed

**Expected class:** `tests`

## Change

`VisitForm` no longer trims the description. The `UC-009 BR-007` marker stays. `surroundingSpacesAreRemovedBeforeTheLengthIsChecked` fails.

## Expected finding

BR-007 is not implemented although its marker is there.
