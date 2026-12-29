
package com.opencart.ai.execution;

import java.util.List;

public record TestExecutionStats(
        int totalTests,
        int passedTests,
        int failedTests,
        int skippedTests,
        long executionDurationMillis,
        List<String> failedTestDetails
) {
    public TestExecutionStats {
        failedTestDetails = failedTestDetails == null
                ? List.of()
                : List.copyOf(failedTestDetails);
    }

    public double getPassPercentage() {
        if (totalTests == 0) {
            return 0.0;
        }

        return (passedTests * 100.0) / totalTests;
    }

    public double getFailPercentage() {
        if (totalTests == 0) {
            return 0.0;
        }

        return (failedTests * 100.0) / totalTests;
    }
}
