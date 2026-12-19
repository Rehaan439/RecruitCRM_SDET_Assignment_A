# Recruit CRM SDET Assignment A

15 independent TestNG tests cover the Core rows of [the manual workbook](manual/DemoQA_Manual_Test_Cases.xlsx). Five Manual Only cases stay outside this suite.

## Run

Use JDK 17 or later with JAVA_HOME set, an installed browser and access to DemoQA. The wrapper fetches Maven 3.9.11 and dependencies. Selenium Manager resolves the driver on first use.

From PowerShell in the project root, run `.\mvnw.cmd clean test`. With Maven installed, use `mvn clean test`. On macOS or Linux use `sh mvnw clean test`.

| Run | PowerShell |
|---|---|
| Chrome without a visible window | `.\mvnw.cmd clean test -Dheadless=true` |
| Edge | `.\mvnw.cmd clean test -Dbrowser=edge` |
| Firefox | `.\mvnw.cmd clean test -Dbrowser=firefox` |
| Smoke checks | `.\mvnw.cmd test -Dgroups=smoke` |
| Invalid inputs | `.\mvnw.cmd test -Dgroups=negative` |
| Disable ad blocking | `.\mvnw.cmd test -DadBlock=false` |

The suite is defined in [testng.xml](testng.xml). Each invocation runs one browser sequentially in fresh sessions. Use a separate invocation for each browser. Browser priority is Maven system property, optional TestNG XML browser parameter, then [configuration](src/test/resources/config.properties). Timeouts are in seconds. Use [test data](src/test/resources/input/testdata.properties) for the workbook values. Employee fields follow the table column order. Use yyyy-MM-dd dates and exact DemoQA option labels. Place upload fixtures in [input/images](src/test/resources/input/images) and set picture to the filename. Maven copies inputs onto the test classpath.

Chrome and Edge use host resolver rules. Firefox uses tracking protection and a proxy auto-configuration rule for the same ad domains. Blocking is best effort and cannot cover every third-party or same-origin ad. No extension installation or page element removal is required.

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

Open `output/reports/ExtentReport.html` after execution. Pass and failure screenshots are embedded before teardown and saved by test ID, browser, status and timestamp in `output/screenshots`. Log4j2 writes `a separate timestamped file per run in `execution logs/``. Maven results are under `output/reports/testng`. Each test uses an isolated directory under `output/downloads/`. Successful downloads are removed after validation. Git ignores both `output/` and `execution logs/`. Maven clean leaves them intact. Archive reports before another run replaces them. If the browser cannot start, only the exception is available. Screenshot errors are logged separately. Use synthetic data because screenshots capture page contents.

## Maintenance

Add a failing test with its workbook ID in the TestNG description, implement the smallest page change, run the case and refactor with the suite green. Keep assertions in tests, selectors in pages and shared interactions in BasePage. BaseTest owns suite and driver lifecycle. TestListener records outcomes before teardown. The reporter assumes sequential execution.

## Observed failure in DQA-WT-003

Chrome 159 and Edge 159 both reproduced a deletion issue on [Web Tables](https://demoqa.com/webtables). In a fresh session add EMP-BASE and EMP-SECOND, confirm both rows, then click the delete icon on Mira’s row once. Only Mira should disappear. Both added rows disappeared and the original three rows remained. This breaks the expectation that deleting one record preserves unrelated data. The test retains the original assertion and Maven reports a failure when this occurs.

[Before deletion](evidence/before.png) · [After deletion](evidence/after.png) · Reproduce with `mvn test -Dgroups=webtables`.
