package pages;

import org.openqa.selenium.By;
import utils.functional.JSONUtils;
import utils.functional.WebUtils;
import static utils.functional.WaitUtils.waitForElement;

public class DrawingPage extends BasePage {

    By menuButton;
    By drawingButton;
    By drawingPanel;

    public DrawingPage() {
        menuButton = JSONUtils.getLocator(locators, "menuButton");
        drawingButton = JSONUtils.getLocator(locators, "DrawingMenu");
        drawingPanel = JSONUtils.getLocator(locators, "DrawingPanel");
    }

    /*
    Method to click on the cart button
     */
    public void clickOnMenuButton() throws Exception {
        waitForElement(menuButton).isDisplayed();
        WebUtils.click(menuButton);
    }

    public void clickOnDrawingMenu() throws Exception {
        waitForElement(drawingButton).isDisplayed();
        WebUtils.click(drawingButton);
    }
}
