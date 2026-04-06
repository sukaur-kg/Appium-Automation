package pages;

import org.openqa.selenium.By;
import utils.JSONUtils;
import utils.WebUtils;

import static utils.GestureUtils.Drawing;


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
    public void clickOnMenuButton() {
        WebUtils.click(menuButton);
    }

    public void clickOnDrawingMenu() throws InterruptedException {
        WebUtils.click(drawingButton);
    }

    public void drawOnSection() {
        Drawing(drawingPanel);
    }
}
