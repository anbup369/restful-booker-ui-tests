# Restful-Booker-Platform — Manual Test Cases

**Application Under Test:** Restful-Booker-Platform  
**Environments:**
- **DEV:** `http://localhost`
- **QA:** `https://automationintesting.online/`

**Coverage Summary:** 48 Manual Test Cases across 7 modules (`TC-HOME-01` to `TC-ADM-07`). These Test Case IDs serve as the shared reference across manual QA and all UI automation frameworks.

> **Shared-Environment & Isolation Note:** Both manual QA and UI automation run against shared environments (`qa` public sandbox and `dev`). To avoid false failures from concurrent users or parallel runs, tests use **unique identifiers** (`Room #`, `Subject`, unique descriptions), **verify by target entity** rather than global row/message counts, use **valid reachable assets/URLs** (`/images/room2.jpg`, `http://`/`https://`), and **clean up temporary test data** afterward. See [TEST_STRATEGY.md](TEST_STRATEGY.md#3-test-isolation--data-hygiene-guidelines) for details.

---

## 1. Home, Navigation, Media & Policy Pages

| ID | Title | Preconditions | Steps | Expected Result |
|---|---|---|---|---|
| TC-HOME-01 | Home page displays branding, nav, and rooms | App is running | 1. Open base URL `/`. | Navbar brand is visible and at least one room card is displayed under **Our Rooms**. |
| TC-HOME-02 | Check room availability | User is on `/` | 1. Enter or keep Check In & Check Out dates.<br>2. Click **Check Availability**. | Room list updates for the selected dates and the **Our Rooms** section remains visible with matching room cards. |
| TC-HOME-03 | Privacy & Cookie policy links | User is on `/` | 1. Click **Privacy** and **Cookie** links in the footer (or navigate to `/privacy` and `/cookie`). | Both Privacy Policy and Cookie Policy pages load without errors. |
| TC-HOME-04 | Hero banner logo image & Book Now CTA | User is on `/` | 1. Inspect the hero banner section.<br>2. Verify the background image, `Welcome to ...` heading, and description.<br>3. Click **Book Now**. | Hero background image loads cleanly and clicking **Book Now** scrolls/jumps to the **Booking** section. |
| TC-HOME-05 | Room card images, features & pricing display | At least 1 room exists | 1. Inspect each room card on `/`.<br>2. Check the room image, title, description, feature badges, and price. | All room images load without broken icons; price (`£<amount> per night`) and feature badges render properly. |
| TC-HOME-06 | Home navbar links & mobile menu toggler | User is on `/` | 1. Verify top navigation links (**Rooms**, **Booking**, **Amenities**, **Location**, **Contact**, **Admin**).<br>2. Resize viewport to mobile width and click the mobile menu button. | All navigation links are visible on desktop, and the mobile menu button expands the navigation items. |
| TC-HOME-07 | Location map & contact info section | User is on `/` | 1. Scroll to the **Location** section.<br>2. Inspect the map, **Contact Information**, and **Getting Here** details. | Map tiles render without errors and Contact Information / Getting Here details are displayed. |
| TC-HOME-08 | Footer quick links, social icons & Admin panel link | User is on `/` | 1. Scroll to the page footer.<br>2. Verify social icon links (Facebook, Instagram, Twitter), Quick Links (**Home**, **Rooms**, **Booking**, **Contact**), author link, and **Admin panel** link. | All footer links are visible and clicking **Admin panel** navigates to `/admin`. |
| TC-HOME-09 | Privacy cross-link & Cookie external new-tab links | User is on `/privacy` and `/cookie` | 1. On `/privacy`, click the **Cookie-Policy** link.<br>2. On `/cookie`, click an external link (e.g., **Cloudflare**). | `/privacy` navigates to `/cookie`; the external link opens in a new browser tab/window. |
| TC-HOME-10 | Availability filter excludes booked room | A dedicated test room (with a unique description and valid image URL, e.g. `/images/room2.jpg`) is booked for specific future dates | 1. On `/`, enter the booked Check In & Check Out dates.<br>2. Click **Check Availability**.<br>3. Delete the temporary test room afterward. | The booked room is excluded from the available rooms list for those dates. |

---

## 2. Contact Us

| ID | Title | Preconditions | Steps | Expected Result |
|---|---|---|---|---|
| TC-CONT-01 | Submit valid contact message | User is on `/` | 1. Fill Name, Email, Phone (11+ characters), a unique **Subject** (5+ characters), and Message (20+ characters).<br>2. Click **Submit**.<br>3. Delete the test message from `/admin/message` afterward. | Confirmation heading `Thanks for getting in touch <Name>!` is displayed. |
| TC-CONT-02 | Contact form validation on empty submit | User is on `/` | 1. Leave all contact form fields empty.<br>2. Click **Submit**. | Validation error alert is displayed and the form is not submitted. |
| TC-CONT-03 | Contact form field-level boundary validations | User is on `/` | 1. Submit with invalid email format, phone under 11 characters, subject under 5 characters, or message under 20 characters. | Validation error alert is displayed and the form is not submitted. |
| TC-CONT-04 | Contact submission increments Admin unread badge | Guest submits a new message; Admin logs in | 1. Submit a valid contact message on `/` using a unique **Subject**.<br>2. Log in to `/admin`.<br>3. Delete the test message from `/admin/message` afterward. | Unread message badge on **Messages** in the Admin navigation bar displays count 1 or greater. |
| TC-CONT-05 | Contact form handles special characters & XSS safely | User is on `/` | 1. Submit a contact message with a unique **Subject** containing `<script>alert('xss')</script>` and special characters (`&`, quotes).<br>2. Open the submitted message (matching that Subject) in Admin **Messages**.<br>3. Delete the test message afterward. | Message is accepted safely without executing JavaScript alerts on `/` or in Admin **Messages**. |

---

## 3. Room Reservation / Booking

| ID | Title | Preconditions | Steps | Expected Result |
|---|---|---|---|---|
| TC-BOOK-01 | Open reservation form from Home | At least 1 room exists | 1. On `/`, click **Book now** on a room card.<br>2. Verify the reservation calendar and **Reserve Now** button.<br>3. Click **Reserve Now**. | `/reservation/[id]` loads, then the guest details form (**Book This Room**) opens. |
| TC-BOOK-02 | Empty guest booking validation | User is on the guest booking form | 1. Leave Firstname, Lastname, Email, and Phone empty.<br>2. Click **Reserve Now**. | Validation error alert is displayed listing the required fields. |
| TC-BOOK-03 | End-to-end room reservation | A fresh unbooked room exists | 1. Open `/reservation/[id]` for unbooked Check In and Check Out dates.<br>2. Click **Reserve Now**, fill valid guest details, and click **Reserve Now**. | **Booking Confirmed** heading and the selected booking dates are displayed. |
| TC-BOOK-04 | Reservation breadcrumb & Similar Rooms navigation | At least 2 rooms exist | 1. Open `/reservation/[id]`.<br>2. Verify **Similar Rooms You Might Like** images.<br>3. Click **View Details** on a similar room, then click the **Home** breadcrumb link. | Similar room images load; **View Details** opens that room's reservation page; **Home** returns to `/`. |
| TC-BOOK-05 | Cancel guest booking form | User is on the guest booking form (**Book This Room**) | 1. Click **Cancel** on the guest details form. | Guest form closes and user returns to the reservation calendar view without creating a booking. |
| TC-BOOK-06 | Return home from Booking Confirmed | Booking just completed | 1. On the **Booking Confirmed** card, click **Return home**. | User is navigated back to Home `/`. |
| TC-BOOK-07 | Calendar navigation & overlapping booking conflict | Room already booked for target dates | 1. On `/reservation/[id]`, click the calendar **Next**, **Back**, and **Today** buttons.<br>2. Re-open `/reservation/[id]` and navigate to the month of the booked dates. | Calendar month view updates on navigation; previously booked dates display **Unavailable** on the calendar. |
| TC-BOOK-08 | Guest booking field-level validations | User is on the guest booking form | 1. Submit invalid email, phone under 11 characters, or firstname/lastname under 3 characters. | Validation error alert displays specific field validation errors. |

---

## 4. Admin Authentication & Navigation

| ID | Title | Preconditions | Steps | Expected Result |
|---|---|---|---|---|
| TC-AUTH-01 | Admin login with valid credentials | User is on `/admin` | 1. Enter valid username (`admin`) and password (`password`).<br>2. Click **Login**. | Redirects to `/admin/rooms` and displays the room creation form. |
| TC-AUTH-02 | Admin login with invalid credentials | User is on `/admin` | 1. Enter `admin` and an invalid password.<br>2. Click **Login**. | Error alert **Invalid credentials** is displayed. |
| TC-AUTH-03 | Admin logout | Admin is logged in | 1. Click **Logout** in the admin navigation bar. | Session is cleared and user is redirected to Home `/`. |
| TC-AUTH-04 | Admin navbar Front Page, Brand & mobile toggler | Admin is logged in | 1. Resize to mobile viewport and click the mobile menu button.<br>2. Click **Front Page** and the navbar brand link. | Clicking the mobile menu button expands the collapsed navigation menu so admin links become visible; **Front Page** and brand links navigate to Home `/`. |
| TC-AUTH-05 | Unauthenticated access to protected admin routes | User is logged out | 1. Navigate directly to `/admin/rooms`, `/admin/report`, `/admin/branding`, and `/admin/message`. | Protected admin content is not exposed; the Login form is shown. |
| TC-AUTH-06 | Browser Back after Admin Logout does not expose session | Admin is logged in | 1. Click **Logout**.<br>2. Press the browser **Back** button. | Active admin room management is not exposed; the Admin Login form is shown. |

---

## 5. Admin Room & Booking Management

| ID | Title | Preconditions | Steps | Expected Result |
|---|---|---|---|---|
| TC-ROOM-01 | Create a new room | Admin logged in on `/admin/rooms` | 1. Enter a unique Room #, Type, Accessible, Price, and select features (e.g., WiFi).<br>2. Click **Create**. | The new room (matching the entered unique Room #) appears in the rooms list. |
| TC-ROOM-02 | Edit an existing room | Admin logged in; target room exists | 1. Click a room row to open `/admin/room/[id]`.<br>2. Click **Edit**, update the price, and click **Update**. | Updated room price is displayed on the room details page. |
| TC-ROOM-03 | Delete a room | Admin logged in; target room exists | 1. Click the delete icon on the target room row. | The target room (matching its Room #) is removed from the rooms list. |
| TC-ROOM-04 | Create room validation errors | Admin logged in on `/admin/rooms` | 1. Leave Room # or Price empty and click **Create**. | Validation error alert appears and no room is created. |
| TC-ROOM-05 | Cancel editing room details | Admin on `/admin/room/[id]` | 1. Click **Edit**.<br>2. Modify the price.<br>3. Click **Cancel** and reload room details. | Edit mode closes and the original room price remains persisted. |
| TC-ROOM-06 | Edit room type, features, description & image URL | Admin on `/admin/room/[id]` (using a temporary test room) | 1. Click **Edit**, update Type, Accessible, Features, a unique Description, and a valid reachable Image URL (e.g., `/images/room2.jpg`).<br>2. Click **Update**.<br>3. Verify on `/admin/room/[id]`, `/reservation/[id]`, and Home `/`.<br>4. Delete the temporary test room afterward. | Updated room attributes persist on `/admin/room/[id]`, `/reservation/[id]`, and the room is visible on Home `/`. |
| TC-ROOM-07 | Edit & cancel booking in Room Details | Admin on `/admin/room/[id]` with an existing booking | 1. Click the booking **Edit** icon, modify firstname, and click **Cancel** (verify unchanged).<br>2. Click **Edit**, update firstname and deposit paid, and click **Confirm**. | Cancel discards edits; Confirm saves and displays the updated booking details in the row. |
| TC-ROOM-08 | Delete booking in Room Details | Admin on `/admin/room/[id]` with an existing booking | 1. Click the booking **Delete** icon on a booking row. | Booking is removed from the room's booking list. |

---

## 6. Admin Messages

| ID | Title | Preconditions | Steps | Expected Result |
|---|---|---|---|---|
| TC-MSG-01 | View messages list | Guest message submitted; Admin logged in | 1. Click **Messages** in the admin navigation bar (`/admin/message`). | Messages list displays the submitted message row. |
| TC-MSG-02 | Open and close message modal | Message exists in `/admin/message` | 1. Click a message row.<br>2. Verify sender, subject, and body.<br>3. Click **Close**. | Modal displays full message details and closes cleanly (marking the message as read). |
| TC-MSG-03 | Delete a message | Target message (with a known Subject) exists in `/admin/message` | 1. Click the delete icon on the target message row. | The target message (matching its Subject) is removed from the messages list. |
| TC-MSG-04 | Reading a message updates read state & unread badge | An unread message (e.g., newly submitted with a unique Subject) exists | 1. Note the unread count badge (`>= 1`) on **Messages**.<br>2. Open and close the target unread message modal.<br>3. Delete the test message afterward. | Target message row updates to read state and the unread count badge reflects the read state. |

---

## 7. Admin Branding & Report

| ID | Title | Preconditions | Steps | Expected Result |
|---|---|---|---|---|
| TC-ADM-01 | View and update Branding | Admin logged in | 1. Click **Branding** (`/admin/branding`).<br>2. Verify the Name field is populated and ensure Logo URL is a valid `http://` or `https://` URL.<br>3. Click **Submit**.<br>4. Restore original Logo URL afterward if modified. | `"Branding updated!"` confirmation modal appears and closes cleanly. |
| TC-ADM-02 | View Booking Report calendar | Admin logged in | 1. Click **Report** (`/admin/report`). | The Report calendar renders with month view. |
| TC-ADM-03 | Update Branding & restore original | Admin logged in on `/admin/branding` | 1. Update Name, a valid `http://` or `https://` Logo URL, and Description and click **Submit**.<br>2. Open Home `/` and verify the updated Branding Name.<br>3. Restore original branding. | `"Branding updated!"` confirmation appears, updated Branding Name appears immediately on Home `/`, and original branding is restored cleanly. |
| TC-ADM-04 | Branding validation on invalid Logo URL | Admin logged in on `/admin/branding` | 1. Enter a relative/invalid Logo URL.<br>2. Click **Submit**. | Validation error alert is displayed. |
| TC-ADM-05 | Report calendar navigation & booking event | Admin logged in; a booking exists | 1. Open `/admin/report`.<br>2. Click **Next**, **Back**, and **Today** toolbar buttons.<br>3. Locate the booking event. | Calendar switches months cleanly and displays the booked guest event. |
| TC-ADM-06 | Create & cancel booking from Report calendar | Admin logged in; target room exists | 1. Open `/admin/report` and navigate to a future month.<br>2. Drag-select a 2-day slot to open the booking modal and click **Cancel**.<br>3. Drag-select again, enter Firstname/Lastname, select Room and Deposit paid, and click **Book**. | Cancel closes the modal without creating a booking; Book closes the modal and displays the new booking event on the calendar. |
| TC-ADM-07 | Branding update propagates live to Home after cache expiry | Admin logged in | 1. Update Branding Name on `/admin/branding`.<br>2. Wait up to 75 seconds while refreshing Home `/` for the branding cache to refresh.<br>3. Restore original branding. | Updated Branding Name appears in the Home hero heading and original branding is restored cleanly. |
