
package com.opencart.utils;

import org.openqa.selenium.Alert;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TimeoutException;

public final class AlertUtils {

    private AlertUtils() {
        // Prevent object creation
    }

    // Accept alert

    public static void acceptAlert(WebDriver driver) {

        WaitUtils.waitForAlert(driver).accept();
    }

    // Dismiss alert

    public static void dismissAlert(WebDriver driver) {

        WaitUtils.waitForAlert(driver).dismiss();
    }

    // Retrieve alert message

    public static String getAlertText(WebDriver driver) {

        return WaitUtils.waitForAlert(driver).getText();
    }

    // Enter text into prompt

    public static void enterAlertText(
            WebDriver driver, String text) {

        Alert alert = WaitUtils.waitForAlert(driver);

        alert.sendKeys(text);
    }

    // Enter text and accept prompt

    public static void enterTextAndAccept(
            WebDriver driver, String text) {

        Alert alert = WaitUtils.waitForAlert(driver);

        alert.sendKeys(text);

        alert.accept();
    }

    // Verify alert presence

    public static boolean isAlertPresent(
            WebDriver driver) {

        try {

            WaitUtils.waitForAlert(driver);

            return true;

        } catch (TimeoutException e) {

            return false;
        }
    }
}
