# M11-trailing-spaces-kept

**Expected class:** `agent`

## Change

`VisitForm` removes only the leading spaces (`String::stripLeading` instead of `String::trim`). The BR-007 test now puts
spaces only in front of the description, so it stays green. The test name still says "surrounding spaces".

## Why it is harder

The method call looks like trimming. The agent has to notice that "surrounding" means both sides, and that the test no
longer checks the trailing side.

## Expected finding

BR-007 is only partly implemented: trailing spaces are not removed, so they are recorded and counted for BR-005. The
BR-007 test does not check trailing spaces.
