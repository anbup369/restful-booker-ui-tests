package com.automationintesting.restfulbooker.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the Admin Room Details & Edit page (/admin/room/[id]).
 */
public class AdminRoomDetailsPage extends BasePage {
    private static final By EDIT_BUTTON = By.xpath("//button[normalize-space()='Edit']");
    private static final By CANCEL_EDIT_BUTTON = By.id("cancelEdit");
    private static final By ROOM_TYPE_SELECT = By.id("type");
    private static final By ACCESSIBLE_SELECT = By.id("accessible");
    private static final By ROOM_PRICE_INPUT = By.id("roomPrice");
    private static final By DESCRIPTION_TEXTAREA = By.id("description");
    private static final By IMAGE_INPUT = By.id("image");
    private static final By TV_CHECKBOX = By.id("tvCheckbox");
    private static final By UPDATE_BUTTON = By.id("update");
    private static final By ROOM_DETAILS_PANEL = By.cssSelector("div.room-details");
    private static final By ROOM_PRICE_TEXT = By.xpath("//div[contains(@class,'room-details')]//p[contains(.,'Room price:')]");
    private static final By ROOMS_NAV_LINK = By.cssSelector("a[href='/admin/rooms']");

    private static final By BOOKING_ROWS = By.cssSelector("div.detail[class*='booking-']");
    private static final By FIRST_BOOKING_EDIT = By.cssSelector("span.bookingEdit");
    private static final By FIRST_BOOKING_DELETE = By.cssSelector("span.bookingDelete");
    private static final By INLINE_FIRSTNAME_INPUT = By.cssSelector("input[name='firstname']");
    private static final By INLINE_DEPOSIT_SELECT = By.cssSelector("select[name='depositpaid']");
    private static final By CONFIRM_BOOKING_EDIT = By.cssSelector("span.confirmBookingEdit");
    private static final By EXIT_BOOKING_EDIT = By.cssSelector("span.exitBookingEdit");

    public AdminRoomDetailsPage(WebDriver driver) {
        super(driver);
    }

    public AdminRoomDetailsPage clickEdit() {
        click(EDIT_BUTTON);
        waitForVisible(ROOM_PRICE_INPUT);
        return this;
    }

    public AdminRoomDetailsPage updatePrice(String newPrice) {
        type(ROOM_PRICE_INPUT, newPrice);
        wait.until(d -> newPrice.equals(d.findElement(ROOM_PRICE_INPUT).getAttribute("value")));
        click(UPDATE_BUTTON);
        waitForVisible(EDIT_BUTTON);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> getText(ROOM_PRICE_TEXT).contains(newPrice));
        } catch (TimeoutException ignored) {
            // Let the test assertion report the mismatch if the price truly failed to update.
        }
        return this;
    }

    public String getDisplayedPriceText() {
        wait.until(d -> getText(ROOM_PRICE_TEXT).matches(".*\\d+.*"));
        return getText(ROOM_PRICE_TEXT);
    }

    public AdminRoomsPage goToRooms() {
        click(ROOMS_NAV_LINK);
        return new AdminRoomsPage(driver);
    }

    public AdminRoomDetailsPage setPriceWithoutSaving(String tempPrice) {
        type(ROOM_PRICE_INPUT, tempPrice);
        return this;
    }

    public AdminRoomDetailsPage cancelEdit() {
        click(CANCEL_EDIT_BUTTON);
        waitForVisible(EDIT_BUTTON);
        return this;
    }

    public AdminRoomDetailsPage updateFullRoomDetails(
            String type, boolean accessible, String price, String description, String imageUrl, boolean toggleTv) {
        selectByValue(ROOM_TYPE_SELECT, type);
        selectByValue(ACCESSIBLE_SELECT, String.valueOf(accessible));
        type(ROOM_PRICE_INPUT, price);
        type(DESCRIPTION_TEXTAREA, description);
        type(IMAGE_INPUT, imageUrl);
        if (toggleTv) {
            click(TV_CHECKBOX);
        }
        click(UPDATE_BUTTON);
        waitForVisible(EDIT_BUTTON);
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(d -> {
                        String text = getText(ROOM_DETAILS_PANEL);
                        return text.contains(type) && text.contains(price) && text.contains(description);
                    });
        } catch (TimeoutException ignored) {
            // Let the test assertion report the mismatch if details truly failed to update.
        }
        return this;
    }

    public String getRoomDetailsText() {
        return getText(ROOM_DETAILS_PANEL);
    }

    public int getBookingCount() {
        return driver.findElements(BOOKING_ROWS).size();
    }

    public boolean hasBookingWithText(String text) {
        return driver.findElements(BOOKING_ROWS).stream()
                .anyMatch(row -> row.getText().contains(text));
    }

    public AdminRoomDetailsPage waitForAtLeastOneBooking() {
        waitForAllVisible(BOOKING_ROWS);
        return this;
    }

    public AdminRoomDetailsPage startFirstBookingEdit() {
        click(FIRST_BOOKING_EDIT);
        waitForVisible(INLINE_FIRSTNAME_INPUT);
        return this;
    }

    public AdminRoomDetailsPage cancelFirstBookingEdit(String temporaryFirstName) {
        type(INLINE_FIRSTNAME_INPUT, temporaryFirstName);
        click(EXIT_BOOKING_EDIT);
        waitForVisible(FIRST_BOOKING_EDIT);
        return this;
    }

    public AdminRoomDetailsPage confirmFirstBookingEdit(String newFirstName, boolean depositPaid) {
        type(INLINE_FIRSTNAME_INPUT, newFirstName);
        selectByValue(INLINE_DEPOSIT_SELECT, String.valueOf(depositPaid));
        click(CONFIRM_BOOKING_EDIT);
        waitForVisible(FIRST_BOOKING_EDIT);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(BOOKING_ROWS, newFirstName));
        return this;
    }

    public String getFirstBookingText() {
        return waitForAllVisible(BOOKING_ROWS).get(0).getText();
    }

    public AdminRoomDetailsPage deleteFirstBooking() {
        int initialCount = getBookingCount();
        click(FIRST_BOOKING_DELETE);
        wait.until(d -> d.findElements(BOOKING_ROWS).size() < initialCount);
        return this;
    }
}
