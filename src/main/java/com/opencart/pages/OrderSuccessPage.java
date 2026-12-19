
package com.opencart.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.opencart.utils.WaitUtils;

public class OrderSuccessPage extends BasePage {

    private final By successHeading =
            By.cssSelector("#content h1");

    private final By successContent =
            By.id("content");

    private final By continueButton =
            By.cssSelector(
                "#content .buttons a"
            );

    public OrderSuccessPage(WebDriver driver) {

        super(driver);
    }

    public void waitForSuccessPage() {

        WaitUtils.waitForUrlContains(
            driver, "checkout/success"
        );

        WaitUtils.waitForVisibility(
            driver, successHeading
        );
    }

    public String getSuccessHeading() {

        return getElementText(
            successHeading
        );
    }

    public String getSuccessMessage() {

        return getElementText(
            successContent
        );
    }

    public boolean isOrderSuccessful() {

        return getCurrentUrl()
                .contains("checkout/success")
            && getSuccessHeading()
                .toLowerCase()
                .contains("order has been placed");
    }

    public HomePage continueShopping() {

        clickElement(continueButton);

        return new HomePage(driver);
    }
}
