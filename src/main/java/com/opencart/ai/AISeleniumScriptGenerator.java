
package com.opencart.ai;

import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AISeleniumScriptGenerator {

    private static final Logger logger =
            LogManager.getLogger(AISeleniumScriptGenerator.class);

    private final OllamaService ollamaService;

    public AISeleniumScriptGenerator() {
        ollamaService = new OllamaService();
    }

    public String generateScript(
            String testCaseId,
            String testCaseTitle,
            String testSteps,
            String expectedResult,
            String locators)
            throws IOException, InterruptedException {

        logger.info("Starting AI Selenium script generation");

        String prompt = AIScriptPromptBuilder.buildPrompt(
                testCaseId,
                testCaseTitle,
                testSteps,
                expectedResult,
                locators
        );

        String generatedCode =
                ollamaService.generateResponse(prompt);

        logger.info("AI Selenium script generated");

        return generatedCode;
    }
}
