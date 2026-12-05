package com.opencart.pages;

import java.util.List;
import com.opencart.utils.JavaScriptUtils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;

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

    // Page validation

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

    // Telephone availability

    public boolean hasTelephoneField() {

        return driver.findElements(telephoneInput)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public void enterTelephone(String telephone) {

        enterText(telephoneInput, telephone);
    }

    // Enter password

    public void enterPassword(String password) {

        enterText(passwordInput, password);
    }

    // Confirm password availability

    public boolean hasConfirmPasswordField() {

        return driver.findElements(confirmPasswordInput)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public void enterConfirmPassword(
            String confirmPassword) {

        enterText(
            confirmPasswordInput,
            confirmPassword
        );
    }

    // Privacy policy availability

    public boolean hasPrivacyPolicy() {

        return driver.findElements(privacyPolicyCheckbox)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public void setPrivacyPolicy(boolean accept) {

        if (!hasPrivacyPolicy()) {

            throw new IllegalStateException(
                "Privacy policy checkbox is unavailable"
            );
        }

        WebElement checkbox =
            waitForElementVisible(
                privacyPolicyCheckbox
            );

        if (checkbox.isSelected() != accept) {

            JavaScriptUtils.scrollAndClick(
                driver,
                privacyPolicyCheckbox
            );
        }
    }

    public void acceptPrivacyPolicy() {

        setPrivacyPolicy(true);
    }

    // Submit registration

    public void clickContinueButton() {

        JavaScriptUtils.scrollAndClick(
            driver,
            continueButton
        );
    }

    // Retrieve general warning

    public String getWarningMessage() {

        return getElementText(warningMessage);
    }

    public boolean isWarningDisplayed() {

        return isElementDisplayed(warningMessage);
    }

    // Retrieve field-level validation

    public String getFieldError(String fieldName) {

        By errorLocator = By.cssSelector(
            "#error-" + fieldName
            + ", #input-" + fieldName
            + " ~ .text-danger"
            + ", #input-" + fieldName
            + " ~ .invalid-feedback"
        );

        return getElementText(errorLocator);
    }

    // Retrieve native HTML validation

    public String getBrowserValidationMessage(
            String fieldName) {

        WebElement field =
            waitForElementVisible(
                By.id("input-" + fieldName)
            );

        JavascriptExecutor js =
            (JavascriptExecutor) driver;

        Object message = js.executeScript(
            "return arguments[0].validationMessage;",
            field
        );

        return message == null
                ? ""
                : message.toString();
    }

    // Retrieve HTML validity status

    public boolean isBrowserFieldInvalid(
            String fieldName) {

        WebElement field =
            waitForElementVisible(
                By.id("input-" + fieldName)
            );

        JavascriptExecutor js =
            (JavascriptExecutor) driver;

        return Boolean.TRUE.equals(
            js.executeScript(
                "return !arguments[0].validity.valid;",
                field
            )
        );
    }

    // Check visible field errors

    public boolean hasVisibleFieldError(
            String fieldName) {

        By locator = By.cssSelector(
            "#error-" + fieldName
            + ", #input-" + fieldName
            + " ~ .text-danger"
            + ", #input-" + fieldName
            + " ~ .invalid-feedback"
        );

        List<WebElement> errors =
            driver.findElements(locator);

        return errors.stream()
                .anyMatch(element ->
                    element.isDisplayed()
                    && !element.getText().isBlank()
                );
    }

    // Fill registration form

    public void fillRegistrationForm(
            String firstName,
            String lastName,
            String email,
            String telephone,
            String password,
            String confirmPassword,
            boolean acceptPrivacyPolicy) {

        enterFirstName(firstName);

        enterLastName(lastName);

        enterEmail(email);

        if (hasTelephoneField()) {

            enterTelephone(telephone);
        }

        enterPassword(password);

        if (hasConfirmPasswordField()) {

            enterConfirmPassword(confirmPassword);
        }

        if (hasPrivacyPolicy()) {

            setPrivacyPolicy(acceptPrivacyPolicy);
        }
    }

    // Complete registration

    public void registerCustomer(
            String firstName,
            String lastName,
            String email,
            String telephone,
            String password,
            String confirmPassword,
            boolean acceptPrivacyPolicy) {

        fillRegistrationForm(
            firstName,
            lastName,
            email,
            telephone,
            password,
            confirmPassword,
            acceptPrivacyPolicy
        );

        clickContinueButton();
    }

    // Preserve Day 11 method compatibility

    public void registerCustomer(
            String firstName,
            String lastName,
            String email,
            String telephone,
            String password) {

        registerCustomer(
            firstName,
            lastName,
            email,
            telephone,
            password,
            password,
            true
        );
    }
}