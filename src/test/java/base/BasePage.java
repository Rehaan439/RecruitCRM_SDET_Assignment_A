package base;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import utils.*;
import java.time.Duration;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver, String path) {
        this.driver = driver;
        wait = new WebDriverWait(driver,Duration.ofSeconds(Long.parseLong(ConfigReader.get("timeout"))));
        Reporter.step("Open "+path);
        driver.get(ConfigReader.get("baseUrl")+path);
    }
    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }
    protected WebElement ready(By by) {
        var element = wait.until(ExpectedConditions.elementToBeClickable(by));
        ((JavascriptExecutor)driver).executeScript("arguments[0].scrollIntoView({block:'center',behavior:'instant'})",element);
        return element;
    }
    protected void click(By by) {
        Reporter.step("Click "+by);
        ready(by).click();
    }
    protected void type(By by, String value) {
        Reporter.step("Fill "+by);
        var input = ready(by);
        input.sendKeys(Keys.chord(Keys.CONTROL,"a"),value);
    }
}
