package com.automation.listeners;

import com.automation.utils.ConfigReader;
import com.automation.utils.LoggerUtil;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries failed tests up to {@code retryCount} configured in {@code config.properties}
 * or overridden via {@code -DretryCount=}.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LoggerUtil.getLogger(RetryAnalyzer.class);
    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        int maxRetries = ConfigReader.getRetryCount();
        if (attempt < maxRetries) {
            attempt++;
            LOG.warn("Retrying failed test '{}' (attempt {}/{})",
                    result.getMethod().getMethodName(), attempt, maxRetries);
            return true;
        }
        return false;
    }
}
