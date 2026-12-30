
package com.opencart.ai.validation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class AIValidationReportWriter {

    public Path writeReport(
            List<AIValidationResult> results)
            throws IOException {

        Path directory = Paths.get(
                "target",
                "ai-validation-reports"
        );

        Files.createDirectories(directory);

        int passed = 0;
        int failed = 0;

        StringBuilder content = new StringBuilder();

        content.append("AI INTEGRATION VALIDATION REPORT\n");
        content.append("================================\n\n");

        for (AIValidationResult result : results) {

            if (result.passed()) {
                passed++;
            } else {
                failed++;
            }

            content.append("Test: ")
                    .append(result.testName())
                    .append("\n");

            content.append("Status: ")
                    .append(result.passed() ? "PASS" : "FAIL")
                    .append("\n");

            content.append("Message: ")
                    .append(result.message())
                    .append("\n");

            content.append("Response Time: ")
                    .append(result.responseTimeMillis())
                    .append(" ms\n");

            content.append("--------------------------------\n");
        }

        content.append("\nTOTAL CHECKS: ")
                .append(results.size());

        content.append("\nPASSED: ")
                .append(passed);

        content.append("\nFAILED: ")
                .append(failed);

        content.append("\n================================\n");

        Path file = directory.resolve(
                "AI_Validation_Report_"
                + System.currentTimeMillis()
                + ".txt"
        );

        Files.writeString(
                file,
                content.toString(),
                StandardCharsets.UTF_8
        );

        return file;
    }
}
