package pages;

import driver.DriverManager;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.WebDriver;
import utils.functional.JSONUtils;
import utils.functional.WebUtils;
import org.openqa.selenium.By;
import org.testng.Assert;

import static utils.functional.WaitUtils.waitForElement;

public class ProductPage extends BasePage {

    By product;
    By addProductToCartButton;

    public ProductPage() {
        product = JSONUtils.getLocator(locators, "product");
        addProductToCartButton = JSONUtils.getLocator(locators, "addProductToCartButton");
    }

    /*
    Wait for the products page to display on the home page
     */
    public void waitForProductText() {
        waitForElement(product).isDisplayed();
        Assert.assertTrue(WebUtils.getText(product).equalsIgnoreCase("PRODUCTS"), "Products page is not displayed");
    }

    /*
    Method to add a product
     */
    public void addProduct() throws InterruptedException {
        waitForElement(addProductToCartButton).isDisplayed();
        WebUtils.click(addProductToCartButton);
    }
}