
package com.opencart.pages;

import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.opencart.utils.JavaScriptUtils;
import com.opencart.utils.WaitUtils;
import com.opencart.utils.WishlistNotificationUtils;

public class SearchResultsPage extends BasePage {

    // Locators

    private final By pageHeading =
        By.cssSelector("#content h1");

    private final By productCards =
        By.cssSelector("#content .product-thumb");

    private final By productName =
        By.cssSelector("h4 a");

    private final By productPrice =
        By.cssSelector(".price");

    private final By discountedPrice =
        By.cssSelector(".price-new");

    private final By noResultsMessage =
        By.xpath(
            "//*[@id='content']//p"
            + "[contains(normalize-space(),"
            + "'There is no product that matches')]"
        );

    private final String productLinkXPath =
        "//*[@id='content']"
        + "//*[contains(@class,'product-thumb')]"
        + "//h4/a[normalize-space()='%s']";

    private final String wishlistButtonXPath =
        "//*[@id='content']"
        + "//*[contains(@class,'product-thumb')]"
        + "[.//h4/a[normalize-space()='%s']]"
        + "//button[.//i[contains(@class,'fa-heart')]]";

    private final By cartProductCards =
        By.cssSelector(".product-thumb");

    private final By cartProductTitle =
        By.cssSelector("h4 a");

    private final By searchAddToCartButton =
        By.cssSelector("button[onclick*='cart.add']");

    // Constructor

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    // Wait for search results page

    public void waitForSearchPage() {

        WaitUtils.waitForUrlContains(
            driver, "product/search"
        );

        WaitUtils.waitForVisibility(
            driver, pageHeading
        );

        WaitUtils.getWait(driver).until(currentDriver ->
            !getVisibleProductCards().isEmpty()
                || hasNoResultsMessage()
        );
    }

    // Get search page heading

    public String getSearchHeading() {
        return getElementText(pageHeading);
    }

    // Verify search page is displayed

    public boolean isSearchPageDisplayed() {

        return driver.getCurrentUrl()
                .contains("product/search")
            && isElementDisplayed(pageHeading);
    }

    // Get all visible product cards

    private List<WebElement> getVisibleProductCards() {

        return driver.findElements(productCards)
            .stream()
            .filter(WebElement::isDisplayed)
            .toList();
    }

    // Get total visible product count

    public int getProductCount() {
        return getVisibleProductCards().size();
    }

    // Get all product names

    public List<String> getProductNames() {

        return getVisibleProductCards()
            .stream()
            .map(card ->
                card.findElement(productName)
                    .getText().trim()
            )
            .toList();
    }

    // Verify exact product name

    public boolean isProductDisplayed(
            String expectedProductName) {

        return getProductNames()
            .stream()
            .anyMatch(name ->
                name.equalsIgnoreCase(expectedProductName)
            );
    }

    // Verify product matching search keyword

    public boolean containsMatchingProduct(String keyword) {

        String normalizedKeyword =
            keyword.toLowerCase(Locale.ROOT);

        return getProductNames()
            .stream()
            .anyMatch(name ->
                name.toLowerCase(Locale.ROOT)
                    .contains(normalizedKeyword)
            );
    }

    // Verify no results message is displayed

    public boolean hasNoResultsMessage() {

        return driver.findElements(noResultsMessage)
            .stream()
            .anyMatch(WebElement::isDisplayed);
    }

    // Get no results message

    public String getNoResultsMessage() {
        return getElementText(noResultsMessage);
    }

    // Find a specific product card

    private WebElement findProductCard(
            String expectedProductName) {

        return WaitUtils.getWait(driver).until(
            currentDriver ->
                getVisibleProductCards()
                    .stream()
                    .filter(card ->
                        card.findElement(productName)
                            .getText().trim()
                            .equalsIgnoreCase(expectedProductName)
                    )
                    .findFirst()
                    .orElse(null)
        );
    }

    // Get product price

    public String getProductPrice(String expectedProductName) {

        WebElement card =
            findProductCard(expectedProductName);

        List<WebElement> discountedPrices =
            card.findElements(discountedPrice);

        for (WebElement price : discountedPrices) {

            if (price.isDisplayed()) {
                return price.getText().trim();
            }
        }

        return card.findElement(productPrice)
            .getText().trim();
    }

    // Select product and navigate to details page

    public ProductDetailsPage selectProduct(
            String expectedProductName) {

        By productLink = By.xpath(
            String.format(productLinkXPath, expectedProductName)
        );

        System.out.println(
            "Selecting product: " + expectedProductName
        );

        JavaScriptUtils.scrollAndClick(
            driver, productLink
        );

        System.out.println(
            "Product clicked successfully"
        );

        return new ProductDetailsPage(driver);
    }

    // Add a specific product to wishlist from search results

    public String addProductToWishlist(
            String expectedProductName) {

        By productWishlistButton = By.xpath(
            String.format(
                wishlistButtonXPath,
                expectedProductName
            )
        );

        System.out.println(
            "Adding product to wishlist: "
            + expectedProductName
        );

        JavaScriptUtils.scrollAndClick(
            driver, productWishlistButton
        );

        System.out.println(
            "Wishlist button clicked successfully"
        );

        return WishlistNotificationUtils
            .waitForWishlistNotification(driver);
    }

    // Add search product to cart

    public void addSearchProductToCart(
            String expectedProduct) {

        WebElement productCard =
            WaitUtils.getWait(driver).until(currentDriver -> {

                for (WebElement card :
                        currentDriver.findElements(cartProductCards)) {

                    String actualProduct = card
                        .findElement(cartProductTitle)
                        .getText()
                        .trim();

                    if (actualProduct.equalsIgnoreCase(
                            expectedProduct)) {

                        return card;
                    }
                }

                return null;
            });

        productCard.findElement(
            searchAddToCartButton
        ).click();
    }
}
