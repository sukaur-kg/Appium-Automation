package base;

import driver.AppDriver;
import driver.AppFactory;
import io.appium.java_client.AppiumDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.AppiumUtils;
import utils.FirebaseUtils;

import java.io.IOException;

public class BaseTest {


    @BeforeSuite
    public void setUpSuite() {
        FirebaseUtils.initFirebase();
    }

    @BeforeMethod(alwaysRun = true)
    @Parameters({"platform","deviceName","port"})
    public void setup(String platform,String deviceName,String port) throws Exception {
       AppiumServer server = new AppiumServer(port); // Not static
        server.start();
        AppDriver.setAppiumServer(server);

        AppiumDriver driver =  AppFactory.createDriver(platform, deviceName, port);
        AppDriver.setDriver(driver);
        System.out.println(
                "THREAD=" + Thread.currentThread().getId() +
                        " PLATFORM=" + platform +
                        " DEVICE=" + deviceName +
                        " PORT=" + port);
    }



    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) throws IOException {

        if (result.getStatus() == ITestResult.FAILURE) {
            AppiumUtils.getScreenshot(result.getMethod().getMethodName());
        }

        if (AppDriver.getCurrentDriver() != null) {
            AppDriver.getCurrentDriver().quit();
        }

        if (AppDriver.getAppiumServer() != null) {
            AppDriver.getAppiumServer().stop();
        }
    }

}