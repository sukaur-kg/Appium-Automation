package reporting;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/*
Creates the ExtentReports instance and configures how the HTML report looks.
 */
public class ExtentManager{

    private static ExtentReports extent;

    public static ExtentReports getInstance() {
        if (extent == null) {
            String reportPath = System.getProperty("user.dir") + "/report/ExtentReport.html";
            ExtentSparkReporter reporter = new ExtentSparkReporter(reportPath);
            reporter.config().setReportName("Master Appium Automation Execution Report");
            reporter.config().setDocumentTitle("Automation Report");
            extent = new ExtentReports();
            extent.attachReporter(reporter);
            extent.setSystemInfo("Framework", "Master Appium Framework");
            extent.setSystemInfo("Author", "Supreet");
        }
        return extent;
    }
}