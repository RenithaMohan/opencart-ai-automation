
package com.opencart.models;

import java.math.BigDecimal;

public record OrderItem(

    String productName,

    int quantity,

    BigDecimal unitPrice,

    BigDecimal lineTotal

) {

    public OrderItem {

        if (productName == null
                || productName.isBlank()) {

            throw new IllegalArgumentException(
                "Product name is required"
            );
        }

        if (quantity <= 0) {

            throw new IllegalArgumentException(
                "Quantity must be positive"
            );
        }

        if (unitPrice == null
                || lineTotal == null
                || unitPrice.signum() < 0
                || lineTotal.signum() < 0) {

            throw new IllegalArgumentException(
                "Invalid order item price"
            );
        }
    }
}
