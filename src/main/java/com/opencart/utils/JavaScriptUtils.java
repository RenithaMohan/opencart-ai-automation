package com.opencart.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;

public final class JavaScriptUtils {

    private JavaScriptUtils() {
        // Prevent object creation
    }

    private static JavascriptExecutor getExecutor(
            WebDriver driver) {

        return (JavascriptExecutor) driver;
    }

    // Scroll to element

    public static void scrollToElement(
            WebDriver driver, By locator) {

        WebElement element =
                WaitUtils.waitForPresence(driver, locator);

        getExecutor(driver).executeScript(
            "arguments[0].scrollIntoView({block:'center'});",
            element
        );
    }

    // Scroll to bottom

    public static void scrollToBottom(WebDriver driver) {

        getExecutor(driver).executeScript(
            "window.scrollTo(0, document.body.scrollHeight);"
        );
    }

    // Scroll to top

    public static void scrollToTop(WebDriver driver) {

        getExecutor(driver).executeScript(
            "window.scrollTo(0, 0);"
        );
    }

    // JavaScript click

    public static void clickUsingJavaScript(
            WebDriver driver, By locator) {

        WebElement element =
                WaitUtils.waitForClickable(driver, locator);

        getExecutor(driver).executeScript(
            "arguments[0].click();",
            element
        );
    }
    

    // Retrieve document title

    public static String getDocumentTitle(
            WebDriver driver) {

        return (String) getExecutor(driver)
                .executeScript("return document.title;");
    }

    // Retrieve document ready state

    public static String getDocumentReadyState(
            WebDriver driver) {

        return (String) getExecutor(driver)
                .executeScript(
                    "return document.readyState;"
                );
    }

    // Highlight an element for debugging

    public static void highlightElement(
            WebDriver driver, By locator) {

        WebElement element =
                WaitUtils.waitForVisibility(driver, locator);

        getExecutor(driver).executeScript(
            "arguments[0].style.outline='3px solid red';",
            element
        );
    }

    // Scroll and click

    public static void scrollAndClick(
            WebDriver driver, By locator) {

        WebElement element =
                WaitUtils.waitForClickable(driver, locator);

        JavascriptExecutor js =
                getExecutor(driver);

        js.executeScript(
            "arguments[0].scrollIntoView({block:'center', inline:'center'});",
            element
        );

        try {
            element.click();

        } catch (ElementClickInterceptedException exception) {

            js.executeScript(
                "arguments[0].click();",
                element
            );
        }
    }
}