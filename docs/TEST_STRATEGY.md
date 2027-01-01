# Restful-Booker-Platform — UI Test Strategy & Coverage Scope

**Related Documents:**
- [Manual Test Cases](Manual_Test_Cases.md) (`TC-HOME-01` to `TC-ADM-07`)
- [Consolidated Product Defects](consolidated_defects_to_fix.md) (`DEF-01` to `DEF-06`)
- [Intentional & Known Defects](intentional_defects.md) (`INT-01` to `INT-06`)

---

## 1. Testing Types Currently Covered (In Scope)

| Testing Type | Coverage Summary | Test Case IDs |
|---|---|---|
| **Smoke Testing** | Home page load, room listing render, Admin login, core navigation | `TC-HOME-01`, `TC-AUTH-01` |
| **Functional & End-to-End (E2E)** | Availability search, guest booking flow, contact submission -> Admin unread badge -> read/delete, room & booking CRUD, branding, report calendar | `TC-HOME-10`, `TC-CONT-01..05`, `TC-BOOK-01..08`, `TC-ROOM-01..08`, `TC-ADM-01..07` |
| **Negative & Boundary Validation** | Empty form submissions, invalid email/phone/name/URL formats, invalid login credentials | `TC-CONT-02..03`, `TC-BOOK-02`, `TC-BOOK-08`, `TC-AUTH-02`, `TC-ROOM-04`, `TC-ADM-04` |
| **UI, Media & Basic Responsive** | Hero/room image loading, map rendering, footer/external new-tab links, mobile menu toggle | `TC-HOME-04..09`, `TC-AUTH-04` |
| **Session & Security (Auth Guard)** | Direct unauthenticated access to protected `/admin/*` routes, post-logout Back navigation, XSS/special-character contact input | `TC-AUTH-05..06`, `TC-CONT-05` |
| **Cross-Browser & Parallel Execution** | Full suite verified across Chrome, Edge, and Firefox (parallel isolated suite + sequential global-state & slow cache-expiry runs) | `TC-HOME-01`..`TC-ADM-07` |
| **Regression** | Full functional suite (`47` fast test cases) plus `1` slow 60s branding cache propagation check (`48` total test cases) | `TC-HOME-01`..`TC-ADM-07` |

---

## 2. Testing Types Not Yet Covered / Out of Scope

| Testing Type | Current Status | Recommended Layer / Tooling |
|---|---|---|
| **Accessibility (a11y)** | Not covered (keyboard `Tab`/`Esc` navigation, ARIA roles, color contrast) | **UI / Lighthouse / axe-core** |
| **Visual Regression** | Not covered (pixel/layout diffs across desktop, tablet, and mobile viewports) | **Visual testing tools** (e.g., Playwright/Percy/Applitools) |
| **API / Contract Testing** | Not covered directly (HTTP status codes, JSON schemas, auth headers) | **Dedicated API suite** (e.g., REST Assured / Postman) |
| **Performance / Load Testing** | Not covered (page load Web Vitals, concurrent booking load) | **Performance tools** (e.g., JMeter / k6 / Lighthouse) |
| **Deep Security / Pen Testing** | Not covered (SQLi/CSRF/cookie security flags) | **API & security testing tools** |

---

## 3. Test Isolation & Data Hygiene Guidelines

Because `qa` (`https://automationintesting.online/`) is a shared public sandbox and `dev` runs tests concurrently in parallel suites, both manual QA and all UI automation frameworks follow these isolation rules instead of generic global-state checks:

1. **Assert on Test-Owned Entities, Not Global Counts:**
   - Verify rooms, bookings, and messages by their **unique identifier** (`Room #`, guest name, message `Subject`) rather than `totalCount == initialCount`. Global counts break whenever another user, sandbox reset, or parallel test adds/removes an unrelated record.
2. **Use Unique Test Data for Mutating Flows:**
   - Generate unique room numbers, descriptions, and timestamped message subjects so tests never collide with existing default data or other sessions.
3. **Use Valid, Reachable Assets & URLs:**
   - Newly created rooms default to an external image URL (`mwtestconsultancy.co.uk`) that can fail in isolated `dev` environments; tests updating room details use `/images/room2.jpg`. Branding submissions ensure `Logo URL` uses `http://` or `https://` to pass validation.
4. **Always Clean Up Temporary Data (Teardown / Cleanup):**
   - Delete temporary rooms and contact messages and restore modified global branding (`Name`, `Description`, `Logo URL`) in guaranteed teardown/cleanup hooks (and after manual checks) so broken-image rooms or leftover messages do not affect `TC-HOME-05` or inbox state.
5. **Isolate Global-State Tests From Parallel Workers:**
   - Tests that mutate global branding, shared admin session state (logout / Back navigation), or read all Home room images must run sequentially (separate from parallel workers).

---

## 4. Recommended Next UI Additions

1. **Lightweight Accessibility Check:** Add automated accessibility scanning (e.g., `axe-core`) on `/` and `/admin` if a11y compliance becomes a target.
2. **Room-Form Special-Character / XSS Input Handling:** Add manual and automated coverage for special-character / XSS-like input on Admin Room create/edit forms (complementing `TC-CONT-05` on the Contact form).
