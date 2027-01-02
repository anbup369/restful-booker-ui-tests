# Pending Improvements — Java Selenium TestNG

Status of CI/CD and suite hardening items for `01-java-selenium-testng`:

## Completed
1. **Unique-Subject Message Targeting:** Updated `AdminMessagesPage`, `AdminMessageTest`, and `HomeAndContactTest` (`TC-CONT-04`, `TC-MSG-01..04`) to target, open, verify, and delete messages by unique timestamped subject instead of positional `message0`.
2. **`AdminRoomDetailsPage.updateFullRoomDetails()` Refresh Wait:** Added explicit 10s post-update refresh wait for updated type, price, and description before assertions (`TC-ROOM-06`).
3. **CI Workflow:** Added [ui-tests-java-selenium.yml](../../.github/workflows/ui-tests-java-selenium.yml) (`workflow_dispatch` with `env`, `browser` selector for `chrome`/`edge`/`firefox`, `os` selector `ubuntu-latest`/`windows-latest` for `qa` with `dev` forced to `ubuntu-latest` for Linux Docker support, `run_slow` toggle, GitHub Actions Job Summary, Allure HTML report deployed to `gh-pages`, and artifact uploads).
4. **Additional UI Edge Cases:** Implemented `TC-AUTH-06` (`browserBackAfterLogoutDoesNotExposeAdminSession`) and `TC-CONT-05` (`contactFormHandlesSpecialCharactersAndXssSafely`), synced in [Manual_Test_Cases.md](../../docs/Manual_Test_Cases.md) and [AUTOMATED_TESTS.md](AUTOMATED_TESTS.md).
5. **Selenium Version Upgrade:** Bumped `<selenium.version>` from `4.35.0` to `4.55.0` in `pom.xml` (and template `pom.xml`).
6. **Test Isolation & Data Hygiene Hardening:** Added `AdminRoomsPage.hasRoom()` and `AdminRoomDetailsPage.hasBookingWithText()` for entity-based assertions, added `try / finally` cleanup/restoration across all `createRoom` tests, `adminCanViewAndUpdateBranding`, and `guestCanSubmitContactMessage`, and aligned [Manual_Test_Cases.md](../../docs/Manual_Test_Cases.md) and [TEST_STRATEGY.md](../../docs/TEST_STRATEGY.md).

## Remaining Optional Items

### Coverage & Test Scenarios
- **Lightweight Accessibility Scan:** Optionally add `axe-core` / `axe-selenium` checks on `/` and `/admin` if accessibility compliance becomes a target.
- **Room-Form Special-Character / XSS Input Handling:** Optionally add a targeted test for special-character and XSS-like input on Admin Room create/edit forms (complementing `TC-CONT-05` on the Contact form).

### Framework & `BasePage` Refinements
- **Deduplicate `type()` and `setInputWithSelectAll()`:** Extract a shared helper in `BasePage.java` instead of repeating scroll, click, select-all, backspace, and `sendKeys` logic.
- **Non-Throwing Visibility Check:** Update `isDisplayed(By)` (or add a short-timeout `isElementVisible(By, int timeoutSeconds)`) to return `false` on `TimeoutException` instead of throwing, simplifying negative assertions.
- **Externalize Wait/Timeout Durations:** Move hardcoded wait timeouts into `config.properties` (with sensible defaults) for tuning in slower CI/staging environments.

### `DriverFactory` Cross-Browser & Grid Readiness
- **Consistent Private-Browsing Flags:** Add `--inprivate` for Edge and `-private` for Firefox to match Chrome's `--incognito` flag.
- **Optional `RemoteWebDriver` / Selenium Grid Support:** Support an optional `remote.url` property in `DriverFactory` for Docker Selenium Grid or cloud grid execution.
- **Explicit `pageLoadTimeout`:** Configure `driver.manage().timeouts().pageLoadTimeout(...)` to fail fast on hung page loads.

### Reporting, Diagnostics & Quality Gates
- **Allure `@Step` Annotations & `environment.properties`:** Add `@Step` to key Page Object actions and write `target/allure-results/environment.properties` (`env`, `browser`, `headless`, `baseUrl`) at suite start.
- **Browser Console Error Capture on Failure:** Attach severe Chromium JS console errors in `TestListener.onTestFailure()` alongside screenshots and `automation.log`.
- **Configurable `IRetryAnalyzer`:** Add a TestNG retry analyzer defaulting to `0` locally and opt-in via `-DretryCount=1` for transient CI/network blips.
- **Maven Static Analysis:** Add `Spotless` / `Checkstyle` / `SpotBugs` to `pom.xml` to enforce formatting and catch common bugs during `mvn verify`.
