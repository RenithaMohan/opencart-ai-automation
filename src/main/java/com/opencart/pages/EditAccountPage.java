package com.opencart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.opencart.utils.WaitUtils;

public class EditAccountPage extends BasePage {

    private final By firstNameInput =
        By.id("input-firstname");

    private final By lastNameInput =
        By.id("input-lastname");

    private final By emailInput =
        By.id("input-email");

    private final By telephoneInput =
        By.id("input-telephone");

    private final By continueButton =
        By.cssSelector(
            "#content form button[type='submit'], "
            + "#content form input[type='submit']"
        );

    private final By successMessage =
        By.cssSelector(".alert-success");

    public EditAccountPage(WebDriver driver) {
        super(driver);
    }

    public void waitForEditAccountPage() {

        WaitUtils.waitForUrlContains(
            driver, "account/edit"
        );

        WaitUtils.waitForVisibility(
            driver, firstNameInput
        );
    }

    public void updateCustomerName(
            String firstName,
            String lastName) {

        enterFirstName(firstName);

        enterLastName(lastName);

        saveAccountInformation();

        WaitUtils.waitForText(
            driver,
            successMessage,
            "successfully updated"
        );

        System.out.println(
            "Customer information updated"
        );
    }

    public String getSuccessMessage() {

        WaitUtils.waitForVisibility(
            driver, successMessage
        );

        return getElementText(successMessage);
    }

    public boolean isEditAccountPageDisplayed() {

        return isElementDisplayed(firstNameInput)
            && isElementDisplayed(lastNameInput)
            && isElementDisplayed(emailInput);
    }

    public String getFirstName() {

        return getElementAttribute(
            firstNameInput, "value"
        );
    }

    public String getLastName() {

        return getElementAttribute(
            lastNameInput, "value"
        );
    }

    public String getEmail() {

        return getElementAttribute(
            emailInput, "value"
        );
    }

    public boolean hasTelephoneField() {

        return driver.findElements(telephoneInput)
            .stream()
            .anyMatch(WebElement::isDisplayed);
    }

    public String getTelephone() {

        return getElementAttribute(
            telephoneInput, "value"
        );
    }

    public void enterFirstName(String firstName) {

        enterText(firstNameInput, firstName);
    }

    public void enterLastName(String lastName) {

        enterText(lastNameInput, lastName);
    }

    public void enterEmail(String email) {

        enterText(emailInput, email);
    }

    public void enterTelephone(String telephone) {

        enterText(telephoneInput, telephone);
    }

    public void saveAccountInformation() {

        clickElement(continueButton);
    }
}