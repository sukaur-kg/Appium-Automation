//package base;
//
//import driver.DriverInitializer;
//import driver.DriverManager;
//import enums.ExecutionType;
//import io.appium.java_client.AppiumDriver;
//// import io.appium.java_client.android.AndroidDriver;
//import org.apache.logging.log4j.LogManager;
//import org.apache.logging.log4j.Logger;
//import org.openqa.selenium.JavascriptExecutor;
//import org.testng.ITestResult;
//import org.testng.annotations.*;
//import utils.functional.ExcelUtils;
//import utils.functional.ScreenshotUtils;
//
//import java.lang.reflect.Method;
//import utils.network.NetworkManager;
//import utils.network.NetworkManager;
//import utils.network.NetworkManager;
//
///**
// * Base class for all test classes.
// * Subclasses must implement initPageObjects() to wire up their page objects
// */
//public abstract class BaseTest {
//
//    protected static final Logger log = LogManager.getLogger(BaseTest.class);
//    protected ThreadLocal<String> executionType = new ThreadLocal<>();
//    private String sheetName;
//
//    @Parameters("sheetName")
//    @BeforeClass
//    public void setUp(String sheetName) {
//        this.sheetName = sheetName;
//    }
//
//    @DataProvider(name = "deviceMatrix", parallel = true)
//    public Object[][] getDevices() throws Exception {
//        String path = System.getProperty("user.dir") + ConfigReader.get("datasheet.path");
//        return ExcelUtils.getDeviceData(path, sheetName);
//    }
//
//    @BeforeMethod(alwaysRun = true)
//    public void setUp(Method method, Object[] testData) throws Exception {
//        String platform        = testData[0].toString();
//        String deviceName      = testData[1].toString();
//        String platformVersion = testData[2] != null ? testData[2].toString() : "";
//        String execType        = testData[3].toString();
//        String port            = testData[4] != null ? testData[4].toString() : "";
//        String appPackage      = testData[5] != null ? testData[5].toString() : "";
//        String appActivity     = testData[6] != null ? testData[6].toString() : "";
//        String automationName  = testData[7] != null ? testData[7].toString() : "";
//        String bundleId        = testData[8] != null ? testData[8].toString() : "";
//
//        executionType.set(execType);
//        DriverInitializer.initializeDriver(
//                platform, execType, deviceName, platformVersion,
//                port, appPackage, appActivity, automationName, bundleId
//        );
//    }
//
//    @AfterMethod(alwaysRun = true)
//    public final void tearDown(ITestResult result) {
//        AppiumDriver driver = DriverManager.getDriver();
//        try {
//            String execType = executionType.get();
//            if (driver != null && executionType != null
//                    && execType.equalsIgnoreCase(ExecutionType.BROWSERSTACK.name())) {
//                markBrowserStackSession(driver, result);
//            }
//            if (result.getStatus() == ITestResult.FAILURE) {
//                log.error("Test FAILED:", result.getMethod().getMethodName());
//                ScreenshotUtils.takeScreenshot(result.getMethod().getMethodName());
//            }
//        } catch (Exception e) {
//            log.warn("Error in tearDown:", e.getMessage());
//        } finally {
//            DriverInitializer.quitDriver();
//        }
//    }
//
//    private void markBrowserStackSession(AppiumDriver driver, ITestResult result) {
//        String status = result.getStatus() == ITestResult.SUCCESS ? "passed" : "failed";
//        String reason = result.getMethod().getMethodName();
//        try {
//            ((JavascriptExecutor) driver).executeScript(
//                    "browserstack_executor: {\"action\": \"setSessionStatus\", " +
//                            "\"arguments\": {\"status\":\"" + status + "\", " +
//                            "\"reason\": \"" + reason + "\"}}");
//            log.info("BrowserStack session marked: {}", status);
//        } catch (Exception e) {
//            log.warn("Could not mark BrowserStack session: {}", e.getMessage());
//        }
//    }
//}


package base;

import driver.DriverInitializer;
import driver.DriverManager;
import enums.ExecutionType;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver; // <-- UNCOMMENTED
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.functional.ExcelUtils;
import utils.functional.ScreenshotUtils;
import utils.network.NetworkManager;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for all test classes.
 * Subclasses must implement initPageObjects() to wire up their page objects
 */
public abstract class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);
    protected ThreadLocal<String> executionType = new ThreadLocal<>();
    private String sheetName;

    // --- FIX 1: PROTECTED FIELD DECLARED HERE FOR CartTest INHERITANCE ---
    protected NetworkManager network;

    @Parameters("sheetName")
    @BeforeClass
    public void setUp(String sheetName) {
        this.sheetName = sheetName;
    }

    @DataProvider(name = "deviceMatrix", parallel = true)
    public Object[][] getDevices() throws Exception {
        String path = System.getProperty("user.dir") + ConfigReader.get("datasheet.path");
        Object[][] allData = ExcelUtils.getDeviceData(path, sheetName);

        if (allData == null || allData.length == 0) {
            return new Object[0][0];
        }

        // Clean ghost/blank rows from Excel at the source
        List<Object[]> validRows = new ArrayList<>();
        for (Object[] row : allData) {
            if (row != null && row.length > 0 && row[0] != null && !row[0].toString().trim().isEmpty()) {
                validRows.add(row);
            }
        }
        return validRows.toArray(new Object[0][]);
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method, Object[] testData) throws Exception {
        if (testData == null || testData.length == 0) {
            log.info("Skipping driver setup for non-data-driven context method: {}", method.getName());
            return;
        }

        String platform        = testData[0].toString();
        String deviceName      = testData[1].toString();
        String platformVersion = testData[2] != null ? testData[2].toString() : "";
        String execType        = testData[3].toString();
        String port            = testData[4] != null ? testData[4].toString() : "";
        String appPackage      = testData[5] != null ? testData[5].toString() : "";
        String appActivity     = testData[6] != null ? testData[6].toString() : "";
        String automationName  = testData[7] != null ? testData[7].toString() : "";
        String bundleId        = testData[8] != null ? testData[8].toString() : "";

        executionType.set(execType);
        DriverInitializer.initializeDriver(
                platform, execType, deviceName, platformVersion,
                port, appPackage, appActivity, automationName, bundleId
        );

        // --- FIX 2: INSTANTIATE NETWORK MANAGER FOR ACTIVE ANDROID SESSION ---
        AppiumDriver baseDriver = DriverManager.getDriver();
        if (baseDriver instanceof AndroidDriver) {
            this.network = new NetworkManager((AndroidDriver) baseDriver);
        }
    }

    @AfterMethod(alwaysRun = true)
    public final void tearDown(ITestResult result) {
        AppiumDriver driver = DriverManager.getDriver();
        try {
            String execType = executionType.get();
            if (driver != null && executionType != null && execType != null
                    && execType.equalsIgnoreCase(ExecutionType.BROWSERSTACK.name())) {
                markBrowserStackSession(driver, result);
            }
            if (result.getStatus() == ITestResult.FAILURE) {
                log.error("Test FAILED: {}", result.getMethod().getMethodName());
                ScreenshotUtils.takeScreenshot(result.getMethod().getMethodName());
            }
        } catch (Exception e) {
            log.warn("Error in tearDown: {}", e.getMessage());
        } finally {
            // --- FIX 3: SAFE HARDWARE RESET AFTER EACH TEST ---
            if (network != null) {
                try {
                    network.restoreFullSignal();
                    network.enableWiFi();
                } catch (Exception ignored) {}
            }
            DriverInitializer.quitDriver();
        }
    }

    private void markBrowserStackSession(AppiumDriver driver, ITestResult result) {
        String status = result.getStatus() == ITestResult.SUCCESS ? "passed" : "failed";
        String reason = result.getMethod().getMethodName();
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "browserstack_executor: {\"action\": \"setSessionStatus\", " +
                            "\"arguments\": {\"status\":\"" + status + "\", " +
                            "\"reason\": \"" + reason + "\"}}");
            log.info("BrowserStack session marked: {}", status);
        } catch (Exception e) {
            log.warn("Could not mark BrowserStack session: {}", e.getMessage());
        }
    }
}