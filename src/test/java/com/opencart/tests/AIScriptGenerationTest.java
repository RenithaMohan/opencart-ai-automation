
package com.opencart.tests;

import java.nio.file.Files;
import java.nio.file.Path;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.ai.AISeleniumScriptGenerator;
import com.opencart.ai.AIScriptValidator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AIScriptGenerationTest {

    private static final Logger logger =
            LogManager.getLogger(AIScriptGenerationTest.class);

    @Test(groups = {"ai-script"})
    public void generateLoginAutomationScript() throws Exception {

        logger.info("Starting AI script generation test");

        AISeleniumScriptGenerator generator =
                new AISeleniumScriptGenerator();

        String testCaseId = "TC_LOGIN_001";

        String title =
                "Verify login with valid customer credentials";

        String steps = """
                1. Navigate to the OpenCart login page.
                2. Enter the registered customer email.
                3. Enter the registered customer password.
                4. Click the Login button.
                """;

        String expectedResult =
                "Customer should successfully log in and "
                + "see the My Account page.";

        String locators = """
                Email: input[name='email']
                Password: input[name='password']
                Login button: input[type='submit']
                Account heading: #content h2
                """;

        String response = generator.generateScript(
                testCaseId,
                title,
                steps,
                expectedResult,
                locators
        );

        logger.info("AI response received");

        String javaCode =
                AIScriptValidator.extractJavaCode(response);

        AIScriptValidator.validate(javaCode);

        Path outputDirectory =
                Path.of("target", "ai-generated");

        Files.createDirectories(outputDirectory);

        Path outputFile =
                outputDirectory.resolve(testCaseId + ".java");

        Files.writeString(outputFile, javaCode);

        Assert.assertTrue(
                Files.exists(outputFile),
                "Generated Java file should exist");

        Assert.assertTrue(
                Files.size(outputFile) > 0,
                "Generated Java file should not be empty");

        System.out.println("Generated file: "
                + outputFile.toAbsolutePath());

        logger.info("AI script generation completed");
    }
}
