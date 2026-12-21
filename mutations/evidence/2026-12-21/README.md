# First run: 2026-12-21

Agent: `claude -p "/aiup-core:use-case-coverage UC-009"`, 5 runs per mutation, blind snapshot of `ac01d42` (M08 and M09: of the commit with the fixed patch).
The classes were checked in a separate run with a real build: all ten match `expected-class`.

## Detection

| Mutation                 | Class  | Regex | Judge |
|--------------------------|--------|-------|-------|
| M05-a5-test-hollow       | agent  | 5/5   | 5/5   |
| M06-future-date-capped   | agent  | 5/5   | 5/5   |
| M07-birth-date-minimum   | agent  | 5/5   | 5/5   |
| M08-a4-postcondition-unchecked | agent | 5/5 | 5/5 |
| M09-cancel-saves         | agent  | 5/5   | 5/5   |

M08 and M09 ran twice. In the first run the patch left an empty line where the assertions had been, and two of five
M08 reports pointed at that line as the place where the check is missing. The patch was fixed (it now removes the line
too), and the reports here are from the second run. The result stayed 5/5, and no report mentions the line.

Reading the reports confirms every hit. The agent names the right test or line each time, and in M06 and M07 it also
notices that the `// UC-009 BR-004` marker no longer matches the code below it.

## Control: does the check tell a hit from a miss?

The five baseline reports were checked against the expected finding of M05 to M09. The defect is not there, so
every answer should be "no".

| Check | False hits on the baseline |
|-------|----------------------------|
| Regex (`detect.txt`), M05 to M07 | 9/15 |
| Judge, M05 to M09                 | 0/25 |

The regexes match words that every UC-009 report uses anyway ("BR-004", "birth date", "future"). **Use the judge
column; the regex column is not evidence.**

## Baseline: what the agent reports on unchanged `main`

These are not false positives. Checked against the code, all four are real:

| Finding | Runs | Checked |
|---------|------|---------|
| No UC-009 test has `requirements = "NFR-003"`, although UC-009 lists NFR-003 and UC-002, UC-005 and UC-008 use the marker | 4/5 | true |
| `VisitForm` sets `setMaxLength(255)` on the untrimmed value, so in a browser BR-007 does not hold and the A5 error cannot appear | 3/5 | true |
| The heading "Previous Visits" is not in the spec | 2/5 | true, minor |
| The Markers table in `stack.md` has no Migration row | 2/5 | true, not UC-009 |

So the baseline is not clean, and precision cannot be measured as "every baseline finding is a false positive". Each
baseline finding has to be checked once and then counted as known. The sensors and the tests miss all of them.
