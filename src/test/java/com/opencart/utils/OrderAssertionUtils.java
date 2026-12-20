
package com.opencart.utils;

import java.math.BigDecimal;
import java.util.List;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import com.opencart.models.OrderItem;
import com.opencart.models.OrderSnapshot;

public final class OrderAssertionUtils {

    private OrderAssertionUtils() {
    }

    public static OrderItem findUniqueItem(
            OrderSnapshot order,
            String productName) {

        List<OrderItem> matches =
            order.items().stream()

                .filter(item ->
                    item.productName()
                        .equalsIgnoreCase(
                            productName
                        )
                )

                .toList();

        Assert.assertEquals(

            matches.size(),

            1,

            "Expected one matching order item: "
                + productName
        );

        return matches.get(0);
    }

    public static void assertProductQuantity(
            OrderSnapshot order,
            String productName,
            int expectedQuantity) {

        OrderItem item =
            findUniqueItem(
                order,
                productName
            );

        Assert.assertEquals(

            item.quantity(),

            expectedQuantity,

            "Order quantity mismatch"
        );
    }

    public static void assertLineTotal(
            OrderItem item) {

        BigDecimal expectedTotal =
            item.unitPrice().multiply(

                BigDecimal.valueOf(
                    item.quantity()
                )
            );

        Assert.assertEquals(

            item.lineTotal()
                .compareTo(expectedTotal),

            0,

            "Line total mismatch: "
                + item.productName()
        );
    }

    public static void assertMatchingOrders(
            OrderSnapshot customerOrder,
            OrderSnapshot adminOrder) {

        Assert.assertEquals(

            adminOrder.orderId(),

            customerOrder.orderId(),

            "Order ID mismatch"
        );

        Assert.assertEquals(

            adminOrder.items().size(),

            customerOrder.items().size(),

            "Product count mismatch"
        );

        SoftAssert softAssert =
            new SoftAssert();

        for (OrderItem expected :
                customerOrder.items()) {

            OrderItem actual =
                findUniqueItem(

                    adminOrder,

                    expected.productName()
                );

            softAssert.assertEquals(

                actual.quantity(),

                expected.quantity(),

                "Quantity mismatch: "
                    + expected.productName()
            );

            softAssert.assertEquals(

                actual.unitPrice()
                    .compareTo(
                        expected.unitPrice()
                    ),

                0,

                "Unit price mismatch: "
                    + expected.productName()
            );

            softAssert.assertEquals(

                actual.lineTotal()
                    .compareTo(
                        expected.lineTotal()
                    ),

                0,

                "Line total mismatch: "
                    + expected.productName()
            );
        }

        softAssert.assertEquals(

            adminOrder.grandTotal()
                .compareTo(
                    customerOrder.grandTotal()
                ),

            0,

            "Grand total mismatch"
        );

        softAssert.assertAll();
    }
}
