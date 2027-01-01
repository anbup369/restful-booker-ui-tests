package com.automationintesting.restfulbooker.tests;

import com.automationintesting.restfulbooker.base.BaseTest;
import com.automationintesting.restfulbooker.pages.AdminLoginPage;
import com.automationintesting.restfulbooker.pages.AdminRoomsPage;
import com.automationintesting.restfulbooker.pages.HomePage;
import com.automationintesting.restfulbooker.pages.ReservationPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;

public class BookingTest extends BaseTest {

    @Test
    public void guestCanOpenReservationFormFromHome() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        ReservationPage reservationPage = homePage.clickBookNowOnFirstRoom();

        Assert.assertTrue(
                reservationPage.isBookingCalendarLoaded(),
                "Reservation calendar and Reserve Now button should be visible"
        );

        reservationPage.openGuestForm();
        Assert.assertEquals(reservationPage.getCardTitle(), "Book This Room");
    }

    @Test
    public void emptyGuestBookingShowsValidationErrors() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        ReservationPage reservationPage = homePage.clickBookNowOnFirstRoom()
                .openGuestForm()
                .submitGuestBooking("", "", "", "");

        String errorText = reservationPage.getErrorText();
        Assert.assertFalse(errorText.isBlank(), "Validation error alert should be displayed for empty guest details");
    }

    @Test
    public void guestCanCompleteRoomReservation() {
        String roomNumber = String.valueOf(300 + (int) (System.currentTimeMillis() % 699));
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .createRoom(roomNumber, "Single", true, "150", true);
        String roomId = roomsPage.getRoomIdByName(roomNumber);

        try {
            String checkin = LocalDate.now().plusDays(1).toString();
            String checkout = LocalDate.now().plusDays(2).toString();

            ReservationPage reservationPage = new ReservationPage(getDriver())
                    .openForRoom(getBaseUrl(), roomId, checkin, checkout)
                    .openGuestForm()
                    .submitGuestBooking("Bob", "Booker", "bob.booker@example.com", "01234567890");

            Assert.assertEquals(reservationPage.waitForBookingConfirmed(), "Booking Confirmed");
        } finally {
            new AdminRoomsPage(getDriver())
                    .open(getBaseUrl())
                    .deleteRoomByName(roomNumber);
        }
    }

    @Test
    public void reservationBreadcrumbAndSimilarRoomsWork() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        ReservationPage reservationPage = homePage.clickBookNowOnFirstRoom();
        Assert.assertTrue(reservationPage.areSimilarRoomImagesLoaded(), "Similar room images should load");

        String initialUrl = getDriver().getCurrentUrl();
        String newUrl = reservationPage.clickFirstSimilarRoomViewDetails();
        Assert.assertNotEquals(newUrl, initialUrl, "Clicking View Details should navigate to another room");

        HomePage returnedHome = reservationPage.clickBreadcrumbHome();
        Assert.assertTrue(returnedHome.isLoaded(), "Breadcrumb Home link should return to Home");
    }

    @Test
    public void guestCanCancelBookingForm() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        ReservationPage reservationPage = homePage.clickBookNowOnFirstRoom()
                .openGuestForm()
                .cancelGuestForm();

        Assert.assertTrue(reservationPage.isBookingCalendarLoaded(),
                "Cancelling guest form should return to #doReservation view");
    }

    @Test
    public void guestCanReturnHomeAfterBookingConfirmed() {
        String roomNumber = String.valueOf(300 + (int) (System.currentTimeMillis() % 699));
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .createRoom(roomNumber, "Single", true, "130", true);
        String roomId = roomsPage.getRoomIdByName(roomNumber);

        try {
            String checkin = LocalDate.now().plusDays(3).toString();
            String checkout = LocalDate.now().plusDays(4).toString();

            ReservationPage reservationPage = new ReservationPage(getDriver())
                    .openForRoom(getBaseUrl(), roomId, checkin, checkout)
                    .openGuestForm()
                    .submitGuestBooking("Clara", "Return", "clara.return@example.com", "01234567890");
            Assert.assertEquals(reservationPage.waitForBookingConfirmed(), "Booking Confirmed");

            HomePage homePage = reservationPage.clickReturnHome();
            Assert.assertTrue(homePage.isLoaded(), "Return home button should navigate back to Home");
        } finally {
            new AdminRoomsPage(getDriver()).open(getBaseUrl()).deleteRoomByName(roomNumber);
        }
    }

    @Test
    public void calendarNavigationAndOverlappingBookingConflict() {
        String roomNumber = String.valueOf(300 + (int) (System.currentTimeMillis() % 699));
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .createRoom(roomNumber, "Single", true, "155", true);
        String roomId = roomsPage.getRoomIdByName(roomNumber);

        try {
            LocalDate checkinDate = LocalDate.now().plusDays(5);
            LocalDate checkoutDate = LocalDate.now().plusDays(6);
            String checkin = checkinDate.toString();
            String checkout = checkoutDate.toString();

            ReservationPage reservationPage = new ReservationPage(getDriver())
                    .openForRoom(getBaseUrl(), roomId, checkin, checkout);
            String initialLabel = reservationPage.getCalendarMonthLabel();
            reservationPage.clickCalendarNext();
            Assert.assertNotEquals(reservationPage.getCalendarMonthLabel(), initialLabel, "Next should change calendar month");
            reservationPage.clickCalendarBack().clickCalendarToday();
            Assert.assertEquals(reservationPage.getCalendarMonthLabel(), initialLabel, "Today should return to current month");

            reservationPage.openGuestForm()
                    .submitGuestBooking("First", "Guest", "first@example.com", "01234567890")
                    .waitForBookingConfirmed();

            ReservationPage secondAttempt = new ReservationPage(getDriver())
                    .openForRoom(getBaseUrl(), roomId, checkin, checkout);
            int monthsAhead = (checkinDate.getYear() - LocalDate.now().getYear()) * 12
                    + (checkinDate.getMonthValue() - LocalDate.now().getMonthValue());
            for (int i = 0; i < monthsAhead; i++) {
                secondAttempt.clickCalendarNext();
            }
            Assert.assertTrue(secondAttempt.hasUnavailableCalendarEvent(),
                    "Previously booked dates should show Unavailable on reservation calendar");
        } finally {
            new AdminRoomsPage(getDriver()).open(getBaseUrl()).deleteRoomByName(roomNumber);
        }
    }

    @DataProvider(name = "invalidGuestBookingData")
    public Object[][] invalidGuestBookingData() {
        return new Object[][]{
                {"Bob", "Booker", "invalid-email", "01234567890"},
                {"Bob", "Booker", "bob@example.com", "12345"},
                {"Bo", "Booker", "bob@example.com", "01234567890"},
                {"Bob", "Bo", "bob@example.com", "01234567890"}
        };
    }

    @Test(dataProvider = "invalidGuestBookingData")
    public void guestBookingBoundaryValidationsShowErrors(
            String firstName, String lastName, String email, String phone) {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        ReservationPage reservationPage = homePage.clickBookNowOnFirstRoom()
                .openGuestForm()
                .submitGuestBooking(firstName, lastName, email, phone);

        Assert.assertFalse(reservationPage.getErrorText().isBlank(),
                "Validation error alert should appear for invalid guest details");
    }
}
