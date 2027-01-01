package com.automationintesting.restfulbooker.tests;

import com.automationintesting.restfulbooker.base.BaseTest;
import com.automationintesting.restfulbooker.pages.AdminBrandingPage;
import com.automationintesting.restfulbooker.pages.AdminLoginPage;
import com.automationintesting.restfulbooker.pages.AdminReportPage;
import com.automationintesting.restfulbooker.pages.AdminRoomsPage;
import com.automationintesting.restfulbooker.pages.HomePage;
import com.automationintesting.restfulbooker.pages.ReservationPage;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

public class AdminAuthAndBrandingTest extends BaseTest {

    @Test
    public void adminCanLoginWithValidCredentials() {
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password");

        Assert.assertTrue(roomsPage.isLoaded(), "Admin rooms page should load after valid login");
        Assert.assertTrue(roomsPage.getRoomCount() > 0, "Existing rooms should be listed");
    }

    @Test
    public void invalidAdminLoginShowsError() {
        AdminLoginPage loginPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginExpectingFailure("admin", "wrongpassword");

        Assert.assertEquals(loginPage.getErrorMessage(), "Invalid credentials");
    }

    @Test
    public void adminCanLogout() {
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password");
        Assert.assertTrue(roomsPage.isLoaded(), "Admin rooms page should load before logout");
        HomePage homePage = roomsPage.logout();

        Assert.assertTrue(homePage.isLoaded(), "User should be redirected to Home page after logout");
    }

    @Test
    public void browserBackAfterLogoutDoesNotExposeAdminSession() {
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password");
        Assert.assertTrue(roomsPage.isLoaded(), "Admin rooms page should load before logout");

        HomePage homePage = roomsPage.logout();
        Assert.assertTrue(homePage.isLoaded(), "User should be redirected to Home page after logout");

        getDriver().navigate().back();
        AdminLoginPage loginPage = new AdminLoginPage(getDriver());
        Assert.assertTrue(loginPage.isLoaded(),
                "Navigating Back after logout should show Admin login rather than active admin session");
    }

    @Test
    public void adminCanViewAndUpdateBranding() {
        AdminBrandingPage brandingPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .goToBranding();

        Assert.assertFalse(brandingPage.getBrandNameValue().isBlank(), "Brand name should be populated");
        String originalLogo = brandingPage.getLogoUrlValue();
        try {
            brandingPage.setLogoUrl("https://automationintesting.online/images/rbp-logo.jpg")
                    .submitBranding();
            Assert.assertTrue(brandingPage.getConfirmationModalText().contains("Branding updated!"));
            brandingPage.closeConfirmationModal();
        } finally {
            if (originalLogo != null && originalLogo.startsWith("http")) {
                new AdminRoomsPage(getDriver())
                        .open(getBaseUrl())
                        .goToBranding()
                        .setLogoUrl(originalLogo)
                        .submitBranding()
                        .closeConfirmationModal();
            }
        }
    }

    @Test
    public void adminCanViewBookingReport() {
        AdminReportPage reportPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .goToReport();

        Assert.assertTrue(reportPage.isCalendarDisplayed(), "Report calendar should be visible");
    }

    @Test
    public void adminNavbarFrontPageBrandAndMobileTogglerWork() {
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password");
        Assert.assertTrue(roomsPage.toggleMobileAdminNavbar(), "Mobile admin navbar toggler should expand menu");

        HomePage frontPage = roomsPage.goToFrontPage();
        Assert.assertTrue(frontPage.isLoaded(), "Front Page link should navigate to Home");

        roomsPage = new AdminRoomsPage(getDriver()).open(getBaseUrl());
        HomePage brandHome = roomsPage.clickAdminBrand();
        Assert.assertTrue(brandHome.isLoaded(), "Admin navbar brand should navigate to Home");
    }

    @Test
    public void unauthenticatedAccessToProtectedAdminRoutesShowsLogin() {
        String normalizedBase = getBaseUrl().endsWith("/")
                ? getBaseUrl().substring(0, getBaseUrl().length() - 1)
                : getBaseUrl();

        for (String route : new String[]{"/admin/rooms", "/admin/report", "/admin/branding", "/admin/message"}) {
            getDriver().get(normalizedBase + route);
            AdminLoginPage loginPage = new AdminLoginPage(getDriver());
            Assert.assertTrue(loginPage.isLoaded(), "Route " + route + " should show login when unauthenticated");
        }
    }

    @Test
    public void brandingUpdatePersistsOnHomeAndRestoresOriginal() {
        AdminBrandingPage brandingPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .goToBranding();

        String originalName = brandingPage.getBrandNameValue();
        String originalDesc = brandingPage.getDescriptionValue();
        String originalLogo = brandingPage.getLogoUrlValue();
        String tempName = "Updated Alpha & Co";

        try {
            brandingPage.setName(tempName)
                    .setDescription("Temporary branding verification description.")
                    .setLogoUrl("https://automationintesting.online/images/rbp-logo.jpg")
                    .submitBranding();
            Assert.assertTrue(brandingPage.getConfirmationModalText().contains("Branding updated!"));
            brandingPage.closeConfirmationModal();

            HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
            Assert.assertTrue(homePage.getHeroHeadingText().contains(tempName),
                    "Updated branding name should appear immediately on Home page");
        } finally {
            new AdminRoomsPage(getDriver())
                    .open(getBaseUrl())
                    .goToBranding()
                    .setName(originalName)
                    .setDescription(originalDesc)
                    .setLogoUrl(originalLogo != null && originalLogo.startsWith("http")
                            ? originalLogo
                            : "https://automationintesting.online/images/rbp-logo.jpg")
                    .submitBranding()
                    .closeConfirmationModal();
        }
    }

    @Test
    public void brandingValidationRejectsInvalidLogoUrl() {
        AdminBrandingPage brandingPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .goToBranding();

        brandingPage.getBrandNameValue();
        String errorText = brandingPage.setLogoUrl("/relative-invalid-logo.jpg")
                .submitBrandingExpectingError();
        Assert.assertFalse(errorText.isBlank(), "Invalid logoUrl should show branding validation error");
    }

    @Test
    public void reportCalendarNavigationAndBookingEventWork() {
        String roomNumber = String.valueOf(600 + (int) (System.currentTimeMillis() % 399));
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .createRoom(roomNumber, "Single", true, "160", true);
        String roomId = roomsPage.getRoomIdByName(roomNumber);

        try {
            String checkin = LocalDate.now().plusDays(1).toString();
            String checkout = LocalDate.now().plusDays(2).toString();
            new ReservationPage(getDriver())
                    .openForRoom(getBaseUrl(), roomId, checkin, checkout)
                    .openGuestForm()
                    .submitGuestBooking("Report", "EventGuest", "report@example.com", "01234567890")
                    .waitForBookingConfirmed();

            AdminReportPage reportPage = new AdminRoomsPage(getDriver())
                    .open(getBaseUrl())
                    .goToReport();
            Assert.assertTrue(reportPage.isCalendarDisplayed(), "Report calendar should render");

            String initialMonth = reportPage.getToolbarLabel();
            reportPage.clickNext();
            Assert.assertNotEquals(reportPage.getToolbarLabel(), initialMonth, "Next button should advance month");
            reportPage.clickBack().clickToday();
            Assert.assertEquals(reportPage.getToolbarLabel(), initialMonth, "Today button should restore current month");

            List<String> events = reportPage.getEventTitles();
            Assert.assertTrue(events.stream().anyMatch(e -> e.contains("Report EventGuest")),
                    "Report calendar should show booking event for Report EventGuest");
        } finally {
            new AdminRoomsPage(getDriver()).open(getBaseUrl()).deleteRoomByName(roomNumber);
        }
    }

    @Test
    public void adminCanCreateAndCancelBookingFromReportCalendar() {
        String roomNumber = String.valueOf(600 + (int) (System.currentTimeMillis() % 399));
        AdminRoomsPage roomsPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .createRoom(roomNumber, "Double", true, "180", true);
        String roomId = roomsPage.getRoomIdByName(roomNumber);

        try {
            AdminReportPage reportPage = roomsPage.goToReport();
            Assert.assertTrue(reportPage.isCalendarDisplayed(), "Report calendar should render");

            reportPage.clickNext();
            reportPage.selectDateRangeOnCalendar(10, 11);
            Assert.assertTrue(reportPage.isAdminBookingModalVisible(), "AdminBooking modal should open on slot drag");
            reportPage.cancelAdminBookingModal();
            Assert.assertFalse(reportPage.isAdminBookingModalVisible(), "AdminBooking modal should close on Cancel");

            reportPage.selectDateRangeOnCalendar(10, 11)
                    .submitAdminBooking("ReportAdmin", "Booker", roomId, true);
            Assert.assertTrue(
                    reportPage.getEventTitles().stream().anyMatch(e -> e.contains("ReportAdmin Booker")),
                    "Report calendar should display newly created AdminBooking event"
            );
        } finally {
            new AdminRoomsPage(getDriver()).open(getBaseUrl()).deleteRoomByName(roomNumber);
        }
    }

    @Test(groups = {"slow"})
    public void brandingUpdatePropagatesLiveToHomeAfterCacheExpiry() {
        AdminBrandingPage brandingPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .goToBranding();

        String originalName = brandingPage.getBrandNameValue();
        String originalDesc = brandingPage.getDescriptionValue();
        String originalLogo = brandingPage.getLogoUrlValue();
        String updatedName = "Live Cache & Check";

        try {
            brandingPage.setName(updatedName)
                    .setDescription("Live cache propagation verification description.")
                    .setLogoUrl("https://automationintesting.online/images/rbp-logo.jpg")
                    .submitBranding()
                    .closeConfirmationModal();

            WebDriverWait cacheWait = new WebDriverWait(getDriver(), Duration.ofSeconds(75), Duration.ofSeconds(5));
            Boolean reflected = cacheWait.until(driver -> {
                HomePage homePage = new HomePage(driver).open(getBaseUrl());
                return homePage.getHeroHeadingText().contains(updatedName);
            });
            Assert.assertTrue(Boolean.TRUE.equals(reflected),
                    "Updated branding name should propagate to Home page after 60s cache expires");
        } finally {
            new AdminRoomsPage(getDriver())
                    .open(getBaseUrl())
                    .goToBranding()
                    .setName(originalName)
                    .setDescription(originalDesc)
                    .setLogoUrl(originalLogo != null && originalLogo.startsWith("http")
                            ? originalLogo
                            : "https://automationintesting.online/images/rbp-logo.jpg")
                    .submitBranding()
                    .closeConfirmationModal();
        }
    }
}
