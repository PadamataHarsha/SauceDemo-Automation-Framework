package Listeners;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import Utlites.ConfigReader;
import Utlites.ScreenshotUtil;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import Utlites.EmailUtil;

/**
 * TestListener: Custom TestNG listener implementing ITestListener.
 * Captures test events and integrates with Extent Report.
 * 
 * WHY LISTENER PATTERN IS REQUIRED FOR REPORTING:
 * - Tests run independently, framework doesn't know when they start/stop
 * - Listener intercepts test lifecycle events (start, pass, fail, skip, finish)
 * - At each event, log to Extent Report and capture screenshots
 * - Listener is thread-safe (each thread has its own ExtentTest via ExtentTestManager)
 * 
 * THREAD-SAFETY IN PARALLEL EXECUTION:
 * - Thread 1 test starts: onStart() -> ExtentTestManager.setExtentTest(test1)
 * - Thread 2 test starts: onStart() -> ExtentTestManager.setExtentTest(test2)
 * - Thread 3 test starts: onStart() -> ExtentTestManager.setExtentTest(test3)
 * - Each thread's onSuccess/onFailure uses ExtentTestManager.getExtentTest()
 * - Result: Thread-1 logs to test1, Thread-2 logs to test2, Thread-3 logs to test3
 * - No interference, no cross-contamination
 * 
 * LIFECYCLE EVENTS:
 * 1. onStart(): Test begins -> Create ExtentTest, store in ThreadLocal
 * 2. onSuccess(): Test PASSED -> Log status, capture screenshot, mark PASS
 * 3. onFailure(): Test FAILED -> Log error, capture screenshot, mark FAIL
 * 4. onSkip(): Test SKIPPED -> Log skip reason
 * 5. onFinish(): All tests complete -> Flush report to HTML file
 */
public class TestListener implements ITestListener {

    /**
     * Invoked when test starts.
     * Creates ExtentTest instance for current thread and stores in ThreadLocal.
     *
     */
    @Override
    public void onTestStart(ITestResult result) {
        // Get ExtentReports (singleton, shared by all threads)
        ExtentReports extentReports = ExtentManager.getInstance();
        
        // Get test method name
        String testName = result.getMethod().getMethodName();
        String testDescription = result.getMethod().getDescription();
        if (testDescription == null || testDescription.isEmpty()) {
            testDescription = testName;
        }
        
        // Create ExtentTest for this thread
        ExtentTest extentTest = extentReports.createTest(testName, testDescription);
        
        // Store in ThreadLocal for this thread
        ExtentTestManager.setExtentTest(extentTest);
        
        // Log test start
        System.out.println("[TEST LISTENER START] Test: " + testName 
                + " | Thread: " + ExtentTestManager.getThreadName() 
                + " | Thread-ID: " + ExtentTestManager.getThreadId());
    }

    /**
     * Invoked when test passes.
     * Logs success status and captures screenshot.
     * 
     * @param result ITestResult containing test result information
     */
    @Override
    public void onTestSuccess(ITestResult result) {
        // Get ExtentTest for this thread
        ExtentTest extentTest = ExtentTestManager.getExtentTest();
        
        String testName = result.getMethod().getMethodName();
        
        // Log test pass
        extentTest.log(Status.PASS, "Test passed successfully");
        
        // Capture screenshot on PASS
        try {
            String screenshotPath = captureScreenshot(testName, "PASS");
            extentTest.addScreenCaptureFromPath(screenshotPath, "Screenshot - PASS");
            System.out.println("[TEST LISTENER PASS] Screenshot: " + screenshotPath);
        } catch (Exception e) {
            extentTest.log(Status.WARNING, "Failed to capture screenshot: " + e.getMessage());
            System.out.println("[TEST LISTENER WARNING] Screenshot capture failed: " + e.getMessage());
        }
        
        System.out.println("[TEST LISTENER SUCCESS] Test: " + testName 
                + " | Thread: " + ExtentTestManager.getThreadName());

        // Avoid ThreadLocal memory retention in long parallel runs
        ExtentTestManager.removeExtentTest();
    }

    /**
     * Invoked when test fails.
     * Logs failure details, exception stack trace, and captures screenshot.
     * 
     * @param result ITestResult containing test result and exception information
     */
    @Override
    public void onTestFailure(ITestResult result) {
        // Get ExtentTest for this thread
        ExtentTest extentTest = ExtentTestManager.getExtentTest();
        
        String testName = result.getMethod().getMethodName();
        
        // Log test failure with exception
        extentTest.log(Status.FAIL, "Test failed with exception: " + result.getThrowable());
        extentTest.log(Status.FAIL, "Stacktrace: " + getStackTrace(result.getThrowable()));
        
        // Capture screenshot on FAIL
        try {
            String screenshotPath = captureScreenshot(testName, "FAIL");
            extentTest.addScreenCaptureFromPath(screenshotPath, "Screenshot - FAIL");
            System.out.println("[TEST LISTENER FAIL] Screenshot: " + screenshotPath);
        } catch (Exception e) {
            extentTest.log(Status.WARNING, "Failed to capture screenshot: " + e.getMessage());
            System.out.println("[TEST LISTENER WARNING] Screenshot capture failed: " + e.getMessage());
        }
        
        System.out.println("[TEST LISTENER FAILURE] Test: " + testName
                + " | Thread: " + ExtentTestManager.getThreadName()
                + " | Error: " + result.getThrowable().getMessage());

        // Avoid ThreadLocal memory retention in long parallel runs
        ExtentTestManager.removeExtentTest();
    }

    /**
     * Invoked when test is skipped.
     * Logs skip reason.
     * 
     * @param result ITestResult containing skip information
     */
    @Override
    public void onTestSkipped(ITestResult result) {
        // Get ExtentTest for this thread
        ExtentTest extentTest = ExtentTestManager.getExtentTest();
        
        String testName = result.getMethod().getMethodName();
        
        // Log skip reason
        extentTest.log(Status.SKIP, "Test skipped. Reason: " + result.getSkipCausedBy());
        
        System.out.println("[TEST LISTENER SKIP] Test: " + testName
                + " | Thread: " + ExtentTestManager.getThreadName());

        ExtentTestManager.removeExtentTest();
    }

    /**
     * Invoked at the end of all tests (after all threads complete).
     * Flushes the Extent Report to HTML file.
     * 
     * WHY THIS IS CRITICAL FOR PARALLEL EXECUTION:
     * - All 3 tests execute in parallel (threads 1, 2, 3)
     * - Each thread logs data to its ExtentTest (in memory)
     * - TestNG calls onFinish() ONCE, after ALL tests complete
     * - onFinish() calls ExtentManager.flush()
     * - flush() writes all buffered data from all tests to ExtentReport.html
     * - Result: Complete report with all 3 tests
     * 
     * @param context ITestContext containing overall test results
     */
    @Override
    public void onFinish(ITestContext context) {
        // Flush report first so attachment is guaranteed to exist
        ExtentManager.flush();

        int passed = context.getPassedTests().size();
        int failed = context.getFailedTests().size();
        int skipped = context.getSkippedTests().size();

        System.out.println("================================================");
        System.out.println("Automation Execution Complete");
        System.out.println("Tests Passed: " + passed);
        System.out.println("Tests Failed: " + failed);
        System.out.println("Tests Skipped: " + skipped);
        System.out.println("================================================");

        String sendEmailValue = ConfigReader.getProperty("sendEmail", "false");
        boolean isEmailEnabled = Boolean.parseBoolean(sendEmailValue.trim());

        if (isEmailEnabled) {
            System.out.println("Email sending enabled. Sending Extent Report.");
            try {
                EmailUtil.sendReportEmail(ExtentManager.getReportPath(), passed, failed, skipped);
                System.out.println("Email sent successfully.");
            } catch (Exception e) {
                System.out.println("Email sending failed: " + e.getMessage());
            }
        } else {
            System.out.println("Email sending disabled in configuration.");
        }

        System.out.println("[TEST LISTENER FINISH] Report generated: " + ExtentManager.getReportPath());
    }

    /**
     * Capture screenshot using ScreenshotUtil.
     * Includes thread ID in filename to avoid collisions in parallel execution.
     * 
     * @param testName Name of the test
     * @param status PASS or FAIL
     * @return Path to screenshot file
     * @throws Exception If screenshot capture fails
     */
    private String captureScreenshot(String testName, String status) throws Exception {
        // Utility appends thread id and timestamp; keep base filename stable and readable.
        String filename = testName + "_" + status;

        return ScreenshotUtil.captureScreenshot(filename);
    }

    /**
     * Extract stack trace from exception.
     * Converts exception to readable string for Extent Report.
     * 
     * @param throwable Exception to extract trace from
     * @return Formatted stack trace string
     */
    private String getStackTrace(Throwable throwable) {
        StringBuilder stackTrace = new StringBuilder();
        StackTraceElement[] elements = throwable.getStackTrace();
        
        for (StackTraceElement element : elements) {
            stackTrace.append("\n").append(element.toString());
        }
        
        return stackTrace.toString();
    }

    /**
     * Called when test fails within a success percentage.
     * Not used in this implementation.
     */
    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        // Not implemented
    }

    /**
     * Called when test context starts.
     * Can be used for suite-level setup.
     * Not used in this implementation.
     */
    @Override
    public void onStart(ITestContext context) {
        // Not implemented
    }
}








