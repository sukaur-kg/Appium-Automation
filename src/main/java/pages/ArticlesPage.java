package pages;

import org.openqa.selenium.By;
import utils.functional.JSONUtils;
import utils.functional.WaitUtils;
import utils.functional.WebUtils;

public class ArticlesPage extends BasePage {

    By eyeshadowpallete;

    public ArticlesPage() {
        eyeshadowpallete = JSONUtils.getLocator(locators, "eyeshadow");
    }

    public void ClickOnProduct() throws InterruptedException {
        WaitUtils.waitForElement(eyeshadowpallete);
        WebUtils.click(eyeshadowpallete);
    }
}