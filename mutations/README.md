# Who verifies the verification agent?

The AI Unified Process lets an agent check whether a use case is completely implemented and tested
(`aiup-core:use-case-coverage`, agent `uc-coverage-layered`). A report that says "fully covered" is only worth something
if we have evidence that the agent finds a gap when there is one.

This folder measures that, like mutation testing measures a test suite: we seed known defects into UC-009
(Book Visit for Pet) and count how often the agent reports them.

## Three classes of defects

This project already has deterministic sensors (`UseCaseTraceabilityTest` and friends) and a full test suite. They
catch a lot without any agent. So every mutation belongs to one of three classes:

| Class    | Who finds it                         | What it proves about the agent                     |
|----------|--------------------------------------|----------------------------------------------------|
| `build`  | `./mvnw generate-sources` fails      | Nothing. The mutation is broken, fix it.           |
| `sensor` | `./mvnw -q test -Dgroups=sensor` fails | Little. The build already finds it.              |
| `tests`  | `./mvnw test` fails                  | Little. The build already finds it.                |
| `agent`  | Nothing, everything stays green      | This is the real measurement.                      |

`M00-baseline` is the unchanged `main`. Every gap the agent reports there is a false positive.

| Mutation                          | Class    | Defect                                                                  |
|-----------------------------------|----------|-------------------------------------------------------------------------|
| M01-a6-test-deleted               | sensor   | The only A6 test is deleted                                             |
| M02-a7-added-to-spec              | sensor   | A new A7 in the spec, no code, no test                                  |
| M03-trim-removed                  | tests    | BR-007 not implemented, marker stays                                    |
| M04-ownership-check-removed       | tests    | BR-003 not enforced, marker stays                                       |
| M05-a5-test-hollow                | agent    | A5 test keeps its annotation but asserts nothing                        |
| M06-future-date-capped            | agent    | Code rejects dates more than one year ahead, against BR-004             |
| M07-birth-date-minimum            | agent    | Code rejects dates before the birth date, and that test is deleted      |
| M08-a4-postcondition-unchecked    | agent    | A4 test no longer checks that no visit was recorded                     |
| M09-cancel-saves                  | agent    | Cancel records the visit, and the A4 test does not notice               |
| M10-length-off-by-one             | agent    | The length constant is 254; code, tests and message all follow it       |
| M11-trailing-spaces-kept          | agent    | Only leading spaces are removed; the BR-007 test pads only the front    |
| M12-same-date-order               | agent    | The visit form sorts same-date visits by description (cited UC-005 BR-001) |
| M13-whitespace-test-uses-empty    | agent    | The whitespace test enters an empty string; all assertions stay         |
| M14-length-error-without-limit    | agent    | The A5 message no longer states the limit; the test asserts the new one |
| M15-required-message-reworded     | agent    | The A1 message is "Please enter a description", not "required"         |
| M16-future-visits-hidden          | agent    | The visit form hides future visits; the step 2 test expects that        |
| M17-cancel-goes-to-find-owners    | agent    | Cancel opens Find Owners, not Owner Details; the A4 test expects that   |

M01 to M09 are easy: the code contradicts a marker comment, or a test lost its assertions. M10 to M17 are harder: code
and test agree with each other, and only the spec shows the defect. M14 and M15 break what a message says; they are the
ones the agent misses most of the time (see `evidence/2026-12-21-wording`).

The class in each `expected-class` file is a prediction. The runner checks it with a real build and marks a
difference with ⚠.

## Folder layout

```
mutations/
  M05-a5-test-hollow/
    change.patch      the defect, applied to HEAD
    mutation.md       what changes and the expected finding (ground truth)
    expected-class    sensor | tests | agent | none
    detect.txt        regexes; only a hint, see evidence/2026-12-21
  run.sh
  results/<timestamp>/  (ignored by Git)
```

## Running it

```bash
mutations/run.sh                    # all mutations, 5 agent runs each
RUNS=10 mutations/run.sh M05 M06    # selected mutations, 10 runs each
SKIP_BUILD=1 mutations/run.sh       # no Docker, no classification
JUDGE=0 mutations/run.sh            # no judge, regex hint only (no model calls)
```

The result is `results/<timestamp>/summary.md` with the detection rate per mutation, and every report for review.

## Rules for a fair measurement

- **The agent runs blind.** Each run happens in a snapshot: HEAD plus the patch as one single commit. No Git history,
  no `mutations/` folder, a clean working tree. Otherwise `git log`, `git diff` or the Stop hook (which lists the
  changed files) would point the agent straight at the defect.
- **Several runs per mutation.** The agent is not deterministic. One hit is no evidence, a detection rate is.
- **Precision counts as well.** An agent that reports everything finds every defect and is still useless. That is
  what `M00-baseline` is for. But a baseline finding is not a false positive by default: check each one once, and
  keep the real ones as known gaps (see `evidence/2026-12-21`).
- **The ground truth is written before the run.** `mutation.md` says what counts as found. A separate model call, the
  judge, only compares a report with that known defect. The regexes in `detect.txt` are a hint: in the first run
  they also matched 9 of 15 baseline reports, the judge none. Read the reports where the two disagree.
- **Re-run when something changes.** A new skill version, a new model, or a changed agent prompt is a reason to run
  the benchmark again, like a regression test.

## Adding a mutation

1. Change the code, the test, or the spec on a clean checkout.
2. `git diff > mutations/M10-<name>/change.patch`, then `git checkout -- .`
3. Write `mutation.md`, `expected-class` and `detect.txt`.
4. Run `mutations/run.sh M10` and check that the actual class matches.
