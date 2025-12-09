package driver;

import base.ConfigReader;
import utils.AppiumUtils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.net.URL;

public class AppFactory {

    static AppiumDriver driver;
    private static final Logger log = AppiumUtils.getLogger(AppFactory.class);

    public static AppiumDriver createDriver(String platform, String port) throws MalformedURLException {
        AppiumDriver driver;

        String serverUrl = "http://127.0.0.1:" + port + "/";

        if (platform.equalsIgnoreCase("android")) {
            UiAutomator2Options options = new UiAutomator2Options();
            options.setAutomationName(ConfigReader.get("android.automationName"))
                    .setDeviceName(ConfigReader.get("android.deviceName"))
                    .setAppPackage(ConfigReader.get("android.appPackage"))
                    .setAppActivity(ConfigReader.get("android.appActivity"));

            driver = new AndroidDriver(new URL(serverUrl), options);
            log.info("Android Driver started → " + serverUrl);
            return driver;
        } else if (platform.equalsIgnoreCase("ios")) {

            XCUITestOptions options = new XCUITestOptions();
            options.setAutomationName(ConfigReader.get("ios.automationName"))
                    .setDeviceName(ConfigReader.get("ios.deviceName"))
                    .setBundleId(ConfigReader.get("ios.bundleId"));

            driver = new IOSDriver(new URL(serverUrl), options);
            log.info("iOS Driver started → " + serverUrl);
            return driver;
        }

        throw new RuntimeException("Invalid platform: " + platform);
    }
}