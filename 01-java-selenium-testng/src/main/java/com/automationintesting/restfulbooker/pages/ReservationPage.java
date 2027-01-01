package com.automationintesting.restfulbooker.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object for the room reservation page (/reservation/[id]).
 */
public class ReservationPage extends BasePage {
    private static final By OPEN_BOOKING_FORM_BUTTON = By.id("doReservation");
    private static final By FIRSTNAME_INPUT = By.cssSelector("input[name='firstname']");
    private static final By LASTNAME_INPUT = By.cssSelector("input[name='lastname']");
    private static final By EMAIL_INPUT = By.cssSelector("input[name='email']");
    private static final By PHONE_INPUT = By.cssSelector("input[name='phone']");
    private static final By SUBMIT_RESERVATION_BUTTON = By.xpath("//button[normalize-space()='Reserve Now']");
    private static final By CANCEL_BOOKING_BUTTON = By.xpath("//button[normalize-space()='Cancel']");
    private static final By RETURN_HOME_BUTTON = By.cssSelector(".booking-card a[href='/']");
    private static final By BREADCRUMB_HOME_LINK = By.cssSelector("nav[aria-label='breadcrumb'] a[href='/']");
    private static final By SIMILAR_ROOM_IMAGES = By.cssSelector("section.bg-light img.card-img-top");
    private static final By FIRST_SIMILAR_VIEW_DETAILS = By.cssSelector("section.bg-light a[href^='/reservation/']");
    private static final By CALENDAR_TOOLBAR_LABEL = By.cssSelector(".rbc-toolbar-label");
    private static final By CALENDAR_NEXT_BUTTON = By.xpath("//div[contains(@class,'rbc-toolbar')]//button[normalize-space()='Next']");
    private static final By CALENDAR_BACK_BUTTON = By.xpath("//div[contains(@class,'rbc-toolbar')]//button[normalize-space()='Back']");
    private static final By CALENDAR_TODAY_BUTTON = By.xpath("//div[contains(@class,'rbc-toolbar')]//button[normalize-space()='Today']");
    private static final By BOOKING_CARD_TITLE = By.cssSelector(".booking-card h2.card-title");
    private static final By BOOKING_ERROR_ALERT = By.cssSelector(".booking-card .alert-danger");

    public ReservationPage(WebDriver driver) {
        super(driver);
    }

    public ReservationPage openForRoom(String baseUrl, String roomId, String checkin, String checkout) {
        String normalizedBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        driver.get(normalizedBase + "/reservation/" + roomId + "?checkin=" + checkin + "&checkout=" + checkout);
        waitForVisible(OPEN_BOOKING_FORM_BUTTON);
        return this;
    }

    public boolean isBookingCalendarLoaded() {
        return isDisplayed(OPEN_BOOKING_FORM_BUTTON);
    }

    public ReservationPage openGuestForm() {
        click(OPEN_BOOKING_FORM_BUTTON);
        waitForVisible(FIRSTNAME_INPUT);
        return this;
    }

    public ReservationPage submitGuestBooking(String firstName, String lastName, String email, String phone) {
        type(FIRSTNAME_INPUT, firstName);
        type(LASTNAME_INPUT, lastName);
        type(EMAIL_INPUT, email);
        type(PHONE_INPUT, phone);
        click(SUBMIT_RESERVATION_BUTTON);
        return this;
    }

    public String getCardTitle() {
        return getText(BOOKING_CARD_TITLE);
    }

    public String waitForBookingConfirmed() {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(BOOKING_CARD_TITLE, "Booking Confirmed"));
        return getText(BOOKING_CARD_TITLE);
    }

    public String getErrorText() {
        return getText(BOOKING_ERROR_ALERT);
    }

    public ReservationPage cancelGuestForm() {
        click(CANCEL_BOOKING_BUTTON);
        waitForVisible(OPEN_BOOKING_FORM_BUTTON);
        return this;
    }

    public HomePage clickReturnHome() {
        click(RETURN_HOME_BUTTON);
        return new HomePage(driver);
    }

    public HomePage clickBreadcrumbHome() {
        click(BREADCRUMB_HOME_LINK);
        return new HomePage(driver);
    }

    public boolean areSimilarRoomImagesLoaded() {
        List<WebElement> visibleImages = waitForAllVisible(SIMILAR_ROOM_IMAGES);
        if (visibleImages.isEmpty()) {
            return false;
        }
        scrollIntoView(visibleImages.get(0));
        try {
            Boolean allLoaded = wait.until(ExpectedConditions.refreshed(d -> {
                List<WebElement> images = d.findElements(SIMILAR_ROOM_IMAGES);
                return !images.isEmpty() && images.stream().allMatch(this::isImageLoaded);
            }));
            return Boolean.TRUE.equals(allLoaded);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean hasUnavailableCalendarEvent() {
        By eventLocator = By.cssSelector(".rbc-event-content");
        waitForAllVisible(eventLocator);
        return driver.findElements(eventLocator).stream()
                .anyMatch(el -> el.getText().contains("Unavailable"));
    }

    public String clickFirstSimilarRoomViewDetails() {
        click(FIRST_SIMILAR_VIEW_DETAILS);
        waitForVisible(OPEN_BOOKING_FORM_BUTTON);
        return driver.getCurrentUrl();
    }

    public String getCalendarMonthLabel() {
        return getText(CALENDAR_TOOLBAR_LABEL);
    }

    public ReservationPage clickCalendarNext() {
        String before = getCalendarMonthLabel();
        click(CALENDAR_NEXT_BUTTON);
        wait.until(d -> !getCalendarMonthLabel().equals(before));
        return this;
    }

    public ReservationPage clickCalendarBack() {
        String before = getCalendarMonthLabel();
        click(CALENDAR_BACK_BUTTON);
        wait.until(d -> !getCalendarMonthLabel().equals(before));
        return this;
    }

    public ReservationPage clickCalendarToday() {
        click(CALENDAR_TODAY_BUTTON);
        wait.until(ExpectedConditions.refreshed(
                ExpectedConditions.visibilityOfElementLocated(CALENDAR_TOOLBAR_LABEL)));
        return this;
    }
}
