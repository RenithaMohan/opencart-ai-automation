
package com.opencart.ai.failure;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class AIFailureReportWriter {

    public static Path saveReport(
            String testName,
            String analysis) throws IOException {

        Path reportDirectory = Path.of(
                "target",
                "ai-failure-analysis",
                "reports"
        );

        Files.createDirectories(reportDirectory);

        String safeName = testName.replaceAll(
                "[^a-zA-Z0-9._-]",
                "_"
        );

        String fileName =
                safeName + "_AI_Analysis.txt";

        Path reportFile =
                reportDirectory.resolve(fileName);

        Files.writeString(reportFile, analysis);

        return reportFile;
    }
}
