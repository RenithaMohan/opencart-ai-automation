package com.opencart.utils;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentReportManager {

    private static ExtentReports extent;

    private ExtentReportManager() {
        // Prevent object creation
    }

    public static synchronized ExtentReports getInstance() {

        if (extent == null) {

            String timestamp = new SimpleDateFormat(
                    "yyyyMMdd_HHmmss").format(new Date());

            String reportPath = System.getProperty("user.dir")
                    + "/target/extent-reports/ExtentReport_"
                    + timestamp + ".html";

            File reportDirectory = new File(
                    System.getProperty("user.dir")
                    + "/target/extent-reports");

            if (!reportDirectory.exists()) {
                reportDirectory.mkdirs();
            }

            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(reportPath);

            sparkReporter.config().setDocumentTitle(
                    "OpenCart Automation Report");

            sparkReporter.config().setReportName(
                    "OpenCart Test Execution");

            sparkReporter.config().setTimeStampFormat(
                    "dd-MM-yyyy HH:mm:ss");

            extent = new ExtentReports();

            extent.attachReporter(sparkReporter);

            extent.setSystemInfo("Application", "OpenCart");

            extent.setSystemInfo("Automation Tool",
                    "Selenium WebDriver");

            extent.setSystemInfo("Test Framework", "TestNG");

            extent.setSystemInfo("Programming Language", "Java 17");

        }

        return extent;
    }

    public static synchronized void flushReport() {

        if (extent != null) {
            extent.flush();
        }
    }
}