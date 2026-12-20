
package com.opencart.pages.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.opencart.pages.BasePage;
import com.opencart.utils.ConfigReader;
import com.opencart.utils.WaitUtils;

public class AdminLoginPage extends BasePage {

    private final By usernameField =
            By.id("input-username");

    private final By passwordField =
            By.id("input-password");

    private final By loginButton =
            By.cssSelector(
                "button[type='submit']"
            );

    private final By errorMessage =
            By.cssSelector(".alert-danger");

    public AdminLoginPage(WebDriver driver) {
        super(driver);
    }

    public void openAdminApplication() {

        driver.get(
            ConfigReader.getProperty("adminUrl")
        );
    }

    public void waitForLoginPage() {

        waitForElementVisible(usernameField);

        waitForElementVisible(passwordField);
    }

    public boolean isLoginPageDisplayed() {

        return isElementDisplayed(usernameField)
            && isElementDisplayed(passwordField)
            && isElementDisplayed(loginButton);
    }

    public void enterUsername(String username) {

        enterText(usernameField, username);
    }

    public void enterPassword(String password) {

        enterText(passwordField, password);
    }

    public void clickLoginButton() {

        clickElement(loginButton);
    }

    public void login(
            String username,
            String password) {

        enterUsername(username);

        enterPassword(password);

        clickLoginButton();
    }

    public String getLoginErrorMessage() {

        return getElementText(errorMessage);
    }

    public boolean isLoginErrorDisplayed() {

        return driver.findElements(errorMessage)
            .stream()
            .anyMatch(element ->
                element.isDisplayed()
                && !element.getText().isBlank()
            );
    }

    public void waitForLoginError() {

        WaitUtils.waitForVisibility(
            driver, errorMessage
        );
    }

    public boolean isPasswordMasked() {

        return "password".equals(
            getElementAttribute(
                passwordField,
                "type"
            )
        );
    }
}
