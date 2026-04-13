package tests;

import base.BaseTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.DrawingPage;
import pages.LoginPage;
import pages.ProductPage;
import reporting.ExtentListener;

@Listeners(ExtentListener.class)
public class DrawingTest extends BaseTest {


    @Test(dataProvider = "deviceMatrix")
    public void drawPanel(String platform,
                          String deviceName,
                          String platformVersion,
                          String executionType,
                          String port,String appPackage,      // ← new
                          String appActivity,     // ← new
                          String automationName,  // ← new
                          String bundleId ) throws InterruptedException {

        LoginPage loginPage = new LoginPage();
        DrawingPage drawingPage = new DrawingPage();

        loginPage.loginToApp();
        drawingPage.clickOnMenuButton();
        drawingPage.clickOnDrawingMenu();
        //drawingPage.drawOnSection();
    }
}