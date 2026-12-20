
package com.opencart.pages.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.opencart.pages.BasePage;

public class AdminCustomerDetailsPage
        extends BasePage {

    private final By firstName =
            By.id("input-firstname");

    private final By lastName =
            By.id("input-lastname");

    private final By email =
            By.id("input-email");

    public AdminCustomerDetailsPage(
            WebDriver driver) {

        super(driver);
    }

    public void waitForCustomerDetails() {

        waitForElementVisible(firstName);

        waitForElementVisible(email);
    }

    public String getFirstName() {

        return waitForElementVisible(firstName)
                .getDomProperty("value");
    }

    public String getLastName() {

        return waitForElementVisible(lastName)
                .getDomProperty("value");
    }

    public String getEmail() {

        return waitForElementVisible(email)
                .getDomProperty("value");
    }
}
