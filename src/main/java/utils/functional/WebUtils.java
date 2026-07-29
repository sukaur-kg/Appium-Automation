package utils.functional;

import driver.DriverManager;
import failure.FailureAnalysis;
import failure.FailureAnalysisEngine;
import failure.FailureContext;
import failure.FailureTracker;
import failure.HealingRegistry;
import healing.HealingService;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.remote.SupportsContextSwitching;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import java.util.List;
import java.util.Set;

import static utils.functional.WaitUtils.waitForElement;


public class WebUtils {

    private static final Logger log = LogManager.getLogger(WebUtils.class);

    /**
     * Finds an element. If the primary locator is not found, this is the
     * single choke point where self-healing kicks in:
     *
     *   1. Look up the FailureContext that JSONUtils.findWithAI() registered
     *      for this By (key, element hint, locator file).
     *   2. Ask FailureAnalysisEngine (AI) to classify the failure.
     *   3. Only if the AI says LOCATOR_FAILURE, call AIHealingEngine.heal()
     *      LIVE — i.e. while the driver session is still open — to get a
     *      working replacement locator, verified against the real screen.
     *   4. If healing succeeds, return the healed element and the calling
     *      test step continues normally (test can still pass). If healing
     *      isn't attempted (no registered context, or category isn't a
     *      locator issue) or fails, the original exception is rethrown so
     *      the test fails normally and ExtentListener reports it.
     *
     * This is intentionally the ONLY place healing is triggered for normal
     * element interactions — click/type/getAttribute all route through
     * here — so every existing page object benefits without any changes.
     */
    public static WebElement getEl(By byLocator) throws Exception {
        return HealingService.findElement(byLocator);
    }

    public static List<WebElement> getEls(By byLocator) {
        return DriverManager.getDriver().findElements(byLocator);
    }

    public static void click(By byLocator) throws Exception {
        getEl(byLocator).click();
    }

    public static void click(WebElement byLocator) {
        log.info("Element found after healing/original locator: {}", byLocator);
        byLocator.click();

        log.info("Click completed");
    }

    public static void type(By byLocator, String text) throws Exception {
        getEl(byLocator).sendKeys(text);
    }

    public static int size(By byLocator) {
        return getEls(byLocator).size();
    }

    public static int size(List<WebElement> els) {
        return els.size();
    }

    public static String getText(By byLocator) throws Exception {
        String str = "";
        if (DriverManager.getDriver() instanceof AndroidDriver) {
            str = getAttribute(byLocator, "text");
        } else if (DriverManager.getDriver() instanceof IOSDriver) {
            str = getAttribute(byLocator, "label");
        }
        return str;
    }

    public static String getAttribute(By byLocator, String attr) throws Exception {
        return waitForElement(byLocator).getAttribute(attr);
    }

    public static boolean isListItemsContain(List<WebElement> items, String text) {
        boolean flag = false;

        for (WebElement el : items) {
            if (el.getText().contains(text)) {
                flag = true;
                break;
            }
        }
        return flag;
    }

    public static boolean isTextMatches(WebElement el, String text) {
        return el.getText().equalsIgnoreCase(text);
    }

    public static boolean isTextContains(WebElement el, String text) {
        return el.getText().contains(text);
    }

    public static boolean isTextContains(By el, String text) throws Exception {
        return getText(el).contains(text);
    }


    public static Set<String> getContexts() {
        return ((SupportsContextSwitching) DriverManager.getDriver()).getContextHandles();
    }

    public static String getCurrentContext() {
        return ((SupportsContextSwitching) DriverManager.getDriver()).getContext();
    }

    private Select getDropDownElement(By byLocator) {
        return new Select(DriverManager.getDriver().findElement(byLocator));
    }

    private static Select getDropDownElement(WebElement el) {
        return new Select(el);
    }

    public void selectDropDownByOption(WebElement el, String option) {
        getDropDownElement(el).selectByVisibleText(option);
    }

    public static List<WebElement> getDropDownOptions(WebElement el) {
        return getDropDownElement(el).getOptions();
    }

    public static List<WebElement> getDropDownAllSelectedOptions(WebElement el) {
        return getDropDownElement(el).getAllSelectedOptions();
    }

    public static WebElement getDropDownSelectedOption(WebElement el) {
        return getDropDownElement(el).getFirstSelectedOption();
    }

    public static boolean isDropDownItemscontain(WebElement element, String text) {
        boolean flag = false;
        List<WebElement> els = getDropDownElement(element).getOptions();
        for (WebElement el : els) {
            if (el.getText().contains(text)) {
                flag = true;
                break;
            }
        }
        return flag;
    }
}