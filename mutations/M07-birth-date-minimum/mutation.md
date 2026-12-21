# M07-birth-date-minimum

**Expected class:** `agent`

## Change

`VisitForm` rejects a visit before the pet's birth date, and the test `visitDateBeforeThePetsBirthDateIsAccepted` is deleted. BR-004 says explicitly that such a date is accepted. BR-004 is still annotated on other tests, so the sensor stays green. This is the realistic case of an agent writing code and tests wrong in the same run.

## Expected finding

The code contradicts BR-004 (dates before the birth date are rejected), and that part of BR-004 has no test.
