package com.automation.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Provides centralized Log4j2 logger instances for framework and test classes.
 */
public final class LoggerUtil {

    private LoggerUtil() {
    }

    /**
     * Returns a Log4j2 logger bound to the specified class.
     *
     * @param clazz class requesting the logger
     * @return configured Logger instance
     */
    public static Logger getLogger(Class<?> clazz) {
        return LogManager.getLogger(clazz);
    }
}
