
package com.opencart.tests;

import java.math.BigDecimal;
import java.util.Set;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.pages.CheckoutPage;
import com.opencart.pages.OrderSuccessPage;
import com.opencart.pages.OrderHistoryPage;
import com.opencart.pages.OrderDetailsPage;

import com.opencart.utils.CheckoutTestUtils;

public class OrderHistoryTest extends BaseTest {

    private static final String PRODUCT =
            "MacBook";

    @Test(groups = {
        "sanity",
        "regression",
        "orders"
    })
    public void verifyPlacedOrderInHistory() {

        CheckoutTestUtils.createLoggedInCustomer(
            getDriver()
        );

        OrderHistoryPage historyPage =
                CheckoutTestUtils.openOrderHistory(
                    getDriver()
                );

        Set<String> previousOrders =
                historyPage.getOrderIds();

        OrderSuccessPage successPage =
                CheckoutTestUtils.placeTestOrder(
                    getDriver(),
                    PRODUCT,
                    1
                );

        Assert.assertTrue(
            successPage.isOrderSuccessful()
        );

        historyPage =
                CheckoutTestUtils.openOrderHistory(
                    getDriver()
                );

        String newOrderId =
                historyPage.waitForNewOrderId(
                    previousOrders
                );

        Assert.assertFalse(
            newOrderId.isBlank(),
            "New order ID was not found"
        );

        Assert.assertEquals(
            historyPage.getOrderIds().size(),
            previousOrders.size() + 1,
            "Unexpected order count"
        );
    }

    @Test(groups = {
        "regression",
        "orders"
    })
    public void verifyPlacedOrderDetails() {

        CheckoutTestUtils.createLoggedInCustomer(
            getDriver()
        );

        OrderHistoryPage historyPage =
                CheckoutTestUtils.openOrderHistory(
                    getDriver()
                );

        Set<String> previousOrders =
                historyPage.getOrderIds();

        int quantity = 2;

        CheckoutPage checkoutPage =
                CheckoutTestUtils.openCheckout(
                    getDriver(),
                    PRODUCT,
                    quantity
                );

        CheckoutTestUtils.completeBillingAndShipping(
            checkoutPage,
            CheckoutTestUtils.createTestAddress()
        );

        CheckoutTestUtils.completeShippingMethod(
            checkoutPage,
            "flat.flat"
        );

        CheckoutTestUtils.completePaymentMethod(
            checkoutPage,
            "cod"
        );

        BigDecimal expectedTotal =
                checkoutPage.getOrderTotal();

        BigDecimal expectedLineTotal =
                checkoutPage.getConfirmationLineTotal(
                    PRODUCT
                );

        OrderSuccessPage successPage =
                checkoutPage.confirmOrder();

        Assert.assertTrue(
            successPage.isOrderSuccessful()
        );

        historyPage =
                CheckoutTestUtils.openOrderHistory(
                    getDriver()
                );

        String orderId =
                historyPage.waitForNewOrderId(
                    previousOrders
                );

        OrderDetailsPage detailsPage =
                historyPage.openOrder(orderId);

        Assert.assertEquals(
            detailsPage.getProductQuantity(
                PRODUCT
            ),
            quantity
        );

        Assert.assertEquals(
            detailsPage.getProductLineTotal(
                PRODUCT
            ).compareTo(expectedLineTotal),
            0,
            "Recorded product total mismatch"
        );

        Assert.assertEquals(
            detailsPage.getOrderTotal()
                .compareTo(expectedTotal),
            0,
            "Recorded order total mismatch"
        );
    }
}
