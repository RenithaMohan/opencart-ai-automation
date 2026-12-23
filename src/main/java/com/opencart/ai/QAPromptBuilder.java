
package com.opencart.ai;

public class QAPromptBuilder {

    private QAPromptBuilder() {
        // Utility class
    }

    public static String buildTestCasePrompt(
            String module,
            String requirements,
            int numberOfTestCases) {

        return """
                Act as a Senior QA Engineer.

                Application: OpenCart E-commerce
                Module: %s

                Requirements:
                %s

                Generate %d detailed functional test cases.

                For every test case include:
                1. Test Case ID
                2. Test Case Title
                3. Test Scenario
                4. Preconditions
                5. Test Steps
                6. Test Data
                7. Expected Result
                8. Test Type
                9. Priority

                Include positive, negative and boundary scenarios
                wherever supported by the requirements.

                Return a valid JSON array only.
                Do not use Markdown code fences.
                Do not add explanations outside the JSON.
                Do not invent unsupported application behavior.

                Expected JSON structure:

                [
                  {
                    "testCaseId": "LOGIN_TC_001",
                    "testCaseTitle": "Example title",
                    "testScenario": "Example scenario",
                    "preconditions": "Example precondition",
                    "testSteps": [
                      "Step 1",
                      "Step 2"
                    ],
                    "testData": "Example data",
                    "expectedResult": "Example result",
                    "testType": "Positive",
                    "priority": "High"
                  }
                ]
                """.formatted(
                    module,
                    requirements,
                    numberOfTestCases
                );
    }
}
