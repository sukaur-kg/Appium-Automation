package pages;

import org.testng.Assert;
import utils.FirebaseUtils;
import utils.WebUtils;
import utils.AppiumUtils;
import com.fasterxml.jackson.databind.JsonNode;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends WebUtils {

    By userName;
    By loginButton;
    By eyeshadowpallete;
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
       // eyeshadowpallete = AppiumUtils.getLocator(locators, "eyeshadow");
        loginButton = AppiumUtils.getLocator(locators, "loginButton");
    }

    /*
    Login to the application
     */
    public void loginToApp() throws InterruptedException {
       // wait(4000);
//        Thread.sleep(5000);
//         click(eyeshadowpallete);
//        boolean crashed = FirebaseUtils.isAppCrashed();
//        Assert.assertTrue(crashed,"App did not crash");
      // boolean eventTriggered = FirebaseValidation.validateLoginEvent();

       // Assert.assertTrue(eventTriggered,"Login event not triggered in Firebase");
        click(userName);
        click(loginButton);
        Thread.sleep(2000);
       // click(eyeshadowpallete);
    }
}