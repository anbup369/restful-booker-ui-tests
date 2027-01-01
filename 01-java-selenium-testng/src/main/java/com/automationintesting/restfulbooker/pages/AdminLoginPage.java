package com.automationintesting.restfulbooker.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page Object for the Admin Login page (/admin).
 */
public class AdminLoginPage extends BasePage {
    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("doLogin");
    private static final By ERROR_ALERT = By.cssSelector(".alert.alert-danger");

    public AdminLoginPage(WebDriver driver) {
        super(driver);
    }

    public AdminLoginPage open(String baseUrl) {
        String normalizedBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        driver.get(normalizedBase + "/admin");
        waitForVisible(USERNAME_INPUT);
        return this;
    }

    public AdminRoomsPage loginAs(String username, String password) {
        submitCredentials(username, password);
        return new AdminRoomsPage(driver);
    }

    public AdminLoginPage loginExpectingFailure(String username, String password) {
        submitCredentials(username, password);
        return this;
    }

    public String getErrorMessage() {
        return getText(ERROR_ALERT);
    }

    public boolean isLoaded() {
        return isDisplayed(USERNAME_INPUT) && isDisplayed(LOGIN_BUTTON);
    }

    private void submitCredentials(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
    }
}
