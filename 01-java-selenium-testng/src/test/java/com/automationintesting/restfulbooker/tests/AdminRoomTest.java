package com.automationintesting.restfulbooker.tests;

import com.automationintesting.restfulbooker.base.BaseTest;
import com.automationintesting.restfulbooker.pages.AdminLoginPage;
import com.automationintesting.restfulbooker.pages.AdminRoomDetailsPage;
import com.automationintesting.restfulbooker.pages.AdminRoomsPage;
import com.automationintesting.restfulbooker.pages.HomePage;
import com.automationintesting.restfulbooker.pages.ReservationPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.LocalDate;

public class AdminRoomTest extends BaseTest {

    @Test
    public void adminCanCreateEditAndDeleteRoom() {
        String roomNumber = String.valueOf(400 + (int) (System.currentTimeMillis() % 599));
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password");

        roomsPage.createRoom(roomNumber, "Double", true, "140", true);
        boolean deleted = false;
        try {
            Assert.assertTrue(roomsPage.hasRoom(roomNumber), "Newly created room should be listed in Admin Rooms");

            AdminRoomDetailsPage detailsPage = roomsPage.openRoomByName(roomNumber)
                    .clickEdit()
                    .updatePrice("199");
            Assert.assertTrue(detailsPage.getDisplayedPriceText().contains("199"), "Updated room price should be displayed");

            roomsPage = detailsPage.goToRooms();
            roomsPage.deleteRoomByName(roomNumber);
            deleted = true;
            Assert.assertFalse(roomsPage.hasRoom(roomNumber), "Deleted room should no longer be listed in Admin Rooms");
        } finally {
            if (!deleted) {
                new AdminRoomsPage(getDriver()).open(getBaseUrl()).deleteRoomByName(roomNumber);
            }
        }
    }

    @Test
    public void createEmptyRoomShowsValidationErrors() {
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password");

        String errorText = roomsPage.submitEmptyRoomExpectingError();
        Assert.assertFalse(errorText.isBlank(), "Empty room submission should display validation error");
    }

    @Test
    public void cancelEditingRoomDiscardsChanges() {
        String roomNumber = String.valueOf(400 + (int) (System.currentTimeMillis() % 599));
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .createRoom(roomNumber, "Single", false, "120", false);

        try {
            AdminRoomDetailsPage detailsPage = roomsPage.openRoomByName(roomNumber)
                    .clickEdit()
                    .setPriceWithoutSaving("999")
                    .cancelEdit()
                    .goToRooms()
                    .openRoomByName(roomNumber);
            Assert.assertTrue(detailsPage.getDisplayedPriceText().contains("120"),
                    "Cancelling room edit should keep original price 120");
        } finally {
            new AdminRoomsPage(getDriver()).open(getBaseUrl()).deleteRoomByName(roomNumber);
        }
    }

    @Test
    public void editRoomTypeFeaturesDescriptionAndImageUrl() {
        String roomNumber = String.valueOf(400 + (int) (System.currentTimeMillis() % 599));
        String updatedDesc = "SuiteDesc" + roomNumber;
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .createRoom(roomNumber, "Single", false, "110", false);
        String roomId = roomsPage.getRoomIdByName(roomNumber);

        try {
            AdminRoomDetailsPage detailsPage = roomsPage.openRoomByName(roomNumber)
                    .clickEdit()
                    .updateFullRoomDetails(
                            "Suite",
                            true,
                            "250",
                            updatedDesc,
                            "/images/room2.jpg",
                            true
                    );

            String detailsText = detailsPage.getRoomDetailsText();
            Assert.assertTrue(detailsText.contains("Suite"), "Updated room type should display");
            Assert.assertTrue(detailsText.contains("250"), "Updated room price should display");
            Assert.assertTrue(detailsText.contains(updatedDesc), "Updated room description should display");

            String checkin = LocalDate.now().plusDays(1).toString();
            String checkout = LocalDate.now().plusDays(2).toString();
            new ReservationPage(getDriver()).openForRoom(getBaseUrl(), roomId, checkin, checkout);
            String publicText = getDriver().findElement(org.openqa.selenium.By.tagName("body")).getText();
            Assert.assertTrue(publicText.contains(updatedDesc),
                    "Updated room description should appear on public reservation page");
            Assert.assertTrue(publicText.contains("250"),
                    "Updated room price should appear on public reservation page");

            HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
            Assert.assertTrue(homePage.hasRoomWithDescription(updatedDesc),
                    "Newly created and updated room should be visible on Home page");
        } finally {
            new AdminRoomsPage(getDriver()).open(getBaseUrl()).deleteRoomByName(roomNumber);
        }
    }

    @Test
    public void adminCanEditCancelAndDeleteBookingInRoomDetails() {
        String roomNumber = String.valueOf(400 + (int) (System.currentTimeMillis() % 599));
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .createRoom(roomNumber, "Double", true, "175", true);
        String roomId = roomsPage.getRoomIdByName(roomNumber);

        try {
            String checkin = LocalDate.now().plusDays(14).toString();
            String checkout = LocalDate.now().plusDays(15).toString();
            new ReservationPage(getDriver())
                    .openForRoom(getBaseUrl(), roomId, checkin, checkout)
                    .openGuestForm()
                    .submitGuestBooking("OrigName", "Guest", "orig@example.com", "01234567890")
                    .waitForBookingConfirmed();

            AdminRoomDetailsPage detailsPage = new AdminRoomsPage(getDriver())
                    .open(getBaseUrl())
                    .openRoomByName(roomNumber)
                    .waitForAtLeastOneBooking();

            detailsPage.startFirstBookingEdit()
                    .cancelFirstBookingEdit("ShouldNotSave");
            Assert.assertTrue(detailsPage.getFirstBookingText().contains("OrigName"),
                    "Cancelling booking edit should preserve OrigName");

            detailsPage.startFirstBookingEdit()
                    .confirmFirstBookingEdit("EditedName", true);
            Assert.assertTrue(detailsPage.getFirstBookingText().contains("EditedName"),
                    "Confirming booking edit should display EditedName");

            detailsPage.deleteFirstBooking();
            Assert.assertFalse(detailsPage.hasBookingWithText("EditedName"),
                    "Deleted booking should no longer be listed in room details");
        } finally {
            new AdminRoomsPage(getDriver()).open(getBaseUrl()).deleteRoomByName(roomNumber);
        }
    }
}
