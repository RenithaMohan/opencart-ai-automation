
package com.opencart.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.testng.annotations.DataProvider;

public final class DataProviderUtils {

    private static final String TEST_DATA_FILE =
        "testdata/TestData.xlsx";

    private DataProviderUtils() {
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
        name = "registrationSmokeData",
        parallel = false
    )
    public static Object[][] getRegistrationSmokeData() {

        return filterRegistrationData(true);
    }

    @DataProvider(
        name = "registrationExtendedData",
        parallel = false
    )
    public static Object[][] getRegistrationExtendedData() {

        return filterRegistrationData(false);
    }

    private static Object[][] filterRegistrationData(
            boolean smokeOnly) {

        List<Map<String, String>> records =
            ExcelUtils.getSheetData(
                TEST_DATA_FILE,
                "RegistrationData"
            );

        List<Object[]> selected =
            new ArrayList<>();

        for (Map<String, String> record : records) {

            String runMode =
                record.get("RunMode");

            if (runMode == null) {

                throw new IllegalArgumentException(
                    "RunMode column is missing"
                );
            }

            if ("N".equalsIgnoreCase(runMode.trim())) {

                continue;
            }

            if (!"Y".equalsIgnoreCase(runMode.trim())) {

                throw new IllegalArgumentException(
                    "Invalid RunMode: " + runMode
                );
            }

            boolean isSmokeCase =
                "TC-REG-001".equals(
                    record.get("TestCaseID")
                );

            if (isSmokeCase == smokeOnly) {

                selected.add(
                    new Object[] { record }
                );
            }
        }

        if (selected.isEmpty()) {

            throw new IllegalStateException(
                "No enabled registration data "
                + "for the selected category"
            );
        }

        return selected.toArray(new Object[0][]);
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

@DataProvider(
    name = "loginSmokeData",
    parallel = false
)
public static Object[][] getLoginSmokeData() {

    return filterLoginData(true);
}

@DataProvider(
    name = "loginNegativeData",
    parallel = false
)
public static Object[][] getLoginNegativeData() {

    return filterLoginData(false);
}

private static Object[][] filterLoginData(
        boolean smokeOnly) {

    Object[][] enabledData =
        ExcelUtils.getEnabledTestData(
            TEST_DATA_FILE,
            "LoginData"
        );

    List<Object[]> selected =
        new ArrayList<>();

    for (Object[] row : enabledData) {

        if (!(row[0] instanceof Map<?, ?> data)) {

            throw new IllegalStateException(
                "Invalid login data structure"
            );
        }

        boolean isSmokeCase =
            "TC-LOGIN-001".equals(
                data.get("TestCaseID")
            );

        if (isSmokeCase == smokeOnly) {

            selected.add(row);
        }
    }

    if (selected.isEmpty()) {

        throw new IllegalStateException(
            "No enabled login cases "
            + "for the selected category"
        );
    }

    return selected.toArray(new Object[0][]);
}


@DataProvider(
    name = "searchSmokeData",
    parallel = false
)
public static Object[][] getSearchSmokeData() {

    return filterModuleData(
        "SearchData",
        "TC-SRCH-001",
        true
    );
}

@DataProvider(
    name = "searchExtendedData",
    parallel = false
)
public static Object[][] getSearchExtendedData() {

    return filterModuleData(
        "SearchData",
        "TC-SRCH-001",
        false
    );
}

@DataProvider(
    name = "productData",
    parallel = false
)
public static Object[][] getProductData() {

    return ExcelUtils.getEnabledTestData(
        TEST_DATA_FILE,
        "ProductData"
    );
}

@DataProvider(
    name = "productSmokeData",
    parallel = false
)
public static Object[][] getProductSmokeData() {

    return filterModuleData(
        "ProductData",
        "TC-PROD-001",
        true
    );
}

@DataProvider(
    name = "productExtendedData",
    parallel = false
)
public static Object[][] getProductExtendedData() {

    return filterModuleData(
        "ProductData",
        "TC-PROD-001",
        false
    );
}

private static Object[][] filterModuleData(
        String sheetName,
        String smokeTestCaseId,
        boolean smokeOnly) {

    Object[][] enabledData =
        ExcelUtils.getEnabledTestData(
            TEST_DATA_FILE,
            sheetName
        );

    List<Object[]> selected =
        new ArrayList<>();

    for (Object[] row : enabledData) {

        if (!(row[0] instanceof Map<?, ?> data)) {

            throw new IllegalStateException(
                "Invalid data structure in "
                + sheetName
            );
        }

        boolean isSmokeCase =
            smokeTestCaseId.equals(
                data.get("TestCaseID")
            );

        if (isSmokeCase == smokeOnly) {

            selected.add(row);
        }
    }

    if (selected.isEmpty()) {

        throw new IllegalStateException(
            "No enabled data for "
            + sheetName
            + " and smokeOnly="
            + smokeOnly
        );
    }

    return selected.toArray(new Object[0][]);
}


@DataProvider(
    name = "wishlistData",
    parallel = false
)
public static Object[][] getWishlistData() {

    return ExcelUtils.getEnabledTestData(
        TEST_DATA_FILE,
        "WishlistData"
    );
}

@DataProvider(
    name = "wishlistSmokeData",
    parallel = false
)
public static Object[][] getWishlistSmokeData() {

    return filterModuleData(
        "WishlistData",
        "TC-WISH-001",
        true
    );
}

@DataProvider(
    name = "wishlistExtendedData",
    parallel = false
)
public static Object[][] getWishlistExtendedData() {

    return filterModuleData(
        "WishlistData",
        "TC-WISH-001",
        false
    );
}

@DataProvider(
	    name = "cartSmokeData",
	    parallel = false
	)
	public static Object[][] getCartSmokeData() {

	    return filterCartData(true);
	}

	@DataProvider(
	    name = "cartExtendedData",
	    parallel = false
	)
	public static Object[][] getCartExtendedData() {

	    return filterCartData(false);
	}
	
	private static Object[][] filterCartData(
	        boolean smokeOnly) {

	    Object[][] allData =
	            ExcelUtils.getEnabledTestData(
	                "testdata/TestData.xlsx",
	                "CartData"
	            );

	    List<Object[]> selected =
	            new ArrayList<>();

	    for (Object[] row : allData) {

	        if (!(row[0] instanceof Map<?, ?> data)) {

	            throw new IllegalArgumentException(
	                "Invalid cart test data"
	            );
	        }

	        boolean smokeCase =
	                "TC-CART-001".equals(
	                    data.get("TestCaseID")
	                );

	        if (smokeOnly == smokeCase) {

	            selected.add(row);
	        }
	    }

	    if (selected.isEmpty()) {

	        throw new IllegalStateException(
	            "No matching enabled cart test data"
	        );
	    }

	    return selected.toArray(
	            new Object[0][]
	    );
	}
	
	@DataProvider(
		    name = "cartData",
		    parallel = false
		)
		public static Object[][] getCartData() {

		    return ExcelUtils.getEnabledTestData(
		            "testdata/TestData.xlsx",
		            "CartData"
		    );
		}
	
	@DataProvider(
		    name = "checkoutSmokeData",
		    parallel = false
		)
		public static Object[][] getCheckoutSmokeData() {

		    return filterCheckoutData(true);
		}

		@DataProvider(
		    name = "checkoutNegativeData",
		    parallel = false
		)
		public static Object[][] getCheckoutNegativeData() {

		    return filterCheckoutData(false);
		}

		@DataProvider(
		    name = "checkoutData",
		    parallel = false
		)
		public static Object[][] getCheckoutData() {

		    return ExcelUtils.getEnabledTestData(
		        "testdata/TestData.xlsx",
		        "CheckoutData"
		    );
		}

private static Object[][] filterCheckoutData(
        boolean smokeOnly) {

    Object[][] allData =
            getCheckoutData();

    List<Object[]> selected =
            new ArrayList<>();

    for (Object[] row : allData) {

        if (!(row[0] instanceof Map<?, ?> data)) {

            throw new IllegalArgumentException(
                "Invalid checkout data"
            );
        }

        boolean smokeCase =
                "TC-CHK-001".equals(
                    data.get("TestCaseID")
                );

        if (smokeOnly == smokeCase) {

            selected.add(row);
        }
    }

    if (selected.isEmpty()) {

        throw new IllegalStateException(
            "No matching enabled checkout data"
        );
    }

    return selected.toArray(
        new Object[0][]
    );
}


@DataProvider(
    name = "adminLoginData",
    parallel = false
)
public static Object[][] getAdminLoginData() {

    return ExcelUtils.getEnabledTestData(
        TEST_DATA_FILE,
        "AdminLoginData"
    );
}

@DataProvider(
    name = "adminLoginSmokeData",
    parallel = false
)
public static Object[][] getAdminLoginSmokeData() {

    return filterModuleData(
        "AdminLoginData",
        "TC-ADM-001",
        true
    );
}

@DataProvider(
    name = "adminLoginNegativeData",
    parallel = false
)
public static Object[][] getAdminLoginNegativeData() {

    return filterModuleData(
        "AdminLoginData",
        "TC-ADM-001",
        false
    );
}

@DataProvider(
    name = "adminProductData",
    parallel = false
)
public static Object[][] getAdminProductData() {

    return ExcelUtils.getEnabledTestData(
        TEST_DATA_FILE,
        "AdminProductData"
    );
}

@DataProvider(
    name = "adminCategoryData",
    parallel = false
)
public static Object[][] getAdminCategoryData() {

    return ExcelUtils.getEnabledTestData(
        TEST_DATA_FILE,
        "AdminCategoryData"
    );
}


@DataProvider(
    name = "e2eData",
    parallel = false
)
public static Object[][] getE2EData() {

    return ExcelUtils.getEnabledTestData(

        TEST_DATA_FILE,

        "E2EData"
    );
}


}
