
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

}
