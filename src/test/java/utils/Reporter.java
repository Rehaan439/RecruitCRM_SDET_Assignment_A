package utils;

import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public final class Reporter {
    private static final ExtentReports report = new ExtentReports();
    private static ExtentTest current;

    public static void init() {
        report.attachReporter(new ExtentSparkReporter(ConfigReader.output("reports").resolve("ExtentReport.html").toString()));
        report.setSystemInfo("OS", System.getProperty("os.name"));
    }
    public static void start(String name) {
        current = report.createTest(name);
        Logger.info(name);
    }
    public static void step(String text) {
        Logger.info(text);
        if (current != null) current.info(text);
    }
    public static ExtentTest current() { return current; }
    public static void finish() { current = null; }
    public static void flush() { report.flush(); }
}
