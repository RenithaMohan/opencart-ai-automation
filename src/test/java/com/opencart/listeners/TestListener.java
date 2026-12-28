
package com.opencart.listeners;

import java.util.HashMap;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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

import java.io.PrintWriter;
import java.io.StringWriter;

import com.opencart.ai.failure.AIFailureAnalysisService;
import com.opencart.ai.failure.AIFailureReportWriter;

public class TestListener implements ITestListener {
	
	private static final Logger logger =
	        LogManager.getLogger(TestListener.class);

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
    	
    	System.out.println(">>> TestListener onTestFailure triggered");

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
    analyseFailureWithAI(result);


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
    
    

private String getStackTrace(Throwable throwable) {

    if (throwable == null) {
        return "No exception details available";
    }

    StringWriter stringWriter = new StringWriter();

    PrintWriter printWriter =
            new PrintWriter(stringWriter);

    throwable.printStackTrace(printWriter);

    printWriter.flush();

    String stackTrace = stringWriter.toString();

    // Avoid sending an excessively large stack trace
    int maxLength = 8000;

    if (stackTrace.length() > maxLength) {
        stackTrace = stackTrace.substring(0, maxLength);
    }

    return stackTrace;
}



private void analyseFailureWithAI(ITestResult result) {
	
	System.out.println(">>> AI failure analysis method started");

    try {

        Throwable throwable = result.getThrowable();

        if (throwable == null) {
            logger.warn(
                    "No throwable available for AI analysis");
            return;
        }

        String testName = result.getName();

        String testClass =
                result.getTestClass()
                      .getName();

        String exceptionName =
                throwable.getClass().getSimpleName();

        String errorMessage =
                throwable.getMessage();

        if (errorMessage == null) {
            errorMessage = "No error message available";
        }

        String stackTrace = getStackTrace(throwable);

        // Do not invent log content.
        // Replace this with your actual sanitized log
        // collection if your framework provides it.
        String executionLogs =
                "Review the corresponding Log4j2 execution log.";

        AIFailureAnalysisService service =
                new AIFailureAnalysisService();

        String analysis = service.analyseFailure(
                testName,
                testClass,
                exceptionName,
                errorMessage,
                stackTrace,
                executionLogs
        );

        var reportFile =
                AIFailureReportWriter.saveReport(
                        testName,
                        analysis
                );

        logger.info(
                "AI failure analysis saved at: "
                + reportFile.toAbsolutePath()
        );

        System.out.println(
                "\n========== AI FAILURE ANALYSIS ==========");

        System.out.println(analysis);

        System.out.println(
                "==========================================");

    } catch (Exception e) {

        // AI failure must not hide the original test failure
        logger.error(
                "AI failure analysis could not be completed",
                e
        );
    }
}

}
