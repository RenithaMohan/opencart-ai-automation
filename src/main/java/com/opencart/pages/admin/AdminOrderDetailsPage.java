
package com.opencart.pages.admin;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import com.opencart.pages.BasePage;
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
}
