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
 * Builds AppiumDriver instances for local/CI and BrowserStack execution.
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    /**
     * Creates a driver for LOCAL or CI execution.
     */
    public static AppiumDriver createLocalDriver(Platform platform,
                                                 String deviceName,
                                                 String port) throws Exception {
        String serverUrl = "http://127.0.0.1:" + port;
        log.info("Creating local driver — platform={}, device={}, url={}", platform, deviceName, serverUrl);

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


    /**
     * Creates a driver for BrowserStack cloud execution
     */
    public static AppiumDriver createBrowserStackDriver(Platform platform,
                                                        String deviceName,
                                                        String platformVersion) throws Exception {

        String username  = ConfigReader.getOrThrow("bs.username");
        String accessKey = ConfigReader.getOrThrow("bs.accesskey");
        String hubUrl    = "https://" + username + ":" + accessKey + "@hub-cloud.browserstack.com/wd/hub";

        log.info("Creating BROWSERSTACK driver — platform={}, device={}, version={}",
                platform, deviceName, platformVersion);

        switch (platform) {
            case ANDROID:
                UiAutomator2Options androidOptions = new UiAutomator2Options();
                androidOptions.setPlatformName("Android");
                androidOptions.setDeviceName(deviceName);
                androidOptions.setPlatformVersion(platformVersion);
                androidOptions.setApp(ConfigReader.get("bs.android.app"));
                androidOptions.setCapability("project", ConfigReader.get("bs.project"));
                androidOptions.setCapability("build",   ConfigReader.get("bs.build"));
                androidOptions.setCapability("name",    "Android Test - " + deviceName);
                return new AndroidDriver(new URL(hubUrl), androidOptions);

            case IOS:
                XCUITestOptions iosOptions = new XCUITestOptions();
                iosOptions.setPlatformName("iOS");
                iosOptions.setDeviceName(deviceName);
                iosOptions.setPlatformVersion(platformVersion);
                iosOptions.setApp(ConfigReader.get("bs.ios.app"));
                iosOptions.setCapability("project", ConfigReader.get("bs.project"));
                iosOptions.setCapability("build",   ConfigReader.get("bs.build"));
                iosOptions.setCapability("name",    "iOS Test - " + deviceName);
                return new IOSDriver(new URL(hubUrl), iosOptions);

            default:
                throw new IllegalArgumentException("Unsupported platform: " + platform);
        }
    }
}