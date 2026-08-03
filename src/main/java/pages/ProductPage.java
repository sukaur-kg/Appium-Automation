package pages;

import utils.functional.JSONUtils;
import utils.functional.WebUtils;
import org.openqa.selenium.By;

import static utils.functional.WaitUtils.waitForElement;

public class ProductPage extends BasePage {

    By product = JSONUtils.findWithAI(locators, "product");

    // Updated to use key that exists in your JSON
    By firstAddProductToCartButton = JSONUtils.findWithAI(locators, "AddToCartBelowSauceLabsBikeLightProduct");

    public void waitForProductText() {
        // waitForElement(product).isDisplayed();
    }

    public void addProduct() throws Exception {
        waitForElement(firstAddProductToCartButton).isDisplayed();
        WebUtils.click(firstAddProductToCartButton);
    }
}