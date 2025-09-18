package com.automation.tutorialninja.report;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.automation.tutorialninja.core.DriverFactory;
import com.automation.tutorialninja.utils.ScreenshotUtil;
import org.testng.*;

public class TestListener implements ITestListener, IInvokedMethodListener {
    private static final ExtentReports extent = ExtentManager.getInstance();
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    @Override
    public void beforeInvocation(IInvokedMethod method, ITestResult testResult) {
        // no-op
    }

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult testResult) {
        // no-op
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = extent.createTest(result.getMethod().getMethodName());
        TEST.set(test);
        TEST.get().log(Status.INFO, "Test started");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        TEST.get().log(Status.PASS, "Test passed");
        extent.flush();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        TEST.get().log(Status.FAIL, result.getThrowable());
        try {
            String screenshot = ScreenshotUtil.take(DriverFactory.getDriver(), result.getMethod().getMethodName());
            if (screenshot != null) TEST.get().addScreenCaptureFromPath(screenshot);
        } catch (Exception e) {
            // ignore
        }
        extent.flush();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        TEST.get().log(Status.SKIP, "Test skipped");
        extent.flush();
    }

    @Override
    public void onStart(ITestContext context) { }

    @Override
    public void onFinish(ITestContext context) {
        extent.flush();
    }
}
