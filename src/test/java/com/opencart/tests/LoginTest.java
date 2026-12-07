package com.opencart.tests;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

import com.opencart.pages.HomePage;
import com.opencart.pages.LoginPage;
import com.opencart.pages.MyAccountPage;
import com.opencart.pages.LogoutPage;

import com.opencart.utils.AssertionUtils;
import com.opencart.utils.ConfigReader;
import com.opencart.utils.CustomerTestUtils;
import com.opencart.utils.CustomerTestUtils.Customer;
import com.opencart.utils.DataProviderUtils;
import com.opencart.utils.TestDataUtils;

public class LoginTest extends BaseTest {

    private static final String LOGIN_ATTEMPT_WARNING =
        "exceeded allowed number of login attempts";


    // TC-LOGIN-001: Valid login

    @Test(
        groups = {
            "smoke",
            "sanity",
            "regression",
            "login"
        },
        dataProvider = "loginSmokeData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyValidLogin(
            Map<String, String> data) {

        executeLoginScenario(data);
    }


    // TC-LOGIN-002 to TC-LOGIN-007: Negative login

    @Test(
        groups = {
            "regression",
            "login"
        },
        dataProvider = "loginNegativeData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyNegativeLogin(
            Map<String, String> data) {

        executeLoginScenario(data);
    }


    // Common login scenario execution

    private void executeLoginScenario(
            Map<String, String> data) {

        String testCaseId =
            data.get("TestCaseID");

        String expectedResult =
            data.get("ExpectedResult");

        String expectedMessage =
            data.get("ExpectedMessage");

        String errorField =
            data.get("ErrorField");

        String createCustomerValue =
            data.get("CreateCustomer");

        if (!"TRUE".equalsIgnoreCase(createCustomerValue)
            && !"FALSE".equalsIgnoreCase(createCustomerValue)) {

            throw new IllegalArgumentException(
                "Invalid CreateCustomer value"
            );
        }

        boolean createCustomer =
            Boolean.parseBoolean(createCustomerValue);

        Customer customer = null;

        if (createCustomer) {

            customer =
                CustomerTestUtils.createCustomer(
                    getDriver()
                );
        }

        String email = resolveCredential(
            data.get("Email"),
            customer
        );

        String password = resolveCredential(
            data.get("Password"),
            customer
        );

        System.out.println(
            "Executing test case: " + testCaseId
        );

        HomePage homePage =
            new HomePage(getDriver());

        LoginPage loginPage =
            homePage.navigateToLoginPage();

        AssertionUtils.assertConditionTrue(
            loginPage.isLoginPageDisplayed(),
            "Login page is unavailable"
        );

        loginPage.login(email, password);

        switch (expectedResult) {

            case "SUCCESS":

                validateSuccessfulLogin();

                break;

            case "INVALID_CREDENTIALS":

                validateInvalidCredentials(
                    loginPage,
                    expectedMessage
                );

                break;

            case "LOGIN_REJECTED":

                validateRejectedLogin(
                    loginPage,
                    expectedMessage,
                    errorField
                );

                break;

            default:

                Assert.fail(
                    "Unsupported expected result: "
                    + expectedResult
                );
        }

        System.out.println(
            "Validation completed: " + testCaseId
        );
    }


    // Resolve dynamic credentials

    private String resolveCredential(
            String value,
            Customer customer) {

        if ("REGISTERED_EMAIL".equals(value)) {

            if (customer == null) {

                throw new IllegalStateException(
                    "Registered customer is required"
                );
            }

            return customer.email();
        }

        if ("REGISTERED_PASSWORD".equals(value)) {

            if (customer == null) {

                throw new IllegalStateException(
                    "Registered customer is required"
                );
            }

            return customer.password();
        }

        return TestDataUtils.resolveTestData(value);
    }


    // Validate successful login

    private void validateSuccessfulLogin() {

        MyAccountPage accountPage =
            new MyAccountPage(getDriver());

        accountPage.waitForAccountPage();

        AssertionUtils.assertConditionTrue(
            accountPage.isAccountPageDisplayed(),
            "Customer login was unsuccessful"
        );
    }


    // NEW: Check maximum login attempts restriction

    private void checkLoginAttemptRestriction(
            String actualMessage) {

        if (actualMessage != null
            && actualMessage.contains(LOGIN_ATTEMPT_WARNING)) {

            Assert.fail(
                "Test environment restriction: "
                + "Maximum login attempts exceeded. "
                + "Wait until the restriction expires "
                + "before executing the test again. "
                + "Actual message: " + actualMessage
            );
        }
    }


    // Validate invalid credentials

    private void validateInvalidCredentials(
            LoginPage loginPage,
            String expectedMessage) {

        AssertionUtils.assertNotBlank(
            expectedMessage,
            "Expected login warning"
        );

        // Wait for the application warning

        createWait().until(driver ->
            loginPage.hasVisibleLoginError()
        );

        String actualMessage =
            loginPage.getLoginErrorMessage();

        System.out.println(
            "Actual login warning: " + actualMessage
        );

        // Check login attempt restriction

        checkLoginAttemptRestriction(actualMessage);

        // Validate expected warning

        AssertionUtils.assertTextContains(
            actualMessage,
            expectedMessage,
            "Invalid credentials warning"
        );

        assertProtectedAccountRequiresLogin();
    }


    // Validate rejected login

    private void validateRejectedLogin(
            LoginPage loginPage,
            String expectedMessage,
            String errorField) {

        createWait().until(driver ->

            loginPage.hasVisibleLoginError()

            || hasNativeValidation(
                loginPage,
                errorField
            )
        );

        if (loginPage.hasVisibleLoginError()) {

            String actualMessage =
                loginPage.getLoginErrorMessage();

            System.out.println(
                "Actual login warning: " + actualMessage
            );

            // Check maximum login attempts

            checkLoginAttemptRestriction(actualMessage);

            AssertionUtils.assertNotBlank(
                expectedMessage,
                "Expected login warning"
            );

            AssertionUtils.assertTextContains(
                actualMessage,
                expectedMessage,
                "Login validation warning"
            );

        } else {

            AssertionUtils.assertConditionTrue(
                hasNativeValidation(
                    loginPage,
                    errorField
                ),
                "Expected native validation "
                + "was not displayed"
            );
        }

        assertProtectedAccountRequiresLogin();
    }


    // Validate browser native HTML validation

    private boolean hasNativeValidation(
            LoginPage loginPage,
            String errorField) {

        if (errorField == null
            || errorField.isBlank()) {

            return false;
        }

        for (String field : errorField.split(",")) {

            String fieldName = field.trim();

            if (loginPage.isBrowserFieldInvalid(fieldName)

                && !loginPage
                    .getBrowserValidationMessage(fieldName)
                    .isBlank()) {

                return true;
            }
        }

        return false;
    }


    // TC-LOGIN-008: Password masking

    @Test(groups = {
        "regression",
        "login"
    })
    public void verifyPasswordMasking() {

        System.out.println("TC-LOGIN-008");

        LoginPage loginPage =
            new HomePage(getDriver())
                .navigateToLoginPage();

        loginPage.enterPassword("Demo1234");

        AssertionUtils.assertConditionTrue(
            loginPage.isPasswordMasked(),
            "Password input is not masked"
        );
    }


    // TC-LOGIN-009: Forgotten password navigation

    @Test(groups = {
        "regression",
        "login"
    })
    public void verifyForgottenPasswordNavigation() {

        System.out.println("TC-LOGIN-009");

        LoginPage loginPage =
            new HomePage(getDriver())
                .navigateToLoginPage();

        loginPage.clickForgottenPassword();

        createWait().until(
            ExpectedConditions.urlContains(
                "account/forgotten"
            )
        );

        AssertionUtils.assertUrlContains(
            getDriver().getCurrentUrl(),
            "account/forgotten"
        );
    }


    // TC-LOGIN-010: Customer logout

    @Test(groups = {
        "smoke",
        "sanity",
        "regression",
        "login"
    })
    public void verifyCustomerLogout() {

        System.out.println("TC-LOGIN-010");

        Customer customer =
            CustomerTestUtils.createCustomer(
                getDriver()
            );

        MyAccountPage accountPage =
            CustomerTestUtils.loginCustomer(
                getDriver(),
                customer
            );

        LogoutPage logoutPage =
            accountPage.logout();

        logoutPage.waitForLogoutPage();

        AssertionUtils.assertConditionTrue(
            logoutPage.isLogoutPageDisplayed(),
            "Logout confirmation is unavailable"
        );

        AssertionUtils.assertTextContains(
            logoutPage.getLogoutHeading(),
            "Account Logout",
            "Logout heading"
        );

        assertProtectedAccountRequiresLogin();
    }


    // TC-LOGIN-011: Account access without login

    @Test(groups = {
        "regression",
        "login"
    })
    public void verifyAccountAccessWithoutLogin() {

        System.out.println("TC-LOGIN-011");

        assertProtectedAccountRequiresLogin();
    }


    // TC-LOGIN-012: Account access after logout

    @Test(groups = {
        "regression",
        "login"
    })
    public void verifyAccountAccessAfterLogout() {

        System.out.println("TC-LOGIN-012");

        Customer customer =
            CustomerTestUtils.createCustomer(
                getDriver()
            );

        MyAccountPage accountPage =
            CustomerTestUtils.loginCustomer(
                getDriver(),
                customer
            );

        LogoutPage logoutPage =
            accountPage.logout();

        logoutPage.waitForLogoutPage();

        // No cookie deletion after logout

        assertProtectedAccountRequiresLogin();

        // Validate protected Edit Account page

        getDriver().get(
            ConfigReader.getProperty("baseUrl")
            + "index.php?route=account/edit"
        );

        LoginPage loginPage =
            new LoginPage(getDriver());

        loginPage.waitForLoginPage();

        AssertionUtils.assertConditionTrue(
            loginPage.isLoginPageDisplayed(),
            "Edit account page must require login"
        );
    }


    // Validate protected account page

    private void assertProtectedAccountRequiresLogin() {

        getDriver().get(
            ConfigReader.getProperty("baseUrl")
            + "index.php?route=account/account"
        );

        LoginPage loginPage =
            new LoginPage(getDriver());

        loginPage.waitForLoginPage();

        AssertionUtils.assertConditionTrue(
            loginPage.isLoginPageDisplayed(),
            "Protected account page "
            + "must require authentication"
        );

        AssertionUtils.assertUrlContains(
            getDriver().getCurrentUrl(),
            "account/login"
        );
    }


    // Create configurable explicit wait

    private WebDriverWait createWait() {

        return new WebDriverWait(
            getDriver(),
            Duration.ofSeconds(
                ConfigReader.getIntProperty(
                    "explicitWait"
                )
            )
        );
    }
}