package pages;

import driver.AppDriver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    By userName;
    private WebDriver driver;

    public LoginPage(WebDriver driver) {
        this.driver = driver;

        if (driver instanceof AndroidDriver) {
            userName = AppiumBy.xpath("//android.widget.TextView[@text=\"standard_user\"]");
        }
        else if (driver instanceof IOSDriver) {
            userName = AppiumBy.xpath("//XCUIElementTypeOther[@name=\"test-standard_user\"]");
        }
    }

    public By loginButton = AppiumBy.accessibilityId("test-LOGIN");

    public void loginToApp(){
     click(userName);
     click(loginButton);
    }
}