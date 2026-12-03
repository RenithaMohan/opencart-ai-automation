
package com.opencart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    // Locators

    private final By emailInput =
            By.id("input-email");

    private final By passwordInput =
            By.id("input-password");

    private final By loginButton =
            By.cssSelector(
                "#content form button[type='submit'], "
                + "#content form input[type='submit']"
            );

    private final By forgottenPasswordLink =
            By.linkText("Forgotten Password");

    private final By errorMessage =
            By.cssSelector(".alert-danger");

    // Constructor

    public LoginPage(WebDriver driver) {

        super(driver);
    }

    // Verify Login page

    public boolean isLoginPageDisplayed() {

        return isElementDisplayed(emailInput)
                && isElementDisplayed(passwordInput)
                && isElementDisplayed(loginButton);
    }

    // Enter email

    public void enterEmail(String email) {

        enterText(emailInput, email);
    }

    // Enter password

    public void enterPassword(String password) {

        enterText(passwordInput, password);
    }

    // Click Login

    public void clickLoginButton() {

        clickElement(loginButton);
    }

    // Perform Login

    public void login(String email, String password) {

        enterEmail(email);

        enterPassword(password);

        clickLoginButton();
    }

    // Retrieve error message

    public String getLoginErrorMessage() {

        return getElementText(errorMessage);
    }

    // Verify error message visibility

    public boolean isLoginErrorDisplayed() {

        return isElementDisplayed(errorMessage);
    }

    // Click Forgotten Password

    public void clickForgottenPassword() {

        clickElement(forgottenPasswordLink);
    }
}
