package com.amazon.listeners;

import com.amazon.utils.DriverManager;
import com.amazon.utils.ScreenshotUtils;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Base64;

/**
 * TestListener - Hooks into TestNG lifecycle to:
 *   1. Create Extent test nodes
 *   2. Log PASS/FAIL/SKIP with screenshots
 *   3. Flush reports after suite
 *
 * Registered in testng XML or via @Listeners annotation on BaseTest.
 *
 * Interview Tip: ITestListener is one of the most common TestNG questions.
 * Know: onTestStart, onTestSuccess, onTestFailure, onTestSkipped.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        log.info("====== Suite Started: {} ======", context.getName());
        ExtentReportManager.getInstance(); // Initialize report
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        log.info("--> Test Started: {}", testName);

        ExtentTest test = ExtentReportManager.getInstance()
                .createTest(testName, description);
        ExtentReportManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✅ PASSED: {}", result.getMethod().getMethodName());
        ExtentReportManager.getTest().log(Status.PASS, "Test PASSED ✅");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.error("❌ FAILED: {} | Reason: {}", testName, result.getThrowable().getMessage());

        ExtentTest test = ExtentReportManager.getTest();
        test.log(Status.FAIL, "Test FAILED ❌");
        test.log(Status.FAIL, result.getThrowable());

        // Capture and attach screenshot to report
        try {
            // Must cast WebDriver to TakesScreenshot — WebDriver alone doesn't have this method
            byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver())
                    .getScreenshotAs(OutputType.BYTES);
            String base64Screenshot = Base64.getEncoder().encodeToString(screenshot);

            // Save screenshot file
            String screenshotPath = ScreenshotUtils.saveScreenshot(testName);
            test.fail("Screenshot on Failure:",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64Screenshot).build());

            log.info("Screenshot saved: {}", screenshotPath);
        } catch (Exception e) {
            log.warn("Could not capture screenshot: {}", e.getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⚠️ SKIPPED: {}", result.getMethod().getMethodName());
        ExtentReportManager.getTest().log(Status.SKIP,
                "Test SKIPPED: " + result.getThrowable());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("====== Suite Finished: {} | Passed: {} | Failed: {} | Skipped: {} ======",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
        ExtentReportManager.flushReports();
        ExtentReportManager.removeTest();
    }
}
