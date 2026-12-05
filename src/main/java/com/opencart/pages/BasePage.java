
package com.opencart.pages;

import java.util.Objects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;

import com.opencart.utils.WaitUtils;

public abstract class BasePage {

    protected final WebDriver driver;

    protected BasePage(WebDriver driver) {

        this.driver = Objects.requireNonNull(
            driver, "WebDriver must not be null"
        );
    }

    // Wait for element visibility

    protected WebElement waitForElementVisible(
            By locator) {

        return WaitUtils.waitForVisibility(
            driver, locator
        );
    }

    // Wait for clickable element

    protected WebElement waitForElementClickable(
            By locator) {

        return WaitUtils.waitForClickable(
            driver, locator
        );
    }

    // Click element

    protected void clickElement(By locator) {

        waitForElementClickable(locator).click();
    }
    
    /*protected void clickElement(By locator) {
        WebElement element =
                waitForElementClickable(locator);

        element.click();
    }*/


    // Enter text

    protected void enterText(
            By locator, String text) {

        WebElement element =
                waitForElementVisible(locator);

        element.clear();

        element.sendKeys(text);
    }

    // Retrieve element text

    protected String getElementText(By locator) {

        return waitForElementVisible(locator)
                .getText();
    }

    // Verify element visibility

    protected boolean isElementDisplayed(
            By locator) {

        try {

            return waitForElementVisible(locator)
                    .isDisplayed();

        } catch (TimeoutException e) {

            return false;
        }
    }

    // Retrieve attribute

    protected String getElementAttribute(
            By locator, String attribute) {

        return waitForElementVisible(locator)
                .getAttribute(attribute);
    }

    // Retrieve page title

    public String getPageTitle() {

        return driver.getTitle();
    }

    // Retrieve current URL

    public String getCurrentUrl() {

        return driver.getCurrentUrl();
    }
}
