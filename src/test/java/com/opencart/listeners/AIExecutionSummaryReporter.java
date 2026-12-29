
package com.opencart.listeners;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.testng.IReporter;
import org.testng.ISuite;
import org.testng.ISuiteResult;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.xml.XmlSuite;

import com.opencart.ai.execution.AIExecutionSummaryService;
import com.opencart.ai.execution.ExecutionSummaryWriter;
import com.opencart.ai.execution.TestExecutionStats;

public class AIExecutionSummaryReporter implements IReporter {

    @Override
    public void generateReport(
            List<XmlSuite> xmlSuites,
            List<ISuite> suites,
            String outputDirectory) {

        int passed = 0;
        int failed = 0;
        int skipped = 0;

        long earliestStart = Long.MAX_VALUE;
        long latestEnd = 0;

        List<String> failedDetails = new ArrayList<>();

        for (ISuite suite : suites) {

            for (ISuiteResult suiteResult
                    : suite.getResults().values()) {

                ITestContext context =
                        suiteResult.getTestContext();

                passed += context.getPassedTests()
                        .getAllResults().size();

                failed += context.getFailedTests()
                        .getAllResults().size();

                skipped += context.getSkippedTests()
                        .getAllResults().size();

                collectFailedDetails(
                        context,
                        failedDetails
                );

                earliestStart = Math.min(
                        earliestStart,
                        context.getStartDate().getTime()
                );

                latestEnd = Math.max(
                        latestEnd,
                        context.getEndDate().getTime()
                );
            }
        }

        int total = passed + failed + skipped;

        long duration = total == 0
                ? 0
                : Math.max(0, latestEnd - earliestStart);

        TestExecutionStats stats = new TestExecutionStats(
                total,
                passed,
                failed,
                skipped,
                duration,
                failedDetails
        );

        System.out.println(
                "Collected TestNG execution statistics:"
        );

        System.out.println("Total: " + total);
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Skipped: " + skipped);

        try {

            AIExecutionSummaryService aiService =
                    new AIExecutionSummaryService();

            String aiSummary =
                    aiService.generateSummary(stats);

            ExecutionSummaryWriter writer =
                    new ExecutionSummaryWriter();

            Path reportPath =
                    writer.writeSummary(stats, aiSummary);

            System.out.println(
                    "AI execution summary saved: " + reportPath
            );

        } catch (Exception e) {

            System.err.println(
                    "AI execution summary generation failed: "
                    + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    private void collectFailedDetails(
            ITestContext context,
            List<String> failedDetails) {

        for (ITestResult result
                : context.getFailedTests().getAllResults()) {

            String testName =
                    result.getMethod().getMethodName();

            Throwable throwable = result.getThrowable();

            String message = throwable == null
                    ? "Failure message not available"
                    : throwable.getMessage();

            if (message == null || message.isBlank()) {
                message = throwable == null
                        ? "Failure message not available"
                        : throwable.getClass().getSimpleName();
            }

            // Keep the prompt reasonably small.
            if (message.length() > 500) {
                message = message.substring(0, 500)
                        + "...";
            }

            failedDetails.add(
                    "Test: " + testName
                    + " | Failure: " + message
            );
        }
    }
}
