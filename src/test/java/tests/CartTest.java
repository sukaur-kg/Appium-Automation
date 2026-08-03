package tests;

import base.BaseTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.LoginPage;
import pages.ProductPage;
import reporting.ExtentListener;

@Listeners(ExtentListener.class)
public class CartTest extends BaseTest {

    // --- SCENARIO 1: ADD PRODUCT WITH WEAK SIGNAL ---
    @Test(dataProvider = "deviceMatrix")
    public void addProductToCart(String platform,
                                 String deviceName,
                                 String platformVersion,
                                 String executionType,
                                 String port,
                                 String appPackage,
                                 String appActivity,
                                 String automationName,
                                 String bundleId) throws Exception {

        LoginPage loginPage = new LoginPage();
        ProductPage productPage = new ProductPage();
        CartPage cartPage = new CartPage();

        loginPage.loginToApp();

        if (network != null) {
            network.simulateWeakSignal();
        }

        productPage.addProduct();

        if (network != null) {
            network.restoreFullSignal();
        }

        cartPage.clickOnCartButton();
        cartPage.clickOnContinueShoppingButton();
    }

    // --- SCENARIO 2: WI-FI SOURCE CHANGE (Wi-Fi to Cellular) ---
    @Test(dataProvider = "deviceMatrix")
    public void testWifiToCellularFallback(String platform,
                                           String deviceName,
                                           String platformVersion,
                                           String executionType,
                                           String port,
                                           String appPackage,
                                           String appActivity,
                                           String automationName,
                                           String bundleId) throws Exception {
        System.out.println("LOG: Starting Wi-Fi to Cellular Fallback Test");

        LoginPage loginPage = new LoginPage();
        ProductPage productPage = new ProductPage();

        loginPage.loginToApp();

        if (network != null) {
            network.disableWiFiAndUseCellular();
        }

        productPage.addProduct();

        if (network != null) {
            network.enableWiFi();
        }
    }

    // --- SCENARIO 3: CIRCUIT-SWITCHED FALLBACK (CSFB) ---
    @Test(dataProvider = "deviceMatrix")
    public void testIncomingCallInterruption(String platform,
                                             String deviceName,
                                             String platformVersion,
                                             String executionType,
                                             String port,
                                             String appPackage,
                                             String appActivity,
                                             String automationName,
                                             String bundleId) throws Exception {
        System.out.println("LOG: Starting CSFB Incoming Call Interruption Test");

        LoginPage loginPage = new LoginPage();
        ProductPage productPage = new ProductPage();
        CartPage cartPage = new CartPage();

        loginPage.loginToApp();
        productPage.addProduct();
        cartPage.clickOnCartButton();

        if (network != null) {
            network.simulateIncomingCall();
        }

        Thread.sleep(5000);

        if (network != null) {
            network.endIncomingCall();
        }

        cartPage.clickOnContinueShoppingButton();
    }
}