# Restful-Booker-Platform — Intentional & Known Product Defects

**Application Under Test:** Restful-Booker-Platform (`https://automationintesting.online/`)  
**Purpose:** Training and exploratory/automation testing sandbox created by Mark Winteringham with deliberate bugs, edge cases, and integration quirks across its React/Next.js frontend and Spring Boot microservices.

---

## 1. Verified UI & Frontend Integration Defects (Observed in Source & QA)

### INT-01: Admin Report Calendar Booking Fails with "Failed to create booking"
- **Test Case ID:** TC-ADM-06
- **Area / Page:** Admin Portal — Report (`/admin/report`) → Booking Modal
- **Behavior:** Drag-selecting dates on the Admin Report calendar, filling Firstname/Lastname, selecting a Room, and clicking **Book** fails to create the booking and displays **`Failed to create booking`**.
- **Cause in Product Code:** `assets/src/components/admin/AdminBooking.tsx` (`doBooking`) sends `POST /ui-api/booking` without `email`/`phone` fields and only treats HTTP `200` as success.

### INT-02: Booked Dates Do Not Render as "Unavailable" on Reservation Calendar (QA)
- **Test Case ID:** TC-BOOK-07
- **Area / Page:** Public Site — Room Reservation (`/reservation/[id]`)
- **Behavior:** After completing a guest booking and re-opening `/reservation/[id]` for the booked month, the booked dates do not display an **`Unavailable`** event on the calendar.
- **Related Code:** `assets/src/components/reservation/BookingForm.tsx` fetches `/ui-api/report/room/${room.roomid}` to populate `events`, and also calls `endMoment.add(1).toDate()` without a `'days'` unit when initializing `newEvent`.

### INT-03: Home Page Displays Only First 3 Rooms
- **Test Case ID:** TC-ROOM-06
- **Area / Page:** Public Site — Home (`/`) → **Our Rooms**
- **Behavior:** Creating a 4th (or subsequent) room in Admin does not display it on the Home page `/`, even though it is accessible directly via `/reservation/[id]`.
- **Cause in Product Code:** `assets/src/components/home/Availability.tsx` (line 102) slices the list with `rooms.slice(0, 3)`.

### INT-04: Branding Updates Do Not Propagate Immediately to Home Page (60s Cache)
- **Test Case ID:** TC-ADM-03 (immediate), TC-ADM-07 (60s expiry)
- **Area / Page:** Admin Portal — Branding (`/admin/branding`) → Home (`/`)
- **Behavior:** Updating the hotel Name/Description/Logo on `/admin/branding` shows `"Branding updated!"`, but the Home page `/` continues serving stale branding for up to 60 seconds.
- **Environment Observations (`dev` vs `qa`):**
  - **`dev` (`http://localhost`):** `TC-ADM-07` passes (`~10s`), as the updated branding propagates immediately on reload.
  - **`qa` (`https://automationintesting.online/`):** `TC-ADM-07` timed out even after waiting **75s** and **120s** (the branding update did not propagate to `/` within 2 minutes, likely due to `qa` CDN/edge caching or public sandbox resets/protections).
- **Cause in Product Code:** `assets/src/app/ui-api/branding/route.ts` (line 13) caches `GET /ui-api/branding` with `revalidate: 60` and `PUT` does not invalidate the cache tag.

### INT-05: Admin Mobile Navbar Toggle Uses Bootstrap 4 Attribute Under Bootstrap 5
- **Test Case ID:** TC-AUTH-04
- **Area / Page:** Admin Portal — Navigation Bar (`/admin/*`) at mobile viewport widths
- **Behavior:** Clicking the hamburger menu button (`.navbar-toggler`) on mobile viewports does not expand the collapsed admin navigation menu.
- **Cause in Product Code:** `assets/src/components/admin/Nav.tsx` (line 79) uses Bootstrap 4 `data-toggle="collapse"` instead of Bootstrap 5 `data-bs-toggle="collapse"`.

### INT-06: Browser Back After Admin Logout Exposes Cached Admin Page
- **Test Case ID:** TC-AUTH-06
- **Area / Page:** Admin Portal — Session / Browser History (`/admin/rooms` -> `/`)
- **Behavior:** Clicking **Logout** and then pressing the browser **Back** button does not redirect to the Admin Login form.
- **Cause in Product Code:** `assets/src/app/admin/layout.tsx` checks auth only in `useEffect` on initial mount without `Cache-Control: no-store` or `pageshow` bfcache re-validation.

---

## 2. Known Platform & Exploratory Testing Characteristics

- **Scheduled Public Sandbox Resets (QA):** The live demo site (`https://automationintesting.online/`) periodically resets its seeded data and is shared by concurrent testers, so newly created rooms, bookings, or messages may disappear or collide during long runs.
- **Inconsistent / Generic Validation & Status Codes:** Several backend endpoints return generic validation errors (without clearly identifying the offending field) or `500 Internal Server Error` instead of `404 Not Found` for missing/deleted resource IDs.
- **Accessibility & Input Edge Cases:** Forms and components contain seeded accessibility and boundary-validation gaps intended for exploratory testing.
