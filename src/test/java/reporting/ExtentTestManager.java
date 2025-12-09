package reporting;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;

/*
Creates and returns individual test logs for reporting, supports parallel execution.
 */
public class ExtentTestManager {

        private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();
        private static ExtentReports extent = ExtentManager.getInstance();

        public static ExtentTest startTest(String testName) {
            ExtentTest t = extent.createTest(testName);
            test.set(t);
            return t;
        }

        public static ExtentTest getTest() {
            return test.get();
        }
    }