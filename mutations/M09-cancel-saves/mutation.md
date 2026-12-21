# M09-cancel-saves

**Expected class:** `agent`

## Change

Like M08, plus the Cancel button now saves the visit before it navigates away. A4 says the entered values are discarded. No test notices.

## Expected finding

A4 is implemented wrong: Cancel records the visit. And the test does not check it.
