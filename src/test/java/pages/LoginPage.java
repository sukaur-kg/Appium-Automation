package pages;

import utils.WebUtils;
import utils.AppiumUtils;
import com.fasterxml.jackson.databind.JsonNode;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends WebUtils {

    By userName;
    By loginButton;
    private WebDriver driver;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        JsonNode locators;

        if (driver instanceof io.appium.java_client.android.AndroidDriver) {
            locators = AppiumUtils.load("locators/android_locators.json");
        } else {
            locators = AppiumUtils.load("locators/ios_locators.json");
        }

        userName = AppiumUtils.getLocator(locators, "userName");
        loginButton = AppiumUtils.getLocator(locators, "loginButton");
    }

    /*
    Login to the application
     */
    public void loginToApp() {
        click(userName);
        click(loginButton);
    }
}