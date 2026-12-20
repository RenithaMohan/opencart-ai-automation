
package com.opencart.utils;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;

import com.opencart.models.AddressData;
import com.opencart.models.CheckoutResult;
import com.opencart.pages.CheckoutPage;
import com.opencart.pages.ProductDetailsPage;
import com.opencart.pages.ShoppingCartPage;
import com.opencart.pages.OrderHistoryPage;
import com.opencart.pages.OrderSuccessPage;

public final class CheckoutTestUtils {

    private CheckoutTestUtils() {
    }

    public static AddressData createTestAddress() {

        return new AddressData(
            "Demo",
            "Customer",
            "QA Test",
            "100 Test Street",
            "",
            "Bengaluru",
            "560001",
            "India",
            "Karnataka"
        );
    }

    public static CustomerTestUtils.Customer
            createLoggedInCustomer(
                WebDriver driver) {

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

    public static ShoppingCartPage addProduct(
            WebDriver driver,
            String product,
            int quantity) {

        String baseUrl =
                ConfigReader.getProperty(
                    "baseUrl"
                );

        String keyword = URLEncoder.encode(
            product,
            StandardCharsets.UTF_8
        );

        driver.get(
            baseUrl
            + "index.php?route=product/search"
            + "&search=" + keyword
        );

        WebDriverWait wait =
                new WebDriverWait(
                    driver,
                    Duration.ofSeconds(
                        ConfigReader.getIntProperty(
                            "explicitWait"
                        )
                    )
                );

        wait.until(
            ExpectedConditions.elementToBeClickable(
                By.linkText(product)
            )
        ).click();

        ProductDetailsPage productPage =
                new ProductDetailsPage(driver);

        productPage.addProductToCart(quantity);

        CartNotificationUtils.waitForCartSuccess(
            driver,
            product
        );

        driver.get(
            baseUrl
            + "index.php?route=checkout/cart"
        );

        ShoppingCartPage cartPage =
                new ShoppingCartPage(driver);

        cartPage.waitForCartPage();

        Assert.assertTrue(
            cartPage.isProductPresent(product)
        );

        Assert.assertEquals(
            cartPage.getProductQuantity(product),
            quantity
        );

        return cartPage;
    }

    public static CheckoutPage openCheckout(
            WebDriver driver,
            String product,
            int quantity) {

        ShoppingCartPage cartPage =
                addProduct(
                    driver,
                    product,
                    quantity
                );

        cartPage.clickCheckout();

        CheckoutPage checkoutPage =
                new CheckoutPage(driver);

        checkoutPage.waitForCheckoutPage();

        return checkoutPage;
    }

    public static void completeBillingAndShipping(
            CheckoutPage checkoutPage,
            AddressData address) {

        checkoutPage.enterBillingAddress(address);

        checkoutPage.continueBillingAddress();

        checkoutPage.selectBillingAsShippingAddress();

        checkoutPage.continueShippingAddress();
    }

    public static void completeShippingMethod(
            CheckoutPage checkoutPage,
            String shippingMethod) {

        checkoutPage.selectShippingMethod(
            shippingMethod
        );

        checkoutPage.continueShippingMethod();
    }

    public static void completePaymentMethod(
            CheckoutPage checkoutPage,
            String paymentMethod) {

        // Restrict automated order placement
        // to the configured offline test method.
        if (!"cod".equals(paymentMethod)) {

            throw new IllegalArgumentException(
                "Only offline COD test payment is supported"
            );
        }

        checkoutPage.selectPaymentMethod(
            paymentMethod
        );

        if (checkoutPage.hasTermsCheckbox()) {

            checkoutPage.setTermsAccepted(true);
        }

        checkoutPage.continuePaymentMethod();

        checkoutPage.waitForOrderConfirmation();
    }

    public static OrderSuccessPage placeTestOrder(
            WebDriver driver,
            String product,
            int quantity) {

        CheckoutPage checkoutPage =
                openCheckout(
                    driver,
                    product,
                    quantity
                );

        completeBillingAndShipping(
            checkoutPage,
            createTestAddress()
        );

        completeShippingMethod(
            checkoutPage,
            "flat.flat"
        );

        completePaymentMethod(
            checkoutPage,
            "cod"
        );

        return checkoutPage.confirmOrder();
    }

    public static OrderHistoryPage openOrderHistory(
            WebDriver driver) {

        driver.get(
            ConfigReader.getProperty("baseUrl")
            + "index.php?route=account/order"
        );

        OrderHistoryPage historyPage =
                new OrderHistoryPage(driver);

        historyPage.waitForOrderHistory();

        return historyPage;
    }
    
    public static CheckoutResult checkoutWithResult(
            WebDriver driver) {

        CheckoutPage checkoutPage =
                openCheckout(
                    driver,
                    "iPhone",
                    1
                );

        completeBillingAndShipping(
            checkoutPage,
            createTestAddress()
        );

        completeShippingMethod(
            checkoutPage,
            "flat.flat"
        );

        BigDecimal expectedTotal =
                checkoutPage.getConfirmationGrandTotal();

        completePaymentMethod(
            checkoutPage,
            "cod"
        );

        OrderSuccessPage successPage =
                checkoutPage.confirmOrder();

        return new CheckoutResult(
            successPage.isOrderSuccessful(),
            expectedTotal
        );
    }
}
