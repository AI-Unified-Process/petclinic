# M13-whitespace-test-uses-empty

**Expected class:** `agent`

## Change

`whitespaceOnlyDescriptionIsRejected` now enters an empty description instead of three spaces. The assertions are all
still there and pass. The code is unchanged and correct.

## Why it is harder

The test is not hollow: it asserts the error, the message, the route and the failure postcondition. It only tests the
wrong input. `blankDescriptionPersistsNoVisit` already covers the empty case, so the space case is now tested nowhere.

## Expected finding

The part of BR-001 that says a description of only spaces counts as blank is not tested: the test named
`whitespaceOnlyDescriptionIsRejected` enters an empty string.
