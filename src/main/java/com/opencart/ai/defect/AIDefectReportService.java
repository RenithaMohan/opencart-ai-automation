
package com.opencart.ai.defect;

import java.nio.file.Path;
import java.util.List;

import com.opencart.ai.OllamaService;

public class AIDefectReportService {

    private final OllamaService ollamaService;
    private final DefectReportPromptBuilder promptBuilder;
    private final DefectReportParser parser;
    private final DefectReportValidator validator;
    private final DefectReportWriter writer;

    public AIDefectReportService() {

        this.ollamaService = new OllamaService();
        this.promptBuilder = new DefectReportPromptBuilder();
        this.parser = new DefectReportParser();
        this.validator = new DefectReportValidator();
        this.writer = new DefectReportWriter();
    }

    public Path generateDefectReport(
            String module,
            String requirementId,
            String requirement,
            String testCaseId,
            String environment,
            String preconditions,
            String steps,
            String expectedResult,
            String actualResult,
            String evidence) throws Exception {

        String prompt = promptBuilder.buildPrompt(
                module,
                requirementId,
                requirement,
                testCaseId,
                environment,
                preconditions,
                steps,
                expectedResult,
                actualResult,
                evidence
        );

        String aiResponse =
                ollamaService.generateResponse(prompt);

        System.out.println("Raw AI Response:");
        System.out.println(aiResponse);

        DefectReport report = parser.parse(aiResponse);

        List<String> errors = validator.validate(report);

        if (!errors.isEmpty()) {
            throw new IllegalStateException(
                    "Generated report failed validation: "
                    + String.join(", ", errors)
            );
        }

        return writer.writeReport(report);
    }
}
