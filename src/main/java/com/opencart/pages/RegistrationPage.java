
package com.opencart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class RegistrationPage extends BasePage {

    // Locators

    private final By firstNameInput =
            By.id("input-firstname");

    private final By lastNameInput =
            By.id("input-lastname");

    private final By emailInput =
            By.id("input-email");

    private final By telephoneInput =
            By.id("input-telephone");

    private final By passwordInput =
            By.id("input-password");

    private final By confirmPasswordInput =
            By.id("input-confirm");

    private final By privacyPolicyCheckbox =
            By.name("agree");

    private final By continueButton =
            By.cssSelector(
                "#content form button[type='submit'], "
                + "#content form input[type='submit']"
            );

    private final By warningMessage =
            By.cssSelector(".alert-danger");

    // Constructor

    public RegistrationPage(WebDriver driver) {

        super(driver);
    }

    // Verify Registration page

    public boolean isRegistrationPageDisplayed() {

        return isElementDisplayed(firstNameInput)
                && isElementDisplayed(lastNameInput)
                && isElementDisplayed(emailInput)
                && isElementDisplayed(passwordInput);
    }

    // Enter first name

    public void enterFirstName(String firstName) {

        enterText(firstNameInput, firstName);
    }

    // Enter last name

    public void enterLastName(String lastName) {

        enterText(lastNameInput, lastName);
    }

    // Enter email

    public void enterEmail(String email) {

        enterText(emailInput, email);
    }

    // Check telephone field availability

    public boolean hasTelephoneField() {

        return !driver.findElements(telephoneInput).isEmpty();
    }

    // Enter telephone

    public void enterTelephone(String telephone) {

        enterText(telephoneInput, telephone);
    }

    // Enter password

    public void enterPassword(String password) {

        enterText(passwordInput, password);
    }

    // Check confirm password field availability

    public boolean hasConfirmPasswordField() {

        return !driver.findElements(
            confirmPasswordInput
        ).isEmpty();
    }

    // Enter confirm password

    public void enterConfirmPassword(String password) {

        enterText(confirmPasswordInput, password);
    }

    // Accept Privacy Policy

    public void acceptPrivacyPolicy() {

        WebElement checkbox =
                waitForElementVisible(
                    privacyPolicyCheckbox
                );

        if (!checkbox.isSelected()) {

            clickElement(privacyPolicyCheckbox);
        }
    }

    // Click Continue

    public void clickContinueButton() {

        clickElement(continueButton);
    }

    // Retrieve warning message

    public String getWarningMessage() {

        return getElementText(warningMessage);
    }

    // Complete registration workflow

    public void registerCustomer(
            String firstName,
            String lastName,
            String email,
            String telephone,
            String password) {

        enterFirstName(firstName);

        enterLastName(lastName);

        enterEmail(email);

        if (hasTelephoneField()) {

            enterTelephone(telephone);
        }

        enterPassword(password);

        if (hasConfirmPasswordField()) {

            enterConfirmPassword(password);
        }

        acceptPrivacyPolicy();

        clickContinueButton();
    }
}
