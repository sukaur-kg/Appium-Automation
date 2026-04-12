package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.functional.JSONUtils;
import utils.functional.WaitUtils;
import utils.functional.WebUtils;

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