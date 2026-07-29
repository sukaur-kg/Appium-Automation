package base;

/**
 * Thread-local store for test artifacts captured during @AfterMethod,
 * while the driver is still alive.
 *
 * WHY THIS EXISTS:
 * TestNG fires @AfterMethod BEFORE notifying ITestListeners (onTestFailure).
 * BaseTest.tearDown() quits the driver in @AfterMethod, so by the time
 * ExtentListener.onTestFailure() is called, the driver is already null.
 *
 * BaseTest captures the screenshot path and page source HERE (before quit),
 * and ExtentListener reads them from here instead of calling the driver.
 *
 * Usage in BaseTest (writer):
 *   TestArtifacts.setScreenshotPath(ScreenshotUtils.takeScreenshot(testName));
 *   TestArtifacts.setPageSource(driver.getPageSource());
 *
 * Usage in ExtentListener (reader — always call clear() in finally):
 *   String path   = TestArtifacts.getScreenshotPath();
 *   String source = TestArtifacts.getPageSource();
 *   TestArtifacts.clear();
 */
public final class TestArtifacts {

    private static final ThreadLocal<String> SCREENSHOT_PATH = new ThreadLocal<>();
    private static final ThreadLocal<String> PAGE_SOURCE     = new ThreadLocal<>();

    private TestArtifacts() {}

    public static void   setScreenshotPath(String path)   { SCREENSHOT_PATH.set(path); }
    public static String getScreenshotPath()               { return SCREENSHOT_PATH.get(); }

    public static void   setPageSource(String source)     { PAGE_SOURCE.set(source); }
    public static String getPageSource()                   { return PAGE_SOURCE.get(); }

    public static void clear() {
        SCREENSHOT_PATH.remove();
        PAGE_SOURCE.remove();
    }
}
