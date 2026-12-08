package com.automation.listeners;

import com.automation.base.DriverFactory;
import com.automation.utils.ExtentManager;
import com.automation.utils.LoggerUtil;
import com.automation.utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.Arrays;

/**
 * TestNG listener integrating Log4j2 lifecycle logging, ExtentReports 5 node creation,
 * and automatic failure screenshot capture.
 */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger LOG = LoggerUtil.getLogger(TestListener.class);

    @Override
    public void onStart(ISuite suite) {
        LOG.info("Starting Test Suite: {}", suite.getName());
        ExtentManager.getInstance(suite.getParameter("browser"));
    }

    @Override
    public void onFinish(ISuite suite) {
        LOG.info("Finishing Test Suite: {}", suite.getName());
        ExtentManager.flushReports();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String displayName = buildDisplayName(result);
        String description = result.getMethod().getDescription();
        String[] groups = result.getMethod().getGroups();

        LOG.info("TEST START: {} | groups={}", displayName, Arrays.toString(groups));
        ExtentManager.createTest(displayName, description, groups);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String displayName = buildDisplayName(result);
        LOG.info("TEST PASS: {}", displayName);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "Test passed");
        }
        ExtentManager.removeTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String displayName = buildDisplayName(result);
        Throwable error = result.getThrowable();
        LOG.error("TEST FAIL: {} - {}", displayName, error != null ? error.getMessage() : "Unknown error");

        ExtentTest test = ExtentManager.getTest();
        WebDriver driver = DriverFactory.getDriver();

        String screenshotPath = ScreenshotUtil.captureScreenshot(driver, result.getMethod().getMethodName());
        String base64 = ScreenshotUtil.captureScreenshotAsBase64(driver);

        if (test != null) {
            if (error != null) {
                test.fail(error);
            } else {
                test.fail("Test failed");
            }

            if (base64 != null) {
                test.fail("Failure Screenshot" + (screenshotPath != null ? " (" + screenshotPath + ")" : ""),
                        MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
            }
        }
        ExtentManager.removeTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String displayName = buildDisplayName(result);
        LOG.warn("TEST SKIP: {}", displayName);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            if (result.wasRetried()) {
                test.log(Status.SKIP, "Test failed and was scheduled for retry");
            } else if (result.getThrowable() != null) {
                test.skip(result.getThrowable());
            } else {
                test.skip("Test skipped");
            }
        }
        ExtentManager.removeTest();
    }

    private String buildDisplayName(ITestResult result) {
        String methodName = result.getMethod().getMethodName();
        Object[] params = result.getParameters();
        if (params != null && params.length > 0) {
            return methodName + " " + Arrays.toString(params);
        }
        return methodName;
    }
}
