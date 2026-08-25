package Utlites;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import Base.DriverFactory;

/**
 * ScreenshotUtil: Utility for capturing and managing screenshots.
 * 
 * REFACTORED FOR PARALLEL EXECUTION:
 * 
 * 1. ADDED THREAD ID TO FILENAME
 *    Before: "screenshots/TestName.png" -> Conflicts when 3 threads run simultaneously
 *    After: "screenshots/TestName_Thread-23_20260821_143022.png" -> Unique per thread
 *    
 *    WHY THIS IS NEEDED:
 *    - If Test A and Test B run in parallel and both need screenshots
 *    - Without thread ID: Both save to same file "LoginTest.png"
 *    - File overwrite happens, losing evidence from first test
 *    - With thread ID: Files are unique, both preserved
 * 
 * 2. ADDED TIMESTAMP TO FILENAME
 *    Why: Each screenshot within a test has unique timestamp
 *    Example: "LoginTest_Thread-23_20260821_143022.png"
 *             "LoginTest_Thread-23_20260821_143025.png" (3 seconds later)
 *    Benefit: Can track when each screenshot was taken in logs
 * 
 * 3. USES DriverFactory.getThreadId()
 *    Why: Gets current thread's ID without relying on external libraries
 *    Safe: Returns correct ID in any threading context
 * 
 * FILENAME PATTERN:
 * src/test/resources/screenshots/
 *   ├── SD_UI_001_Login_Thread-23_20260821_143022.png
 *   ├── SD_UI_001_Login_Thread-23_20260821_143025.png
 *   ├── SD_UI_001_AddToCart_Thread-23_20260821_143030.png
 *   ├── SD_UI_002_Checkout_Thread-24_20260821_143022.png  (Different thread)
 *   ├── SD_UI_002_Checkout_Thread-24_20260821_143025.png
 *   └── SD_UI_003_Payment_Thread-25_20260821_143022.png    (Different thread)
 * 
 * Each thread's screenshots are grouped by thread ID, making debugging easier.
 */
public class ScreenshotUtil {

    // Directory where all screenshots will be stored
    private static final String SCREENSHOT_DIR = "Reports" + File.separator + "screenshots";
    private static final String REPORT_RELATIVE_SCREENSHOT_DIR = "screenshots";

    /**
     * Capture screenshot from current WebDriver and save with thread-safe filename.
     * 
     * @param driver WebDriver instance (must be initialized)
     * @param testName Test name or description (e.g., "LoginTest", "AddToCart")
     */
    public static void captureScreenshot(WebDriver driver, String testName) {
        try {
            // Get screenshot file from WebDriver
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            // Generate thread-safe filename
            String filename = generateFilename(testName);

            // Create destination file with full path
            File destination = new File(SCREENSHOT_DIR + File.separator + filename);

            // Ensure directory exists
            destination.getParentFile().mkdirs();

            // Copy screenshot from source to destination
            Files.copy(
                    source.toPath(),
                    destination.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

            System.out.println("[SCREENSHOT] Captured: " + destination.getAbsolutePath());

        } catch (IOException e) {
            System.err.println("[SCREENSHOT ERROR] Failed to capture screenshot for " + testName);
            e.printStackTrace();
        }
    }

    /**
     * Generate thread-safe filename with timestamp.
     * 
     * NAMING CONVENTION:
     * testName_Thread-{ThreadID}_{Timestamp}.png
     * 
     * Example outputs:
     * - LoginTest_Thread-23_20260821_143022.png
     * - LoginTest_Thread-24_20260821_143022.png (Same test, different thread)
     * - LoginTest_Thread-23_20260821_143025.png (Same thread, 3 sec later)
     * 
     * WHY THREAD ID:
     * Thread-23 and Thread-24 filenames make parallel execution debugging easy.
     * You can see exactly which test ran in which thread.
     * 
     * WHY TIMESTAMP:
     * Multiple screenshots in same test get different filenames.
     * Preserves chronological order.
     * Helps correlate with test logs.
     * 
     * @param testName Test identifier
     * @return Filename with thread ID and timestamp
     */
    private static String generateFilename(String testName) {
        // Get thread ID from DriverFactory
        long threadId = DriverFactory.getThreadId();

        // Generate timestamp
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());

        // Build filename: testName_Thread-{id}_{timestamp}.png
        return String.format("%s_Thread-%d_%s.png", testName, threadId, timestamp);
    }

    /**
     * Capture screenshot with test status (PASS/FAIL) in filename.
     * Useful for identifying failed test screenshots immediately.
     * 
     * USAGE EXAMPLE:
     * @Test
     * public void loginTest() {
     *     try {
     *         loginPage.login("user", "pass");
     *         Assert.assertEquals(productsPage.getPageTitle(), "Products");
     *         ScreenshotUtil.captureScreenshot(driver, "LoginTest", "PASS");
     *     } catch (Exception e) {
     *         ScreenshotUtil.captureScreenshot(driver, "LoginTest", "FAIL");
     *         throw e;
     *     }
     * }
     * 
     * @param driver WebDriver instance
     * @param testName Test name/step name
     * @param status Status (PASS/FAIL/SKIP)
     */
    public static void captureScreenshot(WebDriver driver, String testName, String status) {
        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            // Include status in filename
            String filename = generateFilenameWithStatus(testName, status);
            File destination = new File(SCREENSHOT_DIR + File.separator + filename);

            destination.getParentFile().mkdirs();

            Files.copy(
                    source.toPath(),
                    destination.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

            System.out.println("[SCREENSHOT] Captured: " + destination.getAbsolutePath());

        } catch (IOException e) {
            System.err.println("[SCREENSHOT ERROR] Failed to capture screenshot for " + testName);
            e.printStackTrace();
        }
    }

    /**
     * Generate filename with test status.
     * 
     * NAMING CONVENTION:
     * testName_Status_Thread-{ThreadID}_{Timestamp}.png
     * 
     * Example outputs:
     * - LoginTest_PASS_Thread-23_20260821_143022.png
     * - LoginTest_FAIL_Thread-24_20260821_143022.png
     * 
     * @param testName Test identifier
     * @param status Status (PASS/FAIL/SKIP)
     * @return Filename with status, thread ID and timestamp
     */
    private static String generateFilenameWithStatus(String testName, String status) {
        long threadId = DriverFactory.getThreadId();
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        return String.format("%s_%s_Thread-%d_%s.png", testName, status, threadId, timestamp);
    }

    /**
     * Capture screenshot and return the full path (for Extent Report attachment).
     * Used by TestListener to attach screenshots to Extent Report.
     * 
     * WHY THIS METHOD IS NEEDED FOR EXTENT REPORTS:
     * - TestListener needs the screenshot file path to attach to report
     * - extentTest.addScreenCaptureFromPath(path, description)
     * - This method handles capture AND returns the file path
     * - Extent Reports can then embed the screenshot in HTML
     * 
     * @param filename Screenshot filename (without path)
     * @return Full absolute path to screenshot file
     * @throws Exception If WebDriver not initialized or screenshot capture fails
     */
    public static String captureScreenshot(String filename) throws Exception {
        WebDriver driver = null;
        try {
            // Get driver from current thread
            driver = DriverFactory.getDriver();
        } catch (RuntimeException e) {
            // Driver may not be initialized in some contexts
            // This is acceptable (e.g., setup/teardown failures)
            throw new Exception("WebDriver not initialized for screenshot: " + e.getMessage());
        }

        // Capture screenshot
        File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

        // Generate thread-safe filename with timestamp
        long threadId = DriverFactory.getThreadId();
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String completeFilename = String.format("%s_Thread-%d_%s.png", filename, threadId, timestamp);

        // Create destination file
        File destination = new File(SCREENSHOT_DIR + File.separator + completeFilename);

        // Ensure directory exists
        destination.getParentFile().mkdirs();

        // Copy screenshot
        Files.copy(
                source.toPath(),
                destination.toPath(),
                StandardCopyOption.REPLACE_EXISTING);

        // Return report-relative path so copied/zipped Reports folder remains portable.
        String relativePath = REPORT_RELATIVE_SCREENSHOT_DIR + "/" + completeFilename;
        System.out.println("[SCREENSHOT CAPTURED] " + destination.getAbsolutePath());

        return relativePath;
    }
}