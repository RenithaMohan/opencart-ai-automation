
package com.opencart.ai.validation;

import com.opencart.ai.OllamaService;

public class AIIntegrationTestService {

    private final OllamaService ollamaService;
    private final AIResponseValidator validator;

    public AIIntegrationTestService() {

        this.ollamaService = new OllamaService();
        this.validator = new AIResponseValidator();
    }

    public AIValidationResult validateOllamaResponse() {

        long startTime = System.currentTimeMillis();

        try {

            String prompt = """
                    Act as a software testing trainer.

                    Explain smoke testing in software testing
                    using exactly three simple points.

                    Return plain text.
                    """;

            String response =
                    ollamaService.generateResponse(prompt);

            long duration =
                    System.currentTimeMillis() - startTime;

            var errors =
                    validator.validateTextResponse(response);

            if (!errors.isEmpty()) {

                return new AIValidationResult(
                        "Ollama response validation",
                        false,
                        String.join("; ", errors),
                        duration
                );
            }

            return new AIValidationResult(
                    "Ollama response validation",
                    true,
                    "AI returned a non-empty response",
                    duration
            );

        } catch (Exception e) {

            long duration =
                    System.currentTimeMillis() - startTime;

            return new AIValidationResult(
                    "Ollama response validation",
                    false,
                    e.getClass().getSimpleName()
                    + ": " + e.getMessage(),
                    duration
            );
        }
    }
}
