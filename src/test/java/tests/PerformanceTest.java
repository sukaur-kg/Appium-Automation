package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.ArticlesPage;
import reporting.ExtentListener;
import reporting.ExtentTestManager;
import utils.Performance.FirebaseUtils;
import utils.Performance.PerformanceUtils;

import java.util.Map;

@Listeners(ExtentListener.class)
public class PerformanceTest extends BaseTest {

    ArticlesPage articlesPage;

    @Override
    protected void initPageObjects() {
        articlesPage = new ArticlesPage();
    }

    @Test
    public void DetectCrash() throws InterruptedException {
        PerformanceUtils.startTimer("product_click");
        articlesPage.ClickOnProduct();
        FirebaseUtils.CrashResult crash = FirebaseUtils.checkForCrash();
        long loginMs = PerformanceUtils.stopTimer("product_click");
        String firebaseLink = FirebaseUtils.getFirebaseCrashlyticsLink();
        ExtentTestManager.getTest().info("Product click: " + loginMs + "ms\n" + "Crash detected: " + crash.crashed + "\n" +
                (crash.crashed
                        ? "Exception: " + crash.exception + "\n" +
                        "Location: " + crash.location + "\n" +
                        "Firebase: " + firebaseLink + "\n"
                        : "")
        );
        Map<String, Object> snap = PerformanceUtils.snapshot("product_click", crash);
        ExtentTestManager.getTest().info(
                "CPU: " + snap.get("cpu_pct") + "% | Memory: " + snap.get("memory_kb") + "KB"
        );
        Assert.assertFalse(crash.crashed, "CRASH DETECTED\n" + "Exception: " + crash.exception + "\n" + "Location: " + crash.location + "\n" + "Time: " + loginMs + "ms\n" + "Firebase: " + firebaseLink + "\n" + "Stack Trace:\n" + crash.stackTrace);
    }
}