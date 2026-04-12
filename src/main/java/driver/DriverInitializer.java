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

    /**
     * @param port  May be null for CI / BrowserStack rows in the device matrix.
     */
    public static void initializeDriver(String platformName,
                                        String executionTypeName,
                                        String deviceName,
                                        String platformVersion,
                                        String port) throws Exception {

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
                log.info("Appium started on port {} (requested: {})", resolvedPort, port);
                driver = DriverFactory.createLocalDriver(platform, deviceName, resolvedPort);
                break;

            case BROWSERSTACK:
                log.info("Connecting to BrowserStack cloud for platform={}, device={}",
                        platform, deviceName);
                driver = DriverFactory.createBrowserStackDriver(platform, deviceName, platformVersion);
                break;

            default:
                throw new IllegalArgumentException("Unknown execution type: " + executionType);
        }

        DriverManager.setDriver(driver);
        log.info("Driver ready — platform={}, executionType={}, thread={}",
                platform, executionType, Thread.currentThread().getName());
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