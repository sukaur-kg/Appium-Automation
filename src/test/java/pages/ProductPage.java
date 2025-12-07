package pages;

import base.Utils;
import com.fasterxml.jackson.databind.JsonNode;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

public class ProductPage extends BasePage {

    By product;
    By addProductToCartButton;
    By termsOfService;

    private WebDriver driver;

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        JsonNode locators;

        if (driver instanceof io.appium.java_client.android.AndroidDriver) {
            locators = Utils.load("locators/android_locators.json");
        } else {
            locators = Utils.load("locators/ios_locators.json");
        }

        product = Utils.getLocator(locators, "product");
        addProductToCartButton = Utils.getLocator(locators, "addProductToCartButton");
    }

    public void waitForProductText() {
        waitForEl(product).isDisplayed();
        Assert.assertTrue(getText(product).equalsIgnoreCase("PRODUCTS"), "Products page is not displayed");
    }

    public void addProduct() throws InterruptedException {
        Thread.sleep(5000);
        waitForEl(addProductToCartButton).isDisplayed();
        click(addProductToCartButton);
    }
}