package com.automationintesting.restfulbooker.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * Page Object for the Admin Messages page (/admin/message).
 */
public class AdminMessagesPage extends BasePage {
    private static final By MESSAGES_CONTAINER = By.cssSelector(".messages");
    private static final By MESSAGE_ROWS = By.cssSelector(".messages .row.detail");
    private static final By FIRST_MESSAGE_ROW = By.cssSelector("div[data-testid='message0']");
    private static final By FIRST_DELETE_ICON = By.cssSelector("span[data-testid='DeleteMessage0']");
    private static final By MESSAGE_MODAL = By.cssSelector("div[data-testid='message']");
    private static final By MODAL_CLOSE_BUTTON = By.cssSelector("div[data-testid='message'] button");
    private static final By UNREAD_BADGE = By.cssSelector("a[href='/admin/message'] span.badge");

    public AdminMessagesPage(WebDriver driver) {
        super(driver);
    }

    public int getMessageCount() {
        waitForVisible(MESSAGES_CONTAINER);
        return driver.findElements(MESSAGE_ROWS).size();
    }

    public AdminMessagesPage openFirstMessage() {
        click(FIRST_MESSAGE_ROW);
        waitForVisible(MESSAGE_MODAL);
        return this;
    }

    public String getModalText() {
        return getText(MESSAGE_MODAL);
    }

    public AdminMessagesPage closeModal() {
        click(MODAL_CLOSE_BUTTON);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(MESSAGE_MODAL));
        return this;
    }

    public AdminMessagesPage deleteFirstMessage() {
        int initialCount = getMessageCount();
        click(FIRST_DELETE_ICON);
        wait.until(d -> d.findElements(MESSAGE_ROWS).size() < initialCount);
        return this;
    }

    public int getUnreadBadgeCount() {
        List<WebElement> badges = driver.findElements(UNREAD_BADGE);
        if (badges.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(badges.get(0).getText().trim());
    }

    public String getFirstMessageRowClass() {
        return waitForVisible(By.id("message0")).getAttribute("class");
    }

    public AdminMessagesPage waitUntilFirstMessageMarkedRead() {
        wait.until(d -> d.findElement(By.id("message0")).getAttribute("class").contains("read-true"));
        return this;
    }

    private By rowBySubject(String subject) {
        return By.xpath("//div[contains(@class,'row') and contains(@class,'detail')][.//p[normalize-space()='" + subject + "']]");
    }

    public AdminMessagesPage waitForMessageWithSubject(String subject) {
        waitForVisible(rowBySubject(subject));
        return this;
    }

    public boolean hasMessageWithSubject(String subject) {
        waitForVisible(MESSAGES_CONTAINER);
        return !driver.findElements(rowBySubject(subject)).isEmpty();
    }

    public AdminMessagesPage openMessageBySubject(String subject) {
        click(By.xpath("//div[contains(@class,'row') and contains(@class,'detail')]/div[p[normalize-space()='" + subject + "']]"));
        waitForVisible(MESSAGE_MODAL);
        return this;
    }

    public AdminMessagesPage deleteMessageBySubject(String subject) {
        By rowLocator = rowBySubject(subject);
        waitForVisible(rowLocator);
        click(By.xpath("//div[contains(@class,'row') and contains(@class,'detail')][.//p[normalize-space()='" + subject + "']]//span[contains(@class,'roomDelete')]"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(rowLocator));
        return this;
    }

    public String getMessageRowClassBySubject(String subject) {
        return waitForVisible(rowBySubject(subject)).getAttribute("class");
    }

    public AdminMessagesPage waitUntilMessageMarkedReadBySubject(String subject) {
        wait.until(d -> d.findElement(rowBySubject(subject)).getAttribute("class").contains("read-true"));
        return this;
    }
}
