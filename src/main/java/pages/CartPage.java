package pages;

import utils.functional.JSONUtils;
import utils.functional.WebUtils;
import org.openqa.selenium.By;

import static utils.functional.WaitUtils.waitForElement;

public class CartPage extends BasePage {

    By cartButton;
    By continueShoppingButton;

    public CartPage() {
        cartButton = JSONUtils.getLocator(locators, "cartButton");
        continueShoppingButton = JSONUtils.getLocator(locators, "continueShoppingButton");
    }

    /*
    Method to click on the cart button
     */
    public void clickOnCartButton() throws Exception {
        WebUtils.click(cartButton);
    }

    /*
    Method to click on Continue Shopping Button
     */
    public void clickOnContinueShoppingButton() throws Exception {
        waitForElement(continueShoppingButton).isDisplayed();
        WebUtils.click(continueShoppingButton);
    }
}