package pages;

import org.openqa.selenium.WebElement;
import org.testng.Assert;
import utils.functional.JSONUtils;
import org.openqa.selenium.By;
import utils.functional.WebUtils;

import java.util.logging.Logger;

public class LoginPage extends BasePage {

    Logger logger = Logger.getLogger(LoginPage.class.getName());

    public void loginToApp() throws Exception {

        By userName = JSONUtils.findWithAI(locators, "standard_user");
        By loginButton = JSONUtils.findWithAI(locators, "loginButton");
     //   By  AddToCartForSauceLabsBikeLight = JSONUtils.findWithAI(locators, "AddToCartBelowSauceLabsBikeLightProduct");
       // By removeFromCartButton = JSONUtils.findWithAI(locators, "removeButton");

        WebUtils.click(userName);
        WebUtils.click(loginButton);
       // waitForElement(firstAddProductToCartButton).isDisplayed();
      //  WebUtils.click(AddToCartForSauceLabsBikeLight);
     //   Assert.assertTrue(WebUtils.isTextContains(removeFromCartButton,"REMOVEEE"));
    }
}
