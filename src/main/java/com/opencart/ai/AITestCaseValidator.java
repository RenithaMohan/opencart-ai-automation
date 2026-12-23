package com.opencart.ai;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.opencart.ai.model.AITestCase;

public class AITestCaseValidator {

    private AITestCaseValidator() {
        // Utility class
    }

    public static void validate(List<AITestCase> testCases) {

        if (testCases == null || testCases.isEmpty()) {
            throw new IllegalArgumentException(
                    "Test case list is empty");
        }

        Set<String> ids = new HashSet<>();

        for (AITestCase testCase : testCases) {

            if (testCase.getTestCaseId() == null
                    || testCase.getTestCaseId().isBlank()) {

                throw new IllegalArgumentException(
                        "Test Case ID is missing");
            }

            if (!ids.add(testCase.getTestCaseId())) {
                throw new IllegalArgumentException(
                        "Duplicate Test Case ID: "
                        + testCase.getTestCaseId());
            }

            if (testCase.getTestCaseTitle() == null
                    || testCase.getTestCaseTitle().isBlank()) {

                throw new IllegalArgumentException(
                        "Test Case Title is missing");
            }

            if (testCase.getExpectedResult() == null
                    || testCase.getExpectedResult().isBlank()) {

                throw new IllegalArgumentException(
                        "Expected Result is missing for "
                        + testCase.getTestCaseId());
            }

            if (testCase.getTestSteps() == null
                    || testCase.getTestSteps().isEmpty()) {

                throw new IllegalArgumentException(
                        "Test Steps are missing for "
                        + testCase.getTestCaseId());
            }
        }
    }
}