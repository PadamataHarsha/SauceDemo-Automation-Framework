package Listeners;

import com.aventstack.extentreports.ExtentTest;

/**
 * ExtentTestManager: Thread-safe management of ExtentTest instances using ThreadLocal.
 * 
 * WHY ThreadLocal IS REQUIRED FOR PARALLEL EXECUTION:
 * - In parallel execution, 3 threads run simultaneously
 * - Each thread executes a different test class
 * - Each thread needs its OWN ExtentTest instance
 * - ThreadLocal stores unique ExtentTest per thread (thread_id -> ExtentTest mapping)
 * - Without ThreadLocal, all threads would write to same ExtentTest (log corruption)
 * 
 * ANALOGY TO DriverFactory:
 * - DriverFactory uses ThreadLocal<WebDriver> for thread-safe driver instances
 * - ExtentTestManager uses ThreadLocal<ExtentTest> for thread-safe test reporting
 * - Same pattern, different purpose: drivers vs. reports
 * 
 * THREAD-SAFETY MECHANISM:
 * - ThreadLocal<ExtentTest> extentTestThreadLocal: Each thread gets its own ExtentTest
 * - setExtentTest(ExtentTest): Stores ExtentTest in ThreadLocal for current thread
 * - getExtentTest(): Retrieves ExtentTest for current thread (never another thread's)
 * - removeExtentTest(): Cleans up ThreadLocal to prevent memory leaks
 */
public class ExtentTestManager {

    // ThreadLocal container for ExtentTest instances
    // Each thread accessing this gets its own isolated ExtentTest instance
    private static ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();

    /**
     * Store ExtentTest for the current thread.
     * Called from TestListener.onStart() for each test.
     * 
     * WHY THREADLOCAL.SET() IS CRITICAL:
     * - Thread 1 calls setExtentTest(test1): Stores in extentTestThreadLocal[thread_1 -> test1]
     * - Thread 2 calls setExtentTest(test2): Stores in extentTestThreadLocal[thread_2 -> test2]
     * - Thread 3 calls setExtentTest(test3): Stores in extentTestThreadLocal[thread_3 -> test3]
     * - Each thread's ExtentTest is independent, no interference
     * 
     * @param extentTest ExtentTest instance for current thread
     */
    public static void setExtentTest(ExtentTest extentTest) {
        extentTestThreadLocal.set(extentTest);
    }

    /**
     * Retrieve ExtentTest for the current thread.
     * Called from test methods to log and attach data.
     * 
     * WHY THREADLOCAL.GET() IS CRITICAL:
     * - Returns the ExtentTest associated with calling thread's ID
     * - Thread 1 gets test1, Thread 2 gets test2, Thread 3 gets test3
     * - Each thread sees only its own ExtentTest (isolated reporting)
     * - Log entries written to test1 never appear in test2's report
     * 
     * EXAMPLE IN PARALLEL EXECUTION:
     * Thread-1: log.info("Login successful") -> Writes to Thread-1's ExtentTest
     * Thread-2: log.info("Add to cart") -> Writes to Thread-2's ExtentTest (different)
     * Thread-3: log.info("Checkout") -> Writes to Thread-3's ExtentTest (different)
     * Result: Each test has its own log, no cross-contamination
     * 
     * @return ExtentTest instance for current thread
     */
    public static ExtentTest getExtentTest() {
        ExtentTest extentTest = extentTestThreadLocal.get();
        if (extentTest == null) {
            throw new RuntimeException(
                    "ExtentTest not initialized for this thread. " +
                    "Call ExtentTestManager.setExtentTest() in TestListener.onStart().");
        }
        return extentTest;
    }

    /**
     * Remove ExtentTest from ThreadLocal for current thread.
     * Called from TestListener.onFinish() to clean up resources.
     * 
     * WHY CLEANUP IS ESSENTIAL FOR PARALLEL EXECUTION:
     * - Each test completes, its ExtentTest should be removed
     * - Without removal: ThreadLocal[thread_1 -> test1] persists in memory
     * - In thread pool environments, thread_1 is reused for next test
     * - Old test1 reference causes: memory leak, report mix-up, data corruption
     * - ThreadLocal.remove() deletes reference so it can be garbage collected
     * 
     * CLEANUP SEQUENCE:
     * 1. Test 1 completes: extentTestThreadLocal.remove() -> Clears thread_1's reference
     * 2. Test 2 completes: extentTestThreadLocal.remove() -> Clears thread_2's reference
     * 3. Test 3 completes: extentTestThreadLocal.remove() -> Clears thread_3's reference
     * 4. ExtentManager.flush(): Writes all data to report file
     * Result: Clean state, no memory leaks, report contains all tests
     */
    public static void removeExtentTest() {
        extentTestThreadLocal.remove();
    }

    /**
     * Get thread ID for logging and debugging.
     * Helps correlate ExtentTest instances with thread IDs.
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

