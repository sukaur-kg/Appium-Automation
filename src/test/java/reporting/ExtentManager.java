package reporting;

import base.ConfigReader;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import driver.DriverManager;
import io.appium.java_client.AppiumDriver;

public class ExtentManager {

    private static ExtentReports extent;

    public static ExtentReports getInstance() {
        if (extent == null) {
            String reportPath = System.getProperty("user.dir") + "/report/ExtentReport.html";
            ExtentSparkReporter reporter = new ExtentSparkReporter(reportPath);

            reporter.config().setReportName("Appium Mobile Automation Report");
            reporter.config().setDocumentTitle("Test Execution Report");
            reporter.config().setTheme(Theme.DARK);
            reporter.config().setCss(
                    ".navbar { background-color:#0d47a1 !important; }" +
                            ".brand-logo { color:white !important; }" +
                            ".test-status.pass { background:#1565c0 !important; }" +
                            ".badge-primary { background:#1976d2 !important; }"
            );
            reporter.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");
            reporter.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(reporter);
            extent.setSystemInfo("Framework", "Appium Framework");
            extent.setSystemInfo("Author", "Supreet");
//            extent.setSystemInfo("Platform", ConfigReader.get("execution.env"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            extent.setSystemInfo("OS", System.getProperty("os.name"));
        }
        return extent;
    }

    public static void enrichWithDeviceInfo() {
        AppiumDriver driver = DriverManager.getDriver();
        if (driver == null || extent == null) return;
        try {
            extent.setSystemInfo("Device", driver.getCapabilities().getCapability("deviceName").toString());
            extent.setSystemInfo("Platform Version", driver.getCapabilities().getCapability("platformVersion").toString());
            extent.setSystemInfo("App Package", ConfigReader.get("android.appPackage"));
        } catch (Exception ignored) {
        }
    }
}