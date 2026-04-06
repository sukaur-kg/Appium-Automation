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
            reporter.config().setTheme(Theme.DARK);       // looks great on CI screens
            reporter.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");
            reporter.config().setEncoding("UTF-8");

            extent = new ExtentReports();
            extent.attachReporter(reporter);

            // Static system info
            extent.setSystemInfo("Framework",   "Master Appium Framework");
            extent.setSystemInfo("Author",       "Supreet");
            extent.setSystemInfo("Platform",     ConfigReader.get("execution.env"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            extent.setSystemInfo("OS",           System.getProperty("os.name"));

            // Dynamic device info (set after driver is ready — call enrichWithDeviceInfo())
        }
        return extent;
    }

    /**
     * Call this once after the first driver session is created.
     * Adds real device details to the report header.
     */
    public static void enrichWithDeviceInfo() {
        AppiumDriver driver = DriverManager.getDriver();
        if (driver == null || extent == null) return;
        try {
            extent.setSystemInfo("Device",           driver.getCapabilities().getCapability("deviceName").toString());
            extent.setSystemInfo("Platform Version", driver.getCapabilities().getCapability("platformVersion").toString());
            extent.setSystemInfo("App Package",      ConfigReader.get("android.appPackage"));
        } catch (Exception ignored) {}
    }
}