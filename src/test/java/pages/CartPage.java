package pages;

import base.Utils;
import com.fasterxml.jackson.databind.JsonNode;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CartPage extends BasePage {

    By cartButton;
    By continueShoppingButton;

    private WebDriver driver;

    public CartPage(WebDriver driver) {

        this.driver = driver;
        JsonNode locators;

        if (driver instanceof io.appium.java_client.android.AndroidDriver) {
            locators = Utils.load("locators/android_locators.json");
        } else {
            locators = Utils.load("locators/ios_locators.json");
        }

        cartButton = Utils.getLocator(locators, "cartButton");
        continueShoppingButton = Utils.getLocator(locators, "continueShoppingButton");
    }

    public void clickOnCartButton() {
        click(cartButton);
    }

    public void clickOnContinueShoppingButton() throws InterruptedException {
        Thread.sleep(5000);
        waitForEl(continueShoppingButton).isDisplayed();
        click(continueShoppingButton);
    }
}