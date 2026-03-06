package utils;

import driver.AppDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

import static utils.WebUtils.getEl;

public class WaitUtils {

    private static WebDriverWait getWait() {
        return new WebDriverWait(
                AppDriver.getCurrentDriver(),
                Duration.ofSeconds(30));
    }

    /*
    Wait for a particular element to be located
     */
    public static WebElement waitForElement(By byLocator) {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(byLocator));
    }

    /*
    Wait for a particular element before sending text
     */
    public static void waitAndSendText(By byLocator, String text) {
        waitForElement(byLocator);
        getEl(byLocator).clear();
        getEl(byLocator).sendKeys(text);
    }

    /*
    Wait for a particular element before clicking
     */
    public static void waitAndClick(By byLocator) {
        waitForElement(byLocator).click();
    }

}