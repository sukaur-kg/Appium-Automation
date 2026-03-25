package pages;

import com.fasterxml.jackson.databind.JsonNode;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.AppiumUtils;
import utils.WebUtils;

import static utils.AppiumUtils.Drawing;

public class DrawingPage extends WebUtils{

    By menuButton;
    By drawingButton;
    By drawingPanel;

    private WebDriver driver;

    public DrawingPage(WebDriver driver) {
        this.driver = driver;
        JsonNode locators;

        if (driver instanceof io.appium.java_client.android.AndroidDriver) {
            locators = AppiumUtils.load("locators/android_locators.json");
        } else {
            locators = AppiumUtils.load("locators/ios_locators.json");
        }
        menuButton = AppiumUtils.getLocator(locators, "menuButton");
        drawingButton = AppiumUtils.getLocator(locators, "DrawingMenu");
        drawingPanel = AppiumUtils.getLocator(locators,"DrawingPanel");
    }

    /*
    Method to click on the cart button
     */
    public void clickOnMenuButton() {
        click(menuButton);
    }

    public void clickOnDrawingMenu() throws InterruptedException {
        click(drawingButton);
        Thread.sleep(4000);
    }

    public void drawOnSection() {
        Drawing(drawingPanel);
    }
}
