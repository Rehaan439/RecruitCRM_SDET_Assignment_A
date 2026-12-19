package tests;

import base.BaseTest;
import pages.ButtonsPage;
import org.testng.annotations.*;
import java.util.List;
import static org.testng.Assert.*;
import static utils.ConfigReader.data;

@Test(groups={"regression","buttons"})
public class ButtonsTest extends BaseTest {
    @Test(description="DQA-BT-001 Verify all three clicks", groups="smoke")
    public void clicks() {
        var buttons = new ButtonsPage(driver);
        assertEquals(buttons.doubleClick(),data("doubleClick"));
        assertEquals(buttons.rightClick(),data("rightClick"));
        assertEquals(buttons.clickOnce(),data("singleClick"));
    }
}
