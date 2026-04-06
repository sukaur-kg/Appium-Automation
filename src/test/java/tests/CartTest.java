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

    private ProductPage productPage;
    private CartPage cartPage;
    private LoginPage loginPage;

    @Override
    protected void initPageObjects() {
        loginPage = new LoginPage();
        productPage = new ProductPage();
        cartPage = new CartPage();
    }

    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void addProductToCart() throws InterruptedException {
        loginPage.loginToApp();
        productPage.addProduct();
        cartPage.clickOnCartButton();
        cartPage.clickOnContinueShoppingButton();
    }
}