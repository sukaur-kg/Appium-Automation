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

//    @Override
//    public void onTestFailure(ITestResult result) {
//        long durationMs = result.getEndMillis() - result.getStartMillis();
//        ExtentTestManager.getTest().log(Status.FAIL,
//                "Failed after " + durationMs + "ms — " + result.getThrowable().getMessage());
//        ExtentTestManager.getTest().log(Status.FAIL, result.getThrowable());
//        String screenshotPath = ScreenshotUtils.takeScreenshot(result.getMethod().getMethodName());
//        if (screenshotPath != null) {
//            ExtentTestManager.getTest().addScreenCaptureFromPath(screenshotPath);
//        }
//    }
public void onTestFailure(ITestResult result) {
    // FIX: Check if test exists, if not (failed in @BeforeMethod), create it
    if (ExtentTestManager.getTest() == null) {
        ExtentTestManager.startTest(result.getMethod().getMethodName());
    }

    long durationMs = result.getEndMillis() - result.getStartMillis();
    ExtentTestManager.getTest().log(Status.FAIL,
            "Failed after " + durationMs + "ms — " + result.getThrowable().getMessage());
    ExtentTestManager.getTest().log(Status.FAIL, result.getThrowable());

    try {
        String screenshotPath = ScreenshotUtils.takeScreenshot(result.getMethod().getMethodName());
        if (screenshotPath != null) {
            ExtentTestManager.getTest().addScreenCaptureFromPath(screenshotPath);
        }
    } catch (Exception e) {
        log.warn("Could not take screenshot for failed test: {}", e.getMessage());
    }
}

////    @Override
////    public void onTestSkipped(ITestResult result) {
////        ExtentTestManager.getTest().log(Status.SKIP, "Test skipped: " + result.getThrowable());
////        log.warn("Test skipped: {}", result.getName());
//    }
@Override
public void onTestSkipped(ITestResult result) {
    // Ensure the test object exists in the extent manager
    if (ExtentTestManager.getTest() == null) {
        ExtentTestManager.startTest(result.getMethod().getMethodName());
    }

    ExtentTestManager.getTest().log(Status.SKIP, "Test skipped: " + result.getThrowable());

    // DIAGNOSTIC LOG: Print the exact underlying reason to the IntelliJ terminal console
    log.warn("Test skipped: {} | Reason: {}",
            result.getName(),
            result.getThrowable() != null ? result.getThrowable().getMessage() : "No exception message provided");

    if (result.getThrowable() != null) {
        result.getThrowable().printStackTrace(); // Prints the exact line numbers causing the skip
    }
}
    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getInstance().flush();
        log.info("Suite finished. Report flushed.");
    }
}