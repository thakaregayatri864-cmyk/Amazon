package com.amazon.utils;

import com.amazon.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.time.Duration;

/**
 * DriverManager - Manages WebDriver lifecycle using ThreadLocal.
 *
 * ThreadLocal ensures each parallel test thread gets its own browser instance.
 * Supports: Chrome, Firefox, Edge
 *
 * Interview Tip: Always explain ThreadLocal when asked about parallel execution!
 */
public class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);

    // ThreadLocal ensures thread-safety in parallel test execution
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverManager() {}

    /**
     * Initializes WebDriver based on config/system property.
     * Called from BaseTest @BeforeMethod.
     */
    public static void initDriver() {
        String browser = ConfigReader.get("browser", "chrome").toLowerCase().trim();

        // For local Eclipse runs, ALWAYS use headless=false so Chrome window opens visibly.
        // Change to true only for CI/CD pipeline runs.
        boolean headless = ConfigReader.getBoolean("headless");

        log.info("Initializing browser: {} | Headless: {}", browser, headless);

        WebDriver driver;

        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("--headless");
                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless");
                driver = new EdgeDriver(edgeOptions);
                break;

            case "chrome":
            default:
                // WebDriverManager automatically downloads the correct ChromeDriver
                // version that matches your installed Chrome browser
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = buildChromeOptions(headless);
                driver = new ChromeDriver(chromeOptions);
                break;
        }

        // Timeouts
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(ConfigReader.getInt("implicit.wait")));
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(ConfigReader.getInt("page.load.timeout")));
        driver.manage().window().maximize();

        driverThreadLocal.set(driver);
        log.info("Driver initialized successfully for thread: {}", Thread.currentThread().getId());
    }

    /**
     * Returns the WebDriver for the current thread.
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver not initialized. Call initDriver() first.");
        }
        return driver;
    }

    /**
     * Quits driver and removes from ThreadLocal to prevent memory leaks.
     * Called from BaseTest @AfterMethod.
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
            log.info("Driver quit and removed from ThreadLocal.");
        }
    }

    /**
     * Builds ChromeOptions tuned for both local and CI runs.
     */
    private static ChromeOptions buildChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();

        if (headless) {
            // --headless=new is the modern flag (Chrome 112+)
            // If you are on Chrome below 112, change to: options.addArguments("--headless")
            options.addArguments("--headless=new");
        }

        // Required for Chrome to run stably in all environments
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");   // Fixes WebSocket origin errors in Selenium 4
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--disable-extensions");
        options.addArguments("--start-maximized");

        // Suppress "Chrome is being controlled by automated software" infobar
        options.setExperimentalOption("excludeSwitches",
                new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        return options;
    }
}
