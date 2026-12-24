
package com.opencart.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.opencart.ai.OllamaService;

public class OllamaConnectionTest {

    private static final Logger logger =
            LogManager.getLogger(OllamaConnectionTest.class);

    @Test(groups = {"ai-api"})
    public void verifyOllamaConnection() throws Exception {

        logger.info("Starting Ollama connection test");

        OllamaService service = new OllamaService();

        String prompt =
                "Explain smoke testing in software testing "
                + "using three simple points.";

        String response = service.generateResponse(prompt);

        Assert.assertNotNull(response,
                "AI response should not be null");

        Assert.assertFalse(response.isBlank(),
                "AI response should not be empty");

        System.out.println("AI Generated Response:");
        System.out.println(response);

        logger.info("Ollama connection test completed");
    }
    
    
}
