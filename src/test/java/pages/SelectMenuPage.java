package pages;

import base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import java.util.List;

public class SelectMenuPage extends BasePage {
    private final Select cars;
    public SelectMenuPage(WebDriver driver) {
        super(driver,"/select-menu");
        cars = new Select(ready(By.id("cars")));
    }
    public void selectCars() {
        utils.Reporter.step("Select both configured cars");
        cars.selectByVisibleText(utils.ConfigReader.data("car1"));
        cars.selectByVisibleText(utils.ConfigReader.data("car2"));
    }
    public void removeFirstCar() {
        utils.Reporter.step("Deselect the first car");
        cars.deselectByVisibleText(utils.ConfigReader.data("car1"));
    }
    public List<String> selected() {
        return cars.getAllSelectedOptions().stream().map(WebElement::getText).toList();
    }
}
