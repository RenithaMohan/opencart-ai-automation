
package com.opencart.tests.admin;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.opencart.base.BaseTest;

import com.opencart.pages.admin.AdminDashboardPage;
import com.opencart.pages.admin.AdminCustomersPage;
import com.opencart.pages.admin.AdminCustomerDetailsPage;

import com.opencart.utils.AdminTestUtils;
import com.opencart.utils.CustomerTestUtils;

public class AdminCustomerTest extends BaseTest {

    @Test(groups = {
        "regression",
        "admin",
        "admin-customers"
    })
    public void verifyRegisteredCustomerInAdmin() {

        AdminTestUtils.requireLocalEnvironment();

        CustomerTestUtils.Customer customer =
            CustomerTestUtils.createCustomer(
                getDriver()
            );

        AdminDashboardPage dashboard =
            AdminTestUtils.loginAdmin(getDriver());

        AdminCustomersPage customersPage =
                dashboard.navigateToCustomers();

        customersPage.filterByEmail(
            customer.email()
        );

        Assert.assertTrue(
            customersPage.isCustomerPresent(
                customer.email()
            ),
            "Registered customer missing in admin"
        );
    }

    @Test(groups = {
        "regression",
        "admin",
        "admin-customers"
    })
    public void verifyRegisteredCustomerDetails() {

        AdminTestUtils.requireLocalEnvironment();

        CustomerTestUtils.Customer customer =
            CustomerTestUtils.createCustomer(
                getDriver()
            );

        AdminDashboardPage dashboard =
            AdminTestUtils.loginAdmin(getDriver());

        AdminCustomersPage customersPage =
                dashboard.navigateToCustomers();

        customersPage.filterByEmail(
            customer.email()
        );

        AdminCustomerDetailsPage details =
                customersPage.openCustomer(
                    customer.email()
                );

        SoftAssert softAssert =
                new SoftAssert();

        softAssert.assertEquals(
            details.getFirstName(),
            customer.firstName(),
            "First name mismatch"
        );

        softAssert.assertEquals(
            details.getLastName(),
            customer.lastName(),
            "Last name mismatch"
        );

        softAssert.assertEquals(
            details.getEmail(),
            customer.email(),
            "Email mismatch"
        );

        softAssert.assertAll();
    }
}
