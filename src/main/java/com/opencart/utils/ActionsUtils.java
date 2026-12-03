
package com.opencart.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.openqa.selenium.interactions.Actions;

public final class ActionsUtils {

    private ActionsUtils() {
        // Prevent object creation
    }

    // Mouse hover

    public static void hover(
            WebDriver driver, By locator) {

        WebElement element =
                WaitUtils.waitForVisibility(driver, locator);

        new Actions(driver)
                .moveToElement(element)
                .perform();
    }

    // Double-click

    public static void doubleClick(
            WebDriver driver, By locator) {

        WebElement element =
                WaitUtils.waitForClickable(driver, locator);

        new Actions(driver)
                .doubleClick(element)
                .perform();
    }

    // Right-click

    public static void rightClick(
            WebDriver driver, By locator) {

        WebElement element =
                WaitUtils.waitForVisibility(driver, locator);

        new Actions(driver)
                .contextClick(element)
                .perform();
    }

    // Drag and drop

    public static void dragAndDrop(
            WebDriver driver,
            By sourceLocator,
            By targetLocator) {

        WebElement source =
                WaitUtils.waitForVisibility(
                    driver, sourceLocator
                );

        WebElement target =
                WaitUtils.waitForVisibility(
                    driver, targetLocator
                );

        new Actions(driver)
                .dragAndDrop(source, target)
                .perform();
    }

    // Press keyboard key

    public static void pressKey(
            WebDriver driver, Keys key) {

        new Actions(driver)
                .sendKeys(key)
                .perform();
    }

    // Press key combination

    public static void pressKeyCombination(
            WebDriver driver,
            Keys modifier,
            CharSequence key) {

        new Actions(driver)
                .keyDown(modifier)
                .sendKeys(key)
                .keyUp(modifier)
                .perform();
    }

    // Scroll to element

    public static void scrollToElement(
            WebDriver driver, By locator) {

        WebElement element =
                WaitUtils.waitForPresence(driver, locator);

        new Actions(driver)
                .scrollToElement(element)
                .perform();
    }
}
