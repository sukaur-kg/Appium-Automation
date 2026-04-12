package utils.functional;

import driver.DriverManager;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.remote.SupportsContextSwitching;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;
import java.util.Set;

import static utils.functional.WaitUtils.waitForElement;


public class WebUtils {

    public static WebElement getEl(By byLocator) {
        return DriverManager.getDriver().findElement(byLocator);
    }

    public static List<WebElement> getEls(By byLocator) {
        return DriverManager.getDriver().findElements(byLocator);
    }

    public static void click(By byLocator) {
        getEl(byLocator).click();
    }

    public static void type(By byLocator, String text) {
        getEl(byLocator).sendKeys(text);
    }

    public static int size(By byLocator) {
        return getEls(byLocator).size();
    }

    public static int size(List<WebElement> els) {
        return els.size();
    }

    public static String getText(By byLocator) {
        String str = "";
        if (DriverManager.getDriver() instanceof AndroidDriver) {
            str = getAttribute(byLocator, "text");
        } else if (DriverManager.getDriver() instanceof IOSDriver) {
            str = getAttribute(byLocator, "label");
        }
        return str;
    }

    public static String getAttribute(By byLocator, String attr) {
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