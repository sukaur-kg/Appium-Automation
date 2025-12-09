package pages;

import utils.WebUtils;
import utils.AppiumUtils;
import com.fasterxml.jackson.databind.JsonNode;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import static utils.WaitUtils.waitForElement;

public class ProductPage extends WebUtils {

    By product;
    By addProductToCartButton;

    private WebDriver driver;

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        JsonNode locators;

        if (driver instanceof io.appium.java_client.android.AndroidDriver) {
            locators = AppiumUtils.load("locators/android_locators.json");
        } else {
            locators = AppiumUtils.load("locators/ios_locators.json");
        }

        product = AppiumUtils.getLocator(locators, "product");
        addProductToCartButton = AppiumUtils.getLocator(locators, "addProductToCartButton");
    }

    /*
    Wait for the products page to display on the home page
     */
    public void waitForProductText() {
        waitForElement(product).isDisplayed();
        Assert.assertTrue(getText(product).equalsIgnoreCase("PRODUCTS"), "Products page is not displayed");
    }

    /*
    Method to add a product
     */
    public void addProduct() throws InterruptedException {
        Thread.sleep(5000);
        waitForElement(addProductToCartButton).isDisplayed();
        click(addProductToCartButton);
    }
}