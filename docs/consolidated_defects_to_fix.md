# Consolidated Product Defects

## DEF-01: Creating a Booking from the Admin Report Calendar Fails

- **Test Case ID:** TC-ADM-06
- **Area / Page:** Admin Portal — Report (`/admin/report`)
- **Environment:** QA (`https://automationintesting.online/`)
- **Severity:** High

### Steps to Reproduce
1. Log in to the Admin Portal (`/admin`) and open the **Report** tab (`/admin/report`).
2. Navigate to the next month using **Next** (to select future dates).
3. Drag across two consecutive date cells on the calendar to open the **Book** modal.
4. Enter a valid **Firstname** and **Lastname**, select a **Room**, choose **Deposit paid?** (`true` or `false`), and click **Book**.

### Expected Result
- The booking is created, the modal closes, and the new booking event appears on the Report calendar.

### Actual Result
- The modal remains open and displays the error alert: **`Failed to create booking`**.

### Technical Notes (Application Source)
- `AdminBooking.tsx` (`doBooking`) submits `POST /ui-api/booking` without `email`/`phone` fields and only treats HTTP `200` as success, falling back to `"Failed to create booking"` when the API rejects the request or returns another status.

---

## DEF-02: Booked Dates Not Displayed as "Unavailable" on Reservation Calendar

- **Test Case ID:** TC-BOOK-07
- **Area / Page:** Public Site — Room Reservation (`/reservation/[id]`)
- **Environment:** QA (`https://automationintesting.online/`)
- **Severity:** High

### Steps to Reproduce
1. Open a room's reservation page (`/reservation/[id]`) for future dates (e.g., 5–6 days from the current date).
2. Open the reservation form, enter valid guest details (**Firstname**, **Lastname**, **Email**, **Phone**), and submit to receive **Booking Confirmed**.
3. Re-open the same room's reservation page (`/reservation/[id]`) and navigate the calendar to the month containing the booked dates (e.g., click **Next** when the booked dates fall in the next month).

### Expected Result
- The booked dates appear as **`Unavailable`** on the room reservation calendar.

### Actual Result
- No **`Unavailable`** event is displayed on the reservation calendar for those booked dates.

---

## DEF-03: Admin Mobile Navbar Toggle Fails to Expand Navigation Menu

- **Test Case ID:** TC-AUTH-04
- **Area / Page:** Admin Portal — Navigation Bar (`/admin/*`)
- **Environment:** QA (`https://automationintesting.online/`)
- **Severity:** Medium

### Steps to Reproduce
1. Log in to the Admin Portal (`/admin`).
2. Resize the browser viewport to mobile width (e.g., `375x812`).
3. Click the mobile hamburger menu button.

### Expected Result
- The collapsed admin navigation menu expands and links (`Rooms`, `Report`, `Branding`, `Messages`, `Front Page`, `Logout`) become visible.

### Actual Result
- Clicking the mobile menu button does not expand the collapsed navigation menu.

### Technical Notes (Application Source)
- `assets/src/components/admin/Nav.tsx` uses Bootstrap 4 `data-toggle="collapse"` instead of Bootstrap 5 `data-bs-toggle="collapse"`.

---

## DEF-04: Branding Updates Do Not Propagate Immediately to Home Page

- **Test Case ID:** TC-ADM-03 (immediate), TC-ADM-07 (60s+ cache expiry)
- **Area / Page:** Admin Portal — Branding (`/admin/branding`) → Home (`/`)
- **Environment:** QA (`https://automationintesting.online/`)
- **Severity:** Medium

### Steps to Reproduce
1. Log in to the Admin Portal and open **Branding** (`/admin/branding`).
2. Update the hotel **Name**, **Description**, and **Logo URL**, then click **Submit** (`"Branding updated!"` confirmation appears).
3. Immediately open the Home page (`/`).

### Expected Result
- The updated Branding Name appears immediately in the Home page hero heading.

### Actual Result
- The Home page continues displaying the old Branding Name for up to 60 seconds.
- **Environment Observations (`TC-ADM-07` — Live Cache Expiry Check):**
  - **`dev` (`http://localhost`):** Passes (`~10s`).
  - **`qa` (`https://automationintesting.online/`):** Fails/times out even after waiting **75s** and **120s**; the branding update does not propagate to `/` within 2 minutes on the public `qa` environment.

### Technical Notes (Application Source)
- `assets/src/app/ui-api/branding/route.ts` caches `GET /ui-api/branding` with `revalidate: 60` and `PUT` does not invalidate the cache tag.

---

## DEF-05: Newly Created/Updated 4th+ Rooms Are Hidden from Home Page

- **Test Case ID:** TC-ROOM-06
- **Area / Page:** Public Site — Home (`/`) → **Our Rooms**
- **Environment:** QA (`https://automationintesting.online/`)
- **Severity:** Medium

### Steps to Reproduce
1. Log in to the Admin Portal (`/admin/rooms`) when 3 or more rooms already exist.
2. Create a new room, then edit its Type, Features, Description, and Image URL and click **Update**.
3. Open the Home page (`/`).

### Expected Result
- The newly created and updated room is visible in the **Our Rooms** section on `/`.

### Actual Result
- The new room is accessible via `/reservation/[id]`, but is not displayed on `/`.

### Technical Notes (Application Source)
- `assets/src/components/home/Availability.tsx` slices the rooms list with `rooms.slice(0, 3)`, hiding 4th and subsequent rooms on `/`.

---

## DEF-06: Browser Back Button After Admin Logout Does Not Redirect to Login

- **Test Case ID:** TC-AUTH-06
- **Area / Page:** Admin Portal — Session / Navigation (`/admin/rooms` -> `/`)
- **Environment:** QA (`https://automationintesting.online/`)
- **Severity:** Medium

### Steps to Reproduce
1. Log in to the Admin Portal (`/admin`) to reach `/admin/rooms`.
2. Click **Logout** (which navigates to `/`).
3. Press the browser **Back** button.

### Expected Result
- Active admin content is not exposed; the user is presented with the Admin Login form (`/admin`).

### Actual Result
- The Admin Login form does not appear (`#username` is not shown), leaving the previously cached `/admin/rooms` view accessible via browser history/bfcache.

### Technical Notes (Application Source)
- `assets/src/app/admin/layout.tsx` validates auth only inside `useEffect` on mount without `Cache-Control: no-store` headers or `pageshow` bfcache re-validation after `Nav.tsx` clears the token and redirects via `window.location.href = '/'`.


