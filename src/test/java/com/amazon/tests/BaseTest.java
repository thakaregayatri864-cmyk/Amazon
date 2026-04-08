package com.amazon.tests;

import com.amazon.config.ConfigReader;
import com.amazon.listeners.ExtentReportManager;
import com.amazon.listeners.TestListener;
import com.amazon.pages.HomePage;
import com.amazon.utils.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.*;

/**
 * BaseTest - Parent class for all test classes.
 *
 * FIX: homePage stored in ThreadLocal so each parallel thread
 * and each retry gets its own initialized instance.
 *
 * Root cause of NullPointerException:
 * - parallel="methods" means each @Test method runs in its own thread
 * - RetryAnalyzer retries on a NEW thread
 * - That new thread never ran @BeforeMethod(alwaysRun = true), so homePage was null
 * - Solution: ThreadLocal<HomePage> ensures each thread has its own instance
 */
@Listeners({TestListener.class})
public class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);

    // ThreadLocal so each parallel thread + retry gets its own HomePage
    private static final ThreadLocal<HomePage> homePageThreadLocal = new ThreadLocal<>();

    // Getter used by all test classes — always returns correct thread's instance
    protected HomePage getHomePage() {
    if (homePageThreadLocal.get() == null) {
        log.warn("HomePage was null — reinitializing for thread: {}", Thread.currentThread().getId());
        try {
            DriverManager.getDriver();
        } catch (Exception e) {
            log.warn("Driver was null — initializing driver again");
            DriverManager.initDriver();
        }
        HomePage homePage = new HomePage();
        homePage.open();
        homePageThreadLocal.set(homePage);
    }
    return homePageThreadLocal.get();
}


    @BeforeSuite
    public void beforeSuite() {
        log.info("========== SUITE STARTING ==========");
        ExtentReportManager.getInstance();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        log.info("---------- Test Setup: Initializing Driver ----------");
        DriverManager.initDriver();
        // Create and store HomePage in ThreadLocal for THIS thread
        HomePage homePage = new HomePage();
        homePage.open();
        homePageThreadLocal.set(homePage);
        log.info("Browser opened and navigated to Amazon.in");
    }

    @AfterMethod
    public void tearDown() {
        log.info("---------- Test Teardown: Quitting Driver ----------");
        DriverManager.quitDriver();
        // Clean up ThreadLocal to prevent memory leaks
        homePageThreadLocal.remove();
    }

    @AfterSuite
    public void afterSuite() {
        log.info("========== SUITE COMPLETE: Flushing Reports ==========");
        ExtentReportManager.flushReports();
    }

    protected String getBaseUrl() {
        return ConfigReader.get("base.url");
    }
}
