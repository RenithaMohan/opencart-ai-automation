
package com.opencart.pages.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.opencart.pages.BasePage;
import com.opencart.utils.WaitUtils;

public class AdminOrdersPage extends BasePage {

    private final By orderIdFilter =
            By.id("input-order-id");

    private final By filterButton =
            By.id("button-filter");

    private final By orderRows =
            By.cssSelector(
                "#form-order table tbody tr"
            );

    public AdminOrdersPage(WebDriver driver) {
        super(driver);
    }

    public void waitForOrdersPage() {

        WaitUtils.waitForUrlContains(
            driver, "sale/order"
        );

        WaitUtils.waitForVisibility(
            driver, orderIdFilter
        );
    }

    public void filterByOrderId(String orderId) {

        enterText(orderIdFilter, orderId);

        clickElement(filterButton);

        waitForOrdersPage();
    }

    private WebElement findOrderRow(String orderId) {

        return WaitUtils.getWait(driver).until(currentDriver -> {

            for (WebElement row :
                    currentDriver.findElements(orderRows)) {

                var cells = row.findElements(
                    By.tagName("td")
                );

                if (cells.size() >= 3
                        && cells.get(1)
                            .getText()
                            .trim()
                            .equals(orderId)) {

                    return row;
                }
            }

            return null;
        });
    }

    public boolean isOrderPresent(String orderId) {

        return findOrderRow(orderId).isDisplayed();
    }

    public AdminOrderDetailsPage openOrder(String orderId) {

        WebElement row = findOrderRow(orderId);

        row.findElement(
            By.cssSelector(
                "a[href*='sale/order/info']"
            )
        ).click();

        AdminOrderDetailsPage page =
                new AdminOrderDetailsPage(driver);

        page.waitForOrderDetails();

        return page;
    }
}
