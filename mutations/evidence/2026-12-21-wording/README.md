# Wording mutations: 2026-12-21

After M14 (found 1/5), three more mutations each break one clause of UC-009 while code and test agree, and M14 ran
another five times. Agent: `claude -p "/aiup-core:use-case-coverage UC-009"`, blind snapshot, judge on. A real build
in this run confirms all four as `agent`.

## Detection

| Mutation                         | Clause in the spec                                         | Kind of clause    | Judge |
|----------------------------------|------------------------------------------------------------|-------------------|-------|
| M14-length-error-without-limit   | A5: "an error ... stating the maximum length"              | message content   | 2/5 (first run 1/5, together **3/10**) |
| M15-required-message-reworded    | A1: a "required" error on the description field            | message content   | **2/5** |
| M16-future-visits-hidden         | Step 2: "all of its recorded visits, those dated in the future included" | behaviour | 5/5 |
| M17-cancel-goes-to-find-owners   | A4: "returns to the Owner Details view"                    | navigation        | 5/5 |

Judge control: the five baseline reports against M15 to M17 give 0/15 hits.

## The pattern

The weakness is narrower than "wording". The agent finds a broken clause about **what the system does** (which visits
it shows, which view it opens), even when the test asserts the wrong behaviour. It misses a broken clause about **what
a message says**.

The reports show how. The agent writes a short description of each unit into its matrix, then checks code and tests
against that description, not against the spec:

| What the matrix row keeps                          | Runs | Found |
|----------------------------------------------------|------|-------|
| M14: "stating the maximum length"                  | 3    | 3     |
| M14: shortened, e.g. "field error, all values kept" | 7   | 0     |
| M15: `"required"` in quotes                        | 2    | 2     |
| M15: `required` without quotes, or dropped         | 3    | 0     |

So the outcome is decided when the agent writes the row, before it reads any code. In M15 run 1 the word "required"
is still there, without quotes: the agent read it as "the field is required", not as the text of the message.

## What this suggests for the skill

The agent could quote, not paraphrase, every message text a step or flow prescribes, and check that text against the
code. M14 and M15 are the regression tests for such a change.
