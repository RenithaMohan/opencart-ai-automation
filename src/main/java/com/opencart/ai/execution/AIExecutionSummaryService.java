
package com.opencart.ai.execution;

import com.opencart.ai.OllamaService;

public class AIExecutionSummaryService {

    private final OllamaService ollamaService;
    private final TestExecutionSummaryPromptBuilder promptBuilder;

    public AIExecutionSummaryService() {
        this.ollamaService = new OllamaService();
        this.promptBuilder =
                new TestExecutionSummaryPromptBuilder();
    }

    public String generateSummary(TestExecutionStats stats)
            throws Exception {

        if (stats == null) {
            throw new IllegalArgumentException(
                    "Execution statistics cannot be null");
        }

        String prompt = promptBuilder.buildPrompt(stats);

        return ollamaService.generateResponse(prompt);
    }
}
