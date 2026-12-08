package com.automation.utils;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures browser screenshots to disk and Base64 for Extent Report embedding.
 */
public final class ScreenshotUtil {

    private static final Logger LOG = LoggerUtil.getLogger(ScreenshotUtil.class);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final Path SCREENSHOT_DIR = Paths.get("screenshots");

    private ScreenshotUtil() {
    }

    /**
     * Saves a PNG screenshot for the given test name under {@code screenshots/}.
     *
     * @return saved file path, or {@code null} if capture failed
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            LOG.warn("Cannot capture screenshot for '{}': WebDriver is null", testName);
            return null;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            String sanitizedName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
            String fileName = sanitizedName + "_" + LocalDateTime.now().format(FORMATTER) + ".png";
            Path destination = SCREENSHOT_DIR.resolve(fileName);

            byte[] pngBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.write(destination, pngBytes);
            LOG.info("Saved failure screenshot: {}", destination.toAbsolutePath());
            return destination.toString();
        } catch (IOException | RuntimeException e) {
            LOG.error("Failed to capture screenshot for test '{}'", testName, e);
            return null;
        }
    }

    /**
     * Captures the current browser viewport as a Base64-encoded PNG string.
     *
     * @return Base64 PNG string, or {@code null} if capture failed
     */
    public static String captureScreenshotAsBase64(WebDriver driver) {
        if (driver == null) {
            return null;
        }
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (RuntimeException e) {
            LOG.error("Failed to capture Base64 screenshot", e);
            return null;
        }
    }
}
