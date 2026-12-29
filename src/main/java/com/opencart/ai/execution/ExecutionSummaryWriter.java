
package com.opencart.ai.execution;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ExecutionSummaryWriter {

    public Path writeSummary(
            TestExecutionStats stats,
            String aiSummary) throws IOException {

        Path directory = Paths.get(
                "target",
                "ai-execution-summary"
        );

        Files.createDirectories(directory);

        String fileName = "AI_Execution_Summary_"
                + System.currentTimeMillis() + ".txt";

        Path file = directory.resolve(fileName);

        String content = """
                AI-POWERED TEST EXECUTION SUMMARY
                =================================

                ACTUAL TESTNG EXECUTION STATISTICS

                Total Tests: %d
                Passed Tests: %d
                Failed Tests: %d
                Skipped Tests: %d

                Pass Percentage: %.2f%%
                Fail Percentage: %.2f%%

                Execution Duration: %d milliseconds

                =================================

                AI-GENERATED ANALYSIS

                %s

                =================================
                Note: AI observations are suggestions.
                Review them before sharing as QA findings.
                """.formatted(
                    stats.totalTests(),
                    stats.passedTests(),
                    stats.failedTests(),
                    stats.skippedTests(),
                    stats.getPassPercentage(),
                    stats.getFailPercentage(),
                    stats.executionDurationMillis(),
                    aiSummary == null
                            ? "AI analysis unavailable."
                            : aiSummary
                );

        Files.writeString(
                file,
                content,
                StandardCharsets.UTF_8
        );

        return file;
    }
}
