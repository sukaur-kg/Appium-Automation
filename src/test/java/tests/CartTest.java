package tests;

import base.BaseTest;
import driver.AppDriver;
import io.appium.java_client.AppiumDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.LoginPage;
import pages.ProductPage;
import reporting.ExtentListener;

import java.net.MalformedURLException;

@Listeners(ExtentListener.class)
public class CartTest extends BaseTest {

        ProductPage productPage;
        CartPage cartPage;
        LoginPage loginPage;

        @BeforeMethod(alwaysRun = true)
        public void pageSetup() {
            AppiumDriver driver = AppDriver.getCurrentDriver();
            productPage = new ProductPage(driver);
            cartPage = new CartPage(driver);
            loginPage = new LoginPage(driver);
        }

        @Test
        public void addProductToCart() throws InterruptedException, MalformedURLException {
            loginPage.loginToApp();
            productPage.addProduct();
            cartPage.clickOnCartButton();
            cartPage.clickOnContinueShoppingButton();
        }
}