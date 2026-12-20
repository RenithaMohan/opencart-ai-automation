package com.opencart.models;

import java.math.BigDecimal;

public record CheckoutResult(

    boolean successful,

    BigDecimal confirmationTotal

) {

	
}

