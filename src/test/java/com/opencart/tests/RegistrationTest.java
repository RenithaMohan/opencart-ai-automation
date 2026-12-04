
package com.opencart.tests;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.pages.HomePage;
import com.opencart.pages.RegistrationPage;
import com.opencart.pages.AccountSuccessPage;

import com.opencart.utils.AssertionUtils;
import com.opencart.utils.ConfigReader;
import com.opencart.utils.DataProviderUtils;
import com.opencart.utils.TestDataUtils;

public class RegistrationTest extends BaseTest {

    @Test(
        groups = {
            "smoke",
            "sanity",
            "regression",
            "registration"
        },
        dataProvider = "registrationSmokeData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyValidRegistration(
            Map<String, String> data) {

        executeRegistrationScenario(data);
    }

    @Test(
        groups = {
            "sanity",
            "regression",
            "registration"
        },
        dataProvider = "registrationExtendedData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyRegistrationScenarios(
            Map<String, String> data) {

        executeRegistrationScenario(data);
    }

    private void executeRegistrationScenario(
            Map<String, String> data) {

        String testCaseId =
            data.get("TestCaseID");

        String expectedResult =
            data.get("ExpectedResult");

        String expectedMessage =
            data.get("ExpectedMessage");

        String errorField =
            data.get("ErrorField");

        String firstName =
            TestDataUtils.resolveTestData(
                data.get("FirstName")
            );

        String lastName =
            TestDataUtils.resolveTestData(
                data.get("LastName")
            );

        String email =
            TestDataUtils.resolveTestData(
                data.get("Email")
            );

        String telephone =
            data.get("Telephone");

        String password =
            data.get("Password");

        String confirmPassword =
            data.get("ConfirmPassword");

        String privacyValue =
            data.get("AcceptPrivacy");

        if (!"TRUE".equalsIgnoreCase(privacyValue)
                && !"FALSE".equalsIgnoreCase(privacyValue)) {

            throw new IllegalArgumentException(
                "Invalid AcceptPrivacy value: "
                + privacyValue
            );
        }

        boolean acceptPrivacy =
            Boolean.parseBoolean(privacyValue);

        System.out.println(
            "Executing test case: " + testCaseId
        );

        // Prepare duplicate account independently

        if ("DUPLICATE_EMAIL".equals(expectedResult)) {

            email = createExistingCustomer();
        }

        HomePage homePage =
            new HomePage(getDriver());

        RegistrationPage registrationPage =
            homePage.navigateToRegistrationPage();

        AssertionUtils.assertConditionTrue(
            registrationPage
                .isRegistrationPageDisplayed(),
            "Registration page is unavailable"
        );

        // Version-specific scenario checks

        if ("PASSWORD_MISMATCH".equals(expectedResult)
                && !registrationPage
                    .hasConfirmPasswordField()) {

            throw new SkipException(
                "Confirm password field is unavailable"
            );
        }

        if ("PRIVACY_REQUIRED".equals(expectedResult)
                && !registrationPage.hasPrivacyPolicy()) {

            throw new SkipException(
                "Privacy policy checkbox is unavailable"
            );
        }

        // Perform registration

        registrationPage.registerCustomer(
            firstName,
            lastName,
            email,
            telephone,
            password,
            confirmPassword,
            acceptPrivacy
        );

        // Validate actual application outcome

        validateRegistrationOutcome(
            registrationPage,
            expectedResult,
            errorField,
            expectedMessage
        );

        System.out.println(
            "Validation completed: " + testCaseId
        );
    }

    private void validateRegistrationOutcome(
            RegistrationPage registrationPage,
            String expectedResult,
            String errorField,
            String expectedMessage) {

        switch (expectedResult) {

            case "SUCCESS":

                validateSuccessfulRegistration(
                    expectedMessage
                );

                break;

            case "DUPLICATE_EMAIL":
            case "PRIVACY_REQUIRED":

                validateGeneralWarning(
                    registrationPage,
                    expectedMessage
                );

                break;

            case "INVALID_EMAIL":
            case "FIRSTNAME_REQUIRED":
            case "LASTNAME_REQUIRED":
            case "EMAIL_REQUIRED":
            case "PASSWORD_REQUIRED":
            case "PASSWORD_MISMATCH":
            case "INVALID_PASSWORD_LENGTH":
            case "FIRSTNAME_LENGTH":
            case "LASTNAME_LENGTH":

                validateFieldError(
                    registrationPage,
                    errorField,
                    expectedMessage
                );

                break;

            case "MANDATORY_FIELDS":

                validateMandatoryFields(
                    registrationPage
                );

                break;

            default:

                Assert.fail(
                    "Unsupported expected result: "
                    + expectedResult
                );
        }
    }

    private void validateSuccessfulRegistration(
            String expectedMessage) {

        AccountSuccessPage successPage =
            new AccountSuccessPage(getDriver());

        successPage.waitForSuccessPage();

        AssertionUtils.assertConditionTrue(
            successPage.isSuccessPageDisplayed(),
            "Account success page is unavailable"
        );

        AssertionUtils.assertNotBlank(
            expectedMessage,
            "Expected success message"
        );

        AssertionUtils.assertTextContains(
            successPage.getSuccessHeading(),
            expectedMessage,
            "Registration success message"
        );
    }

    private void validateGeneralWarning(
            RegistrationPage registrationPage,
            String expectedMessage) {

        AssertionUtils.assertNotBlank(
            expectedMessage,
            "Expected warning message"
        );

        WebDriverWait wait =
            createValidationWait();

        wait.until(driver ->

            driver.findElements(
                By.cssSelector(".alert-danger")
            ).stream().anyMatch(element ->

                element.isDisplayed()
                && element.getText()
                    .contains(expectedMessage)
            )
        );

        AssertionUtils.assertTextContains(
            registrationPage.getWarningMessage(),
            expectedMessage,
            "Registration warning"
        );

        assertRegistrationRejected();
    }

    private void validateFieldError(
            RegistrationPage registrationPage,
            String fieldName,
            String expectedMessage) {

        AssertionUtils.assertNotBlank(
            fieldName,
            "Expected error field"
        );

        WebDriverWait wait =
            createValidationWait();

        wait.until(driver ->

            registrationPage
                .hasVisibleFieldError(fieldName)

            || registrationPage
                .isBrowserFieldInvalid(fieldName)
        );

        if (registrationPage
                .hasVisibleFieldError(fieldName)) {

            String actualError =
                registrationPage
                    .getFieldError(fieldName);

            AssertionUtils.assertNotBlank(
                expectedMessage,
                "Expected field error"
            );

            AssertionUtils.assertTextContains(
                actualError,
                expectedMessage,
                fieldName + " validation"
            );

        } else {

            AssertionUtils.assertConditionTrue(
                registrationPage
                    .isBrowserFieldInvalid(fieldName),
                fieldName + " should be invalid"
            );

            AssertionUtils.assertNotBlank(
                registrationPage
                    .getBrowserValidationMessage(
                        fieldName
                    ),
                fieldName + " browser validation"
            );
        }

        assertRegistrationRejected();
    }

    private void validateMandatoryFields(
            RegistrationPage registrationPage) {

        String[] requiredFields = {
            "firstname",
            "lastname",
            "email",
            "password"
        };

        // Browsers may stop submission at the
        // first invalid native HTML field.

        boolean nativeValidationBlocked = false;

        for (String field : requiredFields) {

            if (registrationPage
                    .isBrowserFieldInvalid(field)) {

                nativeValidationBlocked = true;

                AssertionUtils.assertNotBlank(
                    registrationPage
                        .getBrowserValidationMessage(
                            field
                        ),
                    field + " browser validation"
                );
            }
        }

        if (!nativeValidationBlocked) {

            for (String field : requiredFields) {

                createValidationWait().until(driver ->
                    registrationPage
                        .hasVisibleFieldError(field)
                );

                AssertionUtils.assertNotBlank(
                    registrationPage.getFieldError(field),
                    field + " validation message"
                );
            }
        }

        assertRegistrationRejected();
    }

    private void assertRegistrationRejected() {

        AssertionUtils.assertConditionFalse(
            getDriver().getCurrentUrl()
                .contains("account/success"),
            "Invalid registration reached success page"
        );

        AssertionUtils.assertConditionTrue(
            getDriver().getCurrentUrl()
                .contains("account/register"),
            "Customer should remain on registration page"
        );
    }

    private WebDriverWait createValidationWait() {

        return new WebDriverWait(
            getDriver(),
            Duration.ofSeconds(
                ConfigReader.getIntProperty(
                    "explicitWait"
                )
            )
        );
    }

    private String createExistingCustomer() {

        String existingEmail =
            TestDataUtils.generateUniqueEmail();

        HomePage homePage =
            new HomePage(getDriver());

        RegistrationPage registrationPage =
            homePage.navigateToRegistrationPage();

        registrationPage.registerCustomer(
            "Existing",
            "Customer",
            existingEmail,
            "9876500001",
            "Demo1234"
        );

        validateSuccessfulRegistration(
            "Your Account Has Been Created"
        );

        // Reset browser session for duplicate test

        getDriver().manage().deleteAllCookies();

        getDriver().get(
            ConfigReader.getProperty("baseUrl")
        );

        return existingEmail;
    }
}
