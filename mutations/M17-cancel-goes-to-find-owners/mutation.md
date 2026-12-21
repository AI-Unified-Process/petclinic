# M17-cancel-goes-to-find-owners

**Expected class:** `agent`

## Change

Cancel navigates to the Find Owners view instead of the Owner Details view. The A4 test asserts the route `owners/find`.

## Why it is harder

A4 step 1 names the target: "returns to the Owner Details view". Code and test agree on another view.

## Expected finding

A4 is not met: Cancel returns to Find Owners, not to the Owner Details view, and the A4 test asserts that route.
