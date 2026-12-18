
package com.opencart.tests;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.pages.HomePage;
import com.opencart.pages.ProductDetailsPage;
import com.opencart.pages.SearchResultsPage;
import com.opencart.pages.ShoppingCartPage;
import com.opencart.pages.MyAccountPage;
import com.opencart.pages.WishlistPage;

import com.opencart.utils.ConfigReader;
import com.opencart.utils.PriceUtils;
import com.opencart.utils.CartNotificationUtils;
import com.opencart.utils.CustomerTestUtils;
import com.opencart.utils.DataProviderUtils;

public class ShoppingCartTest extends BaseTest {

    private static final String PRODUCT_ONE =
            "MacBook";

    private static final String PRODUCT_TWO =
            "iPhone";

    private String getBaseUrl() {

        return ConfigReader.getProperty("baseUrl");
    }

    private WebDriverWait createWait() {

        return new WebDriverWait(
            getDriver(),
            Duration.ofSeconds(
                ConfigReader.getIntProperty(
                    "explicitWait"
                )
            )
        );
    }

    private void searchProduct(String product) {

        String keyword = URLEncoder.encode(
                product,
                StandardCharsets.UTF_8
        );

        getDriver().get(
            getBaseUrl()
            + "index.php?route=product/search"
            + "&search=" + keyword
        );
    }

    private ProductDetailsPage openProduct(
            String product) {

        searchProduct(product);

        By productLink = By.linkText(product);

        createWait().until(
            org.openqa.selenium.support.ui
                .ExpectedConditions
                .elementToBeClickable(productLink)
        ).click();

        createWait().until(driver ->
            driver.findElements(
                By.id("button-cart")
            ).stream().anyMatch(
                element -> element.isDisplayed()
            )
        );

        return new ProductDetailsPage(getDriver());
    }

    private void addProduct(
            String product,
            int quantity) {

        ProductDetailsPage productPage =
                openProduct(product);

        productPage.addProductToCart(quantity);

        CartNotificationUtils.waitForCartSuccess(
            getDriver(),
            product
        );
    }

    private ShoppingCartPage openCart() {

        getDriver().get(
            getBaseUrl()
            + "index.php?route=checkout/cart"
        );

        ShoppingCartPage cartPage =
                new ShoppingCartPage(getDriver());

        cartPage.waitForCartPage();

        Assert.assertTrue(
            cartPage.isCartPageDisplayed(),
            "Shopping cart page was not displayed"
        );

        return cartPage;
    }

    private void assertPriceEquals(
            BigDecimal actual,
            BigDecimal expected,
            String message) {

        Assert.assertEquals(
            actual.compareTo(expected),
            0,
            message + " | Expected: " + expected
                    + " | Actual: " + actual
        );
    }

    @Test(
    	    groups = {
    	        "smoke",
    	        "sanity",
    	        "regression",
    	        "cart"
    	    },
    	    dataProvider = "cartSmokeData",
    	    dataProviderClass = DataProviderUtils.class
    	)
    	public void verifyAddProductToCart(
    	        Map<String, String> data) {

    	    executeCartScenario(data);
    	}
    @Test(
    	    groups = {"regression", "cart"},
    	    dataProvider = "cartExtendedData",
    	    dataProviderClass = DataProviderUtils.class
    	)
    	public void verifyCartQuantityScenarios(
    	        Map<String, String> data) {

    	    executeCartScenario(data);
    	}
    

private void executeCartScenario(
        Map<String, String> data) {

    String testCaseId =
            data.get("TestCaseID");

    String product =
            data.get("ProductName");

    int initialQuantity =
            Integer.parseInt(
                data.get("InitialQuantity")
            );

    String updatedQuantity =
            data.get("UpdatedQuantity");

    String expectedResult =
            data.get("ExpectedResult");

    System.out.println(
        "Executing: " + testCaseId
    );

    addProduct(product, initialQuantity);

    ShoppingCartPage cartPage = openCart();

    Assert.assertTrue(
        cartPage.isProductPresent(product),
        "Product was not added"
    );

    Assert.assertEquals(
        cartPage.getProductQuantity(product),
        initialQuantity,
        "Initial quantity mismatch"
    );

    if (updatedQuantity != null &&
            !updatedQuantity.isBlank()) {

        cartPage.updateProductQuantity(
            product,
            updatedQuantity
        );
    }

    switch (expectedResult) {

        case "PRODUCT_ADDED":
        case "QUANTITY_UPDATED":

            int expectedQuantity =
                    Integer.parseInt(
                        data.get("ExpectedQuantity")
                    );

            cartPage.waitForProductQuantity(
                product,
                expectedQuantity
            );

            // Reopen the cart to verify persisted
            // quantity, not just the input value.
            cartPage = openCart();

            Assert.assertEquals(
                cartPage.getProductQuantity(product),
                expectedQuantity,
                "Product quantity mismatch"
            );

            BigDecimal expectedTotal =
                    PriceUtils.calculateLineTotal(
                        cartPage.getUnitPrice(product),
                        expectedQuantity
                    );

            assertPriceEquals(
                cartPage.getLineTotal(product),
                expectedTotal,
                "Line total mismatch"
            );

            break;

        case "PRODUCT_REMOVED":

            createWait().until(driver ->
                driver.findElements(
                    By.cssSelector(
                        "#content form table tbody tr"
                    )
                ).isEmpty()
            );

            cartPage = openCart();

            Assert.assertFalse(
                cartPage.isProductPresent(product),
                "Product should have been removed"
            );

            Assert.assertTrue(
                cartPage.isCartEmpty(),
                "Cart should be empty"
            );

            break;

        case "INVALID_QUANTITY":

            // Enable only if the confirmed requirement
            // is to preserve the original quantity.
            cartPage = openCart();

            Assert.assertTrue(
                cartPage.isProductPresent(product),
                "Product unexpectedly removed"
            );

            Assert.assertEquals(
                cartPage.getProductQuantity(product),
                Integer.parseInt(
                    data.get("ExpectedQuantity")
                ),
                "Invalid quantity changed cart state"
            );

            break;

        case "STOCK_WARNING":

            cartPage = openCart();

            Assert.assertTrue(
                cartPage.hasVisibleWarning(),
                "Expected stock warning not displayed"
            );

            Assert.assertTrue(
                cartPage.getWarningMessage()
                    .toLowerCase()
                    .contains("stock"),
                "Incorrect stock warning"
            );

            break;

        default:

            Assert.fail(
                "Unsupported expected result: "
                + expectedResult
            );
    }
}

@Test(groups = {"sanity", "regression", "cart"})
public void verifyAddProductFromSearchResults() {

    searchProduct(PRODUCT_ONE);

    SearchResultsPage searchPage =
            new SearchResultsPage(getDriver());

    searchPage.addSearchProductToCart(
        PRODUCT_ONE
    );

    CartNotificationUtils.waitForCartSuccess(
        getDriver(),
        PRODUCT_ONE
    );

    ShoppingCartPage cartPage = openCart();

    Assert.assertTrue(
        cartPage.isProductPresent(PRODUCT_ONE),
        "Search product not added to cart"
    );

    Assert.assertEquals(
        cartPage.getProductQuantity(PRODUCT_ONE),
        1
    );
}

@Test(groups = {"regression", "cart"})
public void verifyAddProductFromWishlist() {

    CustomerTestUtils.Customer customer =
            CustomerTestUtils.createCustomer(
                getDriver()
            );

    CustomerTestUtils.loginCustomer(
        getDriver(),
        customer
    );

    openProduct(PRODUCT_ONE);

    By addToWishlist = By.cssSelector(
        "button[onclick*='wishlist.add']"
    );

    createWait().until(
        org.openqa.selenium.support.ui
            .ExpectedConditions
            .elementToBeClickable(addToWishlist)
    ).click();

    createWait().until(driver ->
        driver.findElements(
            By.cssSelector(".alert-success")
        ).stream().anyMatch(element ->
            element.isDisplayed()
            && element.getText()
                .contains(PRODUCT_ONE)
            && element.getText().toLowerCase()
                .contains("wish list")
        )
    );

    getDriver().get(
        getBaseUrl()
        + "index.php?route=account/wishlist"
    );

    WishlistPage wishlistPage =
            new WishlistPage(getDriver());

    wishlistPage.addWishlistProductToCart(
        PRODUCT_ONE
    );

    CartNotificationUtils.waitForCartSuccess(
        getDriver(),
        PRODUCT_ONE
    );

    ShoppingCartPage cartPage = openCart();

    Assert.assertTrue(
        cartPage.isProductPresent(PRODUCT_ONE),
        "Wishlist product not added to cart"
    );
}

@Test(groups = {"sanity", "regression", "cart"})
public void verifyAddMultipleProducts() {

    addProduct(PRODUCT_ONE, 1);

    addProduct(PRODUCT_TWO, 2);

    ShoppingCartPage cartPage = openCart();

    Assert.assertTrue(
        cartPage.isProductPresent(PRODUCT_ONE)
    );

    Assert.assertTrue(
        cartPage.isProductPresent(PRODUCT_TWO)
    );

    Assert.assertEquals(
        cartPage.getUniqueProductCount(),
        2
    );

    Assert.assertEquals(
        cartPage.getTotalQuantity(),
        3
    );
}

@Test(groups = {"regression", "cart"})
public void verifyDuplicateProductQuantity() {

    addProduct(PRODUCT_ONE, 1);

    addProduct(PRODUCT_ONE, 2);

    ShoppingCartPage cartPage = openCart();

    Assert.assertEquals(
        cartPage.getUniqueProductCount(),
        1,
        "Duplicate cart row found"
    );

    Assert.assertEquals(
        cartPage.getProductQuantity(PRODUCT_ONE),
        3,
        "Combined quantity mismatch"
    );
}

@Test(groups = {"smoke", "sanity", "regression", "cart"})
public void verifyRemoveProduct() {

    addProduct(PRODUCT_ONE, 1);

    ShoppingCartPage cartPage = openCart();

    cartPage.removeProduct(PRODUCT_ONE);

    cartPage = openCart();

    Assert.assertFalse(
        cartPage.isProductPresent(PRODUCT_ONE)
    );

    Assert.assertTrue(
        cartPage.isCartEmpty(),
        "Cart is not empty after removal"
    );
}

@Test(groups = {"regression", "cart"})
public void verifyRemoveOneOfMultipleProducts() {

    addProduct(PRODUCT_ONE, 1);

    addProduct(PRODUCT_TWO, 2);

    ShoppingCartPage cartPage = openCart();

    cartPage.removeProduct(PRODUCT_ONE);

    cartPage = openCart();

    Assert.assertFalse(
        cartPage.isProductPresent(PRODUCT_ONE)
    );

    Assert.assertTrue(
        cartPage.isProductPresent(PRODUCT_TWO)
    );

    Assert.assertEquals(
        cartPage.getUniqueProductCount(),
        1
    );

    Assert.assertEquals(
        cartPage.getProductQuantity(PRODUCT_TWO),
        2
    );
}

@Test(groups = {"regression", "cart"})
public void verifyProductUnitPrice() {

    ProductDetailsPage productPage =
            openProduct(PRODUCT_ONE);

    By displayedPrice = By.cssSelector(
        "#content ul.list-unstyled h2"
    );

    String productPriceText =
            createWait().until(
                org.openqa.selenium.support.ui
                    .ExpectedConditions
                    .visibilityOfElementLocated(
                        displayedPrice
                    )
            ).getText();

    BigDecimal expectedPrice =
            PriceUtils.parseCartPrice(
                productPriceText
            );

    productPage.addProductToCart(1);

    CartNotificationUtils.waitForCartSuccess(
        getDriver(),
        PRODUCT_ONE
    );

    ShoppingCartPage cartPage = openCart();

    assertPriceEquals(
        cartPage.getUnitPrice(PRODUCT_ONE),
        expectedPrice,
        "Product unit price mismatch"
    );
}

@Test(groups = {"regression", "cart"})
public void verifyProductLineTotal() {

    int quantity = 3;

    addProduct(PRODUCT_ONE, quantity);

    ShoppingCartPage cartPage = openCart();

    BigDecimal unitPrice =
            cartPage.getUnitPrice(PRODUCT_ONE);

    BigDecimal expectedTotal =
            PriceUtils.calculateLineTotal(
                unitPrice,
                quantity
            );

    BigDecimal actualTotal =
            cartPage.getLineTotal(PRODUCT_ONE);

    assertPriceEquals(
        actualTotal,
        expectedTotal,
        "Product line total mismatch"
    );
}

@Test(groups = {"regression", "cart"})
public void verifyCartSubtotal() {

    addProduct(PRODUCT_ONE, 2);

    addProduct(PRODUCT_TWO, 1);

    ShoppingCartPage cartPage = openCart();

    BigDecimal expectedSubtotal =
            PriceUtils.calculateLineTotal(
                cartPage.getUnitPrice(PRODUCT_ONE),
                2
            ).add(
                PriceUtils.calculateLineTotal(
                    cartPage.getUnitPrice(PRODUCT_TWO),
                    1
                )
            );

    assertPriceEquals(
        cartPage.getDisplayedSubtotal(),
        expectedSubtotal,
        "Shopping cart subtotal mismatch"
    );
}

@Test(groups = {"regression", "cart"})
public void verifyEmptyShoppingCart() {

    ShoppingCartPage cartPage = openCart();

    Assert.assertTrue(
        cartPage.isCartEmpty(),
        "Expected empty shopping cart"
    );

    Assert.assertEquals(
        cartPage.getUniqueProductCount(),
        0
    );
}

@Test(groups = {"regression", "cart"})
public void verifyGuestShoppingCart() {

    addProduct(PRODUCT_ONE, 2);

    ShoppingCartPage cartPage = openCart();

    Assert.assertTrue(
        cartPage.isProductPresent(PRODUCT_ONE)
    );

    getDriver().get(
        getBaseUrl()
        + "index.php?route=account/account"
    );

    createWait().until(driver ->
        driver.getCurrentUrl()
            .contains("account/login")
    );

    cartPage = openCart();

    Assert.assertEquals(
        cartPage.getProductQuantity(PRODUCT_ONE),
        2,
        "Guest cart was not retained"
    );
}

@Test(groups = {"regression", "cart"})
public void verifyAuthenticatedCartPersistence() {

    CustomerTestUtils.Customer customer =
            CustomerTestUtils.createCustomer(
                getDriver()
            );

    MyAccountPage accountPage =
            CustomerTestUtils.loginCustomer(
                getDriver(),
                customer
            );

    addProduct(PRODUCT_ONE, 2);

    ShoppingCartPage cartPage = openCart();

    Assert.assertEquals(
        cartPage.getProductQuantity(PRODUCT_ONE),
        2
    );

    getDriver().get(
        getBaseUrl()
        + "index.php?route=account/logout"
    );

    createWait().until(driver ->
        driver.getCurrentUrl()
            .contains("account/logout")
    );

    getDriver().get(getBaseUrl());

    CustomerTestUtils.loginCustomer(
        getDriver(),
        customer
    );

    cartPage = openCart();

    Assert.assertTrue(
        cartPage.isProductPresent(PRODUCT_ONE),
        "Product not retained after re-login"
    );

    Assert.assertEquals(
        cartPage.getProductQuantity(PRODUCT_ONE),
        2,
        "Cart quantity not retained"
    );
}

@Test(groups = {"regression", "cart"})
public void verifyCartHeaderCount() {

    addProduct(PRODUCT_ONE, 2);

    addProduct(PRODUCT_TWO, 1);

    ShoppingCartPage cartPage = openCart();

    HomePage homePage =
            new HomePage(getDriver());

    String headerText =
            homePage.getCartHeaderText();

    String expectedCount =
            String.valueOf(
                cartPage.getTotalQuantity()
            );

    Assert.assertTrue(
        headerText.matches(
            "^\\s*" + expectedCount
            + "\\s+item.*"
        ),
        "Incorrect cart header: " + headerText
    );

    Assert.assertEquals(
        cartPage.getTotalQuantity(),
        3
    );
}

@Test(groups = {"sanity", "regression", "cart"})
public void verifyCheckoutNavigation() {

    addProduct(PRODUCT_ONE, 1);

    ShoppingCartPage cartPage = openCart();

    cartPage.clickCheckout();

    createWait().until(driver ->
        driver.getCurrentUrl()
            .contains("checkout/checkout")
    );

    Assert.assertTrue(
        getDriver().getCurrentUrl()
            .contains("checkout/checkout"),
        "Checkout navigation failed"
    );
}





    // Add the following test methods here.
}
