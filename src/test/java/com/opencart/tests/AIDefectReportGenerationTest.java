
package com.opencart.tests;

import java.nio.file.Path;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.ai.defect.AIDefectReportService;

public class AIDefectReportGenerationTest {

    @Test(groups = {"ai-defect"})
    public void generateLoginDefectReport() throws Exception {

        AIDefectReportService service =
                new AIDefectReportService();

        Path reportPath = service.generateDefectReport(

                "Customer Login",

                "REQ_LOGIN_001",

                "Registered customers should be able "
                + "to log in using valid credentials.",

                "TC_LOGIN_001",

                "Windows 10 Pro 22H2, Chrome, "
                + "OpenCart local test environment",

                "A registered customer account exists "
                + "and is active.",

                "1. Open the OpenCart application.\n"
                + "2. Navigate to the Login page.\n"
                + "3. Enter a registered email address.\n"
                + "4. Enter the correct password.\n"
                + "5. Click the Login button.",

                "The customer should successfully log in "
                + "and reach the My Account page.",

                "The application displays an error message "
                + "instead of logging in.",

                "Test execution log indicates login failure. "
                + "Screenshot: login_failure.png"
        );

        Assert.assertNotNull(
                reportPath,
                "Report path should not be null"
        );

        Assert.assertTrue(
                java.nio.file.Files.exists(reportPath),
                "Generated defect report should exist"
        );

        System.out.println(
                "Defect report generated: " + reportPath
        );
    }
}
