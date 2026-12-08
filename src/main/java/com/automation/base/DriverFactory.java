package com.automation.base;

import com.automation.utils.ConfigReader;
import com.automation.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Thread-safe WebDriver factory backed by {@link ThreadLocal} to support parallel execution.
 * Uses Selenium Manager (built into Selenium 4) for automatic browser driver resolution.
 */
public final class DriverFactory {

    private static final Logger LOG = LoggerUtil.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();
    private static final ThreadLocal<String> BROWSER_THREAD_LOCAL = new ThreadLocal<>();

    private DriverFactory() {
    }

    /**
     * Initializes a WebDriver instance for the current thread.
     * Priority: system property {@code -Dbrowser} > TestNG parameter {@code browserOverride} > {@code config.properties}.
     *
     * @param browserOverride optional browser name from TestNG XML parameter
     * @return initialized WebDriver for the current thread
     */
    public static WebDriver initDriver(String browserOverride) {
        String resolvedBrowser = resolveBrowser(browserOverride);
        boolean headless = ConfigReader.isHeadless();
        int pageLoadTimeout = ConfigReader.getPageLoadTimeout();

        LOG.info("Initializing {} driver (headless={}, thread={})",
                resolvedBrowser, headless, Thread.currentThread().getName());

        WebDriver driver = createDriver(resolvedBrowser, headless);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
        driver.manage().window().maximize();

        DRIVER_THREAD_LOCAL.set(driver);
        BROWSER_THREAD_LOCAL.set(resolvedBrowser);
        return driver;
    }

    public static WebDriver getDriver() {
        return DRIVER_THREAD_LOCAL.get();
    }

    public static String getBrowserName() {
        String active = BROWSER_THREAD_LOCAL.get();
        return active != null ? active : ConfigReader.getBrowser();
    }

    /**
     * Quits the current thread's WebDriver and clears ThreadLocal state to prevent leaks.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver != null) {
            try {
                LOG.info("Quitting {} driver on thread {}", getBrowserName(), Thread.currentThread().getName());
                driver.quit();
            } catch (Exception e) {
                LOG.warn("Error while quitting WebDriver", e);
            } finally {
                DRIVER_THREAD_LOCAL.remove();
                BROWSER_THREAD_LOCAL.remove();
            }
        }
    }

    private static String resolveBrowser(String browserOverride) {
        String sysBrowser = System.getProperty("browser");
        if (sysBrowser != null && !sysBrowser.trim().isEmpty() && !sysBrowser.trim().startsWith("${")) {
            return sysBrowser.trim().toLowerCase();
        }
        if (browserOverride != null && !browserOverride.trim().isEmpty()) {
            return browserOverride.trim().toLowerCase();
        }
        return ConfigReader.getBrowser().toLowerCase();
    }

    private static WebDriver createDriver(String browser, boolean headless) {
        switch (browser) {
            case "chrome":
                return new ChromeDriver(buildChromeOptions(headless));
            case "firefox":
                return new FirefoxDriver(buildFirefoxOptions(headless));
            case "edge":
                return new EdgeDriver(buildEdgeOptions(headless));
            default:
                LOG.error("Unsupported browser requested: {}", browser);
                throw new IllegalArgumentException(
                        "Unsupported browser '" + browser + "'. Supported values: chrome, firefox, edge.");
        }
    }

    private static ChromeOptions buildChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-notifications", "--remote-allow-origins=*");

        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
        }
        return options;
    }

    private static FirefoxOptions buildFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless", "--width=1920", "--height=1080");
        }
        return options;
    }

    private static EdgeOptions buildEdgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-notifications");

        if (headless) {
            options.addArguments("--headless=new", "--window-size=1920,1080", "--no-sandbox", "--disable-dev-shm-usage");
        }
        return options;
    }
}
