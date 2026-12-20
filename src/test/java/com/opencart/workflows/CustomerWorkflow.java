
package com.opencart.workflows;

import java.util.Set;
import java.util.Locale;
import java.util.List;
import java.math.BigDecimal;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import com.opencart.models.CheckoutResult;
import com.opencart.models.OrderItem;
import com.opencart.models.OrderSnapshot;

import com.opencart.pages.HomePage;
import com.opencart.pages.SearchResultsPage;
import com.opencart.pages.ProductDetailsPage;
import com.opencart.pages.WishlistPage;
import com.opencart.pages.OrderHistoryPage;
import com.opencart.pages.OrderDetailsPage;

import com.opencart.utils.ConfigReader;
import com.opencart.utils.CustomerTestUtils;
import com.opencart.utils.CartNotificationUtils;
import com.opencart.utils.CheckoutTestUtils;
import com.opencart.utils.PriceUtils;

public class CustomerWorkflow {

    private final WebDriver driver;

    public CustomerWorkflow(WebDriver driver) {

        this.driver = driver;
    }

    public CustomerTestUtils.Customer
            registerAndLogin() {

        CustomerTestUtils.Customer customer =
            CustomerTestUtils.createCustomer(
                driver
            );

        CustomerTestUtils.loginCustomer(
            driver,
            customer
        );

        return customer;
    }

    public ProductDetailsPage openProduct(
            String productName) {

        driver.get(
            ConfigReader.getProperty("baseUrl")
        );

        HomePage homePage =
            new HomePage(driver);

        SearchResultsPage searchPage =
            homePage.searchProduct(productName);

        searchPage.waitForSearchPage();

        Assert.assertTrue(
            searchPage.isProductDisplayed(
                productName
            ),
            "Product not found: " + productName
        );

        ProductDetailsPage productPage =
            searchPage.selectProduct(
                productName
            );

        productPage.waitForProductDetailsPage();

        Assert.assertEquals(
            productPage.getProductName(),
            productName
        );

        return productPage;
    }

    public BigDecimal getStorefrontPrice(
            String productName) {

        ProductDetailsPage page =
            openProduct(productName);

        return PriceUtils.parsePrice(
            page.getProductPrice()
        );
    }

    public void addProductToCart(
            String productName,
            int quantity) {

        Assert.assertTrue(quantity > 0);

        ProductDetailsPage productPage =
            openProduct(productName);

        productPage.enterQuantity(
            String.valueOf(quantity)
        );

        productPage.addProductToCart(1);

        String notification =
            CartNotificationUtils.waitForCartSuccess(
                driver,
                productName
            );
        assertSuccessNotification(
            notification,
            productName
        );
    }

    public void moveWishlistProductToCart(
            String productName) {

        ProductDetailsPage productPage =
            openProduct(productName);

        String notification =
            productPage.addProductToWishlist();

        assertSuccessNotification(
            notification,
            productName
        );

        HomePage homePage =
            new HomePage(driver);

        WishlistPage wishlistPage =
            homePage.navigateToWishlistPage();

        wishlistPage.waitForWishlistPage();

        Assert.assertTrue(
            wishlistPage.isProductInWishlist(
                productName
            )
        );

        wishlistPage.addWishlistProductToCart(
        	    productName
        	);

        	notification =
        	    CartNotificationUtils.waitForCartSuccess(
        	        driver,
        	        productName
        	    );

        assertSuccessNotification(
            notification,
            productName
        );
    }

    private void assertSuccessNotification(
            String notification,
            String productName) {

        String actual =
            notification.toLowerCase(
                Locale.ROOT
            );

        Assert.assertTrue(
            actual.contains("success"),
            "Operation was not successful"
        );

        Assert.assertTrue(
            actual.contains(
                productName.toLowerCase(
                    Locale.ROOT
                )
            ),
            "Notification product mismatch"
        );
    }

    public OrderHistoryPage openOrderHistory() {

        return CheckoutTestUtils
            .openOrderHistory(driver);
    }

    public Set<String> captureOrderIds() {

        return Set.copyOf(
            openOrderHistory().getOrderIds()
        );
    }

    public OrderSnapshot placeOrder(
            Set<String> previousIds) {

        CheckoutResult result =
            CheckoutTestUtils.checkoutWithResult(
                driver
            );

        Assert.assertTrue(
            result.successful(),
            "Order confirmation failed"
        );

        OrderHistoryPage history =
            openOrderHistory();

        String orderId =
            history.waitForNewOrderId(
                previousIds
            );

        OrderSnapshot snapshot =
            readOrder(orderId);

        Assert.assertEquals(

            snapshot.grandTotal()
                .compareTo(
                    result.confirmationTotal()
                ),

            0,

            "Checkout and order total mismatch"
        );

        return snapshot;
    }

    public OrderSnapshot readOrder(
            String orderId) {

        OrderHistoryPage history =
            openOrderHistory();

        OrderDetailsPage details =
            history.openOrderDetails(orderId);

        List<OrderItem> items =
            details.getOrderItems();

        return new OrderSnapshot(

            orderId,

            items,

            details.getOrderGrandTotal()
        );
    }

    public String getOrderStatus(
            String orderId) {

        return openOrderHistory()
            .getOrderStatus(orderId);
    }

    public void relogin(
            CustomerTestUtils.Customer customer) {

        CustomerTestUtils.resetBrowserSession(
            driver
        );

        CustomerTestUtils.loginCustomer(
            driver,
            customer
        );
    }
}
