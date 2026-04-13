package base;

import driver.DriverInitializer;
import driver.DriverManager;
import enums.ExecutionType;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.functional.ExcelUtils;
import utils.functional.ScreenshotUtils;

import java.lang.reflect.Method;

/**
 * Base class for all test classes.
 * Subclasses must implement initPageObjects() to wire up their page objects
 */
public abstract class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);
    protected ThreadLocal<String> executionType = new ThreadLocal<>();
    private String sheetName;

    @Parameters("sheetName")
    @BeforeClass
    public void setUp(String sheetName) {
        this.sheetName = sheetName;
    }

    @DataProvider(name = "deviceMatrix", parallel = true)
    public Object[][] getDevices() throws Exception {
        String path = System.getProperty("user.dir") + ConfigReader.get("datasheet.path");
        return ExcelUtils.getDeviceData(path, sheetName);
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method, Object[] testData) throws Exception {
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
    }

    @AfterMethod(alwaysRun = true)
    public final void tearDown(ITestResult result) {
        AppiumDriver driver = DriverManager.getDriver();
        try {
            String execType = executionType.get();
            if (driver != null && executionType != null
                    && execType.equalsIgnoreCase(ExecutionType.BROWSERSTACK.name())) {
                markBrowserStackSession(driver, result);
            }
            if (result.getStatus() == ITestResult.FAILURE) {
                log.error("Test FAILED:", result.getMethod().getMethodName());
                ScreenshotUtils.takeScreenshot(result.getMethod().getMethodName());
            }
        } catch (Exception e) {
            log.warn("Error in tearDown:", e.getMessage());
        } finally {
            DriverInitializer.quitDriver();
        }
    }


//    private void resetAppState(String platform) {
//
//        if (!platform.equalsIgnoreCase("android")) return;
//        try {
//            String appPackage = ConfigReader.get("android.appPackage");
//            AndroidDriver android = (AndroidDriver) DriverManager.getDriver();
//            android.terminateApp(appPackage);
//            android.activateApp(appPackage);
//            log.debug("App reset: terminated and relaunched {}", appPackage);
//        } catch (Exception e) {
//            log.warn("App reset skipped — {}", e.getMessage());
//        }
//    }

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