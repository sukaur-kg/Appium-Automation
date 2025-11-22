package reporting;

import base.BaseTest;
import base.Utils;
import com.aventstack.extentreports.Status;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ExtentListener extends BaseTest implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTestManager.startTest(result.getMethod().getMethodName());
        Utils.getLogger(getClass()).info("Test Started: " + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTestManager.getTest().log(Status.PASS, "Test Passed");
        Utils.getLogger(getClass()).info("Test Passed: " + result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTestManager.getTest().log(Status.FAIL, result.getThrowable());
        String screenshotPath = Utils.takeScreenshot(result.getMethod().getMethodName());
        ExtentTestManager.getTest().addScreenCaptureFromPath(screenshotPath);
        Utils.getLogger(getClass()).error("Test Failed: " + result.getThrowable());
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getInstance().flush();
        Utils.getLogger(getClass()).info("Test execution finished");
    }
}