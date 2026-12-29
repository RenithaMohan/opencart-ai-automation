
package com.opencart.ai.defect;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DefectReportWriter {

    public Path writeReport(DefectReport report)
            throws IOException {

        Path directory = Paths.get(
                "target",
                "ai-defect-reports"
        );

        Files.createDirectories(directory);

        String fileName = "AI_Defect_Report_"
                + System.currentTimeMillis() + ".txt";

        Path file = directory.resolve(fileName);

        String content = """
                AI-GENERATED DEFECT REPORT
                ==========================

                Defect Title: %s

                Module: %s
                Requirement ID: %s
                Test Case ID: %s
                Environment: %s

                Severity: %s
                Priority: %s

                Preconditions:
                %s

                Steps to Reproduce:
                %s

                Expected Result:
                %s

                Actual Result:
                %s

                Evidence:
                %s

                Suspected Root Cause:
                %s

                Recommendation:
                %s

                ==========================
                REVIEW REQUIRED BEFORE SUBMISSION
                """.formatted(
                    value(report.defectTitle()),
                    value(report.module()),
                    value(report.requirementId()),
                    value(report.testCaseId()),
                    value(report.environment()),
                    value(report.severity()),
                    value(report.priority()),
                    value(report.preconditions()),
                    value(report.stepsToReproduce()),
                    value(report.expectedResult()),
                    value(report.actualResult()),
                    value(report.evidence()),
                    value(report.suspectedRootCause()),
                    value(report.recommendation())
                );

        Files.writeString(
                file,
                content,
                StandardCharsets.UTF_8
        );

        return file;
    }

    private String value(String value) {
        return value == null ? "Not provided" : value;
    }
}
