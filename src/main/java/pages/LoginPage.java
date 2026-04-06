package pages;

import utils.GestureUtils;
import utils.JSONUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.WebUtils;

public class LoginPage extends BasePage {

    By userName;
    By loginButton;
    private WebDriver driver;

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