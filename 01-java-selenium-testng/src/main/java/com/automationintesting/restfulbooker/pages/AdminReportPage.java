package com.automationintesting.restfulbooker.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Page Object for the Admin Report page (/admin/report).
 */
public class AdminReportPage extends BasePage {
    private static final By REPORT_CALENDAR = By.cssSelector(".rbc-calendar");
    private static final By TOOLBAR_LABEL = By.cssSelector(".rbc-toolbar-label");
    private static final By TODAY_BUTTON = By.xpath("//div[contains(@class,'rbc-toolbar')]//button[normalize-space()='Today']");
    private static final By BACK_BUTTON = By.xpath("//div[contains(@class,'rbc-toolbar')]//button[normalize-space()='Back']");
    private static final By NEXT_BUTTON = By.xpath("//div[contains(@class,'rbc-toolbar')]//button[normalize-space()='Next']");
    private static final By EVENT_TITLES = By.cssSelector(".rbc-event-content");
    private static final By DAY_CELLS = By.cssSelector(".rbc-month-view .rbc-day-bg");
    private static final By BOOKING_MODAL = By.cssSelector(".confirmation-modal");
    private static final By FIRSTNAME_INPUT = By.cssSelector(".confirmation-modal input[name='firstname']");
    private static final By LASTNAME_INPUT = By.cssSelector(".confirmation-modal input[name='lastname']");
    private static final By ROOM_SELECT = By.id("roomid");
    private static final By DEPOSIT_SELECT = By.id("depositpaid");
    private static final By BOOK_BUTTON = By.xpath("//div[contains(@class,'confirmation-modal')]//button[normalize-space()='Book']");
    private static final By CANCEL_BUTTON = By.xpath("//div[contains(@class,'confirmation-modal')]//button[normalize-space()='Cancel']");

    public AdminReportPage(WebDriver driver) {
        super(driver);
    }

    public boolean isCalendarDisplayed() {
        return isDisplayed(REPORT_CALENDAR);
    }

    public String getToolbarLabel() {
        return getText(TOOLBAR_LABEL);
    }

    public AdminReportPage clickNext() {
        String before = getToolbarLabel();
        click(NEXT_BUTTON);
        wait.until(d -> !getToolbarLabel().equals(before));
        return this;
    }

    public AdminReportPage clickBack() {
        String before = getToolbarLabel();
        click(BACK_BUTTON);
        wait.until(d -> !getToolbarLabel().equals(before));
        return this;
    }

    public AdminReportPage clickToday() {
        click(TODAY_BUTTON);
        wait.until(ExpectedConditions.refreshed(
                ExpectedConditions.visibilityOfElementLocated(TOOLBAR_LABEL)));
        return this;
    }

    public List<String> getEventTitles() {
        return driver.findElements(EVENT_TITLES).stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public AdminReportPage selectDateRangeOnCalendar(int startCellIndex, int endCellIndex) {
        List<WebElement> cells = waitForAllVisible(DAY_CELLS);
        WebElement start = cells.get(startCellIndex);
        WebElement end = cells.get(endCellIndex);
        scrollIntoView(start);
        new Actions(driver)
                .moveToElement(start)
                .clickAndHold()
                .pause(Duration.ofMillis(150))
                .moveByOffset(20, 10)
                .moveToElement(end, 10, 10)
                .pause(Duration.ofMillis(150))
                .release()
                .perform();
        waitForVisible(BOOKING_MODAL);
        return this;
    }

    public boolean isAdminBookingModalVisible() {
        return !driver.findElements(BOOKING_MODAL).isEmpty() && driver.findElement(BOOKING_MODAL).isDisplayed();
    }

    public AdminReportPage cancelAdminBookingModal() {
        click(CANCEL_BUTTON);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(BOOKING_MODAL));
        return this;
    }

    public AdminReportPage submitAdminBooking(String firstName, String lastName, String roomId, boolean depositPaid) {
        type(FIRSTNAME_INPUT, firstName);
        type(LASTNAME_INPUT, lastName);
        selectByValue(ROOM_SELECT, roomId);
        selectByValue(DEPOSIT_SELECT, String.valueOf(depositPaid));
        click(BOOK_BUTTON);
        By modalAlert = By.cssSelector(".confirmation-modal .alert-danger");
        wait.until(d -> d.findElements(BOOKING_MODAL).isEmpty()
                || (!d.findElements(modalAlert).isEmpty() && d.findElement(modalAlert).isDisplayed()));
        if (!driver.findElements(modalAlert).isEmpty()) {
            throw new AssertionError("AdminBooking failed with alert: " + getText(modalAlert));
        }
        return this;
    }
}
