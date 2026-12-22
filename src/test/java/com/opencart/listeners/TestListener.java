
package com.opencart.listeners;

import java.util.HashMap;
import java.util.Map;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.opencart.base.BaseTest;
import com.opencart.utils.ExtentReportManager;
import com.opencart.utils.ScreenshotUtils;

public class TestListener implements ITestListener {

    private static ExtentReports extent =
            ExtentReportManager.getInstance();

    private static final ThreadLocal<ExtentTest> extentTest =
            new ThreadLocal<>();

    private static final Map<String, ExtentTest> testMap =
            new HashMap<>();

    @Override
    public void onStart(ITestContext context) {
        System.out.println("Test execution started: "
                + context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {

        String testName = result.getMethod().getMethodName();

        ExtentTest test = extent.createTest(testName);

        test.assignCategory(
                result.getMethod().getGroups());

        test.info("Test execution started");

        extentTest.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {

        getTest().log(Status.PASS,
                "Test passed successfully");

        getTest().info("Test execution completed");
    }

    @Override
    public void onTestFailure(ITestResult result) {

        getTest().log(Status.FAIL,
                "Test failed: " + result.getThrowable());
        

    Object testInstance =
            result.getInstance();

    if (testInstance instanceof BaseTest) {

        BaseTest baseTest =
                (BaseTest) testInstance;

        String screenshotPath =
                ScreenshotUtils.captureScreenshot(
                        baseTest.getDriver(),
                        result.getName());
        
        getTest().fail(
                "Test failed. Screenshot attached.",
                MediaEntityBuilder.createScreenCaptureFromPath(
                        screenshotPath
                ).build()
        );

        if (screenshotPath != null) {

            result.setAttribute(
                    "screenshotPath",
                    screenshotPath);
        }
    }



        // Keep your Day 24 screenshot capture logic here.
        // Attach the screenshot to this ExtentTest entry.
    }

    @Override
    public void onTestSkipped(ITestResult result) {

        getTest().log(Status.SKIP,
                "Test skipped: " + result.getThrowable());
    }

    @Override
    public void onFinish(ITestContext context) {

        ExtentReportManager.flushReport();

        extentTest.remove();

        System.out.println("Test execution completed: "
                + context.getName());
    }

    private ExtentTest getTest() {
        return extentTest.get();
    }
}
