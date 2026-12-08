package com.automation.utils;

import com.automation.base.DriverFactory;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Thread-safe ExtentReports 5 manager using {@link ThreadLocal} for parallel execution.
 */
public final class ExtentManager {

    private static final Logger LOG = LoggerUtil.getLogger(ExtentManager.class);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final ThreadLocal<ExtentTest> TEST_THREAD_LOCAL = new ThreadLocal<>();

    private static volatile ExtentReports extentReports;
    private static String reportFilePath;

    private ExtentManager() {
    }

    public static synchronized ExtentReports getInstance() {
        return getInstance(null);
    }

    public static synchronized ExtentReports getInstance(String suiteBrowser) {
        if (extentReports == null) {
            initReports(suiteBrowser);
        }
        return extentReports;
    }

    private static void initReports(String suiteBrowser) {
        Path reportDir = Paths.get("reports");
        try {
            Files.createDirectories(reportDir);
        } catch (IOException e) {
            LOG.error("Failed to create reports directory", e);
            throw new IllegalStateException("Unable to create reports directory", e);
        }

        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        reportFilePath = reportDir.resolve("TestReport_" + timestamp + ".html").toString();

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportFilePath);
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setDocumentTitle("SauceDemo Automation Test Report");
        sparkReporter.config().setReportName("E-Commerce UI Automation Results");
        sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

        String sysBrowser = System.getProperty("browser");
        String resolvedBrowser = (sysBrowser != null && !sysBrowser.trim().isEmpty() && !sysBrowser.trim().startsWith("${"))
                ? sysBrowser.trim().toLowerCase()
                : (suiteBrowser != null && !suiteBrowser.trim().isEmpty() ? suiteBrowser.trim().toLowerCase() : DriverFactory.getBrowserName());

        ExtentReports reports = new ExtentReports();
        reports.attachReporter(sparkReporter);
        reports.setSystemInfo("Application", ConfigReader.getBaseUrl());
        reports.setSystemInfo("Browser", resolvedBrowser);
        reports.setSystemInfo("Headless", String.valueOf(ConfigReader.isHeadless()));
        reports.setSystemInfo("OS", System.getProperty("os.name"));
        reports.setSystemInfo("Java Version", System.getProperty("java.version"));

        extentReports = reports;
        LOG.info("Initialized ExtentReports output at {}", reportFilePath);
    }

    public static synchronized ExtentTest createTest(String testName, String description, String[] groups) {
        ExtentTest test = getInstance().createTest(testName, description);
        if (groups != null && groups.length > 0) {
            test.assignCategory(groups);
        }
        TEST_THREAD_LOCAL.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return TEST_THREAD_LOCAL.get();
    }

    public static void removeTest() {
        TEST_THREAD_LOCAL.remove();
    }

    public static synchronized void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            LOG.info("Flushed ExtentReports to {}", reportFilePath);
        }
    }
}
