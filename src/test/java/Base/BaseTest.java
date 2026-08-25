package Base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * BaseTest: Refactored for parallel test execution with ThreadLocal driver management.
 * 
 * KEY CHANGES FOR PARALLEL EXECUTION:
 * 
 * 1. REMOVED: protected WebDriver driver;
 *    REASON: Instance variables are shared across thread boundaries in inheritance.
 *            With parallel execution, this causes thread interference.
 *            Multiple threads inheriting from BaseTest would share the same 'driver' field.
 * 
 * 2. REPLACED WITH: DriverFactory.getDriver()
 *    REASON: DriverFactory uses ThreadLocal<WebDriver> to isolate driver per thread.
 *            Each thread gets its own isolated WebDriver instance.
 *            No shared state between parallel test threads.
 * 
 * 3. MOVED DRIVER INITIALIZATION: From setUp() to DriverFactory.initializeDriver()
 *    REASON: Centralizes driver creation logic.
 *            Makes driver logic reusable across multiple test classes.
 *            Easier to extend (add more browsers, change timeout, etc.).
 * 
 * 4. SIMPLIFIED @BeforeMethod: Now just calls DriverFactory.initializeDriver("edge")
 *    REASON: setUp() no longer needs driver creation logic.
 *            Each test thread independently initializes its own driver.
 *            TestNG ensures @BeforeMethod runs per test per thread.
 * 
 * 5. SIMPLIFIED @AfterMethod: Now just calls DriverFactory.quitDriver()
 *    REASON: Properly cleans up ThreadLocal resources.
 *            Without remove(), ThreadLocal references prevent garbage collection.
 *            In long-running parallel suites, this causes memory leaks.
 * 
 * HOW IT WORKS IN PARALLEL EXECUTION:
 * 
 * Test Run: 3 parallel threads, each running one test class
 * 
 * Thread-1 (Test A):
 *   @BeforeMethod -> DriverFactory.initializeDriver("edge") -> driverThreadLocal.set(driver_1)
 *   @Test -> new LoginPage(getDriver()) -> Gets driver_1
 *   @AfterMethod -> DriverFactory.quitDriver() -> Closes driver_1, removes from ThreadLocal
 * 
 * Thread-2 (Test B): [Runs simultaneously]
 *   @BeforeMethod -> DriverFactory.initializeDriver("edge") -> driverThreadLocal.set(driver_2)
 *   @Test -> new LoginPage(getDriver()) -> Gets driver_2
 *   @AfterMethod -> DriverFactory.quitDriver() -> Closes driver_2, removes from ThreadLocal
 * 
 * Thread-3 (Test C): [Runs simultaneously]
 *   @BeforeMethod -> DriverFactory.initializeDriver("edge") -> driverThreadLocal.set(driver_3)
 *   @Test -> new LoginPage(getDriver()) -> Gets driver_3
 *   @AfterMethod -> DriverFactory.quitDriver() -> Closes driver_3, removes from ThreadLocal
 * 
 * Result: 3 browsers run completely independently, no conflicts, all complete in parallel.
 */
public class BaseTest {

    /**
     * Initialize WebDriver for the current test thread.
     * TestNG calls @BeforeMethod once per test, per thread.
     * 
     * WHY "edge" IS HARDCODED HERE:
     * - All tests in this suite use Edge browser
     * - Could be made configurable via config.properties if needed later
     * - DriverFactory.initializeDriver() stores driver in ThreadLocal
     * - Thread-ID becomes part of the ThreadLocal key automatically
     */
    @BeforeMethod
    public void setUp() {
        // LOG: Test setup - shows which thread is running which test
        String testName = Thread.currentThread().getStackTrace()[2].getMethodName();
        System.out.println("\n========================================");
        System.out.println("[TEST START] Thread: " + DriverFactory.getThreadName() 
                + " | Thread-ID: " + DriverFactory.getThreadId() 
                + " | Test: " + testName 
                + " | Time: " + System.currentTimeMillis());
        System.out.println("========================================\n");
        
        DriverFactory.initializeDriver("edge");
    }

    /**
     * Utility method to pause execution.
     * Used in tests for wait conditions.
     * 
     * NOTE: This is NOT optimal for parallel execution.
     * Thread.sleep() blocks the entire thread's CPU.
     * In future, replace with WebDriverWait with explicit waits.
     * However, keeping it for backward compatibility with existing tests.
     * 
     * @param seconds Number of seconds to pause
     */
    protected void pause(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Cleanup WebDriver after test execution.
     * TestNG calls @AfterMethod once per test, per thread.
     * 
     * WHY DriverFactory.quitDriver() IS ESSENTIAL:
     * - Closes browser process (frees memory, GPU resources)
     * - Removes ThreadLocal reference (prevents memory leak)
     * - If not removed, ThreadLocal[thread_1 -> driver_1] persists
     * - In thread pool environments, thread_1 is reused for next test
     * - Old driver_1 reference causes: memory leak, driver conflicts, stuck processes
     */
    @AfterMethod
    public void tearDown() {
        // LOG: Test cleanup - confirms thread cleanup
        String testName = Thread.currentThread().getStackTrace()[2].getMethodName();
        System.out.println("\n========================================");
        System.out.println("[TEST END] Thread: " + DriverFactory.getThreadName() 
                + " | Thread-ID: " + DriverFactory.getThreadId() 
                + " | Test: " + testName 
                + " | Time: " + System.currentTimeMillis());
        System.out.println("========================================\n");
        
        DriverFactory.quitDriver();
    }

    /**
     * Get WebDriver instance for current test thread.
     * This method should be used in page objects and tests to get the driver.
     * 
     * THREAD-SAFETY GUARANTEE:
     * - Internally calls driverThreadLocal.get()
     * - Returns WebDriver associated with current thread only
     * - If 3 threads call getDriver() simultaneously:
     *   * Thread-1 -> DriverFactory.getDriver() -> Returns driver_1
     *   * Thread-2 -> DriverFactory.getDriver() -> Returns driver_2
     *   * Thread-3 -> DriverFactory.getDriver() -> Returns driver_3
     * - No crosstalk, no shared state, completely isolated
     * 
     * @return WebDriver instance for the current thread
     */
    public WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    /**
     * Get thread information for logging and debugging.
     * Call this in your @Test methods to see parallel execution proof.
     * 
     * EXAMPLE USAGE IN TEST:
     * @Test
     * public void myTest() {
     *     System.out.println(getThreadInfo());  // Shows thread name and ID
     *     loginPage.login();
     * }
     * 
     * CONSOLE OUTPUT (Parallel):
     * [THREAD INFO] Thread-23: ID=23, Name=TestNG-Test-0
     * [THREAD INFO] Thread-24: ID=24, Name=TestNG-Test-1
     * [THREAD INFO] Thread-25: ID=25, Name=TestNG-Test-2
     * 
     * @return Formatted thread information string
     */
    protected String getThreadInfo() {
        return String.format("[THREAD INFO] Thread-%d: ID=%d, Name=%s",
                DriverFactory.getThreadId(),
                DriverFactory.getThreadId(),
                DriverFactory.getThreadName());
    }
}