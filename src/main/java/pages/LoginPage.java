package pages;

import org.openqa.selenium.By;
import utils.functional.JSONUtils;
import utils.functional.WebUtils;

import java.util.logging.Logger;

public class LoginPage extends BasePage {

    Logger logger = Logger.getLogger(LoginPage.class.getName());

    /*
     * Login to the application
     */
    public void loginToApp() throws Exception {

        By userName = JSONUtils.findWithAI(locators, "standard_user");
        By loginButton = JSONUtils.findWithAI(locators, "loginButton");

        // Allow splash screen to transition to the login page
        Thread.sleep(3000);

        WebUtils.click(userName);
        WebUtils.click(loginButton);
    }
}