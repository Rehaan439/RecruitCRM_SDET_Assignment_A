package tests;

import base.BaseTest;
import pages.SelectMenuPage;
import org.testng.annotations.*;
import java.util.List;
import static org.testng.Assert.*;
import static utils.ConfigReader.data;

@Test(groups={"regression","selectmenu"})
public class SelectMenuTest extends BaseTest {
    @Test(description="DQA-SM-001 Standard multi-select")
    public void cars() {
        var menu = new SelectMenuPage(driver);
        menu.selectCars();
        assertEquals(menu.selected(), List.of(utils.ConfigReader.data("car1"),utils.ConfigReader.data("car2")));
        menu.removeFirstCar();
        assertEquals(menu.selected(), List.of(utils.ConfigReader.data("car2")));
    }
}
