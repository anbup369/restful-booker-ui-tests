package com.automationintesting.restfulbooker.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Page Object for the public Restful-Booker-Platform home page (/).
 */
public class HomePage extends BasePage {
    private static final By NAVBAR_BRAND = By.cssSelector("a.navbar-brand");
    private static final By NAVBAR_TOGGLER = By.cssSelector("button.navbar-toggler");
    private static final By NAVBAR_COLLAPSE = By.id("navbarNav");
    private static final By ADMIN_LINK = By.cssSelector("nav a[href='/admin']");
    private static final By HERO_SECTION = By.cssSelector("section.hero");
    private static final By HERO_HEADING = By.cssSelector("section.hero h1");
    private static final By HERO_DESCRIPTION = By.cssSelector("section.hero p.lead");
    private static final By HERO_BOOK_NOW_CTA = By.cssSelector("section.hero a[href='#booking']");
    private static final By CHECKIN_INPUT = By.xpath("//section[@id='booking']//label[@for='checkin']/following-sibling::div//input");
    private static final By CHECKOUT_INPUT = By.xpath("//section[@id='booking']//label[@for='checkout']/following-sibling::div//input");
    private static final By ROOM_CARDS = By.cssSelector(".room-card");
    private static final By ROOM_IMAGES = By.cssSelector(".room-card img.card-img-top");
    private static final By ROOM_PRICES = By.cssSelector(".room-card .card-footer");
    private static final By LOCATION_SECTION = By.id("location");
    private static final By LOCATION_MAP_TILES = By.cssSelector("section#location img");
    private static final By FOOTER_ADMIN_LINK = By.cssSelector("footer a[href='/admin']");
    private static final By FOOTER_AUTHOR_LINK = By.cssSelector("footer a[href*='mwtestconsultancy']");
    private static final By FOOTER_SOCIAL_ICONS = By.cssSelector("footer a.btn-outline-light");
    private static final By CHECK_AVAILABILITY_BUTTON = By.cssSelector("section#booking button[type='button']");
    private static final By FIRST_BOOK_NOW_BUTTON = By.cssSelector("a.btn.btn-primary[href^='/reservation/']");
    private static final By PRIVACY_LINK = By.cssSelector("footer a[href='/privacy']");
    private static final By COOKIE_LINK = By.cssSelector("footer a[href='/cookie']");
    private static final By PRIVACY_TO_COOKIE_LINK = By.cssSelector("a[href='/cookie']");

    private static final By CONTACT_NAME = By.cssSelector("input[data-testid='ContactName']");
    private static final By CONTACT_EMAIL = By.cssSelector("input[data-testid='ContactEmail']");
    private static final By CONTACT_PHONE = By.cssSelector("input[data-testid='ContactPhone']");
    private static final By CONTACT_SUBJECT = By.cssSelector("input[data-testid='ContactSubject']");
    private static final By CONTACT_DESCRIPTION = By.cssSelector("textarea[data-testid='ContactDescription']");
    private static final By CONTACT_SUBMIT_BUTTON = By.cssSelector("section#contact button[type='button']");
    private static final By CONTACT_CONFIRMATION_HEADING = By.cssSelector("section#contact h3");
    private static final By CONTACT_ERROR_ALERT = By.cssSelector("section#contact .alert-danger");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open(String baseUrl) {
        driver.get(baseUrl);
        waitForVisible(NAVBAR_BRAND);
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(NAVBAR_BRAND) && !waitForAllVisible(ROOM_CARDS).isEmpty();
    }

    public int getRoomCount() {
        return waitForAllVisible(ROOM_CARDS).size();
    }

    public HomePage clickCheckAvailability() {
        click(CHECK_AVAILABILITY_BUTTON);
        waitForAllVisible(ROOM_CARDS);
        return this;
    }

    public String openPrivacyPage() {
        click(PRIVACY_LINK);
        wait.until(ExpectedConditions.urlContains("/privacy"));
        wait.until(d -> !d.findElement(By.tagName("body")).getText().isBlank());
        return getText(By.tagName("body"));
    }

    public String openCookiePage() {
        click(COOKIE_LINK);
        wait.until(ExpectedConditions.urlContains("/cookie"));
        wait.until(d -> !d.findElement(By.tagName("body")).getText().isBlank());
        return getText(By.tagName("body"));
    }

    public ReservationPage clickBookNowOnFirstRoom() {
        click(FIRST_BOOK_NOW_BUTTON);
        return new ReservationPage(driver);
    }

    public HomePage submitContactMessage(String name, String email, String phone, String subject, String message) {
        type(CONTACT_NAME, name);
        type(CONTACT_EMAIL, email);
        type(CONTACT_PHONE, phone);
        type(CONTACT_SUBJECT, subject);
        type(CONTACT_DESCRIPTION, message);
        click(CONTACT_SUBMIT_BUTTON);
        return this;
    }

    public String getContactConfirmationHeading() {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                CONTACT_CONFIRMATION_HEADING, "Thanks for getting in touch"));
        return getText(CONTACT_CONFIRMATION_HEADING);
    }

    public String getContactErrorText() {
        return getText(CONTACT_ERROR_ALERT);
    }

    public AdminLoginPage goToAdmin() {
        click(ADMIN_LINK);
        return new AdminLoginPage(driver);
    }

    public String getHeroBackgroundStyle() {
        return waitForVisible(HERO_SECTION).getAttribute("style");
    }

    public String getHeroHeadingText() {
        return getText(HERO_HEADING);
    }

    public String getHeroDescriptionText() {
        return getText(HERO_DESCRIPTION);
    }

    public HomePage clickHeroBookNow() {
        click(HERO_BOOK_NOW_CTA);
        return this;
    }

    public boolean areAllRoomImagesLoaded() {
        List<WebElement> visibleImages = waitForAllVisible(ROOM_IMAGES);
        if (visibleImages.isEmpty()) {
            return false;
        }
        scrollIntoView(visibleImages.get(0));
        try {
            Boolean allLoaded = wait.until(ExpectedConditions.refreshed(d -> {
                List<WebElement> images = d.findElements(ROOM_IMAGES);
                return !images.isEmpty() && images.stream().allMatch(this::isImageLoaded);
            }));
            return Boolean.TRUE.equals(allLoaded);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean doAllRoomCardsShowPrice() {
        List<WebElement> footers = waitForAllVisible(ROOM_PRICES);
        return !footers.isEmpty() && footers.stream().allMatch(f -> f.getText().contains("per night"));
    }

    public boolean isNavLinkDisplayed(String href) {
        return isDisplayed(By.cssSelector("nav a[href='" + href + "']"));
    }

    public boolean isFooterQuickLinkDisplayed(String text) {
        return isDisplayed(By.xpath("//footer//a[normalize-space()='" + text + "']"));
    }

    public boolean toggleMobileNavbarAndVerify() {
        Dimension original = driver.manage().window().getSize();
        try {
            driver.manage().window().setSize(new Dimension(375, 812));
            click(NAVBAR_TOGGLER);
            wait.until(d -> d.findElement(NAVBAR_COLLAPSE).getAttribute("class").contains("show"));
            return true;
        } finally {
            driver.manage().window().setSize(original);
        }
    }

    public boolean isLocationMapLoaded() {
        scrollIntoView(waitForVisible(LOCATION_SECTION));
        Boolean hasVisibleTile = wait.until(ExpectedConditions.refreshed(d ->
                d.findElements(LOCATION_MAP_TILES).stream().anyMatch(WebElement::isDisplayed)));
        return Boolean.TRUE.equals(hasVisibleTile) && isDisplayed(LOCATION_SECTION);
    }

    public String getLocationSectionText() {
        return getText(LOCATION_SECTION);
    }

    public int getFooterSocialIconCount() {
        return waitForAllVisible(FOOTER_SOCIAL_ICONS).size();
    }

    public boolean isFooterAuthorLinkVisible() {
        return isDisplayed(FOOTER_AUTHOR_LINK);
    }

    public AdminLoginPage clickFooterAdminLink() {
        click(FOOTER_ADMIN_LINK);
        return new AdminLoginPage(driver);
    }

    public String openCookieFromPrivacyPage() {
        click(PRIVACY_LINK);
        wait.until(ExpectedConditions.urlContains("/privacy"));
        click(PRIVACY_TO_COOKIE_LINK);
        wait.until(ExpectedConditions.urlContains("/cookie"));
        wait.until(d -> !d.findElements(By.cssSelector("h1, h2, main p")).isEmpty()
                && !getText(By.tagName("body")).isBlank());
        return getText(By.tagName("body"));
    }

    public String openExternalCookieLinkInNewTab(String linkText) {
        return clickLinkAndSwitchToNewTab(By.xpath("//a[normalize-space()='" + linkText + "']"));
    }

    public HomePage checkAvailabilityForDates(LocalDate checkin, LocalDate checkout) {
        String existing = waitForVisible(CHECKIN_INPUT).getAttribute("value");
        String existingCheckout = waitForVisible(CHECKOUT_INPUT).getAttribute("value");
        DateTimeFormatter formatter = detectDateFormatter(existing, existingCheckout);
        setInputWithSelectAll(CHECKIN_INPUT, checkin.format(formatter));
        setInputWithSelectAll(CHECKOUT_INPUT, checkout.format(formatter));
        click(CHECK_AVAILABILITY_BUTTON);
        return this;
    }

    private DateTimeFormatter detectDateFormatter(String checkinVal, String checkoutVal) {
        LocalDate today = LocalDate.now();
        if (checkinVal != null && checkinVal.matches("\\d{2}/\\d{2}/\\d{4}")) {
            int firstPart = Integer.parseInt(checkinVal.substring(0, 2));
            if (today.getDayOfMonth() != today.getMonthValue()) {
                return firstPart == today.getDayOfMonth()
                        ? DateTimeFormatter.ofPattern("dd/MM/yyyy")
                        : DateTimeFormatter.ofPattern("MM/dd/yyyy");
            }
            // On same-number dates (e.g., 01/01, 02/02), inspect checkout (tomorrow) to disambiguate.
            if (checkoutVal != null && checkoutVal.matches("\\d{2}/\\d{2}/\\d{4}")) {
                LocalDate tomorrow = today.plusDays(1);
                int checkoutFirstPart = Integer.parseInt(checkoutVal.substring(0, 2));
                if (checkoutFirstPart == tomorrow.getDayOfMonth()
                        && tomorrow.getDayOfMonth() != tomorrow.getMonthValue()) {
                    return DateTimeFormatter.ofPattern("dd/MM/yyyy");
                }
                if (checkoutFirstPart == tomorrow.getMonthValue()
                        && tomorrow.getDayOfMonth() != tomorrow.getMonthValue()) {
                    return DateTimeFormatter.ofPattern("MM/dd/yyyy");
                }
            }
        }
        return DateTimeFormatter.ofPattern("dd/MM/yyyy");
    }

    public boolean hasRoomWithDescription(String descriptionSnippet) {
        return waitForAllVisible(ROOM_CARDS).stream()
                .anyMatch(card -> card.getText().contains(descriptionSnippet));
    }

    public boolean waitForRoomWithDescription(String descriptionSnippet) {
        return wait.until(d -> d.findElements(ROOM_CARDS).stream()
                .anyMatch(card -> card.getText().contains(descriptionSnippet)));
    }

    /**
     * Waits until no visible room card contains the given description snippet,
     * handling DOM re-renders during async availability filtering.
     */
    public boolean waitForRoomWithDescriptionToDisappear(String descriptionSnippet) {
        try {
            return wait.ignoring(org.openqa.selenium.StaleElementReferenceException.class)
                    .until(d -> d.findElements(ROOM_CARDS).stream()
                            .noneMatch(card -> card.getText().contains(descriptionSnippet)));
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }
}
