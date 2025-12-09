package base;

import driver.AppDriver;
import driver.AppFactory;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.AppiumUtils;
import java.io.IOException;

public class BaseTest {

    @BeforeClass(alwaysRun = true)
    @Parameters({"platform", "port"})
    public void setup(String platform, String port) throws Exception {
        AppiumServer server = new AppiumServer(); // Not static
        server.setPort(port);
        server.start();
        AppDriver.setDriver(AppFactory.createDriver(platform, port));
        AppDriver.setAppiumServer(server);
    }

    @AfterMethod(alwaysRun = true)
    public void captureScreenshotIfFailed(ITestResult result) throws IOException {
        if (result.getStatus() == ITestResult.FAILURE) {
            AppiumUtils.getScreenshot(result.getMethod().getMethodName());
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