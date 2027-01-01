# Restful-Booker-Platform — UI Testing Repository

This repository is dedicated to **UI testing** of the [Restful-Booker-Platform demo](https://automationintesting.online/) ([Shady Meadows B&B](https://automationintesting.online/)). It contains framework-agnostic **manual test cases**, **UI test strategy and defect documentation**, and **UI test automation** implemented across different automation frameworks.

---

## Environments

| Environment | URL | Notes |
|---|---|---|
| **`dev`** | `http://localhost` | Local instance |
| **`qa`** | `https://automationintesting.online/` | Public demo sandbox (retains intentional defects `INT-01`..`INT-06`) |

> **Local `dev` Setup:** To run tests against `dev`, clone [mwinteringham/restful-booker-platform](https://github.com/mwinteringham/restful-booker-platform) and follow its README instructions to start the application locally via Docker on `http://localhost`.

---

## Repository Structure & Documentation

| Path | Description |
|---|---|
| [docs/Manual_Test_Cases.md](docs/Manual_Test_Cases.md) | 48 framework-agnostic manual UI test cases (`TC-HOME-01` to `TC-ADM-07`) used as the shared reference across manual QA and all automation frameworks |
| [docs/TEST_STRATEGY.md](docs/TEST_STRATEGY.md) | UI testing scope, coverage summary, test isolation & data hygiene guidelines, and recommended additions |
| [docs/consolidated_defects_to_fix.md](docs/consolidated_defects_to_fix.md) | Product defects (`DEF-01` to `DEF-06`) with reproduction steps, Test Case IDs, and `dev` vs. `qa` observations |
| [docs/intentional_defects.md](docs/intentional_defects.md) | Known intentional defects (`INT-01` to `INT-06`) present on the public `qa` sandbox |
| [CHANGELOG.md](CHANGELOG.md) | Chronological log of project updates, fixes, and documentation changes |

---

## UI Automation Frameworks

| Folder | Stack | CI Workflow | Documentation |
|---|---|---|---|
| [01-java-selenium-testng/](01-java-selenium-testng/) | Java 21 + Selenium 4 (`4.55.0`) + TestNG + Allure | [ui-tests-java-selenium.yml](.github/workflows/ui-tests-java-selenium.yml) | [README](01-java-selenium-testng/README.md) · [Automated Tests Mapping](01-java-selenium-testng/docs/AUTOMATED_TESTS.md) · [Pending Improvements](01-java-selenium-testng/docs/PENDING_IMPROVEMENTS.md) |

> Additional UI automation frameworks (e.g., Playwright, Cypress, Robot Framework) will be added as numbered folders alongside `01-java-selenium-testng/`, all mapping to the shared Test Case IDs in [docs/Manual_Test_Cases.md](docs/Manual_Test_Cases.md).
