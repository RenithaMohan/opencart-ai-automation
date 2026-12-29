
package com.opencart.ai.execution;

public class TestExecutionSummaryPromptBuilder {

    public String buildPrompt(TestExecutionStats stats) {

        return """
                Act as a Senior QA Automation Engineer.

                Analyse the following TestNG execution results
                and prepare a professional test execution summary.

                ACTUAL EXECUTION STATISTICS:

                Total Tests: %d
                Passed Tests: %d
                Failed Tests: %d
                Skipped Tests: %d
                Pass Percentage: %.2f%%
                Fail Percentage: %.2f%%
                Execution Duration: %d milliseconds

                FAILED TEST DETAILS:

                %s

                INSTRUCTIONS:

                1. Summarise the execution outcome.
                2. Identify the important failures from the
                   supplied failure details.
                3. Identify possible recurring failure patterns
                   only when supported by the supplied data.
                4. Suggest practical investigation steps.
                5. Mention skipped tests separately.
                6. Do not invent test names or failure messages.
                7. Do not claim that a possible root cause
                   is confirmed.
                8. Do not change the supplied statistics.
                9. If there are no failed tests, mention that.
                10. If information is insufficient, say so.
                11. Return a concise professional report.

                Include these sections:

                1. Execution Overview
                2. Test Result Analysis
                3. Failure Observations
                4. Skipped Test Observations
                5. Recommendations
                6. Overall QA Assessment
                """.formatted(
                    stats.totalTests(),
                    stats.passedTests(),
                    stats.failedTests(),
                    stats.skippedTests(),
                    stats.getPassPercentage(),
                    stats.getFailPercentage(),
                    stats.executionDurationMillis(),
                    formatFailures(stats)
                );
    }

    private String formatFailures(TestExecutionStats stats) {

        if (stats.failedTestDetails().isEmpty()) {
            return "No failed test details were provided.";
        }

        return String.join("\n", stats.failedTestDetails());
    }
}
