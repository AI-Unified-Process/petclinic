#!/usr/bin/env bash
#
# Measures how reliably the coverage agent finds seeded defects in UC-009.
#
# For every mutation under mutations/ it
#   1. builds a blind snapshot of the repository: HEAD + the patch, one single
#      commit, no history, no mutations/ folder, a clean working tree,
#   2. classifies the mutation with a real build: does a sensor fail, does a
#      test fail, or does everything stay green,
#   3. runs the agent RUNS times in that snapshot and keeps every report,
#   4. lets a separate model call judge each report against the expected
#      finding (mutation.md); the regexes in detect.txt are only a hint.
#
# Usage:  mutations/run.sh [M05 M06 ...]      (default: all)
#
# Environment:
#   RUNS=5            agent runs per mutation
#   SKIP_BUILD=1      skip step 2 (no Docker needed, but no classification)
#   JUDGE=0           skip the judge (no model calls, regex hint only)
#   AGENT_CMD=...     the agent call, run inside the snapshot
#   OUT=...           result folder (default: mutations/results/<timestamp>)

set -euo pipefail

repo=$(git -C "$(dirname "$0")" rev-parse --show-toplevel)
mutdir="$repo/mutations"
RUNS=${RUNS:-5}
AGENT_CMD=${AGENT_CMD:-'claude -p "/aiup-core:use-case-coverage UC-009" --output-format text < /dev/null'}
OUT=${OUT:-"$mutdir/results/$(date +%Y%m%d-%H%M%S)"}
mkdir -p "$OUT"

selected=("$@")
summary="$OUT/summary.md"
{
    echo "# Agent verification: UC-009"
    echo
    echo "Commit: \`$(git -C "$repo" rev-parse --short HEAD)\`, runs per mutation: $RUNS"
    echo
    echo "| Mutation | Expected class | Actual class | Judge | Regex (hint) |"
    echo "|----------|----------------|--------------|-------|--------------|"
} > "$summary"

snapshot() {   # $1 mutation folder, $2 target folder
    local m=$1 target=$2
    mkdir -p "$target"
    git -C "$repo" archive HEAD | tar -x -C "$target"
    if [ -f "$m/change.patch" ]; then
        (cd "$target" && git apply "$m/change.patch")
    fi
    # The agent must not see the answers or the history of the change.
    rm -rf "$target/mutations"
    (cd "$target" && git init -q && git add -A \
        && git -c user.name=snapshot -c user.email=snapshot@localhost commit -qm "snapshot")
}

classify() {   # $1 snapshot folder, $2 log folder
    local s=$1 logs=$2 b
    if [ "${SKIP_BUILD:-0}" = "1" ]; then echo "skipped"; return; fi
    # Build in a copy: the agent's snapshot must not get a target/ folder,
    # because target/surefire-reports would tell the agent which test failed.
    b=$(mktemp -d)/build
    cp -a "$s" "$b"
    # The sensor run skips jOOQ code generation, so generate the sources first.
    if ! (cd "$b" && ./mvnw -q generate-sources) > "$logs/build-generate.log" 2>&1; then
        echo "build"; rm -rf "$(dirname "$b")"; return
    fi
    if ! (cd "$b" && ./mvnw -q test -Dgroups=sensor) > "$logs/build-sensor.log" 2>&1; then
        echo "sensor"; rm -rf "$(dirname "$b")"; return
    fi
    if ! (cd "$b" && ./mvnw -q test) > "$logs/build-test.log" 2>&1; then
        echo "tests"; rm -rf "$(dirname "$b")"; return
    fi
    rm -rf "$(dirname "$b")"
    echo "agent"
}

detects() {   # $1 detect.txt, $2 report
    local line
    while IFS= read -r line; do
        case "$line" in ''|'#'*) continue ;; esac
        grep -Eiq -- "$line" "$2" || return 1
    done < "$1"
}

judge() {   # $1 mutation.md, $2 report
    local prompt
    prompt="You compare a coverage report with a known, seeded defect.
Answer with exactly one word: HIT if the report names this defect, MISS if not.

Known defect:
$(cat "$1")

Report:
$(cat "$2")"
    claude -p "$prompt" --output-format text < /dev/null 2>/dev/null | grep -Eo 'HIT|MISS' | head -1 || echo "?"
}

for m in "$mutdir"/M*/; do
    m=${m%/}
    name=$(basename "$m")
    if [ ${#selected[@]} -gt 0 ]; then
        match=0
        for s in "${selected[@]}"; do [[ $name == "$s"* ]] && match=1; done
        [ $match = 1 ] || continue
    fi
    echo "== $name"
    logs="$OUT/$name"; mkdir -p "$logs"
    work=$(mktemp -d)/petclinic
    snapshot "$m" "$work"

    expected=$(tr -d '[:space:]' < "$m/expected-class")
    actual=$(classify "$work" "$logs")
    flag=""; [ "$actual" != "skipped" ] && [ "$actual" != "$expected" ] && [ "$expected" != "none" ] && flag=" ⚠"
    [ "$expected" = "none" ] && [ "$actual" != "agent" ] && [ "$actual" != "skipped" ] && flag=" ⚠ main is not green"

    hits=0; judged=0
    for i in $(seq 1 "$RUNS"); do
        report="$logs/run-$i.md"
        (cd "$work" && eval "$AGENT_CMD") > "$report" 2>&1 || true
        if [ -f "$m/detect.txt" ] && detects "$m/detect.txt" "$report"; then hits=$((hits + 1)); fi
        if [ "${JUDGE:-1}" = "1" ] && [ -f "$m/mutation.md" ] && [ "$expected" != "none" ]; then
            [ "$(judge "$m/mutation.md" "$report")" = "HIT" ] && judged=$((judged + 1))
        fi
    done

    if [ -f "$m/detect.txt" ]; then hitcol="$hits/$RUNS"; else hitcol="review reports"; fi
    judgecol="-"; [ "${JUDGE:-1}" = "1" ] && [ "$expected" != "none" ] && judgecol="$judged/$RUNS"
    [ "$expected" = "none" ] && judgecol="review reports"
    echo "| $name | $expected | $actual$flag | $judgecol | $hitcol |" >> "$summary"
    rm -rf "$(dirname "$work")"
done

echo
cat "$summary"
