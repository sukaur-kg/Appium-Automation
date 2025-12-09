package driver;

import base.AppiumServer;
import utils.AppiumUtils;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

public class AppDriver {

    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static final ThreadLocal<AppiumServer> server = new ThreadLocal<>();

    public static WebDriver getCurrentDriver() {
        return driver.get();
    }

    public static void setDriver(WebDriver Driver) {
        driver.set(Driver);
    }

    public static AppiumServer getAppiumServer() {
        return server.get();
    }

    public static void setAppiumServer(AppiumServer appiumServer) {
        server.set(appiumServer);
    }
}