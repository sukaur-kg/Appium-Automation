package pages;

import base.Utils;
import driver.AppDriver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

public class ProductPage extends BasePage{

    By product;
    By addProductToCartButton;

    By termsOfService;

    private WebDriver driver;

    public ProductPage(WebDriver driver) {
        this.driver = driver;

        if (driver instanceof AndroidDriver) {
            product = AppiumBy.xpath("///android.widget.TextView[@text=\"PRODUCTS\"]");
        }
        else if (driver instanceof IOSDriver) {
            product=AppiumBy.xpath("//XCUIElementTypeStaticText[@name=\"PRODUCTS\"]");
            addProductToCartButton = AppiumBy.xpath("(//XCUIElementTypeOther[@name=\"test-ADD TO CART\"])[1]");
            termsOfService = AppiumBy.accessibilityId(("Terms of Service | Privacy Policy"));
        }
    }


        public void waitForProductText() {
             waitForEl(product).isDisplayed();
             Assert.assertTrue(getText(product).equalsIgnoreCase("PRODUCTS"),"Products page is not displayed");
        }

    public void addProductToCart(){
        click(addProductToCartButton);
    }


    }


  /*  readme
    properties file
            locators spec
                    parallel
browserstack
                            ci/cd pipeline
        repiorting tooutlook
                javadocs
*/