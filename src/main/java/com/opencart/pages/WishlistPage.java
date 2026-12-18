package com.opencart.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import com.opencart.utils.WaitUtils;

public class WishlistPage extends BasePage {

    private final By pageHeading =
            By.cssSelector("#content h1");

    private final By productRows =
            By.cssSelector("#content table tbody tr");

    private final By productName =
            By.cssSelector("td:nth-child(2) a");

    private final By removeButton =
            By.xpath("./td[6]/div/a");
    
    private final By emptyWishlistMessage =
            By.xpath(
                    "//*[@id='content']//p"
                    + "[contains(normalize-space(),"
                    + "'Your wish list is empty')]"
            );
    
    private final By wishlistCartRows =
            By.cssSelector(
                "#content table tbody tr"
            );

    private final By wishlistCartProductName =
            By.cssSelector("td:nth-child(2) a");

    private final By wishlistAddToCartButton =
            By.cssSelector(
                "button[onclick*='cart.add']"
            );
    

    public WishlistPage(WebDriver driver) {
        super(driver);
    }

    public void waitForWishlistPage() {
        WaitUtils.waitForUrlContains(driver, "account/wishlist");

        waitForElementVisible(pageHeading);

        WaitUtils.getWait(driver).until(currentDriver ->
                !getVisibleProductRows().isEmpty()
                        || hasEmptyWishlistMessage()
        );
    }

    public boolean isWishlistPageDisplayed() {
        return driver.getCurrentUrl().contains("account/wishlist")
                && isElementDisplayed(pageHeading);
    }

    public String getWishlistHeading() {
        return getElementText(pageHeading);
    }

    private List<WebElement> getVisibleProductRows() {
        return driver.findElements(productRows)
                .stream()
                .filter(WebElement::isDisplayed)
                .toList();
    }

    public int getWishlistProductCount() {
        return getVisibleProductRows().size();
    }

    public List<String> getWishlistProductNames() {
        return getVisibleProductRows()
                .stream()
                .map(row ->
                        row.findElement(productName)
                                .getText()
                                .trim()
                )
                .toList();
    }

    public boolean isProductInWishlist(String expectedProductName) {
        return getWishlistProductNames()
                .stream()
                .anyMatch(name ->
                        name.equalsIgnoreCase(expectedProductName)
                );
    }

    public long getProductOccurrenceCount(String expectedProductName) {
        return getWishlistProductNames()
                .stream()
                .filter(name ->
                        name.equalsIgnoreCase(expectedProductName)
                )
                .count();
    }

    private WebElement findProductRow(String expectedProductName) {
        return WaitUtils.getWait(driver).until(currentDriver ->
                getVisibleProductRows()
                        .stream()
                        .filter(row ->
                                row.findElement(productName)
                                        .getText()
                                        .trim()
                                        .equalsIgnoreCase(expectedProductName)
                        )
                        .findFirst()
                        .orElse(null)
        );
    }

    public void removeProduct(String expectedProductName) {
        WebElement row = findProductRow(expectedProductName);
        WebElement remove = row.findElement(removeButton);

        WaitUtils.getWait(driver)
                .until(ExpectedConditions.elementToBeClickable(remove))
                .click();

        WaitUtils.getWait(driver).until(currentDriver -> {
            try {
                return !isProductInWishlist(expectedProductName);
            } catch (StaleElementReferenceException e) {
                return false;
            }
        });

        waitForWishlistPage();
    }

    public boolean hasEmptyWishlistMessage() {
        return driver.findElements(emptyWishlistMessage)
                .stream()
                .anyMatch(WebElement::isDisplayed);
    }

    public String getEmptyWishlistMessage() {
        return getElementText(emptyWishlistMessage);
    }

    public boolean isWishlistEmpty() {
        return getWishlistProductCount() == 0
                && hasEmptyWishlistMessage();
    }
    
    public void addWishlistProductToCart(
            String expectedProduct) {

        WebElement productRow =
                WaitUtils.getWait(driver).until(currentDriver -> {

            for (WebElement row :
                    currentDriver.findElements(wishlistCartRows)) {

                String actualProduct = row
                        .findElement(wishlistCartProductName)
                        .getText()
                        .trim();

                if (actualProduct.equalsIgnoreCase(
                        expectedProduct)) {

                    return row;
                }
            }

            return null;
        });

        productRow.findElement(
                wishlistAddToCartButton
        ).click();
    }
}