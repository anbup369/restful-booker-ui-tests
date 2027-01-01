package com.automationintesting.restfulbooker.listeners;

import com.automationintesting.restfulbooker.driver.DriverFactory;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Logs TestNG lifecycle events and captures failure PNG screenshots under target/screenshots/ and Allure.
 */
public class TestListener implements ITestListener {
    private static final Logger log = LoggerFactory.getLogger(TestListener.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    @Override
    public void onTestStart(ITestResult result) {
        log.info("START: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("PASS: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("SKIP: {}.{}", result.getTestClass().getName(), result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getTestClass().getName() + "." + result.getMethod().getMethodName();
        log.error("FAIL: {}", testName, result.getThrowable());
        try {
            WebDriver driver = DriverFactory.getDriver();
            if (driver instanceof TakesScreenshot screenshotTaker) {
                byte[] png = screenshotTaker.getScreenshotAs(OutputType.BYTES);
                Path dir = Path.of("target", "screenshots");
                Files.createDirectories(dir);
                String fileName = result.getMethod().getMethodName() + "-"
                        + LocalDateTime.now().format(TIMESTAMP_FORMAT) + ".png";
                Path screenshotPath = dir.resolve(fileName);
                Files.write(screenshotPath, png);
                log.info("Saved failure screenshot: {}", screenshotPath);
                Allure.addAttachment(result.getMethod().getMethodName(), "image/png",
                        new ByteArrayInputStream(png), ".png");
            }
        } catch (IllegalStateException | IOException e) {
            log.warn("Unable to capture failure screenshot for {}: {}", testName, e.getMessage());
        }
    }
}
