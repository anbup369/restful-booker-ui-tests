package com.automationintesting.restfulbooker.base;

import com.automationintesting.restfulbooker.config.ConfigReader;
import com.automationintesting.restfulbooker.driver.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Base TestNG class managing WebDriver setup and teardown per test method.
 */
public abstract class BaseTest {
    protected final Logger log = LoggerFactory.getLogger(getClass());
    private static final ThreadLocal<String> BASE_URL = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String browser = ConfigReader.get("browser");
        String baseUrl = ConfigReader.getBaseUrl();
        log.info("Initializing {} WebDriver for {} (env={})", browser, baseUrl, ConfigReader.getEnvironment());
        DriverFactory.initDriver();
        BASE_URL.set(baseUrl);
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    protected String getBaseUrl() {
        return BASE_URL.get();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        log.debug("Tearing down WebDriver");
        BASE_URL.remove();
        DriverFactory.quitDriver();
    }
}
