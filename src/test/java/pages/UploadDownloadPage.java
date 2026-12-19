package pages;

import base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.io.File;
import java.nio.file.Path;
import java.time.Duration;
import utils.ConfigReader;

public class UploadDownloadPage extends BasePage {
    public UploadDownloadPage(WebDriver driver) { super(driver,"/upload-download"); }
    public File download(Path folder, String name) {
        click(By.id("downloadButton"));
        File file = folder.resolve(name).toFile();
        new WebDriverWait(driver,Duration.ofSeconds(Long.parseLong(ConfigReader.get("downloadTimeout"))))
            .withMessage("Waiting for complete "+file)
            .until(d -> file.length()>0 && folder.toFile().list().length==1);
        return file;
    }
}
