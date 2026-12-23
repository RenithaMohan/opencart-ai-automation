
package com.opencart.ai;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.opencart.ai.model.AITestCase;

public class AIExcelWriter {

    private AIExcelWriter() {
        // Utility class
    }

    public static void exportTestCases(
            List<AITestCase> testCases,
            String filePath) throws Exception {

        File file = new File(filePath);

        File parent = file.getParentFile();

        if (parent != null) {
            parent.mkdirs();
        }

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet =
                    workbook.createSheet("AI Test Cases");

            String[] headers = {
                "Test Case ID",
                "Test Case Title",
                "Test Scenario",
                "Preconditions",
                "Test Steps",
                "Test Data",
                "Expected Result",
                "Test Type",
                "Priority"
            };

            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i)
                        .setCellValue(headers[i]);
            }

            int rowNumber = 1;

            for (AITestCase testCase : testCases) {

                Row row = sheet.createRow(rowNumber++);

                row.createCell(0).setCellValue(
                        safe(testCase.getTestCaseId()));

                row.createCell(1).setCellValue(
                        safe(testCase.getTestCaseTitle()));

                row.createCell(2).setCellValue(
                        safe(testCase.getTestScenario()));

                row.createCell(3).setCellValue(
                        safe(testCase.getPreconditions()));

                String steps = "";

                if (testCase.getTestSteps() != null) {
                    steps = String.join(
                            "\n",
                            testCase.getTestSteps());
                }

                row.createCell(4).setCellValue(steps);

                row.createCell(5).setCellValue(
                        safe(testCase.getTestData()));

                row.createCell(6).setCellValue(
                        safe(testCase.getExpectedResult()));

                row.createCell(7).setCellValue(
                        safe(testCase.getTestType()));

                row.createCell(8).setCellValue(
                        safe(testCase.getPriority()));
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream output =
                    new FileOutputStream(file)) {

                workbook.write(output);
            }
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
