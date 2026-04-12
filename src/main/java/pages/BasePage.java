package pages;

import com.fasterxml.jackson.databind.JsonNode;
import driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import utils.functional.JSONUtils;

public class BasePage {

    protected JsonNode locators;

    public BasePage() {
        if (DriverManager.getDriver() instanceof AndroidDriver) {
            locators = JSONUtils.load("locators/android_locators.json");
        } else {
            locators = JSONUtils.load("locators/ios_locators.json");
        }
    }
}