
package com.opencart.utils;

import java.util.UUID;

public final class TestDataUtils {

    private TestDataUtils() {
        // Prevent object creation
    }

    public static String generateUniqueEmail() {

        String uniqueId = UUID.randomUUID()
                .toString()
                .replace("-", "");

        return "qa_" + uniqueId + "@example.com";
    }

    public static String generateText(int length) {

        if (length < 0) {
            throw new IllegalArgumentException(
                "Length cannot be negative"
            );
        }

        return "A".repeat(length);
    }

    public static String resolveTestData(String value) {

        if (value == null) {
            return "";
        }

        if ("AUTO_EMAIL".equalsIgnoreCase(value)) {
            return generateUniqueEmail();
        }

        if (value.startsWith("TEXT_")) {

            int length = Integer.parseInt(
                value.substring(5)
            );

            return generateText(length);
        }

        return value;
    }
}
