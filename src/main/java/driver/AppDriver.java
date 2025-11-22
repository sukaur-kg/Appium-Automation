package driver;

import base.Utils;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

public class AppDriver {

    //whyam I creating this file is beacuse I want to share my driver across the framework
        private static final ThreadLocal<WebDriver> driver = new ThreadLocal<WebDriver>();
        private static final Logger log = Utils.getLogger(AppDriver.class);
        private static AppDriver instance = null;//private instance of the class singleton pattern

        private AppDriver(){

        }

        public static AppDriver getInstance(){
            if(instance==null){
                instance = new AppDriver();
            }
            return instance;
        }

        public WebDriver getDriver(){
            return driver.get();
        }

        public static WebDriver getCurrentDriver(){
            return getInstance().getDriver();
        }

        public static void setDriver(WebDriver Driver){
            driver.set(Driver);
            log.info("Driver has been set");
        }
    }