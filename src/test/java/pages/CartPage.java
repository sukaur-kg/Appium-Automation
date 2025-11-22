package pages;

import driver.AppDriver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CartPage extends BasePage{

    By cartButton;
    By continueShoppingButton;

    @AndroidFindBy(accessibility = "menu item log in")
    @iOSXCUITFindBy(accessibility = "menu item log in")
    public WebElement menuLogin;

 private WebDriver driver;
    public CartPage(WebDriver driver) {
        this.driver = driver;

        if (driver instanceof AndroidDriver) {

        }
        else if (driver instanceof IOSDriver) {
            cartButton = AppiumBy.xpath("(//XCUIElementTypeOther[@name=\"1\"])[4]");
            continueShoppingButton = AppiumBy.accessibilityId("test-CONTINUE SHOPPING");
        }
    }

    public void clickOnCartButton() {
        click(cartButton);
        }

        public void clickOnContinueShoppingButton () {
            click(continueShoppingButton);
        }

    }