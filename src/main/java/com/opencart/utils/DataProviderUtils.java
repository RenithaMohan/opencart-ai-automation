
package com.opencart.utils;

import org.testng.annotations.DataProvider;

public final class DataProviderUtils {

    private static final String TEST_DATA_FILE =
            "testdata/TestData.xlsx";

    private DataProviderUtils() {
        // Prevent object creation
    }

    @DataProvider(
        name = "registrationData",
        parallel = false
    )
    public static Object[][] getRegistrationData() {

        return ExcelUtils.getEnabledTestData(
            TEST_DATA_FILE,
            "RegistrationData"
        );
    }

    @DataProvider(
        name = "loginData",
        parallel = false
    )
    public static Object[][] getLoginData() {

        return ExcelUtils.getEnabledTestData(
            TEST_DATA_FILE,
            "LoginData"
        );
    }

    @DataProvider(
        name = "searchData",
        parallel = false
    )
    public static Object[][] getSearchData() {

        return ExcelUtils.getEnabledTestData(
            TEST_DATA_FILE,
            "SearchData"
        );
    }
}
