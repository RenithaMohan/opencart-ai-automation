
package com.opencart.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.utils.DataProviderUtils;

public class DataDrivenValidationTest {

    @Test(
        dataProvider = "registrationData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyRegistrationData(
            Map<String, String> data) {

        Assert.assertNotNull(data.get("TestCaseID"));
        Assert.assertNotNull(data.get("FirstName"));
        Assert.assertNotNull(data.get("LastName"));
        Assert.assertNotNull(data.get("Email"));
        Assert.assertNotNull(data.get("Telephone"));
        Assert.assertNotNull(data.get("Password"));

        Assert.assertNotNull(
            data.get("ConfirmPassword")
        );

        Assert.assertFalse(
            data.get("ExpectedResult").isBlank()
        );

        Assert.assertEquals(
            data.get("RunMode").trim().toUpperCase(),
            "Y"
        );

        System.out.println(
            "Registration data received: "
            + data.get("TestCaseID")
        );
    }

    @Test(
        dataProvider = "loginData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyLoginData(
            Map<String, String> data) {

        Assert.assertNotNull(data.get("TestCaseID"));
        Assert.assertNotNull(data.get("Email"));
        Assert.assertNotNull(data.get("Password"));

        Assert.assertFalse(
            data.get("ExpectedResult").isBlank()
        );

        Assert.assertEquals(
            data.get("RunMode").trim().toUpperCase(),
            "Y"
        );

        System.out.println(
            "Login data received: "
            + data.get("TestCaseID")
        );
        
        Assert.assertNotNull(
        	    data.get("ExpectedMessage")
        	);

        	Assert.assertNotNull(
        	    data.get("ErrorField")
        	);

        	Assert.assertNotNull(
        	    data.get("CreateCustomer")
        	);

        	String createCustomer =
        	    data.get("CreateCustomer");

        	Assert.assertTrue(
        	    "TRUE".equalsIgnoreCase(createCustomer)
        	    || "FALSE".equalsIgnoreCase(createCustomer),
        	    "Invalid CreateCustomer value"
        	);
    }

    @Test(
        dataProvider = "searchData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifySearchData(
            Map<String, String> data) {

        Assert.assertNotNull(data.get("TestCaseID"));

        Assert.assertNotNull(
            data.get("SearchKeyword")
        );

        Assert.assertFalse(
            data.get("ExpectedResult").isBlank()
        );

        Assert.assertEquals(
            data.get("RunMode").trim().toUpperCase(),
            "Y"
        );

        System.out.println(
            "Search data received: "
            + data.get("TestCaseID")
        );
        
        Assert.assertNotNull(
        	    data.get("ExpectedProduct")
        	);

        	Assert.assertNotNull(
        	    data.get("ExpectedMessage")
        	);
    }

@Test(
    groups = {
        "framework",
        "regression"
    },
    dataProvider = "productData",
    dataProviderClass = DataProviderUtils.class
)
public void verifyProductData(
        Map<String, String> data) {

    Assert.assertNotNull(
        data.get("TestCaseID")
    );

    Assert.assertFalse(
        data.get("SearchKeyword").isBlank()
    );

    Assert.assertFalse(
        data.get("ProductName").isBlank()
    );

    Assert.assertNotNull(
        data.get("ExpectedPrice")
    );

    Assert.assertNotNull(
        data.get("ExpectedAvailability")
    );

    Assert.assertNotNull(
        data.get("Quantity")
    );

    Assert.assertFalse(
        data.get("ExpectedResult").isBlank()
    );

    Assert.assertEquals(
        data.get("RunMode").trim().toUpperCase(),
        "Y"
    );

    System.out.println(
        "Product data received: "
        + data.get("TestCaseID")
    );
}


@Test(
    groups = {
        "framework",
        "regression"
    },
    dataProvider = "wishlistData",
    dataProviderClass = DataProviderUtils.class
)
public void verifyWishlistData(
        Map<String, String> data) {

    Assert.assertNotNull(
        data.get("TestCaseID")
    );

    Assert.assertFalse(
        data.get("TestCaseID").isBlank()
    );

    Assert.assertNotNull(
        data.get("ProductName")
    );

    Assert.assertNotNull(
        data.get("SecondProduct")
    );

    Assert.assertNotNull(
        data.get("ActionSource")
    );

    Assert.assertNotNull(
        data.get("ExpectedResult")
    );

    Assert.assertFalse(
        data.get("ExpectedResult").isBlank()
    );

    Assert.assertNotNull(
        data.get("ExpectedCount")
    );

    Assert.assertNotNull(
        data.get("ExpectedMessage")
    );

    Assert.assertEquals(
        data.get("RunMode").trim().toUpperCase(),
        "Y"
    );

    String expectedResult =
        data.get("ExpectedResult");

    if (!"EMPTY_WISHLIST".equals(expectedResult)) {

        Assert.assertFalse(
            data.get("ProductName").isBlank(),
            "Product name is required"
        );
    }

    if (!"GUEST_NOTIFICATION".equals(expectedResult)) {

        int expectedCount =
            Integer.parseInt(
                data.get("ExpectedCount")
            );

        Assert.assertTrue(
            expectedCount >= 0,
            "Wishlist count cannot be negative"
        );
    }

    System.out.println(
        "Wishlist data received: "
        + data.get("TestCaseID")
    );
}

@Test(
	    groups = {"framework", "regression"},
	    dataProvider = "cartData",
	    dataProviderClass = DataProviderUtils.class
	)
	public void verifyCartData(
	        Map<String, String> data) {

	    Assert.assertNotNull(
	        data.get("TestCaseID")
	    );

	    Assert.assertFalse(
	        data.get("ProductName").isBlank()
	    );

	    Assert.assertTrue(
	        Integer.parseInt(
	            data.get("InitialQuantity")
	        ) > 0
	    );

	    Assert.assertNotNull(
	        data.get("UpdatedQuantity")
	    );

	    Assert.assertNotNull(
	        data.get("ExpectedQuantity")
	    );

	    Assert.assertFalse(
	        data.get("ExpectedResult").isBlank()
	    );

	    Assert.assertEquals(
	        data.get("RunMode"),
	        "Y"
	    );
	}



@Test(
    groups = {"framework", "regression"},
    dataProvider = "checkoutData",
    dataProviderClass = DataProviderUtils.class
)
public void verifyCheckoutData(
        Map<String, String> data) {

    Assert.assertFalse(
        data.get("TestCaseID").isBlank()
    );

    Assert.assertFalse(
        data.get("ProductName").isBlank()
    );

    Assert.assertTrue(
        Integer.parseInt(
            data.get("Quantity")
        ) > 0
    );

    String[] addressFields = {
        "FirstName",
        "LastName",
        "Address1",
        "City",
        "Postcode",
        "Country",
        "Region"
    };

    for (String field : addressFields) {

        Assert.assertNotNull(
            data.get(field),
            "Missing column: " + field
        );
    }

    Assert.assertFalse(
        data.get("ShippingMethod").isBlank()
    );

    Assert.assertEquals(
        data.get("PaymentMethod"),
        "cod"
    );

    Assert.assertTrue(
        "TRUE".equalsIgnoreCase(
            data.get("AcceptTerms")
        )
        || "FALSE".equalsIgnoreCase(
            data.get("AcceptTerms")
        )
    );

    Assert.assertTrue(
        "SUCCESS".equals(
            data.get("ExpectedResult")
        )
        || "ADDRESS_REJECTED".equals(
            data.get("ExpectedResult")
        )
    );

    if ("ADDRESS_REJECTED".equals(
            data.get("ExpectedResult"))) {

        Assert.assertFalse(
            data.get("ErrorField").isBlank()
        );

        Assert.assertFalse(
            data.get("ExpectedMessage").isBlank()
        );
    }

    Assert.assertEquals(
        data.get("RunMode"),
        "Y"
    );
}



@Test(
    groups = {"framework", "regression"},
    dataProvider = "adminLoginData",
    dataProviderClass = DataProviderUtils.class
)
public void verifyAdminLoginData(
        Map<String, String> data) {

    Assert.assertFalse(
        data.get("TestCaseID").isBlank()
    );

    Assert.assertNotNull(
        data.get("Username")
    );

    Assert.assertNotNull(
        data.get("Password")
    );

    Assert.assertTrue(
        "SUCCESS".equals(
            data.get("ExpectedResult")
        )
        || "REJECTED".equals(
            data.get("ExpectedResult")
        )
    );

    Assert.assertEquals(
        data.get("RunMode"),
        "Y"
    );
}

@Test(
    groups = {"framework", "regression"},
    dataProvider = "adminProductData",
    dataProviderClass = DataProviderUtils.class
)
public void verifyAdminProductData(
        Map<String, String> data) {

    Assert.assertFalse(
        data.get("TestCaseID").isBlank()
    );

    Assert.assertFalse(
        data.get("ProductPrefix").isBlank()
    );

    Assert.assertTrue(
        new java.math.BigDecimal(
            data.get("Price")
        ).signum() >= 0
    );

    Assert.assertTrue(
        Integer.parseInt(
            data.get("Quantity")
        ) >= 0
    );

    Assert.assertTrue(
        java.util.Set.of(
            "CREATE",
            "SEARCH",
            "UPDATE_PRICE",
            "UPDATE_QUANTITY",
            "DISABLE",
            "INVALID_NAME"
        ).contains(data.get("ExpectedResult"))
    );

    Assert.assertEquals(
        data.get("RunMode"),
        "Y"
    );
}

@Test(
    groups = {"framework", "regression"},
    dataProvider = "adminCategoryData",
    dataProviderClass = DataProviderUtils.class
)
public void verifyAdminCategoryData(
        Map<String, String> data) {

    Assert.assertFalse(
        data.get("TestCaseID").isBlank()
    );

    Assert.assertFalse(
        data.get("CategoryPrefix").isBlank()
    );

    Assert.assertTrue(
        java.util.Set.of(
            "CREATE",
            "SEARCH",
            "INVALID_NAME"
        ).contains(data.get("ExpectedResult"))
    );

    Assert.assertEquals(
        data.get("RunMode"),
        "Y"
    );
}



@Test(
    groups = {"framework", "regression"},
    dataProvider = "e2eData",
    dataProviderClass =
        DataProviderUtils.class
)
public void verifyE2EData(
        Map<String, String> data) {

    Assert.assertFalse(
        data.get("TestCaseID").isBlank()
    );

    String scenario =
        data.get("Scenario");

    Assert.assertTrue(

        java.util.Set.of(

            "PURCHASE",
            "WISHLIST_PURCHASE",
            "MULTIPLE_QUANTITY",
            "MULTIPLE_PRODUCTS",
            "ADMIN_PRODUCT_PURCHASE",
            "PRICE_UPDATE",
            "ADMIN_ORDER_VALIDATION",
            "ORDER_STATUS_UPDATE",
            "ORDER_PERSISTENCE",
            "CUSTOMER_ISOLATION"

        ).contains(scenario)
    );

    Assert.assertTrue(

        Integer.parseInt(
            data.get("Quantity")
        ) > 0
    );

    boolean dynamicProduct =
        "ADMIN_PRODUCT_PURCHASE".equals(scenario)
        || "PRICE_UPDATE".equals(scenario);

    if (dynamicProduct) {

        Assert.assertTrue(

            new java.math.BigDecimal(
                data.get("ExpectedPrice")
            ).signum() > 0
        );

    } else {

        Assert.assertFalse(
            data.get("ProductName").isBlank()
        );
    }

    if ("MULTIPLE_PRODUCTS".equals(scenario)) {

        Assert.assertFalse(
            data.get("SecondProduct").isBlank()
        );

        Assert.assertNotEquals(

            data.get("ProductName"),

            data.get("SecondProduct")
        );
    }

    if ("ORDER_STATUS_UPDATE".equals(scenario)) {

        Assert.assertFalse(
            data.get("TargetStatus").isBlank()
        );
    }

    Assert.assertEquals(
        data.get("RunMode"),
        "Y"
    );
}


}
