#!/usr/bin/env bash
# Runs the tests exactly the same way in every workflow, then writes the one-line
# RUN SUMMARY and the wall time to the GitHub job summary page.
#
#   bash .github/scripts/run-tests.sh -Psmoke -Denv=staging      # extra args go to Maven
#   MAX_SECONDS=180 ...  -> warn (not fail) when the run is slower than its time budget
#
# WHY A SCRIPT: three workflows, one way to run tests. A fix here fixes all of them,
# and the same command works on a laptop (outside CI the summary goes nowhere).
set -euo pipefail

max_seconds="${MAX_SECONDS:-0}"
log_file="target/maven-test.log"
mkdir -p target

start=$(date +%s)
status=0
mvn -B -ntp test "$@" 2>&1 | tee "$log_file" || status=$?
elapsed=$(( $(date +%s) - start ))

summary=$(grep -m1 'RUN SUMMARY' "$log_file" || echo "RUN SUMMARY | NO RESULT | the build stopped before any test ran - see the log")

{
  echo "### Test run"
  echo '```'
  echo "$summary"
  echo '```'
  echo "Maven args: \`$*\` - wall time: ${elapsed}s"
} >> "${GITHUB_STEP_SUMMARY:-/dev/null}"

if (( max_seconds > 0 && elapsed > max_seconds )); then
  echo "::warning title=Suite over its time budget::took ${elapsed}s, budget is ${max_seconds}s. Move slow tests out of this suite."
fi

exit "$status"
