package utils.functional;

import base.ConfigReader;
import driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;


/**
 * Explicit wait utilities.
 */
public class WaitUtils {

    // Loaded once at class initialisation from config — never hardcoded.
    private static final int DEFAULT_TIMEOUT_SECONDS;

    static {
        String raw = ConfigReader.get("wait.timeout.seconds");
        DEFAULT_TIMEOUT_SECONDS = (raw != null && !raw.isBlank())
                ? Integer.parseInt(raw.trim())
                : 30;
    }

    public static WebDriverWait getWait() {
        return new WebDriverWait(DriverManager.getDriver(),
                Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS));
    }

    private static WebDriverWait getWait(int timeoutSeconds) {
        return new WebDriverWait(DriverManager.getDriver(),
                Duration.ofSeconds(timeoutSeconds));
    }

    public static WebElement waitForElement(By locator) throws Exception {
        return getWait().until(ExpectedConditions.presenceOfElementLocated(locator));
}

    public static WebElement waitForElement(By locator, int timeoutSeconds) {
        return getWait(timeoutSeconds)
                .until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    // Visibility (element present AND visible on screen)

    public static WebElement waitForVisibility(By locator) {
        return getWait().until(
                ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // Clickability (visible AND enabled)

    public static WebElement waitForClickability(By locator) {
        return getWait().until(
                ExpectedConditions.elementToBeClickable(locator));
    }

    // Compound helpers
    public static void waitAndClick(By locator) {
        waitForClickability(locator).click();
    }

    public static void waitAndSendText(By locator, String text) throws Exception {
        WebElement el = waitForElement(locator);
        el.clear();
        el.sendKeys(text);
    }
}