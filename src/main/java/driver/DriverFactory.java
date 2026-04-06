package driver;

import base.ConfigReader;
import enums.Platform;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URL;

/**
 * Builds AppiumDriver instances for local and BrowserStack execution.
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    public static AppiumDriver createLocalDriver(Platform platform,
                                                 String deviceName,
                                                 String port) throws Exception {
        String serverUrl = "http://127.0.0.1:" + port;
        log.info("Creating LOCAL driver — platform={}, device={}, port={}",
                platform, deviceName, port);

        switch (platform) {
            case ANDROID:
                UiAutomator2Options androidOptions = new UiAutomator2Options();
                androidOptions
                        .setAutomationName(ConfigReader.get("android.automationName"))
                        .setDeviceName(deviceName)
                        .setAppPackage(ConfigReader.get("android.appPackage"))
                        .setAppActivity(ConfigReader.get("android.appActivity"))
                        .setSystemPort(Integer.parseInt(port) + 1000);
                return new AndroidDriver(new URL(serverUrl), androidOptions);

            case IOS:
                XCUITestOptions iosOptions = new XCUITestOptions();
                iosOptions
                        .setAutomationName(ConfigReader.get("ios.automationName"))
                        .setDeviceName(deviceName)
                        .setBundleId(ConfigReader.get("ios.bundleId"));
                return new IOSDriver(new URL(serverUrl), iosOptions);

            default:
                throw new IllegalArgumentException("Unsupported platform: " + platform);
        }
    }

    public static AppiumDriver createBrowserStackDriver(Platform platform) throws Exception {
        String username = ConfigReader.getOrThrow("bs.username");
        String accessKey = ConfigReader.getOrThrow("bs.accesskey");
        String hubUrl = "https://" + username + ":" + accessKey
                + "@hub-cloud.browserstack.com/wd/hub";
        log.info("Creating BROWSERSTACK driver — platform={}", platform);

        switch (platform) {
            case ANDROID:
                UiAutomator2Options androidOptions = new UiAutomator2Options();
                androidOptions.setPlatformName("Android");
                androidOptions.setDeviceName(ConfigReader.get("bs.android.device"));
                androidOptions.setPlatformVersion(ConfigReader.get("bs.android.version"));
                androidOptions.setApp(ConfigReader.get("bs.android.app"));
                androidOptions.setCapability("project", "Mobile Framework");
                androidOptions.setCapability("build", "Build 1");
                androidOptions.setCapability("name", "Android Test");
                return new AndroidDriver(new URL(hubUrl), androidOptions);

            case IOS:
                XCUITestOptions iosOptions = new XCUITestOptions();
                iosOptions.setPlatformName("iOS");
                iosOptions.setDeviceName(ConfigReader.get("bs.ios.device"));
                iosOptions.setPlatformVersion(ConfigReader.get("bs.ios.version"));
                iosOptions.setApp(ConfigReader.get("bs.ios.app"));
                iosOptions.setCapability("project", "Mobile Framework");
                iosOptions.setCapability("build", "Build 1");
                iosOptions.setCapability("name", "iOS Test");
                return new IOSDriver(new URL(hubUrl), iosOptions);

            default:
                throw new IllegalArgumentException("Unsupported platform: " + platform);
        }
    }
}