package driver;

import base.AppiumServer;
import io.appium.java_client.AppiumDriver;

public class DriverManager {

    private static final ThreadLocal<AppiumDriver> driver = new ThreadLocal<>();
    private static final ThreadLocal<AppiumServer> server = new ThreadLocal<>();

    public static AppiumDriver getDriver() {
        return driver.get();
    }

    public static void setDriver(AppiumDriver drv) {
        driver.set(drv);
    }

    public static void unloadDriver() {
        driver.remove();
    }

    public static AppiumServer getServer() {
        return server.get();
    }

    public static void setServer(AppiumServer appiumServer) {
        server.set(appiumServer);
    }

    public static void unloadServer() {
        server.remove();
    }

}