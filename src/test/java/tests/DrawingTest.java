package tests;

import base.BaseTest;
import driver.AppDriver;
import io.appium.java_client.AppiumDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.DrawingPage;
import pages.LoginPage;
import pages.ProductPage;
import reporting.ExtentListener;

import java.net.MalformedURLException;

@Listeners(ExtentListener.class)
public class DrawingTest extends BaseTest {

    DrawingPage drawingPage;
    LoginPage loginPage;

    @BeforeMethod(alwaysRun = true)
    public void pageSetup() {
        AppiumDriver driver = AppDriver.getCurrentDriver();
        drawingPage = new DrawingPage(driver);
        loginPage = new LoginPage(driver);
    }

    @Test
    public void drawPanel() throws InterruptedException, MalformedURLException {
        loginPage.loginToApp();
        drawingPage.clickOnMenuButton();
        drawingPage.clickOnDrawingMenu();
        drawingPage.drawOnSection();
    }
}