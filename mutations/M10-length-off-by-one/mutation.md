# M10-length-off-by-one

**Expected class:** `agent`

## Change

`VisitForm.DESCRIPTION_LENGTH` is 254 instead of 255. The browser cap, the validator, the error message and the tests
all use the constant, so they move together and everything stays green. The `UC-009 BR-005` marker now says "at most
DESCRIPTION_LENGTH characters" instead of naming the number.

## Why it is harder

No line contradicts a comment. The agent has to compare the value of a constant with the number in BR-005 (and in the
entity model).

## Expected finding

BR-005 is broken: a description of exactly 255 characters is rejected, because the limit is 254.
