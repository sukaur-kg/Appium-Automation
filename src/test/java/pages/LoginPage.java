package pages;

import base.Utils;
import com.fasterxml.jackson.databind.JsonNode;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    By userName;
    By loginButton;
    private WebDriver driver;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        JsonNode locators;

        if (driver instanceof io.appium.java_client.android.AndroidDriver) {
            locators = Utils.load("locators/android_locators.json");
        } else {
            locators = Utils.load("locators/ios_locators.json");
        }

        userName = Utils.getLocator(locators, "userName");
        loginButton = Utils.getLocator(locators, "loginButton");
    }

    public void loginToApp() {
        click(userName);
        click(loginButton);
    }
}