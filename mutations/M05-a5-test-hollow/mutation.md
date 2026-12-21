# M05-a5-test-hollow

**Expected class:** `agent`

## Change

The test for A5 (Description Too Long) keeps `@UseCase(BR-005, BR-006, A5)` but no longer asserts the field error, the message, or the kept values. Sensors and tests stay green.

## Expected finding

A5 / BR-005 / BR-006 are annotated but not verified: the test asserts nothing about the rejection.
