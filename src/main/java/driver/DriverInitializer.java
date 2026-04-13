package driver;

import base.AppiumServer;
import enums.ExecutionType;
import enums.Platform;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Orchestrates driver and server creation for each test thread.
 */
public class DriverInitializer {

    private static final Logger log = LogManager.getLogger(DriverInitializer.class);
    public static void initializeDriver(String platformName,
                                        String executionTypeName,
                                        String deviceName,
                                        String platformVersion,
                                        String port,
                                        String appPackage,
                                        String appActivity,
                                        String automationName,
                                        String bundleId
    ) throws Exception {

        Platform platform = Platform.fromString(platformName);
        ExecutionType executionType = ExecutionType.fromString(executionTypeName);

        AppiumDriver driver;
        switch (executionType) {
            case LOCAL:
            case CI:
                AppiumServer server = new AppiumServer(port);
                server.start(executionTypeName);
                DriverManager.setServer(server);
                String resolvedPort = server.getResolvedPort();
                driver = DriverFactory.createLocalDriver(
                        platform, deviceName, resolvedPort,
                        appPackage, appActivity, automationName, bundleId
                );
                break;

            case BROWSERSTACK:
                driver = DriverFactory.createBrowserStackDriver(
                        platform, deviceName, platformVersion,
                        appPackage, appActivity, automationName, bundleId
                );
                break;

            default:
                throw new IllegalArgumentException("Unknown execution type:" + executionType);
        }

        DriverManager.setDriver(driver);
    }

    /**
     * Quits the driver and stops the local Appium server.
     */
    public static void quitDriver() {
        AppiumDriver driver = DriverManager.getDriver();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                LogManager.getLogger(DriverInitializer.class)
                        .warn("Error quitting driver: {}", e.getMessage());
            } finally {
                DriverManager.unloadDriver();
            }
        }

        AppiumServer server = DriverManager.getServer();
        if (server != null) {
            server.stop();
            DriverManager.unloadServer();
        }
    }
}