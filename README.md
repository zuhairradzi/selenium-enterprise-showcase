# Selenium Enterprise Showcase

[![PR smoke](https://github.com/zuhairradzi/selenium-enterprise-showcase/actions/workflows/pr.yml/badge.svg)](https://github.com/zuhairradzi/selenium-enterprise-showcase/actions/workflows/pr.yml)
[![Nightly regression](https://github.com/zuhairradzi/selenium-enterprise-showcase/actions/workflows/nightly.yml/badge.svg)](https://github.com/zuhairradzi/selenium-enterprise-showcase/actions/workflows/nightly.yml)
[![Manual run](https://github.com/zuhairradzi/selenium-enterprise-showcase/actions/workflows/manual.yml/badge.svg)](https://github.com/zuhairradzi/selenium-enterprise-showcase/actions/workflows/manual.yml)
[![Allure report](https://img.shields.io/badge/Allure-nightly%20report-orange)](https://zuhairradzi.github.io/selenium-enterprise-showcase/)

## Purpose

A **small-scale, full-shape** test automation framework, built for teaching. Beginners usually
start with a "kickstart" project: one file, hard-coded data, no reports. That is the right way to
learn Selenium, and the wrong way to run automation for a team. This repo shows the gap: every
layer a mature framework has is here, and each file is short enough (under ~150 lines) to read in class.

**Stack:** Java 21 · Maven · Selenium 4.54 (Selenium Manager) · TestNG 7 · Cucumber 7 ·
REST Assured 7 · Jackson · OpenCSV · AssertJ · Allure 3 · SLF4J + Log4j2 · Spotless ·
GitHub Actions · Selenium Grid (Docker)

**Systems under test (public practice sites only):**

| Suite  | System | What we test |
|--------|--------|--------------|
| UI     | [saucedemo.com](https://www.saucedemo.com) | login, inventory, cart, checkout |
| API    | [restful-booker.herokuapp.com](https://restful-booker.herokuapp.com) | auth, booking CRUD, contract |
| Hybrid | [automationintesting.online](https://automationintesting.online) | create data by API, check it in the UI (and back) |

---

## Kickstart repo vs this repo

| | Kickstart repo | This repo |
|---|---|---|
| **Locators** | Copied into every test | Private in page objects and components; page objects never assert |
| **Waits** | `Thread.sleep(3000)` | Explicit waits only (`Waits`), implicit wait = 0 |
| **Data** | Typed inline in the test | Builders for objects, CSV for case tables, unique values per run |
| **Config** | URLs hard-coded | `config/{env}.properties`, `-Denv=staging`, any key overridable with `-D` |
| **API** | Not used | REST Assured clients, JSON Schema contracts, API set-up for UI tests |
| **BDD** | None | Cucumber features on the same page objects and clients, run by tag |
| **Reporting** | A stack trace | Allure: steps, curl, screenshots, categories, trend; one-line summary |
| **Parallel** | One test at a time | Parallel TestNG + Cucumber, ThreadLocal driver, Selenium Grid |
| **CI/CD** | Run on your laptop | Smoke on every PR, nightly regression on Grid, manual runs, report on Pages |
| **Secrets** | Password in the code | `.env` locally, GitHub Secrets in CI, only `.env.example` committed |

---

## Architecture

```mermaid
flowchart TB
    subgraph CFG["1 · Config"]
        P["config/{env}.properties"]
        S[".env / GitHub Secrets"]
        CL["ConfigLoader<br/>-D &gt; env var &gt; .env &gt; properties"]
        P --> CL
        S --> CL
    end

    subgraph DRV["2 · Driver & support"]
        DF["DriverFactory<br/>ThreadLocal · local or Grid · headless"]
        W["Waits · PageLoadCheck<br/>explicit waits only"]
    end

    subgraph POM["3 · Pages & components"]
        BP["BasePage<br/>safe click/type, logged steps"]
        PG["Page objects<br/>no assertions"]
        CMP["HeaderComponent"]
        BP --> PG
        CMP --> PG
    end

    subgraph API["4 · API clients"]
        SPEC["ApiSpecs<br/>base URI, JSON, timeouts"]
        CLI["Auth · Booking · Room · Message clients"]
        CURL["ApiCallReporter<br/>curl + response in Allure"]
        SPEC --> CLI
        CURL --> SPEC
    end

    subgraph DATA["5 · Test data"]
        BLD["Builders"]
        CSV["CSV tables"]
        MOD["Jackson models"]
    end

    subgraph TST["6 · Tests & steps"]
        TN["TestNG tests<br/>@Test(groups=...)"]
        CU["Cucumber features + steps<br/>@smoke @api ..."]
    end

    subgraph REP["7 · Reporting & policies"]
        LIS["Listeners & hooks<br/>evidence · run summary"]
        RT["InfrastructureRetry<br/>infra failures only"]
        AL["Allure report<br/>categories · trend"]
        LIS --> AL
        RT --> AL
    end

    subgraph CI["8 · CI/CD"]
        GH["GitHub Actions<br/>PR smoke · nightly · manual"]
        GRID["Selenium Grid<br/>hub + Chrome + Firefox"]
        PAGES["GitHub Pages<br/>Allure report + trend"]
        GH --> GRID
        GH --> PAGES
    end

    CL --> DF
    CL --> SPEC
    DF --> BP
    W --> BP
    DATA --> TST
    POM --> TST
    API --> TST
    TST --> LIS
    REP --> GH
```

---

## Getting started

**Needs:** JDK 21+, Maven 3.9+, Chrome (or Firefox/Edge). Selenium Manager downloads the drivers.
Docker Desktop only if you want to run the Selenium Grid locally.

```bash
cp .env.example .env                    # then fill in the passwords (see "Practice credentials")
git config core.hooksPath .githooks     # once per clone: enables the pre-commit hook
mvn clean test -Psmoke                  # fast suite
mvn allure:serve                        # open the report
```

---

## How to run each suite

### Locally

| Command | What runs |
|---------|-----------|
| `mvn test` | Everything except `@wip` and the demo, env `dev` |
| `mvn test -Psmoke` | Smoke: the critical paths, target under 3 minutes |
| `mvn test -Pregression` | Smoke + regression |
| `mvn test -Papi` | API tests only (no browser) |
| `mvn test -Pui` | UI tests only |
| `mvn test -Phybrid` | API set-up + UI check |
| `mvn test -Dgroups=framework` | Self-tests of the framework (config, driver, data, retry rules) |
| `mvn clean test -Dgroups=demo -Dexclude.groups=none -Dcucumber.filter.tags=@none` | Classroom demo: three tests that fail on purpose, one per Allure category |

Combine with any of these:

| Option | Effect |
|--------|--------|
| `-Denv=staging` | Use `config/staging.properties` (headless, longer timeouts, 2 retries) |
| `-Dbrowser=firefox` / `edge` | Another browser; any config key can be overridden with `-D` |
| `-Dthreads=4` | Number of parallel tests |
| `-Dgrid.url=http://localhost:4444` | Run on the Selenium Grid instead of the local browser |

**On the local Selenium Grid** (Docker):

```bash
docker compose up -d                    # hub + Chrome node + Firefox node
mvn test -Pregression -Dgrid.url=http://localhost:4444 -Dbrowser=firefox -Dthreads=3
docker compose down
```

Grid dashboard: http://localhost:4444/ui · watch the browsers live: http://localhost:7900 (Chrome), http://localhost:7901 (Firefox).

### In CI (GitHub Actions)

| Workflow | Trigger | What it does |
|----------|---------|--------------|
| [`pr.yml`](.github/workflows/pr.yml) | Every pull request | Formatting check, build, `@smoke` headless. Warns if over 3 minutes. Uploads Allure results, logs and the TestNG report |
| [`nightly.yml`](.github/workflows/nightly.yml) | 02:00 MYT daily, or "Run workflow" | Starts the Grid with `docker compose`, runs regression on Chrome **and** Firefox (matrix, 3 parallel sessions each), publishes one Allure report per browser, with trend, to GitHub Pages |
| [`manual.yml`](.github/workflows/manual.yml) | Actions > Manual run > Run workflow | Pick `env` (staging/dev), `tags` (smoke/regression/api/ui/hybrid) and `browser` (chrome/firefox/edge) |

All three call the same script, `.github/scripts/run-tests.sh`, which writes the run summary to
the job page. Habits on show: pinned action and image versions, least-privilege `permissions`,
Maven dependency cache, outdated PR runs cancelled, `fail-fast: false` on the matrix, reports
uploaded even when tests fail, workflow inputs passed through env vars (no script injection).

**One-time setup on GitHub** (Settings > Secrets and variables > Actions; public practice values):

| Name | Kind | Value |
|------|------|-------|
| `SAUCE_USERNAME` | Variable | `standard_user` |
| `SAUCE_PASSWORD` | Secret | shown on the saucedemo login page |
| `BOOKER_USERNAME` | Variable | `admin` |
| `BOOKER_PASSWORD` | Secret | documented by restful-booker |
| `PLATFORM_ADMIN_USERNAME` | Variable | `admin` |
| `PLATFORM_ADMIN_PASSWORD` | Secret | documented by automationintesting.online |

Then Settings > Pages > Source: **GitHub Actions**, so the nightly job can publish the report.
Pull requests from forks get no secrets (GitHub's rule), so their smoke run fails at the first login.

---

## Reports

| Output | Where | For |
|--------|-------|-----|
| One-line summary | End of the console / CI job page | `RUN SUMMARY \| PASSED \| 25 tests \| 25 passed \| 0 failed \| 0 skipped \| 0 retried \| 0m 13s \| env=dev browser=chrome` |
| Allure report | `target/allure-results` → HTML | Steps, evidence, categories, trend |
| TestNG emailable report | `target/surefire-reports/emailable-report.html` | Fallback: one static file, no tooling |

```bash
mvn allure:serve            # build the report and open it in the browser
mvn allure:report           # or build target/site/allure-maven-plugin/index.html (one file, opens by double-click)
```

- **Behaviors**: Epic > Feature > Story > Severity, for TestNG (`@Epic`...) and Cucumber (`@epic=` / `@severity=` tags).
- **Attachments**: curl, response headers and body for every API call; screenshot, page source and
  browser console log for every failed UI test or scenario. Secrets are masked.
- **Categories**: *Infrastructure problems*, *Product defects*, *Test defects*
  (`src/test/resources/allure/categories.json`). A page that never loaded is infrastructure, not a broken locator.
- **Environment**: env, browser, groups, tags, threads, URLs, versions.
- **Trend**: last 20 runs. Locally kept in `.allure/history`; in CI downloaded from the published
  Pages site before each build and published again after it.

---

## Flaky-test policy

**Retry infrastructure failures only. Never retry a product defect or a broken test.**

| Failure | Example | Retried? |
|---------|---------|----------|
| Infrastructure | `net::ERR_CONNECTION_RESET`, `ConnectException`, Grid could not start a session, 502/503/504 | Yes, up to `retry.max` (dev 1, staging 2) |
| Product defect | An assertion failed: the system answered, but wrongly | **No**: reported at once |
| Test defect | Wrong locator, wait timed out, bad data | **No**: fix the test |

Why: a blanket "retry twice" turns an intermittent bug (a race condition, a slow query) into a
green build, and the bug ships. A test with a bad wait "passes on retry" forever instead of being
fixed. But a dropped connection to a shared practice site says nothing about the product, and red
builds for it teach the team to ignore red builds.

How: `RetryPolicy` puts `InfrastructureRetry` on every test (no test opts in or out). It retries
only when `InfrastructureFailures` matches, and that rule is read from the same `categories.json`
pattern Allure uses, so the report and the retry can never disagree. Every retry is logged
(`RETRY 1/2 of ...`), counted in the run summary (`n retried`) and kept in Allure's Retries tab:
a flaky environment stays visible, it is just not allowed to fail the build on its first hiccup.
A test that is flaky for any other reason gets fixed or quarantined with `@wip`, never retried.

---

## Parallel safety

Tests run in parallel (TestNG `parallel=methods`, Cucumber scenarios through a parallel
DataProvider, `-Dthreads`). These rules keep that safe:

- **One browser per test**: `DriverFactory` keeps the driver in a `ThreadLocal`; each test starts
  and quits its own (`DriverFactoryTest` proves no two threads share a session).
- **No shared mutable state in test classes**: TestNG uses ONE instance of a class for all its
  parallel methods, so per-test lists (bookings, rooms to clean up) are `ThreadLocal`, not fields.
- **Per-scenario state in Cucumber**: PicoContainer creates new `UiContext` / `ApiContext` for each scenario.
- **Unique data every run**: builders add a UUID or random value, so two tests never fight over the
  same booking, room or message, even on a shared public site.
- **Each test cleans up its own data** in `@AfterMethod(alwaysRun = true)` / `@After`, with a fresh token.
- **Thread-safe counters only**: e.g. retry counts live in a `ConcurrentHashMap` keyed by test + parameters.
- **Never rely on order**: no `dependsOnMethods`; a test that needs a booking creates one through the API.
- **Grid capacity**: `-Dthreads` should match `SE_NODE_MAX_SESSIONS` in `docker-compose.yml`; extra requests queue.

---

## Code style

- **Spotless** with palantir-java-format (4 spaces, 120 columns): `mvn spotless:apply` fixes,
  `mvn spotless:check` verifies. The check runs in the pre-commit hook, in `mvn verify` and on every PR.
- **Pre-commit hook** (`.githooks/pre-commit`, enable with `git config core.hooksPath .githooks`):
  blocks a staged `.env` and unformatted code, in seconds, before CI would.
- `.editorconfig` and `.gitattributes` keep indentation and LF line endings the same on Windows, Mac and Linux.

---

## Folder-by-folder guide

```text
selenium-enterprise-showcase/
├── .github/workflows/        pr.yml · nightly.yml · manual.yml
├── .github/scripts/          run-tests.sh · wait-for-grid.sh · build-pages-site.sh
├── .githooks/pre-commit      formatting + "no .env" check
├── docker-compose.yml        Selenium Grid: hub + Chrome node + Firefox node
├── allurerc.mjs              Allure 3 report config (categories, history size)
├── pom.xml                   dependencies, suites as profiles, Spotless, Allure
├── .env.example              names of the secrets (values go in .env, never committed)
└── src/test/
    ├── java/com/showcase/
    │   ├── config/  driver/  support/  pages/  components/  api/  data/
    │   ├── tests/  steps/  runners/  reporting/
    └── resources/
        ├── config/  features/  schemas/  testdata/  allure/  META-INF/services/
        └── log4j2.xml  cucumber.properties  allure.properties
```

| Folder | What is in it | Why it exists |
|--------|---------------|---------------|
| `config/` | `ConfigLoader`, `Config` | One place decides URLs, browser, timeouts and secrets: `-D` > env var > `.env` > `{env}.properties` |
| `driver/` | `DriverFactory`, `BrowserType` | Starts Chrome/Firefox/Edge, local or on Grid, one per thread |
| `support/` | `Waits`, `PageLoadCheck`, `Money` | Explicit waits and helpers, so no test ever sleeps |
| `pages/` | `BasePage`, `saucedemo/*`, `platform/*` | Page objects: private locators, fluent actions, every action logged, no assertions |
| `components/` | `HeaderComponent` | UI pieces shared by many pages, written once |
| `api/` | `ApiSpecs`, `ApiCallReporter`, `booker/*`, `platform/*` | API clients; every call shows up in the report as curl |
| `data/` | `TestUsers`, `CsvData`, `builders/`, `models/` | Test data: builders for objects, CSV for case tables, models for JSON |
| `tests/` | `ui/`, `api/`, `hybrid/`, `framework/`, base classes | TestNG tests: intent + assertions only; `framework/` tests the framework itself |
| `steps/` | `Hooks`, `context/`, `ui/`, `api/` | Cucumber step definitions: thin, they call pages and clients |
| `runners/` | `RunCucumberTest` | Runs Cucumber inside TestNG: one command, one parallel pool, one report |
| `reporting/` | listeners, `FailureEvidence`, `InfrastructureRetry`, `Epics` | Evidence on failure, run summary, retry policy, report labels |
| `resources/config/` | `dev.properties`, `staging.properties` | Settings per environment, no secrets |
| `resources/features/` | `login`, `cart`, `booking_api` | BDD scenarios with tags |
| `resources/schemas/` | `booking.schema.json` | API contract checked by the contract tests |
| `resources/testdata/` | `login-rejections.csv` | Data-driven cases: add a row, get a test |
| `resources/allure/` | `categories.json` | Product bug vs test bug vs infrastructure (also drives the retry policy) |
| `resources/META-INF/services/` | listener list | Registers listeners and the retry policy for every run, no XML suite needed |

---

## TestNG and Cucumber, side by side

Both drive the **same** page objects and API clients. Every Maven profile sets both filters, so
`-Psmoke` means "TestNG group `smoke` **and** Cucumber tag `@smoke`".

| | TestNG test | Cucumber scenario |
|---|---|---|
| Written in | `tests/ui/CartTest.java` | `features/cart.feature` + `steps/ui/CartSteps.java` |
| Suite marker | `@Test(groups = {"smoke", "ui"})` | `@smoke @ui` tags |
| Set-up / tear-down | `BaseUiTest` / `BaseApiTest` | `steps/Hooks` (tag-scoped: `@ui` gets a browser) |
| Shared state | `ThreadLocal` | PicoContainer `UiContext` / `ApiContext` per scenario |
| Failure evidence | `FailureArtifactsListener` | `Hooks` → same `FailureEvidence` helper |

Cucumber only: `mvn test -Dgroups=cucumber "-Dcucumber.filter.tags=@api and @regression"`.

## Hybrid tests: API for set-up, UI for the thing under test

| Test | Arrange | Act / Assert | Clean-up |
|---|---|---|---|
| `RoomHybridTest` | create a room with **one API call** | open the room page in the **UI**, check type, description, features | delete the room via API |
| `ContactMessageHybridTest` | none | send the contact form in the **UI** | read the stored message via **API**; delete it via API |

A pure-UI room test needs an admin login and a 7-field form: about 40 browser actions, each a
chance to time out. One API call does the same set-up in about 0.3 s, and the browser is used only
for what is being tested, so a failure points at the right place.

---

## Practice credentials

Published on each practice site. Put them in `.env` locally and in GitHub Secrets for CI, never in code.

| Variable | Where to find the value |
|----------|-------------------------|
| `SAUCE_USERNAME` / `SAUCE_PASSWORD` | Shown on the saucedemo.com login page |
| `BOOKER_USERNAME` / `BOOKER_PASSWORD` | restful-booker API docs, "CreateToken" |
| `PLATFORM_ADMIN_USERNAME` / `PLATFORM_ADMIN_PASSWORD` | automationintesting.online docs (admin login) |

## House rules (baked into the code)

- Page objects never assert; tests and steps do.
- Test data comes from builders or CSV, never inline literals.
- Every API call is logged as a curl command in the report.
- One smoke suite under 3 minutes runs on every PR.
- Secrets only come from CI secrets or `.env`; `.env.example` is committed.
- A failing test attaches a screenshot, page source, stack trace and browser console log.
- Explicit waits only. No `Thread.sleep`.
- Each test creates its own data and can run alone, in any order, in parallel.
- Retries are for known flaky infrastructure only, never to hide a bug.
