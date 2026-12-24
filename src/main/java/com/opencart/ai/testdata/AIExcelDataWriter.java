
package com.opencart.ai.testdata;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class AIExcelDataWriter {

    public void writeToExcel(
            List<AITestData> dataList,
            Path outputFile) throws IOException {

        if (dataList == null || dataList.isEmpty()) {
            throw new IllegalArgumentException(
                    "No test data available for Excel export");
        }

        Path parent = outputFile.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("AI Test Data");

            // Create header row
            Row header = sheet.createRow(0);

            String[] columns = {
                "Test Data ID",
                "Category",
                "First Name",
                "Last Name",
                "Email",
                "Password",
                "Confirm Password",
                "Description"
            };

            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }

            // Add test data records
            int rowNumber = 1;

            for (AITestData data : dataList) {

                Row row = sheet.createRow(rowNumber++);

                row.createCell(0).setCellValue(
                        safe(data.getTestDataId()));

                row.createCell(1).setCellValue(
                        safe(data.getCategory()));

                row.createCell(2).setCellValue(
                        safe(data.getFirstName()));

                row.createCell(3).setCellValue(
                        safe(data.getLastName()));

                row.createCell(4).setCellValue(
                        safe(data.getEmail()));

                row.createCell(5).setCellValue(
                        safe(data.getPassword()));

                row.createCell(6).setCellValue(
                        safe(data.getConfirmPassword()));

                row.createCell(7).setCellValue(
                        safe(data.getDescription()));
            }

            // Adjust column widths
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            try (var outputStream =
                    Files.newOutputStream(outputFile)) {

                workbook.write(outputStream);
            }
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
