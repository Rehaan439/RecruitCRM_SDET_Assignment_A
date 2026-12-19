package pages;

import base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import java.util.List;
import static org.openqa.selenium.By.*;
import static utils.ConfigReader.data;

public class PracticeFormPage extends BasePage {
    public PracticeFormPage(WebDriver driver) { super(driver,"/automation-practice-form"); }

    public void enter(String field, String value) { type(id(field),value); }
    public void fillRequired() {
        enter("firstName",data("first"));
        enter("lastName",data("last"));
        click(xpath("//label[normalize-space()='"+data("gender")+"']"));
        enter("userNumber",data("mobile"));
    }
    public void fillOptional() {
        enter("userEmail",data("email"));
        var date = java.time.LocalDate.parse(data("dob"));
        click(id("dateOfBirthInput"));
        new Select(visible(className("react-datepicker__year-select"))).selectByVisibleText(String.valueOf(date.getYear()));
        new Select(visible(className("react-datepicker__month-select"))).selectByVisibleText(date.format(java.time.format.DateTimeFormatter.ofPattern("MMMM",java.util.Locale.ENGLISH)));
        click(cssSelector(".react-datepicker__day--%03d:not(.react-datepicker__day--outside-month)".formatted(date.getDayOfMonth())));
        addSubjects();
        toggle("hobby1");
        toggle("hobby2");
        upload();
        enter("currentAddress",data("address"));
        choose("state");
        choose("city");
    }
    public void submit() { click(id("submit")); }
    public boolean confirmed() { return !driver.findElements(cssSelector(".modal.show")).isEmpty(); }
    public boolean invalid(String field) {
        return !driver.findElements(cssSelector("#"+field+":invalid")).isEmpty();
    }
    public String result(String label) {
        return visible(xpath("//div[contains(@class,'modal')]//td[normalize-space()='"+label+"']/following-sibling::td")).getText();
    }
    public void addSubjects() {
        for (String subject : List.of(data("subject1"),data("subject2"))) {
            ready(id("subjectsInput")).sendKeys(subject);
            click(xpath("//*[@id='subjectsContainer']//*[contains(@id,'option') and text()='"+subject+"']"));
        }
    }
    public List<String> subjects() {
        return driver.findElements(cssSelector("#subjectsContainer [class*='multiValue'] > div:first-child"))
            .stream().map(WebElement::getText).toList();
    }
    public void removeFirstSubject() {
        click(xpath("//*[@id='subjectsContainer']//div[text()='"+data("subject1")+"' ]/following-sibling::div"));
    }
    public void toggle(String key) { click(xpath("//label[normalize-space()='"+data(key)+"']")); }
    public List<String> hobbies() {
        return driver.findElements(cssSelector("input[id^='hobbies-checkbox']:checked + label"))
            .stream().map(WebElement::getText).toList();
    }
    public boolean cityEnabled() { return driver.findElement(cssSelector("#city input")).isEnabled(); }
    public void choose(String field) {
        click(id(field));
        click(xpath("//*[@id='"+field+"']//*[text()='"+data(field)+"']"));
    }
    public String selection(String field) { return visible(id(field)).getText().trim(); }
    public String upload() {
        var input = driver.findElement(id("uploadPicture"));
        utils.Reporter.step("Upload "+data("picture"));
        input.sendKeys(utils.ConfigReader.picturePath());
        String value = input.getDomProperty("value");
        return value.substring(Math.max(value.lastIndexOf('/'), value.lastIndexOf('\\')) + 1);
    }
}
