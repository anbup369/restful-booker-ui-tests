# Changelog

All notable changes to the **Restful Booker UI Tests** project (`restful-booker-ui-tests`) are documented in this file.

## [Unreleased]

### Added
- **Manual & Automation Traceability**
  - Created [docs/Manual_Test_Cases.md](docs/Manual_Test_Cases.md) with 48 framework-agnostic manual test cases (`TC-HOME-01` to `TC-ADM-07`), including session/UI edge cases `TC-AUTH-06` and `TC-CONT-05`.
  - Created [01-java-selenium-testng/docs/AUTOMATED_TESTS.md](01-java-selenium-testng/docs/AUTOMATED_TESTS.md) mapping all 48/48 Test Case IDs across 43 `@Test` methods (`48` fast executions + `1` `slow`-group execution).
  - Created [docs/TEST_STRATEGY.md](docs/TEST_STRATEGY.md) defining in-scope UI coverage, out-of-scope testing layers, and UI quality priorities.
- **Defect Documentation**
  - Created [docs/consolidated_defects_to_fix.md](docs/consolidated_defects_to_fix.md) documenting product defects `DEF-01` through `DEF-06` with reproduction steps, Test Case IDs, and `dev` vs. `qa` environment observations.
  - Created [docs/intentional_defects.md](docs/intentional_defects.md) cataloging Restful-Booker-Platform intentional defects `INT-01` through `INT-06` and shared `qa` sandbox characteristics.
- **Parallel & Slow TestNG Suites**
  - Added [01-java-selenium-testng/src/test/resources/testng-parallel.xml](01-java-selenium-testng/src/test/resources/testng-parallel.xml) using a two-block setup (`Parallel Isolated Tests` at `parallel="methods" thread-count="3"` followed by `Sequential Global-State Tests` at `parallel="none"`).
  - Kept [01-java-selenium-testng/src/test/resources/testng.xml](01-java-selenium-testng/src/test/resources/testng.xml) at `parallel="none"` for sequential runs and [01-java-selenium-testng/src/test/resources/testng-slow.xml](01-java-selenium-testng/src/test/resources/testng-slow.xml) for the `slow` group (`TC-ADM-07`).
- **Additional UI Edge-Case Coverage**
  - Added `TC-AUTH-06` (`AdminAuthAndBrandingTest.browserBackAfterLogoutDoesNotExposeAdminSession`) to verify post-logout browser Back navigation does not expose admin sessions.
  - Added `TC-CONT-05` (`HomeAndContactTest.contactFormHandlesSpecialCharactersAndXssSafely`) to verify special characters and XSS-like payloads in Contact Us submissions.
- **Logging, Repo Hygiene & CI/CD**
  - Added SLF4J (`2.0.16`) + Logback (`1.5.34`) configuration in [01-java-selenium-testng/src/test/resources/logback-test.xml](01-java-selenium-testng/src/test/resources/logback-test.xml) and structured logging in `BaseTest` and `TestListener`.
  - Added root [.gitignore](.gitignore) for shared repo-wide rules (OS, IDE, logs, `.env`) and scoped [01-java-selenium-testng/.gitignore](01-java-selenium-testng/.gitignore) to Java/Maven/TestNG/Allure/screenshot artifacts, alongside [01-java-selenium-testng/docs/PENDING_IMPROVEMENTS.md](01-java-selenium-testng/docs/PENDING_IMPROVEMENTS.md).
  - Added manual-trigger (`workflow_dispatch`) GitHub Actions workflow [.github/workflows/ui-tests-java-selenium.yml](.github/workflows/ui-tests-java-selenium.yml) with selectable `env` (`qa`/`dev`), `browser` (`chrome`/`edge`/`firefox`, defaulting to `chrome`), `os` (`ubuntu-latest`/`windows-latest` for `qa`, automatically using `ubuntu-latest` for `dev` Linux Docker Compose), and `run_slow` boolean toggle—automatically spinning up `mwinteringham/restful-booker-platform` via `docker compose up -d` when `env=dev`—and running `testng-parallel.xml` followed optionally by `slow-cache-check` (`testng-slow.xml`), with GitHub Actions Job Summary (`$GITHUB_STEP_SUMMARY`), Allure HTML report deployment to GitHub Pages (`gh-pages`), and Allure/log/screenshot artifact uploads.

### Changed
- **Package & Structure:** Standardized Java package namespace to `com.automationintesting.restfulbooker` across `01-java-selenium-testng`.
- **Dependencies:** Upgraded `selenium.version` to `4.55.0` in [01-java-selenium-testng/pom.xml](01-java-selenium-testng/pom.xml).
- **Cross-Browser & Parallel Stability:**
  - Enforced `1920x1080` headless viewport across Chrome, Edge, and Firefox, added headless Chromium stability flags (`--disable-gpu`, `--no-sandbox`, `--disable-dev-shm-usage`), and added a 1-time `SessionNotCreatedException` startup retry in `DriverFactory`.
  - Hardened `BasePage` input typing for React controlled inputs, new-tab handling (`about:blank` wait) for Firefox, stale-safe `getText()`, `behavior: 'instant'` in `scrollIntoView()` (fixing Bootstrap 5 smooth-scroll `ElementClickInterceptedException` on Linux CI), and `waitForAllVisible()` with `ExpectedConditions.refreshed(...)`.
  - Fixed `HomePage.checkAvailabilityForDates()` date-format detection on same-number calendar dates (e.g., `01/01`, `02/02`) by inspecting `CHECKOUT_INPUT` (`tomorrow`) instead of falling back to `MM/dd/yyyy`.
  - Hardened `AdminRoomsPage.toggleMobileAdminNavbar()` with a 2s explicit wait for `.show`, `getRoomIdByName()` with stale-element retry, `ReservationPage.areSimilarRoomImagesLoaded()` with `isImageLoaded()` + `refreshed`, `clickCalendarToday()` / `AdminReportPage.clickToday()` with refreshed toolbar waits, and removed dead `initialCount` in `AdminRoomsPage.createRoom()`.
  - Updated `HomePage.isLocationMapLoaded()` to wait for at least one visible map tile with `ExpectedConditions.refreshed(...)` and `HomePage.areAllRoomImagesLoaded()` to scroll to rooms and wait for `complete && naturalWidth > 0`.
  - Updated `AdminMessagesPage`, `AdminMessageTest`, and `HomeAndContactTest` to target and delete contact messages by unique timestamped subject instead of positional `message0`.
  - Updated `AdminRoomTest.editRoomTypeFeaturesDescriptionAndImageUrl` and `HomeAndContactTest.availabilityFilterExcludesBookedRoom` to use the local app asset `/images/room2.jpg` instead of an external third-party URL, and wrapped all `createRoom` tests in `try / finally` room cleanup.
  - Added a 10s post-update refresh wait in `AdminRoomDetailsPage.updateFullRoomDetails()` (`TC-ROOM-06`).
  - Added `AdminRoomsPage.hasRoom()` and `AdminRoomDetailsPage.hasBookingWithText()` and updated `AdminRoomTest` (`TC-ROOM-01`, `TC-ROOM-03`, `TC-ROOM-08`) to assert by unique `roomNumber` / guest name instead of global counts, preventing false failures on shared `qa` sandboxes.
  - Updated `AdminAuthAndBrandingTest.adminCanViewAndUpdateBranding` (`TC-ADM-01`) and `HomeAndContactTest.guestCanSubmitContactMessage` (`TC-CONT-01`) to restore original `logoUrl` and clean up submitted contact messages in `finally`.
  - Moved `adminCanLogout` and `browserBackAfterLogoutDoesNotExposeAdminSession` to Block 2 (`Sequential Global-State Tests`) in `testng-parallel.xml` to prevent parallel logout interference.
- **Documentation:** Populated root [README.md](README.md) with project purpose, environments (linking to [mwinteringham/restful-booker-platform](https://github.com/mwinteringham/restful-booker-platform) for local `dev` Docker setup), shared docs, and multi-framework index; updated [01-java-selenium-testng/README.md](01-java-selenium-testng/README.md) with coverage summary, framework doc/CI links (including `gh-pages` setup), reports/logs, suite XML options (`testng.xml`, `testng-parallel.xml`, `testng-slow.xml`), environment flags, and updated class structure; aligned [docs/Manual_Test_Cases.md](docs/Manual_Test_Cases.md) (`TC-HOME-10`, `TC-CONT-01`, `TC-CONT-04`, `TC-CONT-05`, `TC-ROOM-01`, `TC-ROOM-03`, `TC-ROOM-06`, `TC-MSG-03`, `TC-MSG-04`, `TC-ADM-01`, `TC-ADM-03`) with entity-based assertions and cleanup; moved `Manual_Test_Cases.md` into `docs/`; and updated [docs/TEST_STRATEGY.md](docs/TEST_STRATEGY.md) and [01-java-selenium-testng/docs/PENDING_IMPROVEMENTS.md](01-java-selenium-testng/docs/PENDING_IMPROVEMENTS.md) with current 48-case/cross-browser coverage, framework-agnostic **Test Isolation & Data Hygiene Guidelines**, completed hardening items, and remaining optional items (lightweight accessibility scan and Room-form XSS/special-character handling); moved `AUTOMATED_TESTS.md` and `PENDING_IMPROVEMENTS.md` into `01-java-selenium-testng/docs/`.
