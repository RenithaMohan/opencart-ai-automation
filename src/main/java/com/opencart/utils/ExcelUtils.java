
package com.opencart.utils;

import java.io.InputStream;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.Set;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;

public final class ExcelUtils {

    private ExcelUtils() {
        // Prevent object creation
    }

    // Open workbook from classpath

    private static Workbook openWorkbook(
            String resourcePath) throws IOException {

        InputStream stream = ExcelUtils.class
                .getClassLoader()
                .getResourceAsStream(resourcePath);

        if (stream == null) {

            throw new IllegalArgumentException(
                "Excel resource not found: "
                + resourcePath
            );
        }

        try (InputStream input = stream) {

            return WorkbookFactory.create(input);
        }
    }

    // Retrieve worksheet

    private static Sheet getSheet(
            Workbook workbook, String sheetName) {

        Sheet sheet = workbook.getSheet(sheetName);

        if (sheet == null) {

            throw new IllegalArgumentException(
                "Worksheet not found: " + sheetName
            );
        }

        return sheet;
    }

    // Retrieve formatted cell value

    private static String formatCell(
            Row row,
            int column,
            DataFormatter formatter,
            FormulaEvaluator evaluator) {

        if (row == null) {
            return "";
        }

        Cell cell = row.getCell(
            column,
            Row.MissingCellPolicy.RETURN_BLANK_AS_NULL
        );

        if (cell == null) {
            return "";
        }

        return formatter.formatCellValue(
            cell, evaluator
        );
    }

    // Read individual cell

    public static String getCellData(
            String resourcePath,
            String sheetName,
            int rowIndex,
            int columnIndex) {

        if (rowIndex < 0 || columnIndex < 0) {

            throw new IllegalArgumentException(
                "Row and column indexes must be non-negative"
            );
        }

        try (Workbook workbook =
                openWorkbook(resourcePath)) {

            Sheet sheet =
                    getSheet(workbook, sheetName);

            DataFormatter formatter =
                    new DataFormatter();

            FormulaEvaluator evaluator =
                    workbook.getCreationHelper()
                            .createFormulaEvaluator();

            return formatCell(
                sheet.getRow(rowIndex),
                columnIndex,
                formatter,
                evaluator
            );

        } catch (IOException e) {

            throw new IllegalStateException(
                "Unable to read Excel cell", e
            );
        }
    }

    // Get number of defined rows

    public static int getRowCount(
            String resourcePath,
            String sheetName) {

        try (Workbook workbook =
                openWorkbook(resourcePath)) {

            return getSheet(workbook, sheetName)
                    .getPhysicalNumberOfRows();

        } catch (IOException e) {

            throw new IllegalStateException(
                "Unable to retrieve row count", e
            );
        }
    }

    // Get header column count

    public static int getColumnCount(
            String resourcePath,
            String sheetName) {

        try (Workbook workbook =
                openWorkbook(resourcePath)) {

            Sheet sheet =
                    getSheet(workbook, sheetName);

            Row header = sheet.getRow(0);

            if (header == null) {
                return 0;
            }

            return Math.max(
                0, header.getLastCellNum()
            );

        } catch (IOException e) {

            throw new IllegalStateException(
                "Unable to retrieve column count", e
            );
        }
    }

    // Read worksheet data using column headers

    public static List<Map<String, String>> getSheetData(
            String resourcePath,
            String sheetName) {

        List<Map<String, String>> records =
                new ArrayList<>();

        try (Workbook workbook =
                openWorkbook(resourcePath)) {

            Sheet sheet =
                    getSheet(workbook, sheetName);

            DataFormatter formatter =
                    new DataFormatter();

            FormulaEvaluator evaluator =
                    workbook.getCreationHelper()
                            .createFormulaEvaluator();

            Row headerRow = sheet.getRow(0);

            if (headerRow == null
                    || headerRow.getLastCellNum() <= 0) {

                throw new IllegalArgumentException(
                    "Worksheet has no header: " + sheetName
                );
            }

            int columnCount =
                    headerRow.getLastCellNum();

            List<String> headers =
                    new ArrayList<>();

            Set<String> uniqueHeaders =
                    new HashSet<>();

            // Read and validate headers

            for (int col = 0;
                    col < columnCount; col++) {

                String header = formatCell(
                    headerRow,
                    col,
                    formatter,
                    evaluator
                ).trim();

                if (header.isEmpty()) {

                    throw new IllegalArgumentException(
                        "Blank header at column: " + col
                    );
                }

                if (!uniqueHeaders.add(header)) {

                    throw new IllegalArgumentException(
                        "Duplicate header: " + header
                    );
                }

                headers.add(header);
            }

            // Read data rows

            for (int rowIndex = 1;
                    rowIndex <= sheet.getLastRowNum();
                    rowIndex++) {

                Row row = sheet.getRow(rowIndex);

                if (row == null) {
                    continue;
                }

                Map<String, String> record =
                        new LinkedHashMap<>();

                boolean hasData = false;

                for (int col = 0;
                        col < columnCount; col++) {

                    String value = formatCell(
                        row,
                        col,
                        formatter,
                        evaluator
                    );

                    if (!value.isBlank()) {
                        hasData = true;
                    }

                    record.put(
                        headers.get(col), value
                    );
                }

                if (hasData) {
                    records.add(record);
                }
            }

            return records;

        } catch (IOException e) {

            throw new IllegalStateException(
                "Unable to read worksheet: "
                + sheetName, e
            );
        }
    }

    // Retrieve enabled test data

    public static Object[][] getEnabledTestData(
            String resourcePath,
            String sheetName) {

        List<Map<String, String>> records =
                getSheetData(
                    resourcePath, sheetName
                );

        List<Object[]> enabledRecords =
                new ArrayList<>();

        for (Map<String, String> record : records) {

            String runMode = record.get("RunMode");

            if (runMode == null) {

                throw new IllegalArgumentException(
                    "RunMode column is missing in "
                    + sheetName
                );
            }

            if ("Y".equalsIgnoreCase(runMode.trim())) {

                enabledRecords.add(
                    new Object[] { record }
                );

            } else if (
                    !"N".equalsIgnoreCase(runMode.trim())) {

                throw new IllegalArgumentException(
                    "Invalid RunMode: " + runMode
                    + " in " + sheetName
                );
            }
        }

        if (enabledRecords.isEmpty()) {

            throw new IllegalStateException(
                "No enabled test data in: " + sheetName
            );
        }

        return enabledRecords.toArray(
            new Object[0][]
        );
    }
}
