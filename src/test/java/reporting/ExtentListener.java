package reporting;

import base.TestArtifacts;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import failure.FailureAnalysis;
import failure.FailureAnalysisEngine;
import failure.FailureContext;
import failure.FailureTracker;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;


public class ExtentListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(ExtentListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        ExtentTestManager.startTest(testName);
        log.info("Test started: {}", testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        long ms = result.getEndMillis() - result.getStartMillis();
        ExtentTest test = ExtentTestManager.getTest();
        if (test != null) {
            test.log(Status.PASS, "Test passed in " + ms + "ms");

            // A test can reach SUCCESS after WebUtils already healed a
            // locator live mid-test (see WebUtils.healAndRetry). Surface
            // that here so passing tests still show what was healed.
            FailureContext healedCtx = FailureTracker.get();
            if (healedCtx != null) {
                test.log(Status.PASS,
                        "✅ Self-healed locator '" + healedCtx.getFailedLocatorKey() +
                                "' during this run — test passed after healing.");
            }
        }
        log.info("Test passed: {} ({}ms)", result.getName(), ms);
        FailureTracker.clear();
    }

    /**
     * Runs AFTER @AfterMethod (TestNG ordering), so by this point
     * BaseTest.tearDown() has already quit the driver. We must NOT try to
     * use DriverManager.getDriver() or attempt live healing here — there is
     * no live session left to verify a healed locator against.
     *
     * What we CAN do:
     *  - Read the screenshot/page source that BaseTest captured into
     *    TestArtifacts BEFORE quitting the driver.
     *  - Read the live-healing outcome that WebUtils already recorded (via
     *    FailureTracker.set()) at the moment the locator failure happened,
     *    while the driver was still alive.
     *  - Run one AI classification pass for reporting (category, root
     *    cause, recommendation) — this only calls the LLM, not the driver,
     *    so it's safe post-mortem.
     */
    @Override
    public void onTestFailure(ITestResult result) {

        ExtentTest test = ExtentTestManager.getTest();
        if (test != null) {
            test.log(Status.FAIL,
                    result.getThrowable() != null
                            ? result.getThrowable().getMessage()
                            : "Test Failed");
        }
        addAIFailureAnalysis(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentTestManager.getTest();
        if (test != null) {
            test.log(Status.SKIP, "Test skipped: " + result.getThrowable());
        }
        log.warn("Test skipped: {}", result.getName());
        FailureTracker.clear();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getInstance().flush();
        ExtentTestManager.unload();
        log.info("Suite finished. Report flushed.");
    }

    private void addAIFailureAnalysis(ITestResult result) {

        ExtentTest test = ExtentTestManager.getTest();
        try {
            Throwable throwable = result.getThrowable();

            FailureContext ctx = new FailureContext();
            ctx.setTestName(result.getMethod().getMethodName());
            ctx.setException(throwable != null ? throwable.toString() : "Unknown failure");
            ctx.setStackTrace(throwable != null ? ExceptionUtils.getStackTrace(throwable) : "N/A");

            String pageSource = TestArtifacts.getPageSource();
            ctx.setPageSource(pageSource != null ? pageSource : "Page source unavailable.");

            // Pick up whatever locator was in play when the failure happened,
            // and — critically — any live healing outcome WebUtils already
            // recorded for it (isHealingAttempted/isHealingSucceeded live on
            // the FailureAnalysis we build below, not on FailureContext, so
            // we re-derive the flags from a sentinel field instead).
            FailureContext locatorCtx = FailureTracker.get();
            boolean liveHealingAttempted = false;
            if (locatorCtx != null) {
                ctx.setFailedLocatorKey(locatorCtx.getFailedLocatorKey());
                ctx.setFailedLocatorValue(locatorCtx.getFailedLocatorValue());
                ctx.setFailedBy(locatorCtx.getFailedBy());
                ctx.setElementHint(locatorCtx.getElementHint());
                ctx.setLocatorFile(locatorCtx.getLocatorFile());
                // WebUtils stamps the exception message onto the context at
                // the moment of failure — its presence tells us a locator
                // lookup actually failed and went through the healing path,
                // as opposed to some other unrelated assertion/app failure.
                liveHealingAttempted = locatorCtx.getFailedLocatorKey() != null;
            }

            log.info("[ExtentListener] Running AI failure analysis for '{}'", ctx.getTestName());
            FailureAnalysis analysis = FailureAnalysisEngine.analyze(ctx);

            // Live healing (if any) already happened inside WebUtils, in the
            // same try where the original NoSuchElementException was caught.
            // If we got here at all (test ended in FAILURE), that attempt
            // did NOT succeed — a successful live heal lets the test pass
            // and never reaches onTestFailure at all. So if a locator was
            // involved, mark it as attempted-but-not-succeeded for the report.
            if (liveHealingAttempted) {
                analysis.setHealingAttempted(true);
                analysis.setHealingSucceeded(false);
            }

            renderAnalysisBlock(analysis);

            String screenshotPath = TestArtifacts.getScreenshotPath();
            if (screenshotPath != null && test != null) {
                try {
                    test.addScreenCaptureFromPath(screenshotPath);
                } catch (Exception e) {
                    log.warn("Could not attach screenshot to report: {}", e.getMessage());
                }
            }

        } catch (Exception e) {
            if (test != null) {
                test.log(Status.WARNING, "AI Failure Analysis error: " + e.getMessage());
            }
            log.error("[ExtentListener] AI analysis exception", e);
        } finally {
            FailureTracker.clear();
            TestArtifacts.clear();
        }
    }


    private void renderAnalysisBlock(FailureAnalysis a) {
        ExtentTest test = ExtentTestManager.getTest();
        if (test == null) return;
        test.info(divider("🤖 AI FAILURE ANALYSIS"));
        test.info(row("Category",       badge(a.getCategory())));
        test.info(row("Root Cause",     a.getRootCause()));
        test.info(row("Confidence",     a.getConfidence()));
        test.info(row("Recommendation", a.getRecommendation()));
        test.info(row("Healing Status",
                healingBadge(a.isHealingSucceeded())));

        if (a.isHealingSucceeded()) {
            test.info("<i>Healed locator persisted. Will be used automatically next run.</i>");
        } else {
            test.info("<i>AI could not find a confident replacement. Manual locator update required.</i>");
        }
        test.info(divider(""));
    }


    private static String divider(String label) {
        return "<hr style='border:1px dashed #888;margin:6px 0;'>" +
                (label.isBlank() ? "" : "<b style='font-size:14px'>" + label + "</b>");
    }

    private static String row(String label, String value) {
        return "<table style='width:100%;border-collapse:collapse;'>" +
                "<tr><td style='width:160px;font-weight:bold;vertical-align:top;color:#555;'>"
                + label + ":</td><td>" + value + "</td></tr></table>";
    }
    private static String healingBadge(boolean healed) {

        if (healed) {
            return "<span style='background:#4CAF50;" +
                    "color:white;" +
                    "padding:4px 10px;" +
                    "border-radius:5px;" +
                    "font-weight:bold;'>✅ HEALED</span>";
        }

        return "<span style='background:#E53935;" +
                "color:white;" +
                "padding:4px 10px;" +
                "border-radius:5px;" +
                "font-weight:bold;'>❌ HEALING FAILED</span>";
    }

    private static String badge(String category) {
        String color;
        switch (category == null ? "" : category.toUpperCase()) {
            case "LOCATOR_FAILURE":   color = "#e74c3c"; break;
            case "APP_CRASH":         color = "#c0392b"; break;
            case "TIMEOUT":           color = "#e67e22"; break;
            case "NETWORK_FAILURE":   color = "#8e44ad"; break;
            case "PERMISSION_POPUP":  color = "#2980b9"; break;
            case "TEST_DATA_ISSUE":   color = "#27ae60"; break;
            case "ASSERTION_FAILURE": color = "#d35400"; break;
            default:                  color = "#7f8c8d";
        }
        return "<span style='background:" + color +
                ";color:white;padding:2px 8px;border-radius:4px;" +
                "font-weight:bold;font-size:12px;'>" +
                (category == null ? "UNKNOWN" : category) + "</span>";
    }
}