package base;

import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag;
import org.apache.logging.log4j.Logger;
import utils.AppiumUtils;

import java.io.File;
import java.time.Duration;

public class AppiumServer {

    static AppiumDriverLocalService server;
   private static String serverPort;
   private static final Logger log = AppiumUtils.getLogger(AppiumServer.class);

    public static void setPort(String port) {
        serverPort = port;
    }

    /*
      Configuration for starting the server
     */
    private static void setInstance(){
        AppiumServiceBuilder builder = new AppiumServiceBuilder()
                .withAppiumJS(new File(ConfigReader.get("appium.js.path")))
                .usingDriverExecutable(new File(ConfigReader.get("node.executable.path")))
                .usingPort(Integer.parseInt(ConfigReader.get("server.port")))
                .withArgument(GeneralServerFlag.LOCAL_TIMEZONE)
                .withLogFile(new File("Appium_" + ConfigReader.get("server.port") + ".log"))
                .withArgument(GeneralServerFlag.LOG_LEVEL, ConfigReader.get("server.loglevel"))
                .withIPAddress(ConfigReader.get("server.ipaddress"))
                .withTimeout(Duration.ofSeconds(Integer.parseInt(ConfigReader.get("server.timeout"))))
                .withArgument(GeneralServerFlag.ALLOW_INSECURE, ConfigReader.get("server.allow_insecure"));

        server = AppiumDriverLocalService.buildService(builder);
    }

    private static AppiumDriverLocalService getInstance(){
        if(server == null){
            setInstance();
        }
        return server;
    }

    /*
    Starts the appium server
     */
    public static void start(){
        getInstance().start();
        System.out.println("Appium Server Started"+ server.getUrl().toString());
        log.info(server.getUrl());
        log.info(server.isRunning());
    }

    /*
    Stops the appium server
     */
    public static void stop(){
        if(server != null){
            getInstance().stop();
            log.info("Appium server stopped");
        }
    }
}