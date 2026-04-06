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

    public static void initializeDriver(String platformName, String executionTypeName,
                                        String deviceName, String port) throws Exception {

        Platform platform = Platform.fromString(platformName);
        ExecutionType executionType = ExecutionType.fromString(executionTypeName);

        AppiumDriver driver;

        switch (executionType) {
            case LOCAL:
                AppiumServer server = new AppiumServer(port);
                server.start();
                DriverManager.setServer(server); // FIX: was missing in original
                driver = DriverFactory.createLocalDriver(platform, deviceName, port);
                break;

            case BROWSERSTACK:
                log.info("Connecting to BrowserStack cloud");
                driver = DriverFactory.createBrowserStackDriver(platform);
                break;

            default:
                throw new IllegalArgumentException("Unknown execution type: " + executionType);
        }

        DriverManager.setDriver(driver);
        log.info("Driver initialised — platform={}, executionType={}", platform, executionType);
    }

    /**
     * Quits the driver and stops the local Appium server, then clears both
     * ThreadLocal slots so no state leaks to the next test on this thread.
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