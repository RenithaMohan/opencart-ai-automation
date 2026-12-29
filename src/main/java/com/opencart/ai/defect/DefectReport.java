
package com.opencart.ai.defect;

public record DefectReport(
        String defectTitle,
        String module,
        String requirementId,
        String testCaseId,
        String environment,
        String severity,
        String priority,
        String preconditions,
        String stepsToReproduce,
        String expectedResult,
        String actualResult,
        String evidence,
        String suspectedRootCause,
        String recommendation
) {
}
