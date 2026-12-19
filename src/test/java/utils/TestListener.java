package utils;

import base.BaseTest;
import org.testng.*;

public class TestListener implements ITestListener, IConfigurationListener {
    public void onTestStart(ITestResult result) {
        Reporter.start(result.getMethod().getDescription());
        var driver = ((BaseTest)result.getInstance()).driver;
        if (driver instanceof org.openqa.selenium.HasCapabilities session) {
            var caps = session.getCapabilities();
            Reporter.step(caps.getBrowserName()+" "+caps.getBrowserVersion());
        }
    }
    public void onTestSuccess(ITestResult result) {
        capture(result,"PASS");
        Reporter.current().pass("All assertions passed");
        Logger.info("PASS "+result.getName());
        Reporter.finish();
    }
    public void onTestSkipped(ITestResult result) {
        if (Reporter.current()==null) onTestStart(result);
        Reporter.current().skip(String.valueOf(result.getThrowable()));
        Logger.info("SKIP "+result.getName());
        Reporter.finish();
    }
    public void onConfigurationFailure(ITestResult result) {
        Reporter.start("Setup or cleanup failure: "+result.getName());
        onTestFailure(result);
        Reporter.flush();
    }
    public void onTestFailure(ITestResult result) {
        Logger.error(result.getName(),result.getThrowable());
        Reporter.current().fail(result.getThrowable());
        capture(result,"FAIL");
        Reporter.finish();
    }

    private void capture(ITestResult result, String status) {
        var driver = ((BaseTest)result.getInstance()).driver;
        if (driver != null) try {
            String browser = ((org.openqa.selenium.HasCapabilities)driver).getCapabilities().getBrowserName();
            String name = Reporter.current().getModel().getName().split(" ")[0]+"_"+browser+"_"+status;
            Reporter.current().addScreenCaptureFromBase64String(Screenshot.capture(driver,name));
            Logger.info("Screenshot saved: "+name);
        } catch (Exception e) {
            Logger.error("Screenshot failed",e);
            Reporter.current().warning("Screenshot unavailable: "+e.getMessage());
        }
    }
}
