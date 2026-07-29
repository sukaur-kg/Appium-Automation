package pages;

import utils.functional.JSONUtils;
import utils.functional.WebUtils;
import org.openqa.selenium.By;
import org.testng.Assert;

import static utils.functional.WaitUtils.waitForElement;

public class ProductPage extends BasePage {

      By product = JSONUtils.findWithAI(locators, "product");
      By  firstAddProductToCartButton = JSONUtils.findWithAI(locators, "firstAddProductToCartButton");


    /*
    Wait for the products page to display on the home page
     */
    public void waitForProductText() {
//        waitForElement(product).isDisplayed();
//        Assert.assertTrue(WebUtils.getText(product).equalsIgnoreCase("PRODUCTS"), "Products page is not displayed");
    }

    /*
    Method to add a product
     */
    public void addProduct() throws Exception {
        waitForElement(firstAddProductToCartButton).isDisplayed();
        WebUtils.click(firstAddProductToCartButton);
    }
}