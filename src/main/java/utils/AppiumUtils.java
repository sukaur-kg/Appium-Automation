package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.fasterxml.jackson.databind.ObjectMapper;
import driver.AppDriver;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public class AppiumUtils {

    static double SCROLL_RATIO = 0.5;
    static Duration SCROLL_DUR = Duration.ofMillis(500);

    public static Set<WebElement> getItems(By listItems) throws InterruptedException {
        String prevPageSource = "";
        Set<WebElement> items = new HashSet<WebElement>();

        if (AppDriver.getCurrentDriver() instanceof AndroidDriver) {
            while (!isEndOfPage(prevPageSource)) {
                prevPageSource = AppDriver.getCurrentDriver().getPageSource();
                for (WebElement el : AppDriver.getCurrentDriver().findElements(listItems)) {
                    items.add(el);
                }
                scroll(ScrollDirection.DOWN, AppiumUtils.SCROLL_RATIO);
                Thread.sleep(1000);
            }
            AppiumUtils.scrollToTop();
        } else if (AppDriver.getCurrentDriver() instanceof IOSDriver) {
            items = AppDriver.getCurrentDriver().findElements(listItems).stream().collect(Collectors.toSet());
        }
        return items;
    }


    /*
    Method for scrolling the page to the top
     */
    public static void scrollToTop() throws InterruptedException {
        String prevPageSource = "";
        while (!isEndOfPage(prevPageSource)) {
            prevPageSource = AppDriver.getCurrentDriver().getPageSource();
            scroll(ScrollDirection.UP, AppiumUtils.SCROLL_RATIO);
            Thread.sleep(100);
        }
    }

    /*
     Method for scrolling the page to the bottom
     */
    public static void scrollToBottom() throws InterruptedException {
        String prevPageSource = "";
        while (!isEndOfPage(prevPageSource)) {
            prevPageSource = AppDriver.getCurrentDriver().getPageSource();
            scroll(ScrollDirection.DOWN, 0.4);
            Thread.sleep(100);
        }
    }

    /*
   Method for scrolling to a particular element
   */
    public static void scrollTo(WebElement el) throws InterruptedException {
        String prevPageSource = "";
        while (!el.isDisplayed()) {
            //prevPageSource = AppDriver.getCurrentDriver().getPageSource();
            scroll(ScrollDirection.DOWN, 0.2);
            Thread.sleep(100);
        }
    }


    /*
    Method for scrolling to a particular element and click
     */
    public static void scrollAndClick(By listItems, String attrName, String text) throws InterruptedException {
        String prevPageSource = "";
        boolean flag = false;

        while (!isEndOfPage(prevPageSource)) {
            prevPageSource = AppDriver.getCurrentDriver().getPageSource();

            for (WebElement el : AppDriver.getCurrentDriver().findElements(listItems)) {
                if (el.getAttribute(attrName).equalsIgnoreCase(text)) {
                    el.click();
                    flag = true; //come out of the for loop
                    break;
                }
            }
            if (flag) break; //come out of the while loop
            else {
                scroll(ScrollDirection.DOWN, AppiumUtils.SCROLL_RATIO);
                Thread.sleep(1000);
            }

        }

    }

    public static void scrollAndClick(By byEl) {
        String prevPageSource = "";
        boolean flag = false;

        while (!isEndOfPage(prevPageSource)) {
            prevPageSource = AppDriver.getCurrentDriver().getPageSource();

            try {
                AppDriver.getCurrentDriver().findElement(byEl).click();
            } catch (org.openqa.selenium.NoSuchElementException e) {
                scroll(ScrollDirection.DOWN, AppiumUtils.SCROLL_RATIO);
            }
        }

    }

    public static boolean isEndOfPage(String pageSource) {
        return pageSource.equals(AppDriver.getCurrentDriver().getPageSource());
    }

    public enum ScrollDirection {
        UP, DOWN, LEFT, RIGHT
    }

    public static void scroll(ScrollDirection dir, double scrollRatio) {

        if (scrollRatio < 0 || scrollRatio > 1) {
            throw new Error("Scroll distance must be between 0 and 1");
        }
        Dimension size = AppDriver.getCurrentDriver().manage().window().getSize();
        System.out.println(size);
        Point midPoint = new Point((int) (size.width * 0.5), (int) (size.height * 0.5));
        int bottom = midPoint.y + (int) (midPoint.y * scrollRatio);
        int top = midPoint.y - (int) (midPoint.y * scrollRatio);
        int left = midPoint.x - (int) (midPoint.x * scrollRatio);
        int right = midPoint.x + (int) (midPoint.x * scrollRatio);

        if (dir == ScrollDirection.UP) {
            swipe(new Point(midPoint.x, top), new Point(midPoint.x, bottom), SCROLL_DUR);
        } else if (dir == ScrollDirection.DOWN) {
            swipe(new Point(midPoint.x, bottom), new Point(midPoint.x, top), SCROLL_DUR);
        } else if (dir == ScrollDirection.LEFT) {
            swipe(new Point(left, midPoint.y), new Point(right, midPoint.y), SCROLL_DUR);
        } else {
            swipe(new Point(right, midPoint.y), new Point(left, midPoint.y), SCROLL_DUR);
        }
    }

    public static void swipe(Point start, Point end, Duration duration) {

        PointerInput input = new PointerInput(PointerInput.Kind.TOUCH, "finger1");
        Sequence swipe = new Sequence(input, 0);
        swipe.addAction(input.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), start.x, start.y));
        swipe.addAction(input.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(input.createPointerMove(duration, PointerInput.Origin.viewport(), end.x, end.y));
        swipe.addAction(input.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        ((AppiumDriver) AppDriver.getCurrentDriver()).perform(ImmutableList.of(swipe));
    }

    public static void longPress(WebElement el) {
        Point location = el.getLocation();
        PointerInput input = new PointerInput(PointerInput.Kind.TOUCH, "finger1");
        Sequence swipe = new Sequence(input, 0);
        swipe.addAction(input.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), location.x, location.y));
        swipe.addAction(input.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(input.createPointerMove(Duration.ofSeconds(1), PointerInput.Origin.viewport(), location.x, location.y));
        swipe.addAction(input.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        ((AppiumDriver) AppDriver.getCurrentDriver()).perform(ImmutableList.of(swipe));
    }

    public static void longPress_gesturePlugin(WebElement el) {
        ((JavascriptExecutor) AppDriver.getCurrentDriver()).executeScript("gesture: longPress", ImmutableMap.of("elementId", ((RemoteWebElement) el).getId(), "pressure", 0.5, "duration", 800));
    }

    public static void swipe_gesturePlugin(WebElement el, String direction) {
        ((JavascriptExecutor) AppDriver.getCurrentDriver()).executeScript("gesture: swipe", ImmutableMap.of("elementId", ((RemoteWebElement) el).getId(), "percentage", 50, "direction", direction));
    }

    private static Point getCenter(WebElement el) {
        Point location = el.getLocation();
        Dimension size = el.getSize();
        return new Point(location.x + size.getWidth() / 2, location.y + size.getHeight() / 2);
    }

    public static void dragNDrop(WebElement source, WebElement target) {
        Point pSourcce = getCenter(source);
        Point pTarget = getCenter(target);
        swipe(pSourcce, pTarget, SCROLL_DUR);
    }

    public static void dragNDrop_gesture(WebElement source, WebElement target) {
        ((JavascriptExecutor) AppDriver.getCurrentDriver()).executeScript("gesture: dragAndDrop", ImmutableMap.of("sourceId", ((RemoteWebElement) source).getId(), "destinationId", ((RemoteWebElement) target).getId()));
    }

//    public static void Drawing(WebElement drawPanel) {
//
//        Point location = drawPanel.getLocation();
//        Dimension size = drawPanel.getSize();
//
//        Point pSource = new Point(location.x + size.getWidth() / 2, location.y + 10);
//        Point pDest = new Point(location.x + size.getWidth() / 2, location.y + size.getHeight() - 10);
//
//        //The same way, try to identify the Points for horigental drawing
//        swipe(pSource, pDest, SCROLL_DUR);
//    }

    public static void Drawing(By drawPanel) {

        AppiumDriver driver = AppDriver.getCurrentDriver();
        WebElement element = driver.findElement(drawPanel);

        Point loc = element.getLocation();
        Dimension size = element.getSize();

        int startX = loc.x + 20;
        int startY = loc.y + size.height / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence draw = new Sequence(finger, 1);

        // Move to starting point
        draw.addAction(finger.createPointerMove(Duration.ZERO,
                PointerInput.Origin.viewport(), startX, startY));
        draw.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

        // Create zig-zag pattern
        int stepX = size.width / 5;
        for (int i = 1; i <= 5; i++) {
            int x = startX + (i * stepX);
            int y = (i % 2 == 0) ? startY - 100 : startY + 100;
            draw.addAction(finger.createPointerMove(Duration.ofMillis(200),
                    PointerInput.Origin.viewport(), x, y));
        }
        draw.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(Collections.singletonList(draw));
    }

    public static void captureScreenShotOf(WebElement el, String fileName) {
        File newImg = el.getScreenshotAs(OutputType.FILE);
        try {
            FileUtils.copyFile(newImg, new File("./screenshot/" + fileName + ".jpg"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    public static void captureFullPageShot(String fileName) {
//        File newImg = ((FirefoxDriver) AppDriver.getCurrentDriver()).getFullPageScreenshotAs(OutputType.FILE);
//        try {
//            FileUtils.copyFile(newImg, new File("./screenshot/" + fileName + ".jpg"));
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    public static String getScreenshot(String imagename) throws IOException, IOException {
        TakesScreenshot ts = (TakesScreenshot) AppDriver.getCurrentDriver();
        File f = ts.getScreenshotAs(OutputType.FILE);
        String filePath = "./screenshot/" + imagename + ".jpg";
        FileUtils.copyFile(f, new File(filePath));
        return filePath;
    }

    public static String convertImg_Base64(String screenshotPath) throws IOException {
        byte[] file = FileUtils.readFileToByteArray(new File(screenshotPath));
        String base64Img = Base64.getEncoder().encodeToString(file);
        return base64Img;
    }

    public static void tap(int x, int y) {
        PointerInput input = new PointerInput(PointerInput.Kind.TOUCH, "finger1");
        Sequence tap = new Sequence(input, 1);
        tap.addAction(input.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
        tap.addAction(input.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        tap.addAction(input.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        ((AppiumDriver) AppDriver.getCurrentDriver()).perform(Arrays.asList(tap));
    }

    public static String takeScreenshot(String testName) {
        try {
            File src = ((TakesScreenshot) AppDriver.getCurrentDriver()).getScreenshotAs(OutputType.FILE);
            String path = System.getProperty("user.dir") + "/screenshot/" + testName + ".png";
            File dest = new File(path);
            FileUtils.copyFile(src, dest);
            return path;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Logger getLogger(Class<?> clazz) {
        return LogManager.getLogger(clazz);
    }

    public static JsonNode load(String fileName) {
        try {
            InputStream stream = AppiumUtils.class.getClassLoader().getResourceAsStream(fileName);

            ObjectMapper mapper = new ObjectMapper();
            return mapper.readTree(stream);
        } catch (Exception e) {
            throw new RuntimeException("Error reading locator file: " + fileName, e);
        }
    }

    public static By getLocator(JsonNode node, String key) {
        String type = node.get(key).get("type").asText();
        String value = node.get(key).get("value").asText();

        switch (type) {
            case "xpath":
                return AppiumBy.xpath(value);
            case "accessibilityId":
                return AppiumBy.accessibilityId(value);
            case "id":
                return By.id(value);
            default:
                throw new RuntimeException("Invalid locator type: " + type);
        }
    }
}