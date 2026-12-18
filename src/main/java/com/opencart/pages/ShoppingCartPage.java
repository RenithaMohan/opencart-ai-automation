
package com.opencart.pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.opencart.utils.PriceUtils;
import com.opencart.utils.WaitUtils;

public class ShoppingCartPage extends BasePage {

    private final By cartHeading =
            By.cssSelector("#content h1");

    private final By cartRows =
            By.cssSelector("#content form table tbody tr");

    private final By productName =
            By.cssSelector("td:nth-child(2) a");

    private final By quantityInput =
            By.cssSelector("input[name^='quantity']");

    private final By unitPrice =
            By.cssSelector("td:nth-child(5)");

    private final By lineTotal =
            By.cssSelector("td:nth-child(6)");

    private final By updateButton =
            By.cssSelector("button[type='submit']");

    private final By removeButton =
            By.cssSelector("button[onclick*='cart.remove']");

    private final By emptyCartMessage =
            By.cssSelector("#content p");

    private final By warningMessage =
            By.cssSelector(".alert-danger");

    private final By checkoutButton =
            By.cssSelector("#content a[href*='checkout/checkout']");

    private final By subtotal =
            By.xpath(
                "//*[@id='content']//tr[" +
                "td/strong[normalize-space()='Sub-Total:']" +
                "]/td[last()]"
            );

    public ShoppingCartPage(WebDriver driver) {
        super(driver);
    }

    public void waitForCartPage() {

        WaitUtils.waitForUrlContains(
            driver, "checkout/cart"
        );

        WaitUtils.waitForVisibility(
            driver, cartHeading
        );
    }

    public boolean isCartPageDisplayed() {

        return getCurrentUrl().contains("checkout/cart")
                && isElementDisplayed(cartHeading);
    }

    private WebElement findProductRow(String expectedProduct) {

        return WaitUtils.getWait(driver).until(currentDriver -> {

            List<WebElement> rows =
                    currentDriver.findElements(cartRows);

            for (WebElement row : rows) {

                List<WebElement> names =
                        row.findElements(productName);

                if (!names.isEmpty() &&
                    names.get(0).getText().trim()
                        .equalsIgnoreCase(expectedProduct)) {

                    return row;
                }
            }

            return null;
        });
    }

    public boolean isProductPresent(String expectedProduct) {

        List<WebElement> rows =
                driver.findElements(cartRows);

        for (WebElement row : rows) {

            List<WebElement> names =
                    row.findElements(productName);

            if (!names.isEmpty() &&
                names.get(0).getText().trim()
                    .equalsIgnoreCase(expectedProduct)) {

                return true;
            }
        }

        return false;
    }

    public int getUniqueProductCount() {

        return driver.findElements(cartRows).size();
    }

    public int getProductQuantity(String product) {

        String quantity = findProductRow(product)
                .findElement(quantityInput)
                .getAttribute("value");

        return Integer.parseInt(quantity);
    }

    public int getTotalQuantity() {

        int total = 0;

        for (WebElement row : driver.findElements(cartRows)) {

            String quantity = row
                    .findElement(quantityInput)
                    .getAttribute("value");

            total += Integer.parseInt(quantity);
        }

        return total;
    }

    public BigDecimal getUnitPrice(String product) {

        String price = findProductRow(product)
                .findElement(unitPrice)
                .getText();

        return PriceUtils.parseCartPrice(price);
    }

    public BigDecimal getLineTotal(String product) {

        String price = findProductRow(product)
                .findElement(lineTotal)
                .getText();

        return PriceUtils.parseCartPrice(price);
    }

    public BigDecimal getCalculatedSubtotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (WebElement row : driver.findElements(cartRows)) {

            String price = row
                    .findElement(lineTotal)
                    .getText();

            total = total.add(
                PriceUtils.parseCartPrice(price)
            );
        }

        return total;
    }

    public BigDecimal getDisplayedSubtotal() {

        return PriceUtils.parseCartPrice(
            WaitUtils.waitForVisibility(driver, subtotal).getText()
        );
    }

    public void updateProductQuantity(
            String product, int quantity) {

        updateProductQuantity(product, String.valueOf(quantity));
    }

    public void updateProductQuantity(
            String product, String quantity) {

        WebElement row = findProductRow(product);

        WebElement input =
                row.findElement(quantityInput);

        input.clear();

        if (!quantity.isEmpty()) {
            input.sendKeys(quantity);
        }

        row.findElement(updateButton).click();
    }

    public void waitForProductQuantity(
            String product, int expectedQuantity) {

        WaitUtils.getWait(driver).until(currentDriver -> {

            try {
                return isProductPresent(product)
                    && getProductQuantity(product) == expectedQuantity;

            } catch (
                org.openqa.selenium.StaleElementReferenceException e
            ) {
                return false;
            }
        });
    }

    public void removeProduct(String product) {

        WebElement row = findProductRow(product);

        row.findElement(removeButton).click();

        WaitUtils.getWait(driver).until(currentDriver -> {

            try {
                return !isProductPresent(product);

            } catch (
                org.openqa.selenium.StaleElementReferenceException e
            ) {
                return false;
            }
        });
    }

    public boolean isCartEmpty() {

        return getUniqueProductCount() == 0
            && driver.findElements(emptyCartMessage)
                .stream()
                .anyMatch(element ->
                    element.isDisplayed()
                    && element.getText().toLowerCase()
                        .contains("shopping cart is empty")
                );
    }

    public boolean hasVisibleWarning() {

        return driver.findElements(warningMessage)
                .stream()
                .anyMatch(element ->
                    element.isDisplayed()
                    && !element.getText().isBlank()
                );
    }

    public String getWarningMessage() {

        return WaitUtils.waitForVisibility(
            driver, warningMessage
        ).getText();
    }

    public void clickCheckout() {

        WaitUtils.waitForClickable(
            driver, checkoutButton
        ).click();
    }
}
