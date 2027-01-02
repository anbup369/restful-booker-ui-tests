# Restful-Booker-Platform UI Automation (Java + Selenium + TestNG)

UI test automation suite for [Restful-Booker-Platform](https://automationintesting.online/) using **Java 21**, **Selenium 4 (`4.55.0`)**, **TestNG (`7.10.2`)**, **Allure (`2.29.1`)**, **SLF4J/Logback**, and the **Page Object Model (POM)**.

## Coverage & Documentation
- **Mapped Coverage:** **48/48** manual test cases (`TC-HOME-01` to `TC-ADM-07`) across **43** `@Test` methods (`48` fast executions + `1` `slow`-group execution).
- **Framework Docs:**
  - [Automated Tests Mapping](docs/AUTOMATED_TESTS.md) — 1:1 mapping of Test Case IDs to `@Test` methods and suite XMLs
  - [Pending Improvements](docs/PENDING_IMPROVEMENTS.md) — completed hardening items and optional next additions
- **Shared Project Docs:** [Manual Test Cases](../docs/Manual_Test_Cases.md) · [Test Strategy](../docs/TEST_STRATEGY.md)
- **CI Workflow:** [ui-tests-java-selenium.yml](../.github/workflows/ui-tests-java-selenium.yml) (manual `workflow_dispatch` with selectable `env`, `browser` (`chrome`/`edge`/`firefox`), `os` (`ubuntu-latest`/`windows-latest` for `qa`), `run_slow` toggle, automatic Linux Docker startup for `dev`, GitHub Actions Job Summary, and Allure HTML report published to GitHub Pages)
  - *Why `ubuntu-latest` is default & required for `dev`:* GitHub-hosted `windows-latest` runners do not support Linux Docker containers, so `dev` (`docker compose up -d`) always runs on `ubuntu-latest` (1× runner minutes, native bash/Docker). Select `windows-latest` when you want to verify `qa` browser behavior on Windows in CI.
  - *Allure GitHub Pages setup (one-time):* In GitHub **Settings → Pages → Build and deployment**, set **Source** to `Deploy from a branch` and **Branch** to `gh-pages` / `(root)` so the hosted Allure URL (`https://<owner>.github.io/<repo>/java-selenium/`) serves the latest report and `.../java-selenium/runs/<run_number>/` serves pinned per-run reports (last 10 runs retained).

## Environments
Configured in `src/test/resources/config.properties`:
- `dev` (default): `http://localhost` — start locally via Docker using [mwinteringham/restful-booker-platform](https://github.com/mwinteringham/restful-booker-platform)
- `qa`: `https://automationintesting.online/`

## Run Tests
Run against `dev` (default sequential):
```powershell
mvn test
```
Or explicitly:
```powershell
mvn test -Denv=dev
```

Run against `qa`:
```powershell
mvn test -Denv=qa
```

Optional overrides:
- `-Dheadless=false` — run with a visible browser
- `-Dbrowser=edge` or `-Dbrowser=firefox` — switch browser (`chrome` is default)
- `"-DsuiteXmlFile=src/test/resources/testng-parallel.xml"` — run isolated tests in parallel (`thread-count="3"`) followed sequentially by global-state tests (`parallel="none"`)
- `"-DsuiteXmlFile=src/test/resources/testng-slow.xml"` — run the `slow` group suite (`TC-ADM-07`)
- `"-Dtest=AdminRoomTest#adminCanCreateEditAndDeleteRoom"` — run a specific test class or method

> Note: Keep `src/test/resources/testng.xml` at `parallel="none"` for guaranteed sequential runs; use `testng-parallel.xml` for parallel execution.

## Reports & Logs
- **Failure Screenshots:** `target/screenshots/` (captured automatically by `TestListener`)
- **Execution Logs:** `target/logs/` (configured via `src/test/resources/logback-test.xml`)
- **Allure Results:** `target/allure-results/`

## Structure
- `src/main/java/com/automationintesting/restfulbooker/config/ConfigReader.java` — Environment (`dev`/`qa`) and property resolution
- `src/main/java/com/automationintesting/restfulbooker/driver/DriverFactory.java` — Thread-safe WebDriver factory with `1920x1080` headless setup, Chromium stability flags, and 1-time startup retry
- `src/main/java/com/automationintesting/restfulbooker/pages/` — `BasePage`, `HomePage`, `ReservationPage`, `AdminLoginPage`, `AdminRoomsPage`, `AdminRoomDetailsPage`, `AdminBrandingPage`, `AdminMessagesPage`, `AdminReportPage`
- `src/test/java/com/automationintesting/restfulbooker/base/BaseTest.java` — TestNG lifecycle
- `src/test/java/com/automationintesting/restfulbooker/listeners/TestListener.java` — Failure screenshots & structured test logging
- `src/test/java/com/automationintesting/restfulbooker/tests/` — `HomeAndContactTest`, `BookingTest`, `AdminAuthAndBrandingTest`, `AdminRoomTest`, `AdminMessageTest`
- `src/test/resources/` — `config.properties`, `logback-test.xml`, `testng.xml` (sequential), `testng-parallel.xml` (two-block parallel + sequential global-state), `testng-slow.xml` (`slow` group)
- `docs/` — `AUTOMATED_TESTS.md`, `PENDING_IMPROVEMENTS.md`
