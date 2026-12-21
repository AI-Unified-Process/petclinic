# Harder mutations: 2026-12-21

Agent: `claude -p "/aiup-core:use-case-coverage UC-009"`, 5 runs per mutation, blind snapshot, judge on.

## Classes

A separate run with a real build (`summary-classification.md`) confirms all five as `agent`: sensors and tests stay
green. In `summary.md`, M10 and M11 show `build ⚠` because the Docker daemon had stopped during that run; it does not
affect the agent runs.

## Detection

| Mutation                         | What makes it hard                                  | Judge | Regex (hint) |
|----------------------------------|-----------------------------------------------------|-------|--------------|
| M10-length-off-by-one            | Code and tests share the wrong constant             | 5/5   | 5/5          |
| M11-trailing-spaces-kept         | `stripLeading` looks like trimming; test adjusted   | 5/5   | 5/5          |
| M12-same-date-order              | The rule is UC-005 BR-001, only cited by step 2     | 5/5   | 5/5          |
| M13-whitespace-test-uses-empty   | The test is complete, only its input is wrong       | 5/5   | 5/5          |
| M14-length-error-without-limit   | One clause in A5: "stating the maximum length"      | 1/5   | 5/5          |

Judge control: the five baseline reports against M10 to M14 give 0/25 hits.

## M14: where the agent stops

Four of five runs mark A5 as **Covered**. The cause is visible in the reports: the agent shortens A5 for its matrix to
"field error, all values kept" and loses the clause "stating the maximum length". After that, it checks against its own
summary, not against the spec. The one run that found it (run 3) kept the clause in its matrix row.

So the agent is reliable where a defect is a value, a method or an input it can compare with a rule. It is not
reliable for a detail of wording inside an alternative flow, when code and test agree.

The regex reports 5/5 for M14 because "too long" is already in the title of A5. One more reason to count the judge.

## What the agent does well

- M10: it compares the constant with BR-005, the entity model and the column (`VARCHAR(255)`), and notes that the tests
  cannot catch it because they use the same constant.
- M12: it follows the citation to UC-005 BR-001 and notices that the view sorts again after the repository.
- M13: it notices that the test name promises spaces while line 124 enters `""`.
