package com.amazon.listeners;

import com.amazon.config.ConfigReader;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReportManager - Manages Extent HTML report lifecycle.
 *
 * ThreadLocal<ExtentTest> ensures each parallel test thread
 * logs to its own node in the report.
 *
 * Interview Tip: This is a classic Singleton + ThreadLocal pattern question!
 */
public class ExtentReportManager {

    private static ExtentReports extentReports;

    // ThreadLocal for thread-safe parallel test reporting
    private static final ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();

    private static final String timestamp =
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

    private ExtentReportManager() {}

    /**
     * Initializes ExtentReports (call once in suite @BeforeSuite).
     */
    public static synchronized ExtentReports getInstance() {
        if (extentReports == null) {
            String reportPath = ConfigReader.get("report.path", "reports/extent/")
                    + "AmazonTestReport_" + timestamp + ".html";

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle("Amazon SDET Test Report");
            sparkReporter.config().setReportName("Amazon.in Automation Suite");
            sparkReporter.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);

            extentReports.setSystemInfo("Project", "Amazon SDET Framework");
            extentReports.setSystemInfo("Environment", ConfigReader.get("env", "prod"));
            extentReports.setSystemInfo("Browser", ConfigReader.get("browser", "chrome"));
            extentReports.setSystemInfo("OS", System.getProperty("os.name"));
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        }
        return extentReports;
    }

    public static ExtentTest getTest() {
        return extentTestThreadLocal.get();
    }

    public static void setTest(ExtentTest test) {
        extentTestThreadLocal.set(test);
    }

    public static void removeTest() {
        extentTestThreadLocal.remove();
    }

    public static void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
        }
    }
}
