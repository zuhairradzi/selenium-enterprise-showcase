#!/usr/bin/env bash
# Builds the GitHub Pages site: one Allure report per browser, each with its own trend.
#
#   bash .github/scripts/build-pages-site.sh https://<owner>.github.io/<repo> chrome firefox
#
# Expects results/allure-results-<browser>/ (downloaded artifacts) and writes site/.
#
# WHY HISTORY COMES FROM THE LIVE SITE: a CI runner starts empty every night. Each
# published report also publishes its history.jsonl, so the next run downloads it,
# appends tonight's run and publishes it again. No cache to expire, no extra branch.
set -euo pipefail

base_url="${1:?usage: build-pages-site.sh <pages-url> <browser>...}"
shift
history_file=".allure/history/report/history.jsonl"   # where allure-maven keeps the trend
mkdir -p site "$(dirname "$history_file")"

published=()
for browser in "$@"; do
  results="results/allure-results-$browser"
  if [[ ! -d "$results" ]]; then
    echo "::warning title=No results for $browser::the $browser job produced no Allure results"
    continue
  fi

  # Restore this browser's trend; the very first run has none, which is fine.
  if ! curl -sfL "$base_url/$browser/history.jsonl" -o "$history_file"; then
    rm -f "$history_file"
    echo "No earlier history for $browser - starting a new trend"
  fi

  rm -rf target/allure-results target/site/allure-maven-plugin
  mkdir -p target
  cp -r "$results" target/allure-results
  mvn -B -ntp allure:report

  mkdir -p "site/$browser"
  cp -r target/site/allure-maven-plugin/. "site/$browser/"
  cp "$history_file" "site/$browser/history.jsonl"
  published+=("$browser")
done

if (( ${#published[@]} == 0 )); then
  echo "::error::No report was built"
  exit 1
fi

# Landing page: one link per browser report.
{
  echo '<!doctype html><html lang="en"><head><meta charset="utf-8">'
  echo '<title>Selenium Enterprise Showcase - nightly reports</title>'
  echo '<style>body{font-family:system-ui,sans-serif;max-width:40rem;margin:3rem auto;padding:0 1rem}a{display:block;margin:.5rem 0;font-size:1.2rem}</style>'
  echo '</head><body><h1>Nightly regression</h1>'
  echo "<p>Built $(date -u '+%Y-%m-%d %H:%M UTC') from commit ${GITHUB_SHA:-local}.</p>"
  for browser in "${published[@]}"; do
    echo "<a href=\"$browser/\">Allure report - $browser</a>"
  done
  echo '</body></html>'
} > site/index.html

echo "Site built for: ${published[*]}"
