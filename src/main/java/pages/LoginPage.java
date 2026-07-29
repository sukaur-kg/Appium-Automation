package pages;

import utils.functional.GestureUtils;
import utils.functional.JSONUtils;
import org.openqa.selenium.By;
import utils.functional.WebUtils;

public class LoginPage extends BasePage {

    By userName;
    By loginButton;

    public LoginPage() {
        userName = JSONUtils.getLocator(locators, "userName");
        loginButton = JSONUtils.getLocator(locators, "loginButton");
    }

    /*
    Login to the application
     */
    /*
    Login to the application
     */
    public void loginToApp() throws InterruptedException {
        // 1. Wait for the Splash Screen to disappear (adjust time if needed)
        Thread.sleep(4000);

        // 2. Now that the Login page is loaded, scroll and click
        GestureUtils.scrollToElement(userName);
        WebUtils.click(userName);
        WebUtils.click(loginButton);
    }
    }
