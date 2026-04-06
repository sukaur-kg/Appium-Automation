package tests;

import base.BaseTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.DrawingPage;
import pages.LoginPage;
import reporting.ExtentListener;
import retry.RetryAnalyzer;

@Listeners(ExtentListener.class)
public class DrawingTest extends BaseTest {

    private DrawingPage drawingPage;
    private LoginPage   loginPage;

    @Override
    protected void initPageObjects() {
        loginPage   = new LoginPage();
        drawingPage = new DrawingPage();
    }

    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void drawPanel() throws InterruptedException {
        loginPage.loginToApp();
        drawingPage.clickOnMenuButton();
        drawingPage.clickOnDrawingMenu();
        drawingPage.drawOnSection();
    }
}