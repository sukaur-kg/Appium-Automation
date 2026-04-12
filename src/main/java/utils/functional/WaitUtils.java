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
 *
 * Default timeout is now read from config.properties (wait.timeout.seconds)
 *
 * waitForVisibility() and waitForClickability() — tests were calling
 * waitForElement() (presence) and then immediately clicking, which can fail if
 * the element is present but not yet interactable.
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

    private static WebDriverWait getWait() {
        return new WebDriverWait(DriverManager.getDriver(),
                Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS));
    }

    private static WebDriverWait getWait(int timeoutSeconds) {
        return new WebDriverWait(DriverManager.getDriver(),
                Duration.ofSeconds(timeoutSeconds));
    }

    // Presence (element in DOM, may not be visible)

    public static WebElement waitForElement(By locator) {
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

    /** Waits until clickable, then clicks. */
    public static void waitAndClick(By locator) {
        waitForClickability(locator).click();
    }

    /** Waits until present, clears, then types. */
    public static void waitAndSendText(By locator, String text) {
        WebElement el = waitForElement(locator);
        el.clear();
        el.sendKeys(text);
    }
}