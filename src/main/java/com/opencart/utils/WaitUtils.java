package com.opencart.utils;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.Alert;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.FluentWait;

public final class WaitUtils {

    private WaitUtils() {
        // Prevent object creation
    }

    // Create explicit wait

    public static WebDriverWait getWait(WebDriver driver) {

        return new WebDriverWait(
            driver,
            Duration.ofSeconds(
                ConfigReader.getIntProperty("explicitWait")
            )
        );
    }

    // Wait for visibility

    public static WebElement waitForVisibility(
            WebDriver driver, By locator) {

        return getWait(driver).until(
            ExpectedConditions.visibilityOfElementLocated(locator)
        );
    }

    // Wait for clickable element

    public static WebElement waitForClickable(
            WebDriver driver, By locator) {

        return getWait(driver).until(
            ExpectedConditions.elementToBeClickable(locator)
        );
    }

    // Wait for element presence

    public static WebElement waitForPresence(
            WebDriver driver, By locator) {

        return getWait(driver).until(
            ExpectedConditions.presenceOfElementLocated(locator)
        );
    }

    // Wait for element invisibility

    public static boolean waitForInvisibility(
            WebDriver driver, By locator) {

        return getWait(driver).until(
            ExpectedConditions.invisibilityOfElementLocated(locator)
        );
    }

    // Wait for expected text

    public static boolean waitForText(
            WebDriver driver,
            By locator,
            String expectedText) {

        return getWait(driver).until(
            ExpectedConditions.textToBePresentInElementLocated(
                locator, expectedText
            )
        );
    }

    // Wait for URL

    public static boolean waitForUrlContains(
            WebDriver driver, String expectedUrl) {

        return getWait(driver).until(
            ExpectedConditions.urlContains(expectedUrl)
        );
    }

    // Wait for page title

    public static boolean waitForTitleContains(
            WebDriver driver, String expectedTitle) {

        return getWait(driver).until(
            ExpectedConditions.titleContains(expectedTitle)
        );
    }

    // Wait for JavaScript alert

    public static Alert waitForAlert(WebDriver driver) {

        return getWait(driver).until(
            ExpectedConditions.alertIsPresent()
        );
    }

    // Fluent wait

    public static WebElement fluentWaitForElement(
            WebDriver driver, By locator) {

        FluentWait<WebDriver> fluentWait =
                new FluentWait<>(driver)

                .withTimeout(
                    Duration.ofSeconds(
                        ConfigReader.getIntProperty("explicitWait")
                    )
                )

                .pollingEvery(Duration.ofMillis(500))

                .ignoring(NoSuchElementException.class)

                .ignoring(StaleElementReferenceException.class);

        return fluentWait.until(
            ExpectedConditions.visibilityOfElementLocated(locator)
        );
    }
}

