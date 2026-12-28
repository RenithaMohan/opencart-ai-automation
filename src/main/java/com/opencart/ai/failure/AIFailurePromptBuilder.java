
package com.opencart.ai.failure;

public class AIFailurePromptBuilder {

    public static String buildPrompt(
            String testName,
            String testClass,
            String exceptionName,
            String errorMessage,
            String stackTrace,
            String executionLogs) {

        return """
                Act as a Senior QA Automation Engineer.

                Analyse the following Selenium automation failure.

                Test Name:
                %s

                Test Class:
                %s

                Exception Type:
                %s

                Error Message:
                %s

                Stack Trace:
                %s

                Execution Logs:
                %s

                Provide the analysis using these sections:

                1. Failure Summary
                2. Possible Root Cause
                3. Evidence Supporting the Analysis
                4. Other Possible Causes
                5. Recommended Debugging Steps
                6. Suggested Automation Code Improvement
                7. Is Application Investigation Required?

                Rules:
                - Analyse only the information provided.
                - Do not claim an unverified root cause as confirmed.
                - Clearly distinguish facts from assumptions.
                - Do not invent missing application details.
                - Do not expose or repeat passwords or tokens.
                - Provide practical Selenium and Java suggestions.
                - If information is insufficient, state what is missing.
                - Do not generate an entire automation framework.
                """.formatted(
                    testName,
                    testClass,
                    exceptionName,
                    errorMessage,
                    stackTrace,
                    executionLogs
                );
    }
}
