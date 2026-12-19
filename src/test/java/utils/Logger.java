package utils;

import org.apache.logging.log4j.LogManager;

public final class Logger {
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger("DemoQA");
    public static void info(String text) { log.info(text); }
    public static void error(String text, Throwable cause) { log.error(text,cause); }
}
