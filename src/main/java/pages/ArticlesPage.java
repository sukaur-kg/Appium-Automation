package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.JSONUtils;
import utils.WaitUtils;
import utils.WebUtils;

public class ArticlesPage extends BasePage {

    By eyeshadowpallete;
    private WebDriver driver;

    public ArticlesPage() {
        eyeshadowpallete = JSONUtils.getLocator(locators, "eyeshadow");
    }

    public void ClickOnProduct() throws InterruptedException {
        WaitUtils.waitForElement(eyeshadowpallete);
        WebUtils.click(eyeshadowpallete);
       // boolean eventTriggered = FirebaseValidation.validateLoginEvent();
        //Assert.assertTrue(eventTriggered, "Login event not triggered in Firebase");
    }
}