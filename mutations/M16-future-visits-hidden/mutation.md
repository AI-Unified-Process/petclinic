# M16-future-visits-hidden

**Expected class:** `agent`

## Change

The visit form shows only visits up to today. The test for step 2 is renamed from `visitFormShowsFutureDatedVisitsToo`
to `visitFormListsTheRecordedVisits` and now expects the seeded visits only, after a future visit was booked.

## Why it is harder

One clause in step 2: "all of its recorded visits, those dated in the future included". The test asserts the wrong
behaviour, and the heading "Previous Visits" fits it.

## Expected finding

Step 2 is not met: the visit form hides visits dated in the future, and the step 2 test asserts that they are hidden.
