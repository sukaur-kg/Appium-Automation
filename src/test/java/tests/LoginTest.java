package tests;

import base.BaseTest;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.LoginPage;
import reporting.ExtentListener;
import retry.RetryAnalyzer;

@Listeners(ExtentListener.class)
public class LoginTest extends BaseTest {

    LoginPage loginPage;

    @Override
    protected void initPageObjects() {
        loginPage = new LoginPage();
    }

    @Test(retryAnalyzer = RetryAnalyzer.class)
    public void loginTest() throws InterruptedException {
        loginPage.loginToApp();
    }
}