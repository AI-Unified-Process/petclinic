# M12-same-date-order

**Expected class:** `agent`

## Change

`BookVisitForPetView` sorts the visits it shows by date and then by description, after the repository has already
returned them by date and booking order. So visits on the same date appear alphabetically in the visit form.
UC-005 still shows them in booking order.

## Why it is harder

The rule is not a rule of UC-009. Step 2 cites it ("in the order of UC-005 BR-001"), and UC-005 BR-001 says visits on
the same date appear in the order they were booked. The UC-005 tests check that, but only on the Owner Details view.
No UC-009 test has two visits on one date.

## Expected finding

Step 2 breaks UC-005 BR-001: the visit form lists visits on the same date by description, not in booking order. No
UC-009 test checks visits on the same date.
