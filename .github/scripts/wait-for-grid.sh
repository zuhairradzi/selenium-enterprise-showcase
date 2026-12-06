#!/usr/bin/env bash
# Waits until the Selenium Grid has the expected number of nodes registered.
#
#   bash .github/scripts/wait-for-grid.sh http://localhost:4444 2
#
# WHY: "docker compose up -d" returns as soon as the containers START, but the nodes
# need a few seconds to register with the hub. Tests started before that fail with
# "session not created" - an infrastructure failure we can simply avoid.
# An explicit wait with a timeout, never a fixed sleep.
set -euo pipefail

grid_url="${1:-http://localhost:4444}"
expected_nodes="${2:-1}"
timeout_seconds="${3:-120}"

deadline=$(( $(date +%s) + timeout_seconds ))
while (( $(date +%s) < deadline )); do
  nodes=$(curl -sf "$grid_url/status" | jq '[.value.nodes[] | select(.availability == "UP")] | length' 2>/dev/null || echo 0)
  if (( nodes >= expected_nodes )); then
    echo "Grid ready: $nodes node(s) up at $grid_url"
    exit 0
  fi
  echo "Waiting for Grid: $nodes/$expected_nodes node(s) up..."
  sleep 3   # polling interval inside a bounded loop, not a fixed wait
done

echo "::error title=Selenium Grid not ready::fewer than $expected_nodes node(s) after ${timeout_seconds}s"
exit 1
