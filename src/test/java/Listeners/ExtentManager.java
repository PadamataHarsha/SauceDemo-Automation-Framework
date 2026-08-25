package Listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ExtentManager: Singleton pattern for managing ExtentReports instance.
 * 
 * WHY SINGLETON PATTERN IS REQUIRED FOR PARALLEL EXECUTION:
 * - All threads write to the SAME report file (ExtentReport.html)
 * - Multiple ExtentReports instances would create separate files (conflicts)
 * - Singleton ensures: One report instance, multiple ExtentTest instances
 * - Each thread has its own ExtentTest (managed by ExtentTestManager)
 * - All threads' reports merge into one HTML file
 * 
 * THREAD-SAFETY:
 * - ExtentReports is thread-safe for writing
 * - ExtentSparkReporter handles concurrent writes to single file
 * - synchronized getInstance() prevents race condition on initialization
 */
public class ExtentManager {

    private static ExtentReports extentReports;
    private static final String REPORTS_DIR = "Reports";
    private static final String REPORT_NAME = "ExtentReport.html";

    /**
     * Synchronized method to get or create ExtentReports instance.
     * Only instantiated once (first thread to call this).
     * Subsequent threads reuse the same instance.
     * 
     * WHY SYNCHRONIZED:
     * - Prevents multiple threads from creating multiple instances
     * - Thread 1 enters: extentReports is null, creates instance
     * - Thread 2 enters: extentReports already exists, returns it
     * - Result: Single report file, all threads writing to it
     * 
     * @return Singleton ExtentReports instance
     */
    public synchronized static ExtentReports getInstance() {
        if (extentReports == null) {
            extentReports = createInstance();
        }
        return extentReports;
    }

    /**
     * Create ExtentReports instance with Spark reporter configuration.
     * Runs only once (synchronized getInstance ensures this).
     * 
     * @return Configured ExtentReports instance
     */
    private static ExtentReports createInstance() {
        // Create Reports directory if not exists
        File reportsDir = new File(REPORTS_DIR);
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }

        // Create report file path with timestamp
        String reportPath = REPORTS_DIR + File.separator + REPORT_NAME;
        
        // Create ExtentSparkReporter (generates Spark HTML report)
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        
        // Configure Spark reporter appearance
        sparkReporter.config().setTheme(Theme.DARK);
        sparkReporter.config().setDocumentTitle("Sauce Demo Test Report");
        sparkReporter.config().setReportName("Automated Test Execution Report");
        sparkReporter.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");
        
        // Create ExtentReports and attach reporter
        ExtentReports extentReports = new ExtentReports();
        extentReports.attachReporter(sparkReporter);
        
        // Add system information
        extentReports.setSystemInfo("OS", System.getProperty("os.name"));
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        extentReports.setSystemInfo("User Name", System.getProperty("user.name"));
        extentReports.setSystemInfo("Execution Date", new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date()));
        
        return extentReports;
    }

    /**
     * Flush all pending data to report file.
     * CRITICAL: Must be called at the END of test suite execution.
     * 
     * WHY ESSENTIAL FOR PARALLEL EXECUTION:
     * - Each thread writes to ExtentReports as tests complete
     * - Written data is buffered in memory
     * - flush() writes ALL buffered data to ExtentReport.html
     * - Without flush(): Report file is incomplete or empty
     * - Called from TestListener.onFinish() (after ALL tests complete)
     * 
     * HOW IT WORKS IN PARALLEL:
     * - Thread 1 completes: adds data to buffer
     * - Thread 2 completes: adds data to buffer
     * - Thread 3 completes: adds data to buffer
     * - onFinish() called (one time, after all tests): flush() writes entire buffer
     * - Result: Complete report with all 3 tests
     */
    public synchronized static void flush() {
        if (extentReports != null) {
            extentReports.flush();
            extentReports = null;  // Reset for next test run
        }
    }

    /**
     * Get the report file path.
     * Used for logging and debugging.
     * 
     * @return Path to ExtentReport.html
     */
    public static String getReportPath() {
        return REPORTS_DIR + File.separator + REPORT_NAME;
    }
}

