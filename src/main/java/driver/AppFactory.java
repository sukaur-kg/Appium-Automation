package driver;

import base.ConfigReader;
import base.Utils;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.MutableCapabilities;

import java.net.MalformedURLException;
import java.net.URL;

public class AppFactory {

    static AppiumDriver driver;
    private static final Logger log = Utils.getLogger(AppFactory.class);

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
        }

        else if (platform.equalsIgnoreCase("ios")) {

            XCUITestOptions options = new XCUITestOptions();
            options.setAutomationName(ConfigReader.get("ios.automationName"))
                    .setDeviceName(ConfigReader.get("ios.deviceName"))
                    .setBundleId(ConfigReader.get("ios.bundleId"));

            driver = new IOSDriver(new URL(serverUrl), options);
            log.info("iOS Driver started → " + serverUrl);
            return driver;
        }

//        else if(platform.equalsIgnoreCase("bs-android")) {
//
//            MutableCapabilities caps = new MutableCapabilities();
//
//            caps.setCapability("platformName", "android");
//            caps.setCapability("deviceName", "Google Pixel 7");
//            caps.setCapability("os_version", "13.0");
//            caps.setCapability("app", "bs://abcd1234efgh5678"); // from upload
//            caps.setCapability("browserstack.user", ConfigReader.get("bs.username"));
//            caps.setCapability("browserstack.key", ConfigReader.get("bs.accesskey"));
//
//            URL url = new URL("http://hub.browserstack.com/wd/hub");
//
//            driver = new AndroidDriver(url, caps);
//            return driver;
//        }
//        else if(platform.equalsIgnoreCase("bs-ios")) {
//
//            MutableCapabilities caps = new MutableCapabilities();
//            caps.setCapability("platformName", "ios");
//            caps.setCapability("deviceName", "iPhone 14");
//            caps.setCapability("os_version", "16");
//            caps.setCapability("app", "bs://abcd1234efgh5678");
//            caps.setCapability("browserstack.user", ConfigReader.get("bs.username"));
//            caps.setCapability("browserstack.key", ConfigReader.get("bs.accesskey"));
//
//            URL url = new URL("http://hub.browserstack.com/wd/hub");
//
//            driver = new IOSDriver(url, caps);
//            return driver;
//        }

        throw new RuntimeException("Invalid platform: " + platform);
    }
}

//    private static void android_launchApp() throws MalformedURLException {
//        UiAutomator2Options options = new UiAutomator2Options();
//        options.setAutomationName(ConfigReader.get("android.automationName"))
//                .setDeviceName(ConfigReader.get("android.deviceName"))
//                .setAppPackage(ConfigReader.get("android.appPackage"))
//                .setAppActivity((ConfigReader.get("android.appActivity")));
//        String serverUrl = ConfigReader.get("appium.server.url");
//        driver = new AndroidDriver(new URL(serverUrl), options);
//        log.info("Android Driver started → " + serverUrl);
//        return driver;
//    }
//
//    private static void ios_launchApp() throws MalformedURLException, MalformedURLException {
//        XCUITestOptions options = new XCUITestOptions();
//        options.setDeviceName(ConfigReader.get("ios.deviceName"))
//                .setBundleId(ConfigReader.get("ios.bundleId"));
//        String serverUrl = ConfigReader.get("appium.server.url");
//        driver = new IOSDriver(new URL(serverUrl), options);
//        AppDriver.setDriver(driver);
//        log.info("ios driver started");
//    }
//
//    public  static void launchApp() throws MalformedURLException {
//        if(AppData.platform.equals("ios")){
//            AppFactory.ios_launchApp();
//        }
//        else if(AppData.platform.equals("android")){
//            AppFactory.android_launchApp();
//        }
//    }
