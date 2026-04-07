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
import utils.ScreenshotUtils;

public abstract class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);
    protected String executionType;

    @BeforeMethod(alwaysRun = true)
    @Parameters({"platform", "executionType", "deviceName", "port"})
    public final void setUp(
            String platform,
            @Optional String executionType,
            @Optional String deviceName,
            @Optional String port) throws Exception {

        this.executionType = executionType;
        DriverInitializer.initializeDriver(platform, executionType, deviceName, port);
        log.info("Driver ready — thread={}, platform={}, device={}",
                Thread.currentThread().getName(), platform, deviceName);
        if (executionType.equalsIgnoreCase(ExecutionType.LOCAL.name())) {
            resetAppState(platform);
        }
        initPageObjects();
    }

    @AfterMethod(alwaysRun = true)
    public final void tearDown(ITestResult result) {

        AppiumDriver driver = DriverManager.getDriver();
        try {
            if (driver != null && executionType.equalsIgnoreCase("browserstack")) {
                String status = result.getStatus() == ITestResult.SUCCESS ? "passed" : "failed";
                ((JavascriptExecutor) driver).executeScript(
                        "browserstack_executor: {\"action\": \"setSessionStatus\", " +
                                "\"arguments\": {\"status\":\"" + status + "\", " +
                                "\"reason\": \"" + result.getMethod().getMethodName() + "\"}}"
                );
                log.info("BrowserStack status set to: {}", status);
            }

            if (result.getStatus() == ITestResult.FAILURE) {
                log.error("Test FAILED: {}", result.getMethod().getMethodName());
                ScreenshotUtils.takeScreenshot(result.getMethod().getMethodName());
            }

        } catch (Exception e) {
            log.warn("Error setting BrowserStack status: {}", e.getMessage());
        } finally {
            DriverInitializer.quitDriver();
        }
    }

    /**
     * Override this in every test class to instantiate page objects.
     * The driver is guaranteed to be ready when this is called.
     */
    protected abstract void initPageObjects();

    private void resetAppState(String platform) {
        if (!platform.equalsIgnoreCase("android")) return;
        try {
            String appPackage = ConfigReader.get("android.appPackage");
            AndroidDriver android = (AndroidDriver) DriverManager.getDriver();
            android.terminateApp(appPackage);
            android.activateApp(appPackage);
            log.debug("App reset: terminated and relaunched {}", appPackage);
        } catch (Exception e) {
            log.warn("App reset skipped — {}", e.getMessage());
        }
    }
}