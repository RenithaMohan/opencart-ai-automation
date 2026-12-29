
package com.opencart.ai.defect;

import java.util.ArrayList;
import java.util.List;

public class DefectReportValidator {

    public List<String> validate(DefectReport report) {

        List<String> errors = new ArrayList<>();

        if (report == null) {
            errors.add("Defect report is null");
            return errors;
        }

        check(report.defectTitle(),
                "Defect title", errors);

        check(report.module(),
                "Module", errors);

        check(report.testCaseId(),
                "Test case ID", errors);

        check(report.expectedResult(),
                "Expected result", errors);

        check(report.actualResult(),
                "Actual result", errors);

        check(report.stepsToReproduce(),
                "Steps to reproduce", errors);

        return errors;
    }

    private void check(
            String value,
            String field,
            List<String> errors) {

        if (value == null
                || value.isBlank()
                || value.equalsIgnoreCase("Not provided")) {

            errors.add(field + " is missing");
        }
    }
}
