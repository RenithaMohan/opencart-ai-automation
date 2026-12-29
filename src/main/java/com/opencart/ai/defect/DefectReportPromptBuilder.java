
package com.opencart.ai.defect;

public class DefectReportPromptBuilder {

    public String buildPrompt(
            String module,
            String requirementId,
            String requirement,
            String testCaseId,
            String environment,
            String preconditions,
            String steps,
            String expectedResult,
            String actualResult,
            String evidence) {

        return """
                Act as an experienced Senior QA Engineer.

                Generate a professional software defect report
                using only the information supplied below.

                DEFECT DETAILS:

                Module: %s
                Requirement ID: %s
                Requirement: %s
                Test Case ID: %s
                Environment: %s
                Preconditions: %s
                Steps Performed: %s
                Expected Result: %s
                Actual Result: %s
                Evidence: %s

                INSTRUCTIONS:

                1. Generate a clear and concise defect title.
                2. Suggest severity and priority based on the
                   supplied impact and evidence.
                3. Do not invent missing information.
                4. Use "Not provided" when a field is missing.
                5. Write reproduction steps clearly and in order.
                6. Do not claim a root cause is confirmed.
                7. If root cause is unknown, say
                   "Requires investigation".
                8. Do not create a fake defect ID.
                9. Do not change the expected or actual result.
                10. Return only valid JSON.
                11. Do not include Markdown code fences.

                OUTPUT JSON FORMAT:

                {
                  "defectTitle": "",
                  "module": "",
                  "requirementId": "",
                  "testCaseId": "",
                  "environment": "",
                  "severity": "",
                  "priority": "",
                  "preconditions": "",
                  "stepsToReproduce": "",
                  "expectedResult": "",
                  "actualResult": "",
                  "evidence": "",
                  "suspectedRootCause": "",
                  "recommendation": ""
                }
                """.formatted(
                    safe(module),
                    safe(requirementId),
                    safe(requirement),
                    safe(testCaseId),
                    safe(environment),
                    safe(preconditions),
                    safe(steps),
                    safe(expectedResult),
                    safe(actualResult),
                    safe(evidence)
                );
    }

    private String safe(String value) {
        return value == null || value.isBlank()
                ? "Not provided"
                : value;
    }
}
