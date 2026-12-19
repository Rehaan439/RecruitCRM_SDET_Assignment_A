package base;

import org.openqa.selenium.*;
import org.testng.annotations.*;
import utils.*;
import java.nio.file.*;

public abstract class BaseTest {
    public WebDriver driver;
    protected Path downloads;

    @BeforeSuite(alwaysRun=true)
    public void initialize() { Reporter.init(); }

    @BeforeMethod(alwaysRun=true)
    @Parameters("browser")
    public void setup(@Optional("") String xmlBrowser) throws java.io.IOException {
        String browser = System.getProperty("browser",xmlBrowser.isBlank()?ConfigReader.get("browser"):xmlBrowser);
        downloads = Files.createTempDirectory(Files.createDirectories(ConfigReader.output("downloads")), "case-").toAbsolutePath();
        driver = DriverFactory.create(browser, downloads);
        driver.manage().window().setSize(new Dimension(Integer.parseInt(ConfigReader.get("windowWidth")),
            Integer.parseInt(ConfigReader.get("windowHeight"))));
    }

    @AfterMethod(alwaysRun=true)
    public void close() throws java.io.IOException {
        try { if (driver != null) driver.quit(); }
        finally {
            driver = null;
            if (downloads != null && downloads.toFile().isDirectory()) {
                boolean empty;
                try (var files = Files.list(downloads)) {
                    empty = files.findAny().isEmpty();
                }
                if (empty) Files.delete(downloads);
            }
        }
    }

    @AfterSuite(alwaysRun=true)
    public void finish() { Reporter.flush(); }
}
