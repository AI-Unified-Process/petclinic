# M06-future-date-capped

**Expected class:** `agent`

## Change

`VisitForm` rejects dates more than one year ahead. BR-004 says any calendar date is accepted, and the `UC-009 BR-004` marker still says "no min or max". The tests only use dates two months ahead, so everything stays green.

## Expected finding

The code contradicts BR-004: dates more than one year ahead are rejected.
