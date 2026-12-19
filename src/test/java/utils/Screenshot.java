package utils;

import org.openqa.selenium.*;
import java.nio.file.*;

public final class Screenshot {
    public static String capture(WebDriver driver, String name) throws java.io.IOException {
        Path folder = Files.createDirectories(ConfigReader.output("screenshots"));
        byte[] png = ((TakesScreenshot)driver).getScreenshotAs(OutputType.BYTES);
        Files.write(folder.resolve(name+"_"+System.currentTimeMillis()+".png"),png);
        return java.util.Base64.getEncoder().encodeToString(png);
    }
}
