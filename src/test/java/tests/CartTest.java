package tests;

import base.BaseTest;
import driver.AppDriver;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.ProductPage;
import reporting.ExtentListener;

import java.net.MalformedURLException;


@Listeners(ExtentListener.class)
public class CartTest extends BaseTest {

        ProductPage productPage;
        CartPage cartPage;

        @BeforeMethod(alwaysRun = true)
        public void pageSetup() {
            WebDriver driver = AppDriver.getCurrentDriver();
            productPage = new ProductPage(driver);
            cartPage = new CartPage(driver);
        }

        @Test
        public void addProductToCart() throws InterruptedException, MalformedURLException {
            productPage.addProduct();
            cartPage.clickOnCartButton();
            cartPage.clickOnContinueShoppingButton();
        }
}