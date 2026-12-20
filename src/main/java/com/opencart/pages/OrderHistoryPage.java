
package com.opencart.pages;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.opencart.utils.WaitUtils;

public class OrderHistoryPage extends BasePage {

    private final By heading =
            By.cssSelector("#content h1");

    private final By orderRows =
            By.cssSelector("#content table tbody tr");

    private final By viewOrderLink =
            By.cssSelector(
                "a[href*='account/order/info']"
            );

    public OrderHistoryPage(WebDriver driver) {
        super(driver);
    }

    public void waitForOrderHistory() {

        WaitUtils.waitForUrlContains(
            driver, "account/order"
        );

        WaitUtils.waitForVisibility(
            driver, heading
        );
    }

    public Set<String> getOrderIds() {

        Set<String> ids = new HashSet<>();

        for (WebElement row :
                driver.findElements(orderRows)) {

            List<WebElement> cells =
                    row.findElements(
                        By.tagName("td")
                    );

            if (cells.size() >= 2) {

                ids.add(
                    cells.get(0)
                        .getText()
                        .trim()
                        .replace("#", "")
                );
            }
        }

        return ids;
    }

    public String waitForNewOrderId(
            Set<String> previousIds) {

        return WaitUtils.getWait(driver).until(currentDriver -> {

            Set<String> currentIds = getOrderIds();

            currentIds.removeAll(previousIds);

            if (currentIds.size() == 1) {

                return currentIds
                        .iterator()
                        .next();
            }

            return null;
        });
    }

    public OrderDetailsPage openOrder(
            String orderId) {

        WebElement orderRow =
                WaitUtils.getWait(driver).until(currentDriver -> {

            for (WebElement row :
                    currentDriver.findElements(orderRows)) {

                List<WebElement> cells =
                        row.findElements(
                            By.tagName("td")
                        );

                if (!cells.isEmpty()) {

                    String actualId =
                            cells.get(0)
                                .getText()
                                .trim()
                                .replace("#", "");

                    if (actualId.equals(orderId)) {
                        return row;
                    }
                }
            }

            return null;
        });

        orderRow.findElement(viewOrderLink).click();

        OrderDetailsPage detailsPage =
                new OrderDetailsPage(driver);

        detailsPage.waitForOrderDetails();

        return detailsPage;
    }
    
    public String getOrderStatus(String orderId) {

        return WaitUtils.getWait(driver).until(currentDriver -> {

            for (WebElement row :
                    currentDriver.findElements(orderRows)) {

                List<WebElement> cells =
                        row.findElements(By.tagName("td"));

                if (cells.size() >= 4) {

                    String actualId =
                            cells.get(0)
                                .getText()
                                .trim()
                                .replace("#", "");

                    if (actualId.equals(orderId)) {

                        return cells.get(3)
                                .getText()
                                .trim();
                    }
                }
            }

            return null;
        });
    }
    
    public OrderDetailsPage openOrderDetails(String orderId) {

        WebElement matchedRow =
            WaitUtils.getWait(driver).until(currentDriver -> {

                for (WebElement row :
                        currentDriver.findElements(orderRows)) {

                    var cells =
                        row.findElements(By.tagName("td"));

                    if (cells.isEmpty()) {
                        continue;
                    }

                    String actualId =
                        cells.get(0)
                            .getText()
                            .trim()
                            .replace("#", "");

                    if (actualId.equals(orderId)) {
                        return row;
                    }
                }

                return null;
            });

        matchedRow.findElement(
            By.cssSelector("a[href*='account/order/info']")
        ).click();

        WaitUtils.waitForUrlContains(
            driver,
            "account/order/info"
        );

        return new OrderDetailsPage(driver);
    }
    
    public boolean containsOrder(String orderId) {

        return getOrderIds().contains(orderId);
    }
}
