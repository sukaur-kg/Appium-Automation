package tests;

import base.BaseTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.LoginPage;
import pages.ProductPage;
import reporting.ExtentListener;
import retry.RetryAnalyzer;

@Listeners(ExtentListener.class)
public class CartTest extends BaseTest {

    @Test(dataProvider = "deviceMatrix")
    public void addProductToCart(String platform,
                                 String deviceName,
                                 String platformVersion,
                                 String executionType,
                                 String port,String appPackage,      // ← new
                                 String appActivity,     // ← new
                                 String automationName,  // ← new
                                 String bundleId  ) throws Exception {

        LoginPage loginPage = new LoginPage();
    //    ProductPage productPage = new ProductPage();
//        CartPage cartPage = new CartPage();

        loginPage.loginToApp();
        // productPage.waitForProductText();
     //  productPage.addProduct();
//        cartPage.clickOnCartButton();
//        cartPage.clickOnContinueShoppingButton();
    }
}