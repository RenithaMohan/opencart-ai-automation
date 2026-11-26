
package com.opencart.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.opencart.utils.ConfigReader;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
            driver,
            Duration.ofSeconds(
                ConfigReader.getIntProperty("explicitWait")
            )
        );
    }

    // Wait for element visibility

    protected WebElement waitForElementVisible(By locator) {

        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(locator)
        );
    }

    // Wait for element to be clickable

    protected WebElement waitForElementClickable(By locator) {

        return wait.until(
            ExpectedConditions.elementToBeClickable(locator)
        );
    }

    // Click an element

    protected void clickElement(By locator) {

        waitForElementClickable(locator).click();
    }

    // Enter text

    protected void enterText(By locator, String text) {

        WebElement element = waitForElementVisible(locator);

        element.clear();
        element.sendKeys(text);
    }

    // Retrieve element text

    protected String getElementText(By locator) {

        return waitForElementVisible(locator).getText();
    }

    // Check element visibility

    protected boolean isElementDisplayed(By locator) {

        try {

            return waitForElementVisible(locator).isDisplayed();

        } catch (TimeoutException e) {

            return false;
        }
    }

    // Retrieve attribute value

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
