
package com.opencart.tests;

import java.util.List;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.utils.ExcelUtils;

public class ExcelValidationTest {

    private static final String FILE =
            "testdata/TestData.xlsx";
    

    @Test
    public void verifyStringCell() {

        String actual = ExcelUtils.getCellData(
            FILE, "ExcelValidation", 1, 0
        );

        Assert.assertEquals(actual, "OpenCart");
        
    }

    @Test
    public void verifyNumericCell() {

        String actual = ExcelUtils.getCellData(
            FILE, "ExcelValidation", 1, 1
        );

        Assert.assertEquals(actual, "100");
    }

    @Test
    public void verifyBooleanCell() {

        String actual = ExcelUtils.getCellData(
            FILE, "ExcelValidation", 1, 2
        );

        Assert.assertEquals(actual, "TRUE");
    }

    @Test
    public void verifyFormulaCell() {

        String actual = ExcelUtils.getCellData(
            FILE, "ExcelValidation", 1, 3
        );

        Assert.assertEquals(actual, "200");
    }

    @Test
    public void verifyBlankCell() {

        String actual = ExcelUtils.getCellData(
            FILE, "ExcelValidation", 1, 4
        );

        Assert.assertEquals(actual, "");
    }

    @Test
    public void verifyLeadingZero() {

        String actual = ExcelUtils.getCellData(
            FILE, "ExcelValidation", 1, 5
        );
       

        Assert.assertEquals(
            actual, "987654321"
        );
    }

    @Test
    public void verifyRowCount() {

        int actual = ExcelUtils.getRowCount(
            FILE, "RegistrationData"
        );
        
        Assert.assertEquals(actual, 16);
    }

    @Test
    public void verifyColumnCount() {

        int actual = ExcelUtils.getColumnCount(
            FILE, "RegistrationData"
        );

        Assert.assertEquals(actual, 12);
    }

    @Test
    public void verifySheetData() {

        List<Map<String, String>> records =
                ExcelUtils.getSheetData(
                    FILE, "RegistrationData"
                );

        Assert.assertEquals(records.size(), 15);

        Assert.assertEquals(
            records.get(0).get("TestCaseID"),
            "TC-REG-001"
        );
    }

    @Test
    public void verifyRunModeFiltering() {

        Object[][] data =
                ExcelUtils.getEnabledTestData(
                    FILE, "RegistrationData"
                );
        System.out.println("Actual: " + data.length);
        Assert.assertEquals(data.length, 15);
    }

    @Test(
        expectedExceptions =
            IllegalArgumentException.class
    )
    public void verifyInvalidSheet() {

        ExcelUtils.getSheetData(
            FILE, "InvalidSheet"
        );
    }

    @Test(
        expectedExceptions =
            IllegalArgumentException.class
    )
    public void verifyMissingFile() {

        ExcelUtils.getSheetData(
            "testdata/MissingFile.xlsx",
            "LoginData"
        );
    }
}
