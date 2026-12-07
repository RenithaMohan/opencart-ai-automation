package com.opencart.tests;

import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.opencart.base.BaseTest;
import com.opencart.pages.MyAccountPage;
import com.opencart.pages.EditAccountPage;
import com.opencart.pages.LogoutPage;

import com.opencart.utils.AssertionUtils;
import com.opencart.utils.ConfigReader;
import com.opencart.utils.CustomerTestUtils;
import com.opencart.utils.CustomerTestUtils.Customer;

public class AccountTest extends BaseTest {

    @Test( groups = {
        "sanity",
        "regression",
        "account"
    })
    public void verifyRegisteredCustomerInformation() {

        System.out.println("TC-ACC-001");

        Customer customer =
            CustomerTestUtils.createCustomer(
                getDriver()
            );

        MyAccountPage accountPage =
            CustomerTestUtils.loginCustomer(
                getDriver(), customer
            );

        EditAccountPage editAccountPage =
            accountPage.navigateToEditAccount();

        editAccountPage.waitForEditAccountPage();

        SoftAssert softAssert =
            AssertionUtils.createSoftAssert();

        softAssert.assertEquals(
            editAccountPage.getFirstName(),
            customer.firstName(),
            "First name mismatch"
        );

        softAssert.assertEquals(
            editAccountPage.getLastName(),
            customer.lastName(),
            "Last name mismatch"
        );

        softAssert.assertEquals(
            editAccountPage.getEmail(),
            customer.email(),
            "Email mismatch"
        );

        if (editAccountPage.hasTelephoneField()) {

            softAssert.assertEquals(
                editAccountPage.getTelephone(),
                customer.telephone(),
                "Telephone mismatch"
            );
        }

        softAssert.assertAll();
    }


    @Test(groups = {
        "regression",
        "account"
    })
    public void verifyUpdateCustomerInformation() {

        System.out.println("TC-ACC-002");

        Customer customer =
            CustomerTestUtils.createCustomer(
                getDriver()
            );

        MyAccountPage accountPage =
            CustomerTestUtils.loginCustomer(
                getDriver(), customer
            );

        EditAccountPage editAccountPage =
            accountPage.navigateToEditAccount();

        editAccountPage.waitForEditAccountPage();

        String updatedFirstName = "Updated";
        String updatedLastName = "CustomerQA";

        // Update customer information

        editAccountPage.updateCustomerName(
            updatedFirstName,
            updatedLastName
        );

        // Validate success message

        AssertionUtils.assertTextContains(
            editAccountPage.getSuccessMessage(),
            "successfully updated",
            "Account update confirmation"
        );

        // Reload the current authenticated page

        getDriver().navigate().refresh();

        editAccountPage.waitForEditAccountPage();

        // Validate saved customer information

        SoftAssert softAssert =
            AssertionUtils.createSoftAssert();

        softAssert.assertEquals(
            editAccountPage.getFirstName(),
            updatedFirstName,
            "Updated first name mismatch"
        );

        softAssert.assertEquals(
            editAccountPage.getLastName(),
            updatedLastName,
            "Updated last name mismatch"
        );

        softAssert.assertEquals(
            editAccountPage.getEmail(),
            customer.email(),
            "Email should remain unchanged"
        );

        softAssert.assertAll();

        System.out.println("TC-ACC-002 completed");
    }


    @Test( groups = {
        "regression",
        "account"
    })
    public void verifyUpdatedInformationAfterRelogin() {

        System.out.println("TC-ACC-003");

        Customer customer =
            CustomerTestUtils.createCustomer(
                getDriver()
            );

        MyAccountPage accountPage =
            CustomerTestUtils.loginCustomer(
                getDriver(), customer
            );

        // Preserve the authenticated My Account URL

        accountPage.waitForAccountPage();

        String accountPageUrl =
            getDriver().getCurrentUrl();

        EditAccountPage editAccountPage =
            accountPage.navigateToEditAccount();

        editAccountPage.waitForEditAccountPage();

        String updatedFirstName = "Persistent";
        String updatedLastName = "CustomerQA";

        editAccountPage.updateCustomerName(
            updatedFirstName,
            updatedLastName
        );

        AssertionUtils.assertTextContains(
            editAccountPage.getSuccessMessage(),
            "successfully updated",
            "Account update confirmation"
        );

        // Return using the authenticated URL

        getDriver().get(accountPageUrl);

        accountPage.waitForAccountPage();

        // Logout

        LogoutPage logoutPage =
            accountPage.logout();

        logoutPage.waitForLogoutPage();

        // Return to storefront

        getDriver().get(
            ConfigReader.getProperty("baseUrl")
        );

        // Login again

        accountPage =
            CustomerTestUtils.loginCustomer(
                getDriver(), customer
            );

        accountPage.waitForAccountPage();

        editAccountPage =
            accountPage.navigateToEditAccount();

        editAccountPage.waitForEditAccountPage();

        SoftAssert softAssert =
            AssertionUtils.createSoftAssert();

        softAssert.assertEquals(
            editAccountPage.getFirstName(),
            updatedFirstName,
            "First name did not persist"
        );

        softAssert.assertEquals(
            editAccountPage.getLastName(),
            updatedLastName,
            "Last name did not persist"
        );

        softAssert.assertEquals(
            editAccountPage.getEmail(),
            customer.email(),
            "Email should remain unchanged"
        );

        softAssert.assertAll();

        System.out.println("TC-ACC-003 completed");
    }
}