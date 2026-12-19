
package com.opencart.pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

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
}
