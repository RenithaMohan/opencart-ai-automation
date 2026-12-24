
package com.opencart.tests;

import java.nio.file.Path;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.ai.OllamaService;
import com.opencart.ai.testdata.AIExcelDataWriter;
import com.opencart.ai.testdata.AITestData;
import com.opencart.ai.testdata.AITestDataParser;
import com.opencart.ai.testdata.AITestDataPromptBuilder;
import com.opencart.ai.testdata.AITestDataValidator;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AITestDataGenerationTest {

    private static final Logger logger =
            LogManager.getLogger(
                    AITestDataGenerationTest.class);

    @Test(groups = {"ai-test-data"})
    public void generateAndExportAITestData() throws Exception {

        logger.info("Starting AI test data generation");

        // Step 1: Create Ollama service
        OllamaService ollamaService = new OllamaService();

        // Step 2: Build AI prompt
        String prompt =
                AITestDataPromptBuilder.buildPrompt();

        // Step 3: Generate data using local AI
        String response =
                ollamaService.generateResponse(prompt);

        Assert.assertNotNull(response,
                "AI response should not be null");

        Assert.assertFalse(response.isBlank(),
                "AI response should not be empty");

        logger.info("AI response received");

        // Step 4: Parse JSON response
        AITestDataParser parser = new AITestDataParser();

        List<AITestData> dataList =
                parser.parse(response);

        // Step 5: Validate generated data
        AITestDataValidator.validate(dataList);
        
        AITestDataValidator.validateCategoryDistribution(dataList);

        Assert.assertEquals(
                dataList.size(),
                8,
                "Expected exactly 8 test data records");

        // Step 6: Export to Excel
        Path outputFile = Path.of(
                "target",
                "ai-generated",
                "AI_Generated_TestData.xlsx"
        );

        AIExcelDataWriter writer =
                new AIExcelDataWriter();

        writer.writeToExcel(dataList, outputFile);

        // Step 7: Verify Excel file
        Assert.assertTrue(
                java.nio.file.Files.exists(outputFile),
                "Excel file should be created");

        Assert.assertTrue(
                java.nio.file.Files.size(outputFile) > 0,
                "Excel file should not be empty");

        logger.info("AI test data exported successfully");

        System.out.println(
                "Generated test data count: "
                + dataList.size());

        System.out.println(
                "Excel file: "
                + outputFile.toAbsolutePath());

        logger.info("AI test data generation completed");
    }
}
