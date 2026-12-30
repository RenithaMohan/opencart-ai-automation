
package com.opencart.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.ai.OllamaService;

public class AIPerformanceValidationTest {

    @Test(groups = {"ai-validation"})
    public void measureOllamaResponseTime() throws Exception {

        OllamaService service = new OllamaService();

        long start = System.currentTimeMillis();

        String response = service.generateResponse(
                "Explain regression testing in three points."
        );

        long duration =
                System.currentTimeMillis() - start;

        Assert.assertNotNull(response);
        Assert.assertFalse(response.isBlank());

        System.out.println(
                "AI Response Time: " + duration + " ms"
        );
    }
}
