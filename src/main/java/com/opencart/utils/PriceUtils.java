
package com.opencart.utils;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PriceUtils {

    private static final Pattern USD_PRICE =
        Pattern.compile(
            "\\$\\s*"
            + "((?:\\d{1,3}(?:,\\d{3})+|\\d+)"
            + "\\.\\d{2})(?![\\d.,])"
        );

    private PriceUtils() {
    }

    public static BigDecimal parsePrice(
            String priceText) {

        if (priceText == null
                || priceText.isBlank()) {

            throw new IllegalArgumentException(
                "Price text cannot be empty"
            );
        }

        String sellingPriceText =
            priceText.split("(?i)Ex\\s*Tax:", 2)[0];

        Matcher matcher =
            USD_PRICE.matcher(sellingPriceText);

        if (!matcher.find()) {

            throw new IllegalArgumentException(
                "Unsupported price format: "
                + priceText
            );
        }

        String numericPrice =
            matcher.group(1).replace(",", "");

        if (matcher.find()) {

            throw new IllegalArgumentException(
                "Multiple selling prices found. "
                + "Select the correct price element."
            );
        }

        return new BigDecimal(numericPrice);
    }

    public static boolean arePricesEqual(
            String firstPrice,
            String secondPrice) {

        BigDecimal first =
            parsePrice(firstPrice);

        BigDecimal second =
            parsePrice(secondPrice);

        return first.compareTo(second) == 0;
    }

    public static boolean isPositivePrice(
            String priceText) {

        return parsePrice(priceText)
            .compareTo(BigDecimal.ZERO) > 0;
    }
}
