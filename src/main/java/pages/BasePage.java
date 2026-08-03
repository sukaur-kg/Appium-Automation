//package pages;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import driver.DriverManager;
//import io.appium.java_client.android.AndroidDriver;
//import org.openqa.selenium.By;
//import org.openqa.selenium.WebElement;
//
//import utils.functional.JSONUtils;
//
//public class BasePage {
//
//    protected JsonNode locators;
//    protected String   locatorFile;
//
//    public BasePage() {
//        if (DriverManager.getDriver() instanceof AndroidDriver) {
//            locatorFile = "locators/android_locators.json";
//        } else {
//            locatorFile = "locators/ios_locators.json";
//        }
//        locators = JSONUtils.loadWithHealedOverrides(locatorFile);
//    }
//
////    /**
////     * Find element with AI healing.
////     * If the element is not found, registers the failure in LocatorFailureTracker
////     * so ExtentListener can trigger FailureAnalysisEngine + AIHealingEngine.
////     */
////    protected WebElement findWithAIHealing(String key, String hint) {
////        try {
////            return JSONUtils.getElementWithAIHealing(locators, key, hint, locatorFile);
////        } catch (Exception e) {
////            By failedBy = extractBy(key);
////            LocatorFailureTracker.set(key, failedBy, hint, locatorFile);
////            throw e;
////        }
////    }
//
//
//    /**
//     * Reconstruct the Selenium By from the locator JSON so AIHealingEngine
//     * receives it in the same shape it expects.
//     */
//    private By extractBy(String key) {
//        try {
//            return JSONUtils.getLocator(locators, key);
//        } catch (Exception e) {
//            return By.xpath("unknown-locator-for-key:" + key);
//        }
//    }
//}


package pages;

import com.fasterxml.jackson.databind.JsonNode;
import driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

import utils.functional.JSONUtils;

public class BasePage {

    protected JsonNode locators;
    protected String   locatorFile;

    public BasePage() {
        if (DriverManager.getDriver() instanceof AndroidDriver) {
            locatorFile = "locators/android_locators.json";
        } else {
            locatorFile = "locators/ios_locators.json";
        }
        locators = JSONUtils.loadWithHealedOverrides(locatorFile);
    }

    /**
     * Reconstruct the Selenium By from the locator JSON so AIHealingEngine
     * receives it in the same shape it expects.
     */
    protected By extractBy(String key) {
        try {
            return JSONUtils.getLocator(locators, key);
        } catch (Exception e) {
            return By.xpath("unknown-locator-for-key:" + key);
        }
    }
}

