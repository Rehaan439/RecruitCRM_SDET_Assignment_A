package pages;

import base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.List;
import java.util.stream.Collectors;
import static org.openqa.selenium.By.*;

public class WebTablesPage extends BasePage {
    private final By dialog = id("registration-form-modal");
    private final By rows = cssSelector(".rt-tbody .rt-tr, tbody tr");
    private final By cells = cssSelector(".rt-td, td");

    public WebTablesPage(WebDriver driver) { super(driver,"/webtables"); }
    public boolean dialogOpen() { return !driver.findElements(dialog).isEmpty(); }
    private void save(String record, boolean edit) {
        String[] values = record.split(",");
        String[] ids = {"firstName","lastName","age","userEmail","salary","department"};
        for (int i=0;i<ids.length;i++)
            if (!edit || i==2 || i>=4) type(id(ids[i]),values[i]);
        click(id("submit"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(dialog));
    }
    public void add(String record) {
        click(id("addNewRecordButton"));
        save(record,false);
    }
    private By action(String record, String action) {
        String email = record.split(",")[3];
        if (action.equals("edit")) type(id("searchBox"),email);
        return xpath("//*[normalize-space(text())='"+email+"']/..//*[starts-with(@id,'"+action+"-record-')]");
    }
    public void edit(String record) {
        click(action(record,"edit"));
        save(record,true);
    }
    public void delete(String record) {
        click(action(record,"delete"));
        wait.until(d -> rowsFor(record).isEmpty());

    }
    public List<String> rowsFor(String record) {
        String email = record.split(",")[3];
        return driver.findElements(rows).stream().map(row -> row.findElements(cells))
            .filter(c -> c.size()>=6 && c.get(3).getText().equals(email))
            .map(c -> c.stream().limit(6).map(WebElement::getText).collect(Collectors.joining(","))).toList();
    }
}

