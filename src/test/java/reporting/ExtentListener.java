package reporting;

import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utils.functional.ScreenshotUtils;

/**
 * TestNG listener that bridges test results into ExtentReports.
 * <p>
 * FIX: Removed "extends BaseTest".
 * <p>
 * A listener is a framework observer — it must implement ITestListener only.
 * Extending BaseTest caused it to inherit @BeforeMethod / @AfterMethod
 * annotations, which TestNG could invoke during listener callbacks, triggering
 * unexpected driver setup and teardown outside of normal test execution.
 * <p>
 * FIX: Logger now uses LogManager directly instead of routing through
 * GestureUtils.getLogger() — a gesture utility has no business providing loggers.
 */
public class ExtentListener implements ITestListener {  // FIX: was "extends BaseTest implements ITestListener"

    private static final Logger log = LogManager.getLogger(ExtentListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTestManager.startTest(result.getMethod().getMethodName());
        log.info("Test started: {}", result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        ExtentTestManager.getTest()
                .log(Status.PASS, "Test passed in " + durationMs + "ms");
        log.info("Test passed: {} ({}ms)", result.getName(), durationMs);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        long durationMs = result.getEndMillis() - result.getStartMillis();
        ExtentTestManager.getTest().log(Status.FAIL,
                "Failed after " + durationMs + "ms — " + result.getThrowable().getMessage());
        ExtentTestManager.getTest().log(Status.FAIL, result.getThrowable());
        String screenshotPath = ScreenshotUtils.takeScreenshot(result.getMethod().getMethodName());
        if (screenshotPath != null) {
            ExtentTestManager.getTest().addScreenCaptureFromPath(screenshotPath);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTestManager.getTest().log(Status.SKIP, "Test skipped: " + result.getThrowable());
        log.warn("Test skipped: {}", result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getInstance().flush();
        log.info("Suite finished. Report flushed.");
    }
}