
package com.opencart.models;

import java.math.BigDecimal;

public record ProductData(

    String name,

    String model,

    String description,

    String metaTitle,

    BigDecimal price,

    int quantity,

    boolean enabled

) {
}
