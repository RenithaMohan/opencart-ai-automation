
package com.opencart.tests;

import java.math.BigDecimal;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.utils.PriceUtils;

public class PriceValidationTest {

    @Test(groups = {"framework", "regression"})
    public void verifyPriceParsing() {

        BigDecimal actual =
                PriceUtils.parseCartPrice("$1,204.00");

        Assert.assertEquals(
            actual.compareTo(
                new BigDecimal("1204.00")
            ),
            0
        );
    }

    @Test(groups = {"framework", "regression"})
    public void verifyLineTotalCalculation() {

        BigDecimal actual =
                PriceUtils.calculateLineTotal(
                    new BigDecimal("602.00"),
                    3
                );

        Assert.assertEquals(
            actual.compareTo(
                new BigDecimal("1806.00")
            ),
            0
        );
    }

    @Test(groups = {"framework", "regression"})
    public void verifyPriceComparison() {

        Assert.assertTrue(
            PriceUtils.arePricesEqual(
                new BigDecimal("602.0"),
                new BigDecimal("602.00")
            )
        );
    }

    @Test(groups = {"framework", "regression"})
    public void verifyCurrencyRounding() {

        Assert.assertEquals(
            PriceUtils.roundCurrency(
                new BigDecimal("12.345")
            ),
            new BigDecimal("12.35")
        );
    }

    @Test(
        groups = {"framework", "regression"},
        expectedExceptions =
            IllegalArgumentException.class
    )
    public void verifyInvalidPrice() {

        PriceUtils.parseCartPrice("Invalid");
    }

    @Test(
        groups = {"framework", "regression"},
        expectedExceptions =
            IllegalArgumentException.class
    )
    public void verifyNegativeQuantity() {

        PriceUtils.calculateLineTotal(
            new BigDecimal("100.00"),
            -1
        );
    }
}
