package base;

import driver.DriverManager;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;

import java.io.File;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Wraps AppiumDriverLocalService startup/shutdown.
 */
public class AppiumServer {

    private AppiumDriverLocalService server;
    private final String port;

    public AppiumServer(String port) {
        this.port = port;
    }

    public void start(String executionType) {
        if (server != null && server.isRunning()) {
            return;
        }

        File logDir = new File("logs/appium");
        if (!logDir.exists()) {
            logDir.mkdirs();
        }

        // --- DYNAMIC ENVIRONMENT VARIABLE INJECTION FOR MACOS / INTELLIJ ---
        String userHome = System.getProperty("user.home");
        String defaultAndroidPath = userHome + "/Library/Android/sdk";

        String androidHome = System.getenv("ANDROID_HOME") != null
                ? System.getenv("ANDROID_HOME")
                : defaultAndroidPath;

        Map<String, String> env = new HashMap<>(System.getenv());
        env.put("ANDROID_HOME", androidHome);
        env.put("ANDROID_SDK_ROOT", androidHome);

        // Ensure platform-tools and emulator paths are appended to the process PATH
        String currentPath = env.getOrDefault("PATH", "");
        env.put("PATH", currentPath + ":" + androidHome + "/platform-tools:" + androidHome + "/emulator");
        // -------------------------------------------------------------------

        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withEnvironment(env) // Injects the environment map directly into the Appium process
                .withArgument(GeneralServerFlag.LOG_LEVEL,     ConfigReader.get("server.loglevel"))
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, ConfigReader.get("server.allow_insecure"))
                .withTimeout(Duration.ofSeconds(
                        Long.parseLong(ConfigReader.get("server.timeout"))));

        if (executionType.equalsIgnoreCase("local")) {
            builder.withAppiumJS(new File(ConfigReader.get("appium.js.path")))
                    .usingDriverExecutable(new File(ConfigReader.get("node.executable.path")));

            if (port != null) {
                builder.usingPort(Integer.parseInt(port))
                        .withLogFile(new File(logDir, "Appium_" + port + ".log"));
            } else {
                builder.usingAnyFreePort()
                        .withLogFile(new File(logDir, "Appium_auto.log"));
            }
        } else {
            builder.usingAnyFreePort()
                    .withLogFile(new File("logs/appium/Appium_CI.log"));
        }

        server = AppiumDriverLocalService.buildService(builder);
        server.start();

        System.out.println("Appium server started at: " + server.getUrl());
        DriverManager.setServer(this);
    }

    public URL getUrl() {
        return server.getUrl();
    }

    public String getResolvedPort() {
        return String.valueOf(server.getUrl().getPort());
    }

    public void stop() {
        if (server != null && server.isRunning()) {
            server.stop();
        }
    }
}