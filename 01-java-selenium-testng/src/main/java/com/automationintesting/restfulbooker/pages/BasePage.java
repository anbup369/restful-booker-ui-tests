package com.automationintesting.restfulbooker.pages;

import com.automationintesting.restfulbooker.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * Base Page Object providing explicit wait and interaction helpers.
 */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        int timeoutSeconds = ConfigReader.getInt("explicitWaitSeconds", 10);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected List<WebElement> waitForAllVisible(By locator) {
        return wait.until(ExpectedConditions.refreshed(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(locator)));
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        WebElement element = waitForClickable(locator);
        scrollIntoView(element);
        element.click();
    }

    protected void type(By locator, String text) {
        WebElement element = waitForVisible(locator);
        scrollIntoView(element);
        element.click();
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        element.sendKeys(text);
    }

    protected void selectByValue(By locator, String value) {
        WebElement element = waitForVisible(locator);
        scrollIntoView(element);
        new Select(element).selectByValue(value);
    }

    protected String getText(By locator) {
        return wait.ignoring(StaleElementReferenceException.class)
                .until(d -> waitForVisible(locator).getText());
    }

    protected boolean isDisplayed(By locator) {
        return waitForVisible(locator).isDisplayed();
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center', inline: 'nearest'});", element);
    }

    protected void setInputWithSelectAll(By locator, String text) {
        WebElement element = waitForVisible(locator);
        scrollIntoView(element);
        element.click();
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        element.sendKeys(Keys.BACK_SPACE);
        element.sendKeys(text);
        element.sendKeys(Keys.ESCAPE);
    }

    protected boolean isImageLoaded(WebElement img) {
        Object result = ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].complete && typeof arguments[0].naturalWidth != 'undefined' && arguments[0].naturalWidth > 0;",
                img);
        return Boolean.TRUE.equals(result);
    }

    protected String clickLinkAndSwitchToNewTab(By locator) {
        String originalHandle = driver.getWindowHandle();
        Set<String> beforeHandles = driver.getWindowHandles();
        click(locator);
        wait.until(d -> d.getWindowHandles().size() > beforeHandles.size());
        for (String handle : driver.getWindowHandles()) {
            if (!beforeHandles.contains(handle)) {
                driver.switchTo().window(handle);
                break;
            }
        }
        wait.until(d -> !d.getCurrentUrl().isBlank() && !"about:blank".equals(d.getCurrentUrl()));
        String newUrl = driver.getCurrentUrl();
        driver.close();
        driver.switchTo().window(originalHandle);
        return newUrl;
    }
}
