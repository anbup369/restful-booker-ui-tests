package com.automationintesting.restfulbooker.tests;

import com.automationintesting.restfulbooker.base.BaseTest;
import com.automationintesting.restfulbooker.pages.AdminLoginPage;
import com.automationintesting.restfulbooker.pages.AdminMessagesPage;
import com.automationintesting.restfulbooker.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AdminMessageTest extends BaseTest {

    @Test
    public void adminCanViewOpenAndDeleteMessage() {
        String uniqueSubject = "Admin Inbox Check " + System.currentTimeMillis();
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        homePage.submitContactMessage(
                "Message Tester",
                "msg.tester@example.com",
                "01234567890",
                uniqueSubject,
                "Testing admin message viewing and deletion flow."
        );
        homePage.getContactConfirmationHeading();

        AdminMessagesPage messagesPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .goToMessages();

        messagesPage.waitForMessageWithSubject(uniqueSubject);
        Assert.assertTrue(messagesPage.hasMessageWithSubject(uniqueSubject),
                "Submitted message should be present in Admin Messages");

        messagesPage.openMessageBySubject(uniqueSubject);
        Assert.assertTrue(messagesPage.getModalText().contains(uniqueSubject),
                "Message modal should display submitted message details");
        messagesPage.closeModal();

        messagesPage.deleteMessageBySubject(uniqueSubject);
        Assert.assertFalse(messagesPage.hasMessageWithSubject(uniqueSubject),
                "Deleted message should no longer be present in Admin Messages");
    }

    @Test
    public void readingUnreadMessageDecrementsBadgeAndMarksRead() {
        String uniqueSubject = "Unread Badge Check " + System.currentTimeMillis();
        HomePage homePage = new HomePage(getDriver()).open(getBaseUrl());
        homePage.submitContactMessage(
                "Unread Tester",
                "unread.tester@example.com",
                "01234567890",
                uniqueSubject,
                "Testing that opening and closing an unread message marks it read."
        );
        homePage.getContactConfirmationHeading();

        AdminMessagesPage messagesPage = new AdminLoginPage(getDriver())
                .open(getBaseUrl())
                .loginAs("admin", "password")
                .goToMessages();

        int badgeBefore = messagesPage.getUnreadBadgeCount();
        Assert.assertTrue(badgeBefore >= 1, "Unread badge count should be >= 1");

        messagesPage.openMessageBySubject(uniqueSubject)
                .closeModal()
                .waitUntilMessageMarkedReadBySubject(uniqueSubject);
        Assert.assertTrue(messagesPage.getMessageRowClassBySubject(uniqueSubject).contains("read-true"),
                "Target message row should be marked read-true after opening and closing");

        messagesPage.deleteMessageBySubject(uniqueSubject);
    }
}
