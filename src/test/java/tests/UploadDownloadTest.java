package tests;

import base.BaseTest;
import pages.UploadDownloadPage;
import org.testng.annotations.*;
import java.util.List;
import static org.testng.Assert.*;
import static utils.ConfigReader.data;

@Test(groups={"regression","uploadDownload"})
public class UploadDownloadTest extends BaseTest {
    @Test(description="DQA-UD-002 Download and decode JPEG")
    public void download() throws Exception {
        var file = new UploadDownloadPage(driver).download(downloads, data("download"));
        assertTrue(file.length()>0, "Downloaded image is empty");
        utils.Reporter.step("Decode "+file.getName()+" ("+file.length()+" bytes)");
        assertNotNull(javax.imageio.ImageIO.read(file), "Unreadable image");
        assertEquals(downloads.toFile().list().length,1,"Unexpected partial files");
        java.nio.file.Files.delete(file.toPath());
    }
}
