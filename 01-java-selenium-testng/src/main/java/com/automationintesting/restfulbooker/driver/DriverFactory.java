package com.automationintesting.restfulbooker.driver;

import com.automationintesting.restfulbooker.config.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.SessionNotCreatedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Thread-safe WebDriver factory using Selenium Manager (built into Selenium 4).
 */
public final class DriverFactory {
    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static void initDriver() {
        if (DRIVER.get() != null) {
            return;
        }
        String browser = ConfigReader.get("browser");
        boolean headless = ConfigReader.getBoolean("headless", true);
        WebDriver driver = createDriverWithRetry(browser, headless);
        if (headless) {
            driver.manage().window().setSize(new Dimension(1920, 1080));
        } else {
            driver.manage().window().maximize();
        }
        DRIVER.set(driver);
    }

    private static WebDriver createDriverWithRetry(String browser, boolean headless) {
        try {
            return createDriver(browser, headless);
        } catch (SessionNotCreatedException ex) {
            LOG.warn("Transient WebDriver startup failure for {}, retrying once: {}", browser, ex.getMessage());
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
            return createDriver(browser, headless);
        }
    }

    private static WebDriver createDriver(String browser, boolean headless) {
        return switch (browser == null ? "chrome" : browser.toLowerCase()) {
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080",
                            "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
                }
                yield new EdgeDriver(options);
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("-headless", "--width=1920", "--height=1080");
                }
                yield new FirefoxDriver(options);
            }
            default -> {
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new", "--window-size=1920,1080",
                            "--disable-gpu", "--no-sandbox", "--disable-dev-shm-usage");
                }
                options.addArguments("--incognito");
                yield new ChromeDriver(options);
            }
        };
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver not initialized. Call DriverFactory.initDriver() first.");
        }
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }
}
