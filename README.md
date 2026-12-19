# Recruit CRM SDET Assignment A

15 independent TestNG tests cover the Core rows of [the manual workbook](manual/DemoQA_Manual_Test_Cases.xlsx). Five Manual Only cases stay outside this suite.

## Run

Use JDK 17 or later with `JAVA_HOME` set, Maven on `PATH`, an installed browser and access to DemoQA. Confirm Maven is available with `mvn -version`. Selenium Manager resolves the browser driver on first use.

Run these commands from the project root.

| Run | Command |
|---|---|
| All 15 tests | `mvn test` |
| Clean `target/` and run all 15 tests | `mvn clean test` |
| Headless Chrome | `mvn clean test -Dheadless=true` |
| Edge | `mvn clean test -Dbrowser=edge` |
| Firefox | `mvn clean test -Dbrowser=firefox` |
| Smoke tests | `mvn test -Dgroups=smoke` |
| Negative tests | `mvn test -Dgroups=negative` |
| Disable ad blocking | `mvn test -DadBlock=false` |

The defaults are Chrome, a visible browser window (`headless=false`) and ad blocking enabled (`adBlock=true`). Maven `-D` options override these settings for the current run. In PowerShell, quote the whole `-D` argument if needed, as in `mvn test "-Dgroups=smoke"`.

If Maven is unavailable, use the optional wrapper with the same goals and options. On Windows run `.\mvnw.cmd clean test`. On macOS or Linux run `sh mvnw clean test`. The wrapper downloads Maven 3.9.11 on first use.

The suite is defined in [testng.xml](testng.xml). Each invocation runs one browser sequentially in fresh sessions. Use a separate invocation for each browser. Browser priority is Maven system property, optional TestNG XML browser parameter, then [configuration](src/test/resources/config.properties). Timeouts are in seconds. Use [test data](src/test/resources/input/testdata.properties) for the workbook values. Employee fields follow the table column order. Use yyyy-MM-dd dates and exact DemoQA option labels. Place upload fixtures in [input/images](src/test/resources/input/images) and set picture to the filename. Maven copies inputs onto the test classpath.

Chrome and Edge use host resolver rules. Firefox uses tracking protection and a proxy auto-configuration rule for the same ad domains. Blocking is best effort and cannot cover every third-party or same-origin ad. No extension installation or page element removal is required.

## Run selected test cases

Pass one DQA ID or a comma-separated list directly to Maven.

```powershell
mvn test "-DtestIds=DQA-PF-001"
mvn test "-DtestIds=DQA-PF-001,DQA-BT-001"
```

The IDs are matched to the TestNG descriptions. If you also select a suite or group, every requested ID must be available in that selection. Maven fails if an ID is missing or the list contains a blank entry.

Use a TestNG group from the coverage table below. Separate group names with commas to run cases from either group. Browser and headless options can be combined with group selection.

```powershell
mvn test "-Dgroups=practiceform,buttons"
mvn test "-Dgroups=webtables" "-Dbrowser=edge" "-Dheadless=true"
```

To run individual cases, use the included [custom suite](custom-suite.xml). It runs `DQA-PF-001` and `DQA-BT-001`. To change the selection, use the Java method names in the `include` elements. The listener records the selected results in Extent Reports and captures screenshots.

```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="Selected DemoQA cases" parallel="none">
  <listeners>
    <listener class-name="utils.TestListener"/>
  </listeners>
  <test name="Selected cases">
    <classes>
      <class name="tests.PracticeFormTest">
        <methods><include name="mandatory"/></methods>
      </class>
      <class name="tests.ButtonsTest">
        <methods><include name="clicks"/></methods>
      </class>
    </classes>
  </test>
</suite>
```

```powershell
mvn test "-Dsuite=custom-suite.xml"
```

## Coverage

| Group | Workbook IDs | Checks |
|---|---|---|
| practiceform | DQA-PF-001 to 009 | Registration, validation, subjects, hobbies, state and city, PNG upload |
| webtables | DQA-WT-001 to 003 | Add, edit and delete records by email |
| selectmenu | DQA-SM-001 | Select and deselect native options |
| buttons | DQA-BT-001 | Double, context and single click messages |
| uploadDownload | DQA-UD-002 and DQA-PF-009 | Decode the downloaded JPEG and check the submitted PNG filename |

DemoQA splits the assignment's form controls across screens. Web Tables provides add/edit text and numeric fields. Practice Form provides dependent dropdowns and multiple subjects. Select Menu covers native multi-select. No single DemoQA add/edit screen covers all of these.

## Evidence

Open `output/reports/ExtentReport.html` after execution. TestNG's default reports and Surefire's routine XML and text files are disabled. Maven still prints the test summary to the terminal. Screenshots are captured before teardown and appear beside the pass or failure entry in the test timeline. The original images are saved by test ID, browser, status and timestamp in `output/screenshots/`. Log4j2 writes a separate timestamped file per run in `execution logs/`. Each test uses an isolated directory under `output/downloads/`. Successful downloads are removed after validation. Git ignores both `output/` and `execution logs/`. Archive reports before another run replaces them. If the browser cannot start, only the exception is available. Screenshot errors are logged separately. Use synthetic data because screenshots capture page contents.

## Maintenance

Add a failing test with its workbook ID in the TestNG description, implement the smallest page change, run the case and refactor with the suite green. Keep assertions in tests, selectors in pages and shared interactions in BasePage. BaseTest owns suite and driver lifecycle. TestListener records outcomes before teardown. The reporter assumes sequential execution.

## Observed failure in DQA-WT-003

Chrome 159 and Edge 159 both reproduced a deletion issue on [Web Tables](https://demoqa.com/webtables). In a fresh session add EMP-BASE and EMP-SECOND, confirm both rows, then click the delete icon on Mira’s row once. Only Mira should disappear. Both added rows disappeared and the original three rows remained. This breaks the expectation that deleting one record preserves unrelated data. The test retains the original assertion and Maven reports a failure when this occurs.

[Before deletion](evidence/before.png) · [After deletion](evidence/after.png) · Reproduce with `mvn test -Dgroups=webtables`.
