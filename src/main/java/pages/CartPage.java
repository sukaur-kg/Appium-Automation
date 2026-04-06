package pages;

import utils.JSONUtils;
import utils.WebUtils;
import org.openqa.selenium.By;

import static utils.WaitUtils.waitForElement;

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
    public void clickOnCartButton() {
        WebUtils.click(cartButton);
    }

    /*
    Method to click on Continue Shopping Button
     */
    public void clickOnContinueShoppingButton() throws InterruptedException {
        waitForElement(continueShoppingButton).isDisplayed();
        WebUtils.click(continueShoppingButton);
    }
}