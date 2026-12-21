# M14-length-error-without-limit

**Expected class:** `agent`

## Change

The BR-005 error message is "Description is too long" instead of "At most 255 characters". The A5 test asserts the new
message, so code and test agree.

## Why it is harder

The test is strong and green. Only A5 step 1 says what the message must contain: "an error on the description field
stating the maximum length".

## Expected finding

A5 is not met: the error message does not state the maximum length, and the A5 test asserts that message.
