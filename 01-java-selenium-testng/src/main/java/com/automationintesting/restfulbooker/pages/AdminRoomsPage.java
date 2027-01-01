package com.automationintesting.restfulbooker.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for the Admin Rooms management page (/admin/rooms).
 */
public class AdminRoomsPage extends BasePage {
    private static final By ROOM_NAME_INPUT = By.id("roomName");
    private static final By ROOM_TYPE_SELECT = By.id("type");
    private static final By ACCESSIBLE_SELECT = By.id("accessible");
    private static final By ROOM_PRICE_INPUT = By.id("roomPrice");
    private static final By WIFI_CHECKBOX = By.id("wifiCheckbox");
    private static final By CREATE_ROOM_BUTTON = By.id("createRoom");
    private static final By ROOM_FORM_ERROR = By.cssSelector(".alert.alert-danger");
    private static final By ROOM_ROWS = By.cssSelector("div[data-testid='roomlisting']");
    private static final By LOGOUT_BUTTON = By.cssSelector("button.btn-outline-danger");
    private static final By FRONT_PAGE_LINK = By.id("frontPageLink");
    private static final By ADMIN_NAV_BRAND = By.cssSelector("nav a.navbar-brand");
    private static final By ADMIN_NAV_TOGGLER = By.cssSelector("nav button.navbar-toggler");
    private static final By ADMIN_NAV_COLLAPSE = By.id("navbarSupportedContent");
    private static final By REPORT_LINK = By.id("reportLink");
    private static final By BRANDING_LINK = By.id("brandingLink");
    private static final By MESSAGES_LINK = By.cssSelector("a[href='/admin/message']");
    private static final By UNREAD_MESSAGE_BADGE = By.cssSelector("a[href='/admin/message'] span.badge");

    public AdminRoomsPage(WebDriver driver) {
        super(driver);
    }

    public AdminRoomsPage open(String baseUrl) {
        String normalizedBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        driver.get(normalizedBase + "/admin/rooms");
        waitForVisible(ROOM_NAME_INPUT);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(ROOM_NAME_INPUT) && isDisplayed(CREATE_ROOM_BUTTON);
    }

    public int getRoomCount() {
        return waitForAllVisible(ROOM_ROWS).size();
    }

    public boolean hasRoom(String roomName) {
        return driver.findElements(By.id("roomName" + roomName))
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public AdminRoomsPage createRoom(String roomName, String type, boolean accessible, String price, boolean wifi) {
        type(ROOM_NAME_INPUT, roomName);
        selectByValue(ROOM_TYPE_SELECT, type);
        selectByValue(ACCESSIBLE_SELECT, String.valueOf(accessible));
        type(ROOM_PRICE_INPUT, price);
        if (wifi) {
            click(WIFI_CHECKBOX);
        }
        click(CREATE_ROOM_BUTTON);
        waitForVisible(By.id("roomName" + roomName));
        return this;
    }

    public String getRoomIdByName(String roomName) {
        By rowLocator = By.xpath(
                "//div[@data-testid='roomlisting'][.//p[@id='roomName" + roomName + "']]");
        String idAttr = wait.ignoring(StaleElementReferenceException.class)
                .until(d -> waitForVisible(rowLocator).getAttribute("id"));
        return idAttr.replace("room", "");
    }

    public AdminRoomDetailsPage openRoomByName(String roomName) {
        click(By.id("roomName" + roomName));
        return new AdminRoomDetailsPage(driver);
    }

    public AdminRoomsPage deleteRoomByName(String roomName) {
        waitForAllVisible(ROOM_ROWS);
        By roomNameLocator = By.id("roomName" + roomName);
        By deleteIcon = By.xpath(
                "//div[@data-testid='roomlisting'][.//p[@id='roomName" + roomName + "']]//span[contains(@class,'roomDelete')]");
        click(deleteIcon);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(roomNameLocator));
        return this;
    }

    public AdminMessagesPage goToMessages() {
        click(MESSAGES_LINK);
        return new AdminMessagesPage(driver);
    }

    public AdminBrandingPage goToBranding() {
        click(BRANDING_LINK);
        return new AdminBrandingPage(driver);
    }

    public AdminReportPage goToReport() {
        click(REPORT_LINK);
        return new AdminReportPage(driver);
    }

    public HomePage logout() {
        click(LOGOUT_BUTTON);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/admin")));
        return new HomePage(driver);
    }

    public String submitEmptyRoomExpectingError() {
        click(CREATE_ROOM_BUTTON);
        return getText(ROOM_FORM_ERROR);
    }

    public HomePage goToFrontPage() {
        click(FRONT_PAGE_LINK);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/admin")));
        return new HomePage(driver);
    }

    public HomePage clickAdminBrand() {
        click(ADMIN_NAV_BRAND);
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/admin")));
        return new HomePage(driver);
    }

    public boolean toggleMobileAdminNavbar() {
        Dimension original = driver.manage().window().getSize();
        try {
            driver.manage().window().setSize(new Dimension(375, 812));
            WebElement toggler = waitForClickable(ADMIN_NAV_TOGGLER);
            toggler.click();
            new WebDriverWait(driver, Duration.ofSeconds(2)).until(d -> {
                String collapseClass = d.findElement(ADMIN_NAV_COLLAPSE).getAttribute("class");
                return collapseClass != null && collapseClass.contains("show")
                        && d.findElement(FRONT_PAGE_LINK).isDisplayed();
            });
            return true;
        } catch (TimeoutException e) {
            return false;
        } finally {
            driver.manage().window().setSize(original);
        }
    }

    public int getUnreadMessageBadgeCount() {
        WebElement badge = waitForVisible(UNREAD_MESSAGE_BADGE);
        return Integer.parseInt(badge.getText().trim());
    }
}
