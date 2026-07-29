//package tests;
//
//import base.BaseTest;
//import org.testng.Assert;
//import org.testng.annotations.Listeners;
//import org.testng.annotations.Test;
//import pages.ArticlesPage;
//import reporting.ExtentListener;
//import reporting.ExtentTestManager;
//import utils.performance.FirebaseUtils;
//import utils.performance.PerformanceUtils;
//
//import java.util.Map;
//
//@Listeners(ExtentListener.class)
//public class PerformanceTest extends BaseTest {
//
//
//    @Test(dataProvider = "deviceMatrix")
//    public void DetectCrash(String platform,
//                          String deviceName,
//                          String platformVersion,
//                          String executionType,
//                          String port,String appPackage,
//                          String appActivity,
//                          String automationName,
//                          String bundleId ) throws InterruptedException {
//
//        ArticlesPage articlesPage = new ArticlesPage();
//        PerformanceUtils.startTimer("product_click");
//        //articlesPage.ClickOnProduct();
//        FirebaseUtils.CrashResult crash = FirebaseUtils.checkForCrash();
//        long loginMs = PerformanceUtils.stopTimer("product_click");
//
//        String firebaseLink = FirebaseUtils.getFirebaseCrashlyticsLink();
//
//        ExtentTestManager.getTest().info("Product click: " + loginMs + "ms\n" + "Crash detected: " + crash.crashed + "\n" +
//                (crash.crashed
//                        ? "Exception: " + crash.exception + "\n" +
//                        "Location: " + crash.location + "\n" +
//                        "Firebase: " + firebaseLink + "\n"
//                        : "")
//        );
//        Map<String, Object> snap = PerformanceUtils.snapshot("product_click", crash);
//        ExtentTestManager.getTest().info(
//                "CPU: " + snap.get("cpu_pct") + "% | Memory: " + snap.get("memory_kb") + "KB"
//        );
//        Assert.assertFalse(crash.crashed, "CRASH DETECTED" + "Exception: " + crash.exception + "\n" + "Location: " + crash.location + "\n" + "Time: " + loginMs + "ms\n" + "Firebase: " + firebaseLink + "\n" + "Stack Trace:\n" + crash.stackTrace);
//    }
//}