package com.opencart.tests;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.ai.OpenAIService;

public class OpenAIConnectionTest {

    private static final Logger logger =
            LogManager.getLogger(OpenAIConnectionTest.class);

    @Test(groups = {"ai-api"})
    public void verifyOpenAIConnection() throws Exception {

        logger.info("Starting OpenAI connection test");

        OpenAIService service = new OpenAIService();

        String prompt =
                "Explain smoke testing in software testing "
                + "using three simple bullet points.";

        String response = service.generateText(prompt);

        logger.info("AI response received");

        Assert.assertNotNull(
                response,
                "AI response should not be null");

        Assert.assertFalse(
                response.isBlank(),
                "AI response should not be empty");

        System.out.println("OpenAI Response:");
        System.out.println(response);

        logger.info("OpenAI connection test completed");
    }
}