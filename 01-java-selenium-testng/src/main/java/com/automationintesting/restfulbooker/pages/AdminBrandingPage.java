package com.automationintesting.restfulbooker.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object for the Admin Branding page (/admin/branding).
 */
public class AdminBrandingPage extends BasePage {
    private static final By NAME_INPUT = By.id("name");
    private static final By LOGO_URL_INPUT = By.id("logoUrl");
    private static final By DESCRIPTION_INPUT = By.id("description");
    private static final By SUBMIT_BUTTON = By.id("updateBranding");
    private static final By ERROR_ALERT = By.cssSelector(".branding-form .alert-danger");
    private static final By CONFIRMATION_MODAL = By.cssSelector(".Modal");
    private static final By MODAL_CLOSE_BUTTON = By.cssSelector(".Modal button");

    public AdminBrandingPage(WebDriver driver) {
        super(driver);
    }

    public String getBrandNameValue() {
        wait.until(d -> {
            String val = d.findElement(NAME_INPUT).getAttribute("value");
            return val != null && !val.isBlank();
        });
        return waitForVisible(NAME_INPUT).getAttribute("value");
    }

    public AdminBrandingPage setLogoUrl(String url) {
        type(LOGO_URL_INPUT, url);
        return this;
    }

    public AdminBrandingPage submitBranding() {
        click(SUBMIT_BUTTON);
        By errorAlert = By.cssSelector(".branding-form .alert-danger");
        wait.until(ExpectedConditions.or(
                ExpectedConditions.textToBePresentInElementLocated(CONFIRMATION_MODAL, "Branding updated!"),
                ExpectedConditions.visibilityOfElementLocated(errorAlert)
        ));
        if (!driver.findElements(errorAlert).isEmpty() && driver.findElement(errorAlert).isDisplayed()) {
            throw new IllegalStateException("Branding update returned error: " + driver.findElement(errorAlert).getText());
        }
        return this;
    }

    public String getConfirmationModalText() {
        return getText(CONFIRMATION_MODAL);
    }

    public AdminBrandingPage closeConfirmationModal() {
        click(MODAL_CLOSE_BUTTON);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(CONFIRMATION_MODAL));
        return this;
    }

    public String getDescriptionValue() {
        return waitForVisible(DESCRIPTION_INPUT).getAttribute("value");
    }

    public String getLogoUrlValue() {
        return waitForVisible(LOGO_URL_INPUT).getAttribute("value");
    }

    public AdminBrandingPage setName(String name) {
        type(NAME_INPUT, name);
        return this;
    }

    public AdminBrandingPage setDescription(String description) {
        type(DESCRIPTION_INPUT, description);
        return this;
    }

    public String submitBrandingExpectingError() {
        click(SUBMIT_BUTTON);
        return getText(ERROR_ALERT);
    }
}
