package reporting;

import com.aventstack.extentreports.ExtentTest;

public class ExtentTestManager {

    private static final ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    public static synchronized ExtentTest startTest(String testName) {
        ExtentTest extentTest =
                ExtentManager.getInstance().createTest(testName);

        test.set(extentTest);
        return extentTest;
    }

    public static ExtentTest getTest() {
        return test.get();
    }

    public static void unload() {
        test.remove();
    }
}