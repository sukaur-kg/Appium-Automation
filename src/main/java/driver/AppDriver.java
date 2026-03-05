package driver;

import base.AppiumServer;
import com.aventstack.extentreports.App;
import io.appium.java_client.AppiumDriver;
import utils.AppiumUtils;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

public class AppDriver {

    private static final ThreadLocal<AppiumDriver> driver = new ThreadLocal<>();
    private static final ThreadLocal<AppiumServer> server = new ThreadLocal<>();

    public static AppiumDriver getCurrentDriver() {
        return driver.get();
    }

    public static void setDriver(AppiumDriver drv) {
        driver.set(drv);
    }

    public static AppiumServer getAppiumServer() {
        return server.get();
    }

    public static void setAppiumServer(AppiumServer appiumServer) {
        server.set(appiumServer);
    }
}