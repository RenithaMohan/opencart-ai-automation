
package com.opencart.pages;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.opencart.models.OrderItem;
import com.opencart.utils.PriceUtils;
import com.opencart.utils.WaitUtils;

public class OrderDetailsPage extends BasePage {

    private final By heading =
            By.cssSelector("#content h1");

    private final By productRows =
            By.cssSelector(
                "#content table tbody tr"
            );

    public OrderDetailsPage(WebDriver driver) {

        super(driver);
    }

    public void waitForOrderDetails() {

        WaitUtils.waitForUrlContains(
            driver, "account/order/info"
        );

        WaitUtils.waitForVisibility(
            driver, heading
        );
    }
    
    private WebElement findProductRow(String productName) {

        return WaitUtils.getWait(driver).until(currentDriver -> {

            for (WebElement row :
                    currentDriver.findElements(productRows)) {

                List<WebElement> cells =
                        row.findElements(By.tagName("td"));

                if (cells.size() >= 5
                        && cells.get(0).getText()
                            .trim()
                            .equalsIgnoreCase(productName)) {

                    return row;
                }
            }

            return null;
        });
    }

    public int getProductQuantity(
            String productName) {

        return Integer.parseInt(
            findProductRow(productName)
                .findElements(By.tagName("td"))
                .get(2)
                .getText()
                .trim()
        );
    }

    public BigDecimal getProductLineTotal(
            String productName) {

        return PriceUtils.parseCartPrice(
            findProductRow(productName)
                .findElements(By.tagName("td"))
                .get(4)
                .getText()
        );
    }

    public BigDecimal getOrderTotal() {

        By total = By.xpath(
            "//*[@id='content']//tfoot/tr[" +
            "td[normalize-space()='Total:']" +
            "]/td[last()]"
        );

        return PriceUtils.parseCartPrice(
            getElementText(total)
        );
    }

    public String getOrderInformation() {

        return getElementText(
            By.id("content")
        );
    }
    

private final By orderProductTable =
    By.xpath(
        "//*[@id='content']//table"
        + "[.//thead//*[normalize-space()='Product Name']]"
    );

public List<OrderItem> getOrderItems() {

    WebElement table =
        waitForElementVisible(orderProductTable);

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

        String productName =
            cells.get(0).getText().trim();

        int quantity =
            Integer.parseInt(
                cells.get(2).getText().trim()
            );

        BigDecimal unitPrice =
            PriceUtils.parsePrice(
                cells.get(3).getText()
            );

        BigDecimal lineTotal =
            PriceUtils.parsePrice(
                cells.get(4).getText()
            );

        items.add(
            new OrderItem(
                productName,
                quantity,
                unitPrice,
                lineTotal
            )
        );
    }

    if (items.isEmpty()) {

        throw new IllegalStateException(
            "No order products found"
        );
    }

    return List.copyOf(items);
}

public BigDecimal getOrderGrandTotal() {

    WebElement table =
        waitForElementVisible(orderProductTable);

    for (WebElement row :
            table.findElements(
                By.cssSelector("tfoot tr")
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

        if ("Total:".equalsIgnoreCase(label)
                || "Total".equalsIgnoreCase(label)) {

            return PriceUtils.parsePrice(
                cells.get(cells.size() - 1)
                    .getText()
            );
        }
    }

    throw new IllegalStateException(
        "Order grand total not found"
    );
}

}
