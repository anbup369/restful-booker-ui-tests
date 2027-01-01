# Java Selenium TestNG — Automated Tests

**Manual Test Cases Reference:** [docs/Manual_Test_Cases.md](../../docs/Manual_Test_Cases.md)  
*(All manual preconditions, steps, and expected results are maintained outside this folder in the document above.)*

## Suite Overview
- **Framework:** Java 21 + Selenium 4 + TestNG + Allure
- **Mapped Coverage:** **48/48** Manual Test Case IDs (`TC-HOME-01` to `TC-ADM-07`)
- **Automated Methods:** **43** `@Test` methods across 5 test classes (`48` fast executions in `testng.xml` / `testng-parallel.xml` + `1` `slow`-group execution in `testng-slow.xml`)
- **Suite XMLs:**
  - `src/test/resources/testng.xml` — Default sequential run (`parallel="none"`)
  - `src/test/resources/testng-parallel.xml` — Two-block parallel run (`Parallel Isolated Tests` at `thread-count="3"`, followed by `Sequential Global-State Tests` at `parallel="none"`)
  - `src/test/resources/testng-slow.xml` — `slow` group suite
- **Execution Options:** `-Denv=dev|qa`, `-Dbrowser=chrome|edge|firefox`, `-Dheadless=true|false`, `"-DsuiteXmlFile=src/test/resources/testng-parallel.xml"`

---

## 1. Home, Navigation, Media & Policy Pages

| Test Case ID | Suite / Group | Automated Test |
|---|---|---|
| TC-HOME-01 | `testng.xml` (fast) | `HomeAndContactTest.homePageDisplaysAvailableRooms` |
| TC-HOME-02 | `testng.xml` (fast) | `HomeAndContactTest.userCanCheckRoomAvailability` |
| TC-HOME-03 | `testng.xml` (fast) | `HomeAndContactTest.footerPolicyPagesLoad` |
| TC-HOME-04 | `testng.xml` (fast) | `HomeAndContactTest.heroBannerLogoAndBookNowCtaWork` |
| TC-HOME-05 | `testng.xml` (fast) | `HomeAndContactTest.roomCardImagesFeaturesAndPricingRender` |
| TC-HOME-06 | `testng.xml` (fast) | `HomeAndContactTest.homeNavbarLinksAndMobileMenuWork` |
| TC-HOME-07 | `testng.xml` (fast) | `HomeAndContactTest.locationMapAndContactInfoRender` |
| TC-HOME-08 | `testng.xml` (fast) | `HomeAndContactTest.footerQuickLinksSocialIconsAndAdminLinkWork` |
| TC-HOME-09 | `testng.xml` (fast) | `HomeAndContactTest.privacyCrossLinkAndCookieExternalTabsWork` |
| TC-HOME-10 | `testng.xml` (fast) | `HomeAndContactTest.availabilityFilterExcludesBookedRoom` |

## 2. Contact Us

| Test Case ID | Suite / Group | Automated Test |
|---|---|---|
| TC-CONT-01 | `testng.xml` (fast) | `HomeAndContactTest.guestCanSubmitContactMessage` |
| TC-CONT-02 | `testng.xml` (fast) | `HomeAndContactTest.emptyContactFormShowsValidationErrors` |
| TC-CONT-03 | `testng.xml` (fast, `@DataProvider`) | `HomeAndContactTest.contactFormBoundaryValidationsShowErrors` |
| TC-CONT-04 | `testng.xml` (fast) | `HomeAndContactTest.contactSubmissionIncrementsAdminUnreadBadge` |
| TC-CONT-05 | `testng.xml` (fast) | `HomeAndContactTest.contactFormHandlesSpecialCharactersAndXssSafely` |

## 3. Room Reservation / Booking

| Test Case ID | Suite / Group | Automated Test |
|---|---|---|
| TC-BOOK-01 | `testng.xml` (fast) | `BookingTest.guestCanOpenReservationFormFromHome` |
| TC-BOOK-02 | `testng.xml` (fast) | `BookingTest.emptyGuestBookingShowsValidationErrors` |
| TC-BOOK-03 | `testng.xml` (fast) | `BookingTest.guestCanCompleteRoomReservation` |
| TC-BOOK-04 | `testng.xml` (fast) | `BookingTest.reservationBreadcrumbAndSimilarRoomsWork` |
| TC-BOOK-05 | `testng.xml` (fast) | `BookingTest.guestCanCancelBookingForm` |
| TC-BOOK-06 | `testng.xml` (fast) | `BookingTest.guestCanReturnHomeAfterBookingConfirmed` |
| TC-BOOK-07 | `testng.xml` (fast) | `BookingTest.calendarNavigationAndOverlappingBookingConflict` |
| TC-BOOK-08 | `testng.xml` (fast, `@DataProvider`) | `BookingTest.guestBookingBoundaryValidationsShowErrors` |

## 4. Admin Authentication & Navigation

| Test Case ID | Suite / Group | Automated Test |
|---|---|---|
| TC-AUTH-01 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.adminCanLoginWithValidCredentials` |
| TC-AUTH-02 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.invalidAdminLoginShowsError` |
| TC-AUTH-03 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.adminCanLogout` |
| TC-AUTH-04 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.adminNavbarFrontPageBrandAndMobileTogglerWork` |
| TC-AUTH-05 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.unauthenticatedAccessToProtectedAdminRoutesShowsLogin` |
| TC-AUTH-06 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.browserBackAfterLogoutDoesNotExposeAdminSession` |

## 5. Admin Room & Booking Management

| Test Case ID | Suite / Group | Automated Test |
|---|---|---|
| TC-ROOM-01 | `testng.xml` (fast) | `AdminRoomTest.adminCanCreateEditAndDeleteRoom` |
| TC-ROOM-02 | `testng.xml` (fast) | `AdminRoomTest.adminCanCreateEditAndDeleteRoom` |
| TC-ROOM-03 | `testng.xml` (fast) | `AdminRoomTest.adminCanCreateEditAndDeleteRoom` |
| TC-ROOM-04 | `testng.xml` (fast) | `AdminRoomTest.createEmptyRoomShowsValidationErrors` |
| TC-ROOM-05 | `testng.xml` (fast) | `AdminRoomTest.cancelEditingRoomDiscardsChanges` |
| TC-ROOM-06 | `testng.xml` (fast) | `AdminRoomTest.editRoomTypeFeaturesDescriptionAndImageUrl` |
| TC-ROOM-07 | `testng.xml` (fast) | `AdminRoomTest.adminCanEditCancelAndDeleteBookingInRoomDetails` |
| TC-ROOM-08 | `testng.xml` (fast) | `AdminRoomTest.adminCanEditCancelAndDeleteBookingInRoomDetails` |

## 6. Admin Messages

| Test Case ID | Suite / Group | Automated Test |
|---|---|---|
| TC-MSG-01 | `testng.xml` (fast) | `AdminMessageTest.adminCanViewOpenAndDeleteMessage` |
| TC-MSG-02 | `testng.xml` (fast) | `AdminMessageTest.adminCanViewOpenAndDeleteMessage` |
| TC-MSG-03 | `testng.xml` (fast) | `AdminMessageTest.adminCanViewOpenAndDeleteMessage` |
| TC-MSG-04 | `testng.xml` (fast) | `AdminMessageTest.readingUnreadMessageDecrementsBadgeAndMarksRead` |

## 7. Admin Branding & Report

| Test Case ID | Suite / Group | Automated Test |
|---|---|---|
| TC-ADM-01 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.adminCanViewAndUpdateBranding` |
| TC-ADM-02 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.adminCanViewBookingReport` |
| TC-ADM-03 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.brandingUpdatePersistsOnHomeAndRestoresOriginal` |
| TC-ADM-04 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.brandingValidationRejectsInvalidLogoUrl` |
| TC-ADM-05 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.reportCalendarNavigationAndBookingEventWork` |
| TC-ADM-06 | `testng.xml` (fast) | `AdminAuthAndBrandingTest.adminCanCreateAndCancelBookingFromReportCalendar` |
| TC-ADM-07 | `testng-slow.xml` (`slow`) | `AdminAuthAndBrandingTest.brandingUpdatePropagatesLiveToHomeAfterCacheExpiry` |
