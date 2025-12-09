package tests;

import base.BaseTest;
import utils.AppiumUtils;
import driver.AppDriver;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.LoginPage;
import pages.ProductPage;
import reporting.ExtentListener;

import java.net.MalformedURLException;

@Listeners(ExtentListener.class)
public class LoginTest extends BaseTest {

    LoginPage loginPage;
    ProductPage productPage;
    CartPage cartPage;

    @BeforeMethod(alwaysRun = true)
    public void pageSetup() {
        WebDriver driver = AppDriver.getCurrentDriver();
        loginPage = new LoginPage(driver);
        productPage = new ProductPage(driver);
        cartPage = new CartPage(driver);
    }

    @Test
    public void loginTest() throws MalformedURLException, InterruptedException {
        loginPage.loginToApp();
        productPage.waitForProductText();
    }

    @Test(dependsOnMethods = "loginTest")
        public void addProductToCart() throws InterruptedException {
        productPage.addProduct();
        cartPage.clickOnCartButton();
        cartPage.clickOnContinueShoppingButton();
    }

    @Test
    public void scrollToTermsAndConditions() throws InterruptedException {
        AppiumUtils.scrollToBottom();
    }
}