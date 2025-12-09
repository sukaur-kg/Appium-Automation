package pages;

import utils.WebUtils;
import utils.AppiumUtils;
import com.fasterxml.jackson.databind.JsonNode;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import static utils.WaitUtils.waitForElement;

public class CartPage extends WebUtils {

    By cartButton;
    By continueShoppingButton;

    private WebDriver driver;

    public CartPage(WebDriver driver) {

        this.driver = driver;
        JsonNode locators;

        if (driver instanceof io.appium.java_client.android.AndroidDriver) {
            locators = AppiumUtils.load("locators/android_locators.json");
        } else {
            locators = AppiumUtils.load("locators/ios_locators.json");
        }

        cartButton = AppiumUtils.getLocator(locators, "cartButton");
        continueShoppingButton = AppiumUtils.getLocator(locators, "continueShoppingButton");
    }

    /*
    Method to click on the cart button
     */
    public void clickOnCartButton() {
        click(cartButton);
    }

    /*
    Method to click on Continue Shopping Button
     */
    public void clickOnContinueShoppingButton() throws InterruptedException {
        Thread.sleep(5000);
        waitForElement(continueShoppingButton).isDisplayed();
        click(continueShoppingButton);
    }
}