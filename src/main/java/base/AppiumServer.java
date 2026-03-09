package base;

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

    public void start() {
        System.out.println("Starting Appium on port: " + port);
//        AppiumServiceBuilder builder = new AppiumServiceBuilder()
//                .withAppiumJS(new File(ConfigReader.get("appium.js.path")))
//                .usingDriverExecutable(new File(ConfigReader.get("node.executable.path")))
//                .usingPort(Integer.parseInt(port))
//                .withLogFile(new File("Appium_" + port + ".log"))
//                .withArgument(GeneralServerFlag.LOG_LEVEL,
//                        ConfigReader.get("server.loglevel"))
//                .withTimeout(Duration.ofSeconds(
//                        Integer.parseInt(ConfigReader.get("server.timeout")))).withArgument(GeneralServerFlag.SESSION_OVERRIDE)
//                .withArgument(GeneralServerFlag.ALLOW_INSECURE,
//                        ConfigReader.get("server.allow_insecure"));


        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .usingAnyFreePort()   // CI friendly
                .withArgument(GeneralServerFlag.LOG_LEVEL,
                        ConfigReader.get("server.loglevel"))
                .withTimeout(Duration.ofSeconds(
                        Integer.parseInt(ConfigReader.get("server.timeout"))))
                .withArgument(GeneralServerFlag.SESSION_OVERRIDE)
                .withArgument(GeneralServerFlag.ALLOW_INSECURE,
                        ConfigReader.get("server.allow_insecure"));

        server = AppiumDriverLocalService.buildService(builder);
        server.start();
    }

    public void stop() {
        if (server != null && server.isRunning()) {
            server.stop();
        }
    }
}