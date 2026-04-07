package base;

import driver.DriverManager;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;

import java.io.File;
import java.time.Duration;

public class AppiumServer {

    private AppiumDriverLocalService server;
    private final String port;

    public AppiumServer(String port) {
        this.port = port;
    }

    /*
    Starting the appium server on the port passing through testng.xml file
     */
    public void start(String executionType) {
        System.out.println("Starting Appium on port: " + port);
        File logDir = new File("logs/appium");
        if (!logDir.exists()) {
            logDir.mkdirs();
        }
        if (server != null && server.isRunning()) {
            return;
        }
//        String env = ConfigReader.get("execution.env");
//        System.out.println("Starting Appium in environment: " + env);
      AppiumServiceBuilder builder = new AppiumServiceBuilder().withArgument(GeneralServerFlag.LOG_LEVEL, ConfigReader.get("server.loglevel")).withTimeout(Duration.ofSeconds(Integer.parseInt(ConfigReader.get("server.timeout")))).withArgument(GeneralServerFlag.SESSION_OVERRIDE).withArgument(GeneralServerFlag.ALLOW_INSECURE, ConfigReader.get("server.allow_insecure"));
//
//        if (env.equalsIgnoreCase("local")) {
//            builder.withAppiumJS(new File(ConfigReader.get("appium.js.path"))).usingDriverExecutable(new File(ConfigReader.get("node.executable.path"))).usingPort(Integer.parseInt(port)).withLogFile(new File(logDir, "Appium_" + port + ".log"));
//
//        } else if (env.equalsIgnoreCase("ci")) {
//            builder.usingAnyFreePort()
//                    .withLogFile(new File("logs/appium/Appium_CI.log"));
//        }
        if(executionType.equalsIgnoreCase("local")) {
            builder.withAppiumJS(new File(ConfigReader.get("appium.js.path"))).usingDriverExecutable(new File(ConfigReader.get("node.executable.path"))).usingPort(Integer.parseInt(port)).withLogFile(new File(logDir, "Appium_" + port + ".log"));
        }
        else {
            builder.usingAnyFreePort()
                    .withLogFile(new File("logs/appium/Appium_CI.log"));
        }
        server = AppiumDriverLocalService.buildService(builder);
        server.start();
        DriverManager.setServer(this); // store in ThreadLocal
    }

    public void stop() {
        if (server != null && server.isRunning()) {
            server.stop();
        }
    }
}