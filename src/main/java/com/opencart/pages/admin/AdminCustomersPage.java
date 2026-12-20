
package com.opencart.pages.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.opencart.pages.BasePage;
import com.opencart.utils.WaitUtils;

public class AdminCustomersPage extends BasePage {

    private final By emailFilter =
            By.id("input-email");

    private final By filterButton =
            By.id("button-filter");

    private final By customerRows =
            By.cssSelector(
                "#form-customer table tbody tr"
            );

    public AdminCustomersPage(WebDriver driver) {
        super(driver);
    }

    public void waitForCustomersPage() {

        WaitUtils.waitForUrlContains(
            driver, "customer/customer"
        );

        WaitUtils.waitForVisibility(
            driver, emailFilter
        );
    }

    public void filterByEmail(String email) {

        enterText(emailFilter, email);

        clickElement(filterButton);

        waitForCustomersPage();
    }

    private WebElement findCustomerRow(String email) {

        return WaitUtils.getWait(driver).until(currentDriver -> {

            for (WebElement row :
                    currentDriver.findElements(customerRows)) {

                var cells = row.findElements(
                    By.tagName("td")
                );

                boolean matched = cells.stream()
                    .anyMatch(cell ->
                        cell.getText()
                            .trim()
                            .equalsIgnoreCase(email)
                    );

                if (matched) {
                    return row;
                }
            }

            return null;
        });
    }

    public boolean isCustomerPresent(String email) {

        return findCustomerRow(email).isDisplayed();
    }

    public AdminCustomerDetailsPage openCustomer(String email) {

        WebElement row = findCustomerRow(email);

        row.findElement(
            By.cssSelector(
                "a[href*='customer/customer/edit']"
            )
        ).click();

        AdminCustomerDetailsPage page =
                new AdminCustomerDetailsPage(driver);

        page.waitForCustomerDetails();

        return page;
    }
}
