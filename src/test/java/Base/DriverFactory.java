package Base;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;

import io.github.bonigarcia.wdm.WebDriverManager;
import Utlites.ConfigReader;

/**
 * DriverFactory: Thread-safe WebDriver management using ThreadLocal pattern.
 * 
 * WHY ThreadLocal IS REQUIRED FOR PARALLEL EXECUTION:
 * - In parallel test execution, multiple threads run simultaneously
 * - Each thread needs its OWN isolated WebDriver instance
 * - ThreadLocal stores a unique WebDriver per thread (thread_id -> WebDriver mapping)
 * - Without ThreadLocal, threads would share a single driver instance, causing:
 *   * Navigation conflicts (test A opens URL while test B is on different URL)
 *   * Element finding failures (locators from test A on test B's page)
 *   * Browser session crashes
 * 
 * THREAD-SAFETY MECHANISM:
 * - ThreadLocal<WebDriver> driverThreadLocal: Each thread gets its own driver
 * - initializeDriver(String browserType): Creates driver only for current thread
 * - getDriver(): Returns driver for current thread (null if not initialized)
 * - quitDriver(): Closes driver and removes from ThreadLocal for current thread
 * 
 * USAGE IN BASETEST:
 * Before (Non-Thread-Safe):
 *   protected WebDriver driver;  // Shared by all threads - CONFLICT!
 * 
 * After (Thread-Safe):
 *   protected WebDriver driver = DriverFactory.getDriver();  // Gets thread-specific driver
 */
public class DriverFactory {

    // ThreadLocal container for WebDriver instances
    // Each thread accessing this gets its own isolated WebDriver instance
    private static ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    /**
     * Initialize WebDriver for the current thread.
     * This method is called once per test thread in @BeforeMethod.
     * 
     * WHY SEPARATE INITIALIZATION:
     * - @BeforeMethod creates/cleans before each test method
     * - Each test thread calls this independently
     * - DriverFactory.initializeDriver() stores driver in ThreadLocal keyed by thread ID
     * - Later calls to DriverFactory.getDriver() retrieve the same driver for that thread
     * 
     * @param browserType Type of browser (e.g., "edge", "chrome", "firefox")
     */
    public static void initializeDriver(String browserType) {
        if (driverThreadLocal.get() == null) {
            WebDriver driver = createDriver(browserType);
            driverThreadLocal.set(driver);
            
            // LOG: Thread initialization for debugging parallel execution
            System.out.println("[DRIVER INIT] Thread: " + getThreadName() 
                    + " | Thread-ID: " + getThreadId() 
                    + " | Browser: " + browserType 
                    + " | Time: " + System.currentTimeMillis());
        }
    }

    /**
     * Create WebDriver instance based on browser type.
     * 
     * WHY THIS LOGIC IS NEEDED:
     * - Supports multiple browser types (extensible for Chrome, Firefox, etc.)
     * - WebDriverManager automatically resolves compatible driver version
     * - Falls back to local bundled driver if network unavailable (offline support)
     * 
     * @param browserType Browser type
     * @return Configured WebDriver instance
     */
    private static WebDriver createDriver(String browserType) {
        WebDriver driver = null;

        try {
            if ("edge".equalsIgnoreCase(browserType)) {
                // WebDriverManager automatically downloads and manages EdgeDriver version
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver();
            } else if ("chrome".equalsIgnoreCase(browserType)) {
                WebDriverManager.chromedriver().setup();
                // Uncomment when Chrome dependency is added to pom.xml
                // driver = new ChromeDriver();
            } else if ("firefox".equalsIgnoreCase(browserType)) {
                WebDriverManager.firefoxdriver().setup();
                // Uncomment when Firefox dependency is added to pom.xml
                // driver = new FirefoxDriver();
            } else {
                throw new IllegalArgumentException("Unsupported browser type: " + browserType);
            }
        } catch (Exception e) {
            // FALLBACK MECHANISM: Use local bundled driver if WebDriverManager fails
            // This handles offline networks, corporate proxies, or restricted DNS
            Path localDriverPath = Path.of("src", "test", "resources", "edgedriver", "msedgedriver1.exe");

            if (Files.exists(localDriverPath)) {
                System.setProperty("webdriver.edge.driver", localDriverPath.toAbsolutePath().toString());
                driver = new EdgeDriver();
            } else {
                throw new RuntimeException(
                        "Unable to resolve EdgeDriver automatically and local driver not found at "
                                + localDriverPath.toAbsolutePath(),
                        e);
            }
        }

        // Configure WebDriver properties common to all instances
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // Load and navigate to base URL
        try {
            driver.get(ConfigReader.getProperty("url"));
        } catch (Exception e) {
            // Fallback URL if config.properties is unavailable
            driver.get("https://www.saucedemo.com/");
        }

        return driver;
    }

    /**
     * Get WebDriver instance for the current thread.
     * This method is called in all Page Objects and tests.
     * 
     * WHY THREADLOCAL.GET() IS CRITICAL:
     * - Returns the driver associated with calling thread's ID
     * - Thread 1 gets its own driver instance
     * - Thread 2 gets its own separate driver instance
     * - They never interfere with each other's navigation or element finding
     * 
     * EXAMPLE WITH 3 PARALLEL THREADS:
     * Thread-1 (Test A): driverThreadLocal.get() -> Driver_1
     * Thread-2 (Test B): driverThreadLocal.get() -> Driver_2
     * Thread-3 (Test C): driverThreadLocal.get() -> Driver_3
     * Each driver is independent, runs in parallel without conflict.
     * 
     * @return WebDriver instance for current thread
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver == null) {
            throw new RuntimeException(
                    "WebDriver not initialized. Call DriverFactory.initializeDriver() in @BeforeMethod.");
        }
        return driver;
    }

    /**
     * Quit WebDriver and clean up for the current thread.
     * This method is called in @AfterMethod to release resources.
     * 
     * WHY CLEANUP IS ESSENTIAL FOR PARALLEL EXECUTION:
     * - Each thread must release its WebDriver instance
     * - Prevents browser process leaks (orphaned browser processes)
     * - Frees system memory for next thread's browser
     * - Without cleanup, 3 parallel tests = 3 open browsers forever (memory drain)
     * - ThreadLocal.remove() prevents memory leaks (old driver reference GC'd)
     * 
     * CLEANUP SEQUENCE:
     * 1. driver.quit() closes browser and process
     * 2. driverThreadLocal.remove() deletes thread-local reference
     * 3. Next @BeforeMethod will initialize fresh driver for this thread
     */
    public static void quitDriver() {
        WebDriver driver = driverThreadLocal.get();
        if (driver != null) {
            // LOG: Thread cleanup for debugging parallel execution
            System.out.println("[DRIVER QUIT] Thread: " + getThreadName() 
                    + " | Thread-ID: " + getThreadId() 
                    + " | Time: " + System.currentTimeMillis());
            
            driver.quit();
            driverThreadLocal.remove();
        }
    }

    /**
     * Get the thread ID for naming artifacts (screenshots, logs).
     * This is used to avoid file name collisions in parallel execution.
     * 
     * WHY THREAD ID IS NEEDED:
     * - 3 parallel threads each call captureScreenshot() simultaneously
     * - Without thread ID, all save to same filename: "screenshot.png"
     * - Files overwrite each other, losing test evidence
     * - With thread ID, files are unique:
     *   * Thread-1: screenshot_Thread-23.png
     *   * Thread-2: screenshot_Thread-24.png
     *   * Thread-3: screenshot_Thread-25.png
     * - Each test thread gets its own screenshot file
     * 
     * @return Current thread's numeric ID
     */
    public static long getThreadId() {
        return Thread.currentThread().getId();
    }

    /**
     * Get thread name for debugging and logs.
     * Helps trace which test is running in which thread.
     * 
     * @return Current thread's name
     */
    public static String getThreadName() {
        return Thread.currentThread().getName();
    }
}




