
package com.opencart.pages.admin;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import com.opencart.models.OrderItem;
import com.opencart.pages.BasePage;
import com.opencart.utils.PriceUtils;
import com.opencart.utils.WaitUtils;

public class AdminOrderDetailsPage extends BasePage {

    private final By orderContent =
            By.id("content");

    private final By orderStatusDropdown =
            By.id("input-order-status");

    private final By notifyCheckbox =
            By.id("input-notify");

    private final By commentField =
            By.id("input-comment");

    private final By addHistoryButton =
            By.id("button-history");

    private final By historyRows =
            By.cssSelector("#history table tbody tr");

    public AdminOrderDetailsPage(WebDriver driver) {
        super(driver);
    }

    public void waitForOrderDetails() {

        WaitUtils.waitForUrlContains(
            driver, "sale/order/info"
        );

        WaitUtils.waitForVisibility(
            driver, orderContent
        );
    }

    public String getOrderInformation() {
        return getElementText(orderContent);
    }

    public String getSelectedOrderStatus() {

        Select status = new Select(
            WaitUtils.waitForVisibility(
                driver, orderStatusDropdown
            )
        );

        return status.getFirstSelectedOption()
                .getText()
                .trim();
    }

    public void selectOrderStatus(String statusName) {

        Select status = new Select(
            WaitUtils.waitForVisibility(
                driver, orderStatusDropdown
            )
        );

        status.selectByVisibleText(statusName);
    }

    public void disableCustomerNotification() {

        WebElement checkbox =
                WaitUtils.waitForClickable(
                    driver, notifyCheckbox
                );

        if (checkbox.isSelected()) {
            checkbox.click();
        }
    }

    public void updateOrderStatus(
            String status,
            String comment) {

        selectOrderStatus(status);

        disableCustomerNotification();

        enterText(commentField, comment);

        clickElement(addHistoryButton);

        waitForHistoryEntry(status, comment);
    }

    public void waitForHistoryEntry(
            String status,
            String comment) {

        WaitUtils.getWait(driver).until(currentDriver -> {

            for (WebElement row :
                    currentDriver.findElements(historyRows)) {

                var cells = row.findElements(
                    By.tagName("td")
                );

                boolean statusFound = cells.stream()
                    .anyMatch(cell ->
                        cell.getText()
                            .trim()
                            .equalsIgnoreCase(status)
                    );

                boolean commentFound = cells.stream()
                    .anyMatch(cell ->
                        cell.getText()
                            .contains(comment)
                    );

                if (statusFound && commentFound) {
                    return true;
                }
            }

            return false;
        });
    }
    

private final By adminOrderProductTable =
    By.xpath(
        "//*[@id='content']//table"
        + "[.//thead//*[normalize-space()='Product']]"
        + "[.//thead//*[normalize-space()='Quantity']]"
    );

public List<OrderItem> getOrderItems() {

    WebElement table =
        waitForElementVisible(
            adminOrderProductTable
        );

    List<OrderItem> items =
        new ArrayList<>();

    for (WebElement row :
            table.findElements(
                By.cssSelector("tbody tr")
            )) {

        List<WebElement> cells =
            row.findElements(By.tagName("td"));

        if (cells.size() < 5) {
            continue;
        }

        items.add(
            new OrderItem(

                cells.get(0)
                    .getText()
                    .trim(),

                Integer.parseInt(
                    cells.get(2)
                        .getText()
                        .trim()
                ),

                PriceUtils.parsePrice(
                    cells.get(3).getText()
                ),

                PriceUtils.parsePrice(
                    cells.get(4).getText()
                )
            )
        );
    }

    if (items.isEmpty()) {

        throw new IllegalStateException(
            "Admin order products not found"
        );
    }

    return List.copyOf(items);
}

public BigDecimal getOrderGrandTotal() {

    WebElement table =
        waitForElementVisible(
            adminOrderProductTable
        );

    for (WebElement row :
            table.findElements(
                By.cssSelector("tbody tr, tfoot tr")
            )) {

        List<WebElement> cells =
            row.findElements(By.tagName("td"));

        if (cells.size() < 2) {
            continue;
        }

        String label =
            cells.get(cells.size() - 2)
                .getText()
                .trim();

        if ("Total".equalsIgnoreCase(label)
                || "Total:".equalsIgnoreCase(label)) {

            return PriceUtils.parsePrice(
                cells.get(cells.size() - 1)
                    .getText()
            );
        }
    }

    throw new IllegalStateException(
        "Admin order total not found"
    );
}

}
