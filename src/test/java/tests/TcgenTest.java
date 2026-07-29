package tests;

import ai.tcgen.TestCase;
import ai.tcgen.TestCaseExporter;
import ai.tcgen.TestCaseGenerator;
import base.BaseTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.LoginPage;
import reporting.ExtentListener;

import java.util.List;

@Listeners(ExtentListener.class)
public class TcgenTest extends BaseTest {

    @Test(dataProvider = "deviceMatrix")
    public void generateTestCases(String platform,
                                  String deviceName,
                                  String platformVersion,
                                  String executionType,
                                  String port,
                                  String appPackage,
                                  String appActivity,
                                  String automationName,
                                  String bundleId) throws Exception {

        log.info("AI Test Case Generator Started");
//        log.info("[TCGen] Generating test cases for Login Screen...");
//        List<TestCase> loginTcs =
//                TestCaseGenerator.generateForCurrentScreen("Login Screen");
//        TestCaseExporter.exportAll(loginTcs, "Login_Screen");
//        printSummary("Login Screen", loginTcs);
        LoginPage loginPage = new LoginPage();
        loginPage.loginToApp();
        Thread.sleep(5000);

        log.info("[TCGen] Generating test cases for Products Screen...");
        List<TestCase> productsTcs = TestCaseGenerator.generateForCurrentScreen("Products Screen");
        TestCaseExporter.exportAll(productsTcs, "Products_Screen");
        printSummary("Products Screen", productsTcs);;
        log.info("=== AI Test Case Generator Complete ===");
        log.info("Output files saved to: {}/test_cases/",
                System.getProperty("user.dir"));
    }

    private void printSummary(String screen, List<TestCase> tcs) {
        log.info("── {} ─────────────────────────", screen);
        log.info("   Total generated : {}", tcs.size());

        long high = tcs.stream().filter(t -> "HIGH".equals(t.getPriority())).count();
        long med  = tcs.stream().filter(t -> "MEDIUM".equals(t.getPriority())).count();
        long low  = tcs.stream().filter(t -> "LOW".equals(t.getPriority())).count();
        long pos  = tcs.stream().filter(t -> "POSITIVE".equals(t.getCategory())).count();
        long neg  = tcs.stream().filter(t -> "NEGATIVE".equals(t.getCategory())).count();
        long edge = tcs.stream().filter(t -> "EDGE_CASE".equals(t.getCategory())).count();
        long acc  = tcs.stream().filter(t -> "ACCESSIBILITY".equals(t.getCategory())).count();

        log.info("   Priority → HIGH:{} MED:{} LOW:{}", high, med, low);
        log.info("   Category → POS:{} NEG:{} EDGE:{} ACC:{}", pos, neg, edge, acc);

        tcs.forEach(tc -> log.info("   {} [{}][{}] {}",
                tc.getId(), tc.getCategory(), tc.getPriority(), tc.getTitle()));
    }
}