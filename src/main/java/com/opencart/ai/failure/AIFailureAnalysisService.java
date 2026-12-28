
package com.opencart.ai.failure;

import java.io.IOException;

import com.opencart.ai.OllamaService;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AIFailureAnalysisService {

    private static final Logger logger =
            LogManager.getLogger(AIFailureAnalysisService.class);

    private final OllamaService ollamaService;

    public AIFailureAnalysisService() {
        ollamaService = new OllamaService();
    }

    public String analyseFailure(
            String testName,
            String testClass,
            String exceptionName,
            String errorMessage,
            String stackTrace,
            String executionLogs)
            throws IOException, InterruptedException {

        logger.info("Starting AI failure analysis");

        String prompt =
                AIFailurePromptBuilder.buildPrompt(
                        testName,
                        testClass,
                        exceptionName,
                        errorMessage,
                        stackTrace,
                        executionLogs
                );

        String analysis =
                ollamaService.generateResponse(prompt);

        if (analysis == null || analysis.isBlank()) {
            throw new IOException(
                    "AI failure analysis response is empty");
        }

        logger.info("AI failure analysis completed");

        return analysis;
    }
}
 