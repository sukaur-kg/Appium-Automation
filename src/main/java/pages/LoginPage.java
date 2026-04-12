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
    public void loginToApp() throws InterruptedException {
        GestureUtils.scrollToElement(userName);
        WebUtils.click(userName);
        WebUtils.click(loginButton);
    }
}