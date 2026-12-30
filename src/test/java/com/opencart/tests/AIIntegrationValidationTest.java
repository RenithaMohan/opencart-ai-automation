
package com.opencart.tests;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.ai.validation.AIIntegrationTestService;
import com.opencart.ai.validation.AIValidationReportWriter;
import com.opencart.ai.validation.AIValidationResult;

public class AIIntegrationValidationTest {

    @Test(groups = {"ai-validation"})
    public void validateLocalAIIntegration() throws Exception {

        AIIntegrationTestService service =
                new AIIntegrationTestService();

        AIValidationResult result =
                service.validateOllamaResponse();

        List<AIValidationResult> results =
                new ArrayList<>();

        results.add(result);

        AIValidationReportWriter writer =
                new AIValidationReportWriter();

        Path reportPath = writer.writeReport(results);

        System.out.println("Validation Status: "
                + (result.passed() ? "PASS" : "FAIL"));

        System.out.println("Message: " + result.message());

        System.out.println("Response Time: "
                + result.responseTimeMillis() + " ms");

        System.out.println("Report: " + reportPath);

        Assert.assertTrue(
                result.passed(),
                "Ollama integration validation failed: "
                + result.message()
        );
    }
}
