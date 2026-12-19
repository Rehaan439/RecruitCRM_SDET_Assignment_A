package utils;

import base.BaseTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.model.Media;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import org.testng.*;

public class TestListener implements ITestListener, IConfigurationListener, IMethodInterceptor {
    @Override
    public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
        String selection = System.getProperty("testIds");
        if (selection == null) {
            return methods;
        }

        var requested = new LinkedHashSet<>(Arrays.stream(selection.split(",", -1))
            .map(String::strip)
            .map(id -> id.toUpperCase(Locale.ROOT))
            .toList());
        if (requested.contains("")) {
            throw new TestNGException("testIds requires a comma-separated list of non-empty DQA IDs");
        }

        var unmatched = new LinkedHashSet<>(requested);
        List<IMethodInstance> selected = methods.stream().filter(method -> {
            String description = method.getMethod().getDescription();
            if (description == null) {
                return false;
            }
            String id = description.strip().split("\\s+", 2)[0];
            unmatched.remove(id);
            return requested.contains(id);
        }).toList();
        if (!unmatched.isEmpty()) {
            throw new TestNGException("DQA IDs unavailable in the current suite and groups: "
                + String.join(", ", unmatched));
        }
        return selected;
    }

    public void onTestStart(ITestResult result) {
        Reporter.start(result.getMethod().getDescription());
        var driver = ((BaseTest)result.getInstance()).driver;
        if (driver instanceof org.openqa.selenium.HasCapabilities session) {
            var caps = session.getCapabilities();
            Reporter.step(caps.getBrowserName()+" "+caps.getBrowserVersion());
        }
    }
    public void onTestSuccess(ITestResult result) {
        Media screenshot = capture(result, "PASS");
        if (screenshot == null) {
            Reporter.current().pass("All assertions passed");
        } else {
            Reporter.current().pass("All assertions passed", screenshot);
        }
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
        Media screenshot = capture(result, "FAIL");
        if (screenshot == null) {
            Reporter.current().fail(result.getThrowable());
        } else {
            Reporter.current().fail(result.getThrowable(), screenshot);
        }
        Reporter.finish();
    }

    private Media capture(ITestResult result, String status) {
        var driver = ((BaseTest)result.getInstance()).driver;
        if (driver != null) try {
            String browser = ((org.openqa.selenium.HasCapabilities)driver).getCapabilities().getBrowserName();
            String name = Reporter.current().getModel().getName().split(" ")[0]+"_"+browser+"_"+status;
            Media screenshot = MediaEntityBuilder.createScreenCaptureFromBase64String(
                Screenshot.capture(driver,name), status + " screenshot").build();
            Logger.info("Screenshot saved: "+name);
            return screenshot;
        } catch (Exception e) {
            Logger.error("Screenshot failed",e);
            Reporter.current().warning("Screenshot unavailable: "+e.getMessage());
        }
        return null;
    }
}
