
package com.opencart.listeners;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.opencart.base.BaseTest;
import com.opencart.utils.ScreenshotUtils;

public class TestListener implements ITestListener {

    @Override
    public void onStart(ITestContext context) {

        System.out.println(
                "====================================");

        System.out.println(
                "TEST STARTED: " + context.getName());

        System.out.println(
                "====================================");
    }

    @Override
    public void onTestStart(ITestResult result) {

        System.out.println(
                "TEST STARTED: " + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {

        System.out.println(
                "TEST PASSED: " + result.getName());
    }


@Override
public void onTestFailure(ITestResult result) {

    System.out.println(
            "TEST FAILED: " + result.getName());

    System.out.println(
            "Failure reason: " +
            result.getThrowable());

    Object testInstance =
            result.getInstance();

    if (testInstance instanceof BaseTest) {

        BaseTest baseTest =
                (BaseTest) testInstance;

        String screenshotPath =
                ScreenshotUtils.captureScreenshot(
                        baseTest.getDriver(),
                        result.getName());

        if (screenshotPath != null) {

            result.setAttribute(
                    "screenshotPath",
                    screenshotPath);
        }
    }
}

    @Override
    public void onTestSkipped(ITestResult result) {

        System.out.println(
                "TEST SKIPPED: " + result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {

        System.out.println(
                "====================================");

        System.out.println(
                "TEST EXECUTION FINISHED: " +
                context.getName());

        System.out.println(
                "Passed: " +
                context.getPassedTests().size());

        System.out.println(
                "Failed: " +
                context.getFailedTests().size());

        System.out.println(
                "Skipped: " +
                context.getSkippedTests().size());

        System.out.println(
                "====================================");
    }
}
