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

public class HomeAndContactTest extends BaseTest {

    @Test
    public void homePageDisplaysAvailableRooms() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        Assert.assertTrue(homePage.isLoaded(), "Home page should load navbar and room cards");
        Assert.assertTrue(homePage.getRoomCount() > 0, "At least one room card should be displayed");
    }

    @Test
    public void userCanCheckRoomAvailability() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl())
                .clickCheckAvailability();
        Assert.assertTrue(homePage.getRoomCount() > 0, "Rooms should remain displayed after checking availability");
    }

    @Test
    public void footerPolicyPagesLoad() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        String privacyText = homePage.openPrivacyPage();
        Assert.assertFalse(privacyText.isBlank(), "Privacy policy page should have content");

        homePage.open(getBaseUrl());
        String cookieText = homePage.openCookiePage();
        Assert.assertFalse(cookieText.isBlank(), "Cookie policy page should have content");
    }

    @Test
    public void guestCanSubmitContactMessage() {
        String uniqueSubject = "Room Inquiry " + System.currentTimeMillis();
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        homePage.submitContactMessage(
                "Alice Tester",
                "alice.tester@example.com",
                "01234567890",
                uniqueSubject,
                "Hello, I would like to ask about late check-in availability."
        );

        try {
            String confirmation = homePage.getContactConfirmationHeading();
            Assert.assertTrue(
                    confirmation.contains("Thanks for getting in touch Alice Tester!"),
                    "Expected contact confirmation heading, but got: " + confirmation
            );
        } finally {
            new AdminLoginPage(getDriver())
                    .open(getBaseUrl())
                    .loginAs("admin", "password")
                    .goToMessages()
                    .deleteMessageBySubject(uniqueSubject);
        }
    }

    @Test
    public void emptyContactFormShowsValidationErrors() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        homePage.submitContactMessage("", "", "", "", "");

        String errorText = homePage.getContactErrorText();
        Assert.assertFalse(errorText.isBlank(), "Validation error alert should be displayed for empty contact form");
    }

    @Test
    public void heroBannerLogoAndBookNowCtaWork() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        String heroStyle = homePage.getHeroBackgroundStyle();
        Assert.assertTrue(heroStyle != null && heroStyle.contains("url("), "Hero should have background logoUrl");
        Assert.assertTrue(homePage.getHeroHeadingText().contains("Welcome to"), "Hero welcome heading should be visible");
        Assert.assertFalse(homePage.getHeroDescriptionText().isBlank(), "Hero description should be visible");

        homePage.clickHeroBookNow();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("#booking"), "Book Now CTA should target #booking");
    }

    @Test
    public void roomCardImagesFeaturesAndPricingRender() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        Assert.assertTrue(homePage.areAllRoomImagesLoaded(), "All room card images should load cleanly");
        Assert.assertTrue(homePage.doAllRoomCardsShowPrice(), "All room cards should display per-night price");
    }

    @Test
    public void homeNavbarLinksAndMobileMenuWork() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        Assert.assertTrue(homePage.isNavLinkDisplayed("/#rooms"), "Rooms nav link should be visible");
        Assert.assertTrue(homePage.isNavLinkDisplayed("/#booking"), "Booking nav link should be visible");
        Assert.assertTrue(homePage.isNavLinkDisplayed("/#amenities"), "Amenities nav link should be visible");
        Assert.assertTrue(homePage.isNavLinkDisplayed("/#location"), "Location nav link should be visible");
        Assert.assertTrue(homePage.isNavLinkDisplayed("/#contact"), "Contact nav link should be visible");
        Assert.assertTrue(homePage.isNavLinkDisplayed("/admin"), "Admin nav link should be visible");
        Assert.assertTrue(homePage.toggleMobileNavbarAndVerify(), "Mobile navbar toggler should expand menu");
    }

    @Test
    public void locationMapAndContactInfoRender() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        Assert.assertTrue(homePage.isLocationMapLoaded(), "Location map tiles should render");
        String locationText = homePage.getLocationSectionText();
        Assert.assertTrue(locationText.contains("Contact Information"), "Contact Information should appear");
        Assert.assertTrue(locationText.contains("Getting Here"), "Getting Here should appear");
    }

    @Test
    public void footerQuickLinksSocialIconsAndAdminLinkWork() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        Assert.assertEquals(homePage.getFooterSocialIconCount(), 3, "Footer should have 3 social icons");
        Assert.assertTrue(homePage.isFooterAuthorLinkVisible(), "Author link should be visible");
        Assert.assertTrue(homePage.isFooterQuickLinkDisplayed("Home"));
        Assert.assertTrue(homePage.isFooterQuickLinkDisplayed("Rooms"));
        Assert.assertTrue(homePage.isFooterQuickLinkDisplayed("Booking"));
        Assert.assertTrue(homePage.isFooterQuickLinkDisplayed("Contact"));

        AdminLoginPage loginPage = homePage.clickFooterAdminLink();
        Assert.assertTrue(loginPage.isLoaded(), "Footer Admin panel link should navigate to /admin");
    }

    @Test
    public void privacyCrossLinkAndCookieExternalTabsWork() {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        String cookieText = homePage.openCookieFromPrivacyPage();
        Assert.assertFalse(cookieText.isBlank(), "Cookie page should load via Privacy page link");

        String cloudflareUrl = homePage.openExternalCookieLinkInNewTab("Cloudflare");
        Assert.assertTrue(cloudflareUrl.contains("cloudflare.com"), "Cloudflare link should open in new tab");
    }

    @Test
    public void availabilityFilterExcludesBookedRoom() {
        String roomNumber = String.valueOf(700 + (int) (System.currentTimeMillis() % 299));
        String uniqueDesc = "UniqueAvailDesc" + roomNumber;
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .createRoom(roomNumber, "Single", true, "145", true);
        String roomId = roomsPage.getRoomIdByName(roomNumber);
        try {
            roomsPage.openRoomByName(roomNumber)
                    .clickEdit()
                    .updateFullRoomDetails("Single", true, "145", uniqueDesc,
                            "/images/room2.jpg", false);

            LocalDate checkin = LocalDate.now().plusDays(10);
            LocalDate checkout = LocalDate.now().plusDays(12);
            new ReservationPage(getDriver())
                    .openForRoom(getBaseUrl(), roomId, checkin.toString(), checkout.toString())
                    .openGuestForm()
                    .submitGuestBooking("Avail", "Checker", "avail@example.com", "01234567890")
                    .waitForBookingConfirmed();

            HomePage homePage = new HomePage(getDriver()).open(getBaseUrl())
                    .checkAvailabilityForDates(checkin, checkout);
            Assert.assertTrue(homePage.waitForRoomWithDescriptionToDisappear(uniqueDesc),
                    "Booked room should be excluded for its reserved dates");
        } finally {
            new AdminRoomsPage(getDriver()).open(getBaseUrl()).deleteRoomByName(roomNumber);
        }
    }

    @DataProvider(name = "invalidContactData")
    public Object[][] invalidContactData() {
        return new Object[][]{
                {"Alice", "not-an-email", "01234567890", "Valid Subject", "This message has more than twenty characters."},
                {"Alice", "alice@example.com", "12345", "Valid Subject", "This message has more than twenty characters."},
                {"Alice", "alice@example.com", "01234567890", "Hi", "This message has more than twenty characters."},
                {"Alice", "alice@example.com", "01234567890", "Valid Subject", "Too short"}
        };
    }

    @Test(dataProvider = "invalidContactData")
    public void contactFormBoundaryValidationsShowErrors(
            String name, String email, String phone, String subject, String message) {
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        homePage.submitContactMessage(name, email, phone, subject, message);
        Assert.assertFalse(homePage.getContactErrorText().isBlank(),
                "Validation error alert should appear for invalid contact input");
    }

    @Test
    public void contactSubmissionIncrementsAdminUnreadBadge() {
        String uniqueSubject = "Badge Check " + System.currentTimeMillis();
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        homePage.submitContactMessage(
                "Badge Tester",
                "badge.tester@example.com",
                "01234567890",
                uniqueSubject,
                "Checking that unread message badge increments in admin navbar."
        );
        homePage.getContactConfirmationHeading();

        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password");
        int unreadCount = roomsPage.getUnreadMessageBadgeCount();
        Assert.assertTrue(unreadCount >= 1, "Unread message badge should be >= 1 after contact submit");

        roomsPage.goToMessages().deleteMessageBySubject(uniqueSubject);
    }

    @Test
    public void contactFormHandlesSpecialCharactersAndXssSafely() {
        String uniqueSubject = "XSS Check " + System.currentTimeMillis();
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        homePage.submitContactMessage(
                "Security Tester",
                "sec.tester@example.com",
                "01234567890",
                uniqueSubject,
                "Testing <script>alert('xss')</script> & special \"chars\" safely."
        );

        String confirmation = homePage.getContactConfirmationHeading();
        Assert.assertTrue(confirmation.contains("Thanks for getting in touch Security Tester!"),
                "Contact form should accept special characters safely without script execution");
        Assert.assertNull(org.openqa.selenium.support.ui.ExpectedConditions.alertIsPresent().apply(getDriver()),
                "No JavaScript alert should execute on Home page");

        var messagesPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .goToMessages()
                .waitForMessageWithSubject(uniqueSubject)
                .openMessageBySubject(uniqueSubject);
        Assert.assertNull(org.openqa.selenium.support.ui.ExpectedConditions.alertIsPresent().apply(getDriver()),
                "No JavaScript alert should execute when viewing message in Admin");
        messagesPage.closeModal().deleteMessageBySubject(uniqueSubject);
    }
}
