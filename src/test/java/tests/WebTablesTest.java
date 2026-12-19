package tests;

import base.BaseTest;
import pages.WebTablesPage;
import org.testng.annotations.*;
import java.util.List;
import static org.testng.Assert.*;
import static utils.ConfigReader.data;

@Test(groups={"regression","webtables"})
public class WebTablesTest extends BaseTest {
    private WebTablesPage table;

    @BeforeMethod(alwaysRun = true)
    protected void open() {
        table = new WebTablesPage(driver);
    }

    @Test(description="DQA-WT-001 Add employee", groups="smoke")
    public void add() {
        table.add(data("EMP-BASE"));
        assertFalse(table.dialogOpen());
        assertEquals(table.rowsFor(data("EMP-BASE")), List.of(data("EMP-BASE")));
    }

    @Test(description="DQA-WT-002 Edit employee")
    public void edit() {
        table.add(data("EMP-BASE"));
        table.edit(data("EMP-EDIT"));
        assertEquals(table.rowsFor(data("EMP-EDIT")), List.of(data("EMP-EDIT")));
    }

    @Test(description="DQA-WT-003 Delete only intended employee")
    public void delete() throws java.io.IOException {
        table.add(data("EMP-BASE"));
        table.add(data("EMP-SECOND"));
        assertEquals(table.rowsFor(data("EMP-SECOND")), List.of(data("EMP-SECOND")));
        assertEquals(table.rowsFor(data("EMP-BASE")), List.of(data("EMP-BASE")));
        utils.Reporter.current().addScreenCaptureFromBase64String(
            utils.Screenshot.capture(driver,"DQA-WT-003_before"), "Both employees before deletion");
        table.delete(data("EMP-BASE"));
        assertTrue(table.rowsFor(data("EMP-BASE")).isEmpty(), "Deleted employee still present");
        assertEquals(table.rowsFor(data("EMP-SECOND")), List.of(data("EMP-SECOND")),
            "Deleting Mira must preserve Ravi and all his original fields");
    }
}


