package pages;

import base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import static org.openqa.selenium.By.*;

public class ButtonsPage extends BasePage {
    public ButtonsPage(WebDriver driver) { super(driver,"/buttons"); }
    // Ad slots can change the layout between pointer movement and click.
    private WebElement stableButton(By locator) {
        WebElement button = ready(locator);
        return wait.until(new java.util.function.Function<WebDriver, WebElement>() {
            private Point previous;
            public WebElement apply(WebDriver browser) {
                Point position = button.getLocation();
                boolean stable = position.equals(previous);
                previous = position;
                return stable ? button : null;
            }
        });
    }

    public String doubleClick() {
        utils.Reporter.step("Double-click the button");
        new Actions(driver).doubleClick(stableButton(id("doubleClickBtn"))).perform();
        return visible(id("doubleClickMessage")).getText();
    }
    public String rightClick() {
        utils.Reporter.step("Right-click the button");
        new Actions(driver).contextClick(stableButton(id("rightClickBtn"))).perform();
        return visible(id("rightClickMessage")).getText();
    }
    public String clickOnce() {
        click(xpath("//button[text()='Click Me']"));
        return visible(id("dynamicClickMessage")).getText();
    }
}
