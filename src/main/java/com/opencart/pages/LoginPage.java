
package com.opencart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.opencart.utils.WaitUtils;

public class LoginPage extends BasePage {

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

    public LoginPage(WebDriver driver) {

        super(driver);
    }

    public boolean isLoginPageDisplayed() {

        return isElementDisplayed(emailInput)
            && isElementDisplayed(passwordInput)
            && isElementDisplayed(loginButton);
    }

    public void waitForLoginPage() {
    	WaitUtils.waitForUrlContains(driver, "account/login");
        WaitUtils.waitForVisibility(driver, emailInput);
    }

    public void enterEmail(String email) {

        enterText(emailInput, email);
    }

    public void enterPassword(String password) {

        enterText(passwordInput, password);
    }

    public void clickLoginButton() {

        clickElement(loginButton);
    }

    public void login(
            String email,
            String password) {

        enterEmail(email);

        enterPassword(password);

        clickLoginButton();
    }

    public String getLoginErrorMessage() {

        return getElementText(errorMessage);
    }

    public boolean isLoginErrorDisplayed() {

        return isElementDisplayed(errorMessage);
    }

    public boolean hasVisibleLoginError() {

        return driver.findElements(errorMessage)
            .stream()
            .anyMatch(element ->
                element.isDisplayed()
                && !element.getText().isBlank()
            );
    }

    public void clickForgottenPassword() {

        clickElement(forgottenPasswordLink);
    }

    public boolean isPasswordMasked() {

        return "password".equalsIgnoreCase(
            getElementAttribute(
                passwordInput,
                "type"
            )
        );
    }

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
}
