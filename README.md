

# Selenium Automation Framework - SauceDemo (Java + TestNG + Maven)

This project is a **beginner-friendly Selenium Automation Framework** built to test the SauceDemo web application.
It uses **Java 17**, **Selenium WebDriver**, **TestNG**, **Maven**, **WebDriverManager**, and **Extent Reports**.

The framework follows the **Page Object Model (POM)** design pattern and supports **parallel execution** using **ThreadLocal WebDriver**.

---

## Checklist (What this README covers)

- [x] Technology stack and why each tool is used
- [x] Framework components explained in simple language
- [x] How all components are connected
- [x] Project structure diagram
- [x] Test cases and page classes overview
- [x] Parallel execution explanation
- [x] What happens when `mvn clean test` runs (step-by-step)
- [x] End-to-end framework execution flow (command -> report)
- [x] What I learned from this project
- [x] AI assistance disclaimer
- [x] Future improvements

---

## 1) Technology Stack

- **Java 17** - Programming language used to write the framework and test logic.
- **Selenium WebDriver** - Automates browser actions like click, type, navigate, and validate UI.
- **TestNG** - Test framework used for annotations (`@Test`, `@BeforeMethod`, `@AfterMethod`), assertions, grouping, and parallel execution.
- **Maven** - Build and dependency management tool (`pom.xml`) used to compile and run tests.
- **Extent Reports** - Generates rich HTML execution reports with status and screenshots.
- **WebDriverManager** - Automatically downloads and manages browser driver binaries.

---

## 2) Core Concepts Explained for Beginners

### Java
Java is the language in which all framework classes and tests are written. It gives object-oriented structure, reusability, and strong IDE/tooling support.

### Selenium
Selenium controls the real browser. For example, it opens the browser, enters login details, clicks buttons, and validates text on the page.

### TestNG
TestNG manages test execution lifecycle:
- `@BeforeMethod` -> setup before each test
- `@Test` -> actual test steps
- `@AfterMethod` -> cleanup after each test

It also reads `testng.xml` to run tests in parallel.

### Maven
Maven reads `pom.xml`, downloads dependencies, compiles code, and runs tests via the Surefire plugin.

### POM (Page Object Model)
POM means each web page has its own Java class. Locators and actions are stored in page classes, not in test classes. This keeps tests clean and maintainable.

### WebDriverManager
Instead of manually placing browser driver binaries and matching versions, WebDriverManager handles driver setup automatically.

### DriverFactory
`DriverFactory` creates and manages WebDriver instances. In this framework, it provides thread-safe browser instances for parallel runs.

### ThreadLocal WebDriver
`ThreadLocal<WebDriver>` gives each parallel test thread its own browser instance. This avoids conflicts when tests run at the same time.

### Listeners
`TestListener` listens to TestNG events (start/pass/fail/skip/finish), logs status to Extent Report, and triggers screenshots.

### Screenshots
`ScreenshotUtil` captures screenshots (with thread id + timestamp in file name) and stores them in `Reports/screenshots`.

### Extent Reports
`ExtentManager` and `ExtentTestManager` create and manage report objects. Final output is generated in `Reports/ExtentReport.html`.

### Config Reader
`ConfigReader` loads settings from `src/test/resources/config.properties` (URL, credentials, browser, email flag, etc.).

### Parallel Execution
Parallel execution is configured in `testng.xml` with:
- `parallel="classes"`
- `thread-count="3"`

This allows three test classes to run simultaneously.

---

## 3) Framework Components (Simple Explanation)

### Base Layer
- **`BaseTest`**
  - Common setup/teardown for all tests.
  - Calls `DriverFactory.initializeDriver()` before each test and `DriverFactory.quitDriver()` after each test.
  - Provides `getDriver()` to child test classes.

- **`DriverFactory`**
  - Creates WebDriver instances.
  - Uses `ThreadLocal<WebDriver>` to isolate drivers per thread.
  - Loads URL from `ConfigReader` and opens the app.

### Utility Layer
- **`ConfigReader`**
  - Reads key-value configuration from `config.properties`.

- **`ScreenshotUtil`**
  - Captures screenshots and returns path for Extent attachment.
  - Uses unique naming to prevent overwrite in parallel execution.

### Reporting Layer
- **`ExtentManager`**
  - Creates one shared ExtentReports instance (singleton).
  - Configures report appearance and output file path.

- **`ExtentTestManager`**
  - Uses `ThreadLocal<ExtentTest>` so each test thread logs to the correct report node.

- **`TestListener`**
  - Handles `onTestStart`, `onTestSuccess`, `onTestFailure`, `onTestSkipped`, `onFinish`.
  - Captures screenshots and attaches them to report.
  - Flushes report at the end.

### Design Pattern Layer
- **Page Object Model (POM)**
  - Keeps page actions in page classes and flow validation in test classes.

---

## 4) Pages Included (POM)

- `LoginPage`
- `ProductsPage`
- `CartPage`
- `CheckoutInformationPage`
- `CheckoutOverviewPage`
- `CheckoutCompletePage`

Each page class contains locators + methods for that page's actions.

---

## 5) Test Cases Included

- `SD_UI_001_EndToEndPurchaseTest`
  - Validates complete purchase flow from login to order confirmation.

- `SD_UI_002_CartUpdateValidationTest`
  - Validates cart update behavior (add/remove/re-add products) and successful checkout.

- `SD_UI_003_CheckoutValidationTest`
  - Validates checkout input error handling (missing first name), then successful completion.

---

## 6) Project Structure Diagram

```text
OHRM/
|-- pom.xml
|-- testng.xml
|-- README.md
|-- Reports/
|   |-- ExtentReport.html
|   `-- screenshots/
`-- src/
    `-- test/
        |-- java/
        |   |-- Base/
        |   |   |-- BaseTest.java
        |   |   `-- DriverFactory.java
        |   |-- Listeners/
        |   |   |-- ExtentManager.java
        |   |   |-- ExtentTestManager.java
        |   |   `-- TestListener.java
        |   |-- Pages/
        |   |   |-- LoginPage.java
        |   |   |-- ProductsPage.java
        |   |   |-- CartPage.java
        |   |   |-- CheckoutInformationPage.java
        |   |   |-- CheckoutOverviewPage.java
        |   |   `-- CheckoutCompletePage.java
        |   |-- Test/java/
        |   |   |-- SD_UI_001_EndToEndPurchaseTest.java
        |   |   |-- SD_UI_002_CartUpdateValidationTest.java
        |   |   `-- SD_UI_003_CheckoutValidationTest.java
        |   `-- Utlites/
        |       |-- ConfigReader.java
        |       `-- ScreenshotUtil.java
        `-- resources/
            `-- config.properties
```

---

## 7) How All Components Are Interconnected

Think of execution as a chain:

1. **Maven + TestNG** starts test execution.
2. `BaseTest` runs `@BeforeMethod`.
3. `BaseTest` asks `DriverFactory` to create a driver.
4. `DriverFactory` uses `ConfigReader` for app URL and initializes browser.
5. Test class creates page objects (`LoginPage`, `ProductsPage`, etc.) using `getDriver()`.
6. Page methods perform actions and validations.
7. `TestListener` listens to each test event and logs to Extent.
8. `ScreenshotUtil` captures screenshot on pass/fail and gives path to listener.
9. `ExtentTestManager` ensures each thread logs into the correct test node.
10. At suite finish, `ExtentManager.flush()` writes final `Reports/ExtentReport.html`.

---

## 8) What Happens When `mvn clean test` Is Executed?

### Step 1: Maven Starts
- Maven reads `pom.xml`.
- It resolves plugins and dependencies (Selenium, TestNG, Extent Reports, WebDriverManager, etc.).

### Step 2: Clean Phase (`clean`)
- Maven deletes old build artifacts (mainly `target/`).
- This ensures a fresh run without stale compiled files or old reports in build output.

### Step 3: Compilation Phase
- `maven-compiler-plugin` compiles Java code with Java 17 settings.
- Test classes and framework classes are prepared for execution.

### Step 4: TestNG Execution via Surefire
- `maven-surefire-plugin` starts test execution.
- Surefire loads `testng.xml` from project root.
- TestNG sees `parallel="classes"` and `thread-count="3"`.
- It schedules the three test classes in parallel threads.

### Step 5: Selenium Browser Launch
- For each running test thread:
  - `BaseTest.setUp()` executes.
  - `DriverFactory.initializeDriver("edge")` is called.
  - WebDriverManager resolves EdgeDriver and launches browser.
  - Browser opens the configured URL.

### Step 6: Test Steps Execute Through POM
- Test class methods run.
- Each test uses page classes (login, products, cart, checkout flow).
- Assertions validate expected behavior.

### Step 7: Screenshot Capture
- On test pass/fail, `TestListener` triggers `ScreenshotUtil`.
- Screenshot file is saved in `Reports/screenshots` with unique name.

### Step 8: Extent Report Generation
- Listener logs pass/fail/skip status and screenshot attachments.
- After all tests complete, `onFinish()` calls `ExtentManager.flush()`.
- Final report is written to `Reports/ExtentReport.html`.

### Step 9: Build Result
- If all tests pass and no build issues occur, Maven prints **BUILD SUCCESS**.
- If any test fails, Maven marks build as failed and details can be checked in Surefire + Extent reports.

---

## 9) How the Framework Execution Flow Works

### End-to-End Workflow (Command to Report)

```text
mvn clean test
   |
   v
Maven reads pom.xml
   |
   v
Surefire plugin starts TestNG using testng.xml
   |
   v
TestNG creates parallel threads (3 classes)
   |
   v
@BeforeMethod in BaseTest (per thread)
   |
   v
DriverFactory creates thread-specific WebDriver
   |
   v
Test class executes page actions through POM
   |
   +--> TestListener logs START/PASS/FAIL/SKIP
   |
   +--> ScreenshotUtil captures screenshot (on pass/fail)
   |
   v
@AfterMethod in BaseTest -> driver quit + ThreadLocal cleanup
   |
   v
TestNG onFinish -> ExtentManager.flush()
   |
   v
Reports/ExtentReport.html generated
```

---

## 10) How to Run the Framework

### Prerequisites
- Java 17 installed
- Maven installed
- Internet connection for first-time dependency/driver download
- Microsoft Edge browser installed

### Run all tests

```powershell
mvn clean test
```

### Run a single test class (example)

```powershell
mvn test -Dtest=SD_UI_001_EndToEndPurchaseTest
```

### Open reports after execution
- Extent report: `Reports/ExtentReport.html`
- Surefire reports: `target/surefire-reports/`

---

## 11) What I Learned From This Project

- **Selenium basics**
  - Browser actions, locators, validations, and handling test data flow.

- **TestNG concepts**
  - Annotations, assertions, suite XML, listeners, and test lifecycle events.

- **Maven lifecycle**
  - How `clean`, compile, and test phases work together in automation execution.

- **POM design pattern**
  - Keeping page actions in page classes for maintainability and reusability.

- **ThreadLocal and parallel execution**
  - Isolating WebDriver/ExtentTest objects per thread to avoid conflicts.

- **Extent Reports**
  - Building readable test reports with logs and screenshot evidence.

- **Debugging Maven Surefire issues**
  - Understanding suite configuration, plugin behavior, and parallel execution troubleshooting.

---

## 12) AI Assistance Disclaimer

GitHub Copilot was used as a development and learning assistant. The framework was refined through testing, debugging, understanding generated code, and learning the underlying concepts.

---

## 13) Future Improvements

- Move hardcoded test data to external files (JSON/CSV/Excel) and environment profiles.
- Replace `Thread.sleep` usage with explicit waits (`WebDriverWait`) for more stable tests.
- Add cross-browser execution (Chrome/Firefox) with configurable browser selection.
- Add API + UI combined validation for end-to-end confidence.
- Integrate CI/CD (GitHub Actions/Jenkins) for scheduled and PR-based execution.
- Add retry analyzer and flaky-test detection.
- Add Allure or dashboard aggregation for historical trends.
- Add tagging strategy (smoke/regression/sanity) and environment-wise suites.

---

## 14) Quick Troubleshooting Tips

- If browser does not launch, verify Java/Maven setup and Edge browser availability.
- If driver resolution fails, check internet/proxy settings or local fallback driver path.
- If tests run sequentially, verify `testng.xml` has `parallel="classes"` and Surefire points to `testng.xml`.
- If report is empty, ensure listener is configured and `onFinish()` is reached.
- If screenshots are missing, check `Reports/screenshots` folder permissions.

---

## 15) Useful Paths

- Test suite config: `testng.xml`
- Build config: `pom.xml`
- Base setup: `src/test/java/Base/BaseTest.java`
- Driver management: `src/test/java/Base/DriverFactory.java`
- Listener: `src/test/java/Listeners/TestListener.java`
- Report manager: `src/test/java/Listeners/ExtentManager.java`
- Screenshot utility: `src/test/java/Utlites/ScreenshotUtil.java`
- Config file: `src/test/resources/config.properties`
- Extent report output: `Reports/ExtentReport.html`

---

If you are new to Selenium automation, start by running one test class first, then run all tests in parallel and compare the report output. That will make the framework architecture very easy to understand.

