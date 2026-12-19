package tests;

import base.BaseTest;
import pages.PracticeFormPage;
import org.testng.annotations.*;
import java.util.List;
import static org.testng.Assert.*;
import static utils.ConfigReader.data;

@Test(groups={"regression","practiceform"})
public class PracticeFormTest extends BaseTest {
    private PracticeFormPage form;

    @BeforeMethod(alwaysRun = true)
    protected void open() {
        form = new PracticeFormPage(driver);
    }

    @Test(description="DQA-PF-001 Mandatory registration", groups="smoke")
    public void mandatory() {
        form.fillRequired();
        form.submit();
        verifySummary("Student Name", data("first")+" "+data("last"), "Gender", data("gender"), "Mobile", data("mobile"));
    }

    private void verifySummary(String... fields) {
        var checks = new org.testng.asserts.SoftAssert();
        for (int i=0; i<fields.length; i+=2)
            checks.assertEquals(form.result(fields[i]), fields[i+1], fields[i]);
        checks.assertAll();
    }

    @Test(description="DQA-PF-002 Complete registration")
    public void complete() {
        form.fillRequired();
        form.fillOptional();
        form.submit();
        verifySummary("Student Name", data("first")+" "+data("last"), "Student Email", data("email"),
            "Gender", data("gender"), "Mobile", data("mobile"), "Date of Birth", java.time.LocalDate.parse(data("dob")).format(
                java.time.format.DateTimeFormatter.ofPattern("dd MMMM,yyyy", java.util.Locale.ENGLISH)),
            "Subjects", data("subject1")+", "+data("subject2"), "Hobbies", data("hobby1")+", "+data("hobby2"), "Picture", data("picture"),
            "Address", data("address"), "State and City", data("state")+" "+data("city"));
    }

    @Test(description="DQA-PF-003 Empty required fields", groups="negative")
    public void empty() {
        form.submit();
        for (String id : List.of("firstName","lastName","gender-radio-1","userNumber"))
            assertTrue(form.invalid(id), id+" should be invalid");
        assertFalse(form.confirmed(),"Invalid registration must not open confirmation");
    }

    @Test(description="DQA-PF-004 Malformed email", groups="negative")
    public void email() {
        form.fillRequired();
        form.enter("userEmail",data("invalidEmail"));
        form.submit();
        assertTrue(form.invalid("userEmail"),"Malformed email should be invalid");
        assertFalse(form.confirmed(),"Invalid registration must not open confirmation");
    }

    @Test(description="DQA-PF-005 Nine digit mobile", groups="negative")
    public void mobile() {
        form.fillRequired();
        form.enter("userNumber",data("shortMobile"));
        form.submit();
        assertTrue(form.invalid("userNumber"),"Short mobile should be invalid");
        assertFalse(form.confirmed(),"Invalid registration must not open confirmation");
    }

    @Test(description="DQA-PF-006 Remove one subject")
    public void subjects() {
        form.fillRequired();
        form.addSubjects();
        assertEquals(form.subjects(), List.of(data("subject1"),data("subject2")));
        form.removeFirstSubject();
        assertEquals(form.subjects(), List.of(data("subject2")));
        form.submit();
        assertEquals(form.result("Subjects"),data("subject2"));
    }

    @Test(description="DQA-PF-007 Independent hobby checkboxes")
    public void hobbies() {
        form.toggle("hobby1");
        assertEquals(form.hobbies(), List.of(data("hobby1")));
        form.toggle("hobby2");
        assertEquals(form.hobbies(), List.of(data("hobby1"),data("hobby2")));
        form.toggle("hobby1");
        assertEquals(form.hobbies(), List.of(data("hobby2")));
    }

    @Test(description="DQA-PF-008 Dependent city")
    public void city() {
        assertFalse(form.cityEnabled(),"City must be disabled before selecting a state");
        form.choose("state");
        assertTrue(form.cityEnabled(),"State selection must enable City");
        form.choose("city");
        assertEquals(form.selection("state"),data("state"));
        assertEquals(form.selection("city"),data("city"));
    }

    @Test(description="DQA-PF-009 Upload PNG", groups="uploadDownload")
    public void upload() {
        form.fillRequired();
        assertEquals(form.upload(),data("picture"));
        form.submit();
        assertEquals(form.result("Picture"),data("picture"));
    }
}
