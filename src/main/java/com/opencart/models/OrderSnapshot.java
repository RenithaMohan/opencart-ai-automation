
package com.opencart.models;

import java.math.BigDecimal;
import java.util.List;

public record OrderSnapshot(

    String orderId,

    List<OrderItem> items,

    BigDecimal grandTotal

) {

    public OrderSnapshot {

        if (orderId == null
                || orderId.isBlank()) {

            throw new IllegalArgumentException(
                "Order ID is required"
            );
        }

        items = List.copyOf(items);

        if (items.isEmpty()) {

            throw new IllegalArgumentException(
                "Order must contain products"
            );
        }

        if (grandTotal == null
                || grandTotal.signum() < 0) {

            throw new IllegalArgumentException(
                "Invalid order total"
            );
        }
    }
}
