package utils.functional;

import driver.DriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.io.IOException;
import java.util.Base64;

public class ScreenshotUtils {

    public static void captureScreenShotOf(WebElement el, String fileName) {
        File newImg = el.getScreenshotAs(OutputType.FILE);
        try {
            FileUtils.copyFile(newImg, new File("./screenshot/" + fileName + ".jpg"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

//    public static void captureFullPageShot(String fileName) {
//        File newImg = ((FirefoxDriver) AppDriver.getDriver()).getFullPageScreenshotAs(OutputType.FILE);
//        try {
//            FileUtils.copyFile(newImg, new File("./screenshot/" + fileName + ".jpg"));
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }

    public static String getScreenshot(String imagename) throws IOException, IOException {
        TakesScreenshot ts = (TakesScreenshot) DriverManager.getDriver();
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

    public static String takeScreenshot(String testName) {
        try {
            File src = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.FILE);
            String path = System.getProperty("user.dir") + "/report/screenshot/" + testName + ".png";
            File dest = new File(path);
            FileUtils.copyFile(src, dest);
            return path;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
