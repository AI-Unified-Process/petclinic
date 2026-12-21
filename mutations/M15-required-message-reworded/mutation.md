# M15-required-message-reworded

**Expected class:** `agent`

## Change

The error for a blank description is "Please enter a description" instead of "required". Both A1 tests assert the new
message. The date field keeps "required".

## Why it is harder

A wording detail, like M14. A1 step 1 asks for a "required" error on the description field. Code and tests agree.

## Expected finding

A1 is not met as written: the description error says "Please enter a description", not "required", and the A1 tests
assert that message.
