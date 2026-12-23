
package com.opencart.tests;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.ai.OllamaService;
import com.opencart.ai.QAPromptBuilder;
import com.opencart.ai.AIExcelWriter;
import com.opencart.ai.AITestCaseParser;
import com.opencart.ai.model.AITestCase;

public class AITestCaseGenerationTest {

    private static final Logger logger =
            LogManager.getLogger(
                    AITestCaseGenerationTest.class);

    @Test(groups = {"ai-api"})
    public void generateLoginTestCases() throws Exception {

        logger.info("Starting AI test case generation");

        String requirements = """
                LOGIN_REQ_001:
                Registered customers can log in using
                valid email and password.

                LOGIN_REQ_002:
                Invalid credentials should not allow login.

                LOGIN_REQ_003:
                Email and password are mandatory.

                LOGIN_REQ_004:
                Forgot Password should navigate to
                the password recovery page.

                LOGIN_REQ_005:
                Successful login should display
                the My Account page.
                """;

        String prompt =
                QAPromptBuilder.buildTestCasePrompt(
                        "Customer Login",
                        requirements,
                        5
                );

        OllamaService service = new OllamaService();

        String aiResponse =
                service.generateResponse(prompt);

        logger.info("AI response received");

        List<AITestCase> testCases =
                AITestCaseParser.parseTestCases(aiResponse);

        Assert.assertFalse(
                testCases.isEmpty(),
                "Generated test cases should not be empty");

        for (AITestCase testCase : testCases) {

            Assert.assertNotNull(testCase.getTestCaseId());
            Assert.assertNotNull(testCase.getTestCaseTitle());
            Assert.assertNotNull(testCase.getExpectedResult());

            System.out.println(
                    "Test Case ID: " + testCase.getTestCaseId());

            System.out.println(
                    "Title: " + testCase.getTestCaseTitle());

            System.out.println(
                    "Scenario: " + testCase.getTestScenario());

            System.out.println(
                    "Expected Result: "
                    + testCase.getExpectedResult());

            System.out.println("--------------------------------");
        }

        logger.info(
                "Generated {} AI test cases",
                testCases.size());
        
        String outputPath =
                System.getProperty("user.dir")
                + "/target/ai-generated/AI_Generated_TestCases.xlsx";

        AIExcelWriter.exportTestCases(testCases, outputPath);

        logger.info("AI test cases exported to Excel");

        System.out.println("Excel file generated at: " + outputPath);
    }
}
