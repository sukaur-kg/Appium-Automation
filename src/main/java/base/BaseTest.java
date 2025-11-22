package base;

import driver.AppDriver;
import driver.AppFactory;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.IOException;

public class BaseTest {

    @BeforeClass(alwaysRun = true)
    @Parameters({"platform", "port"})
    public void setup(String platform, String port) throws Exception {
        if(platform.startsWith("bs")){
            AppDriver.setDriver(AppFactory.createDriver(platform, port));
        }
        AppiumServer.setPort(port);
        AppiumServer.start();
        AppDriver.setDriver(AppFactory.createDriver(platform, port));
    }

    @AfterMethod(alwaysRun = true)
    public void captureScreenshotIfFailed(ITestResult result) throws IOException {
        if (result.getStatus() == ITestResult.FAILURE) {
            Utils.getScreenshot(result.getMethod().getMethodName());
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {

        if (AppDriver.getCurrentDriver()!= null) {
            AppDriver.getCurrentDriver().quit();
        }
        AppiumServer.stop();
    }
}