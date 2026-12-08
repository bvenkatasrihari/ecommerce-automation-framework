package com.automation.base;

import com.automation.pages.LoginPage;
import com.automation.pages.ProductsPage;
import com.automation.utils.ConfigReader;
import com.automation.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Base class for all UI test classes. Manages browser lifecycle per test method
 * so parallel tests never share WebDriver state.
 */
public abstract class BaseTest {

    protected final Logger log = LoggerUtil.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    @Parameters("browser")
    public void setUp(@Optional String browser) {
        WebDriver driver = DriverFactory.initDriver(browser);
        String baseUrl = ConfigReader.getBaseUrl();
        log.info("Navigating to base URL: {}", baseUrl);
        driver.get(baseUrl);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    /**
     * Convenience helper for tests whose precondition is an authenticated standard user session.
     */
    protected ProductsPage loginAsStandardUser() {
        return new LoginPage(getDriver()).loginAs(
                ConfigReader.get("standardUsername"),
                ConfigReader.get("defaultPassword")
        );
    }
}
