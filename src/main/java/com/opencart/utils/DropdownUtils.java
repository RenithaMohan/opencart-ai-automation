
package com.opencart.utils;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.support.ui.Select;

public final class DropdownUtils {

    private DropdownUtils() {
        // Prevent object creation
    }

    private static Select getSelect(
            WebDriver driver, By locator) {

        WebElement element =
                WaitUtils.waitForVisibility(driver, locator);

        return new Select(element);
    }

    // Select using visible text

    public static void selectByVisibleText(
            WebDriver driver,
            By locator,
            String text) {

        getSelect(driver, locator)
                .selectByVisibleText(text);
    }

    // Select using value

    public static void selectByValue(
            WebDriver driver,
            By locator,
            String value) {

        getSelect(driver, locator)
                .selectByValue(value);
    }

    // Select using index

    public static void selectByIndex(
            WebDriver driver,
            By locator,
            int index) {

        getSelect(driver, locator)
                .selectByIndex(index);
    }

    // Retrieve selected option

    public static String getSelectedOption(
            WebDriver driver, By locator) {

        return getSelect(driver, locator)
                .getFirstSelectedOption()
                .getText();
    }

    // Retrieve all dropdown options

    public static List<String> getAllOptions(
            WebDriver driver, By locator) {

        return getSelect(driver, locator)
                .getOptions()
                .stream()
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    // Handle custom dropdown

    public static void selectCustomOption(
            WebDriver driver,
            By dropdownLocator,
            By optionLocator) {

        WaitUtils.waitForClickable(
            driver, dropdownLocator
        ).click();

        WaitUtils.waitForClickable(
            driver, optionLocator
        ).click();
    }
}
