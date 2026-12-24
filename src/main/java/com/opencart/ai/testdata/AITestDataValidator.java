
package com.opencart.ai.testdata;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class AITestDataValidator {

    private static final Set<String> ALLOWED_CATEGORIES =
            Set.of("POSITIVE", "NEGATIVE", "BOUNDARY", "EMPTY");

    public static void validate(List<AITestData> dataList) {

        if (dataList == null || dataList.isEmpty()) {
            throw new IllegalArgumentException(
                    "Test data list is empty");
        }

        Set<String> ids = new HashSet<>();
        Set<String> emails = new HashSet<>();

        for (AITestData data : dataList) {

            if (data == null) {
                throw new IllegalArgumentException(
                        "Null test data record found");
            }

            if (isBlank(data.getTestDataId())) {
                throw new IllegalArgumentException(
                        "Test data ID is missing");
            }

            if (!ids.add(data.getTestDataId().trim())) {
                throw new IllegalArgumentException(
                        "Duplicate test data ID: "
                        + data.getTestDataId());
            }

            if (isBlank(data.getCategory())) {
                throw new IllegalArgumentException(
                        "Category is missing");
            }

            String category = data.getCategory()
                    .trim().toUpperCase(Locale.ROOT);

            if (!ALLOWED_CATEGORIES.contains(category)) {
                throw new IllegalArgumentException(
                        "Invalid category: " + category);
            }

            if (isBlank(data.getDescription())) {
                throw new IllegalArgumentException(
                        "Description is missing for "
                        + data.getTestDataId());
            }

            // Check duplicate non-empty email addresses
            String email = data.getEmail();

            if (!isBlank(email)) {

                String normalizedEmail =
                        email.trim().toLowerCase(Locale.ROOT);

                if (!emails.add(normalizedEmail)) {
                    throw new IllegalArgumentException(
                            "Duplicate email: " + email);
                }
            }

            // Positive records must have mandatory values
            if ("POSITIVE".equals(category)) {

                if (isBlank(data.getFirstName())
                        || isBlank(data.getLastName())
                        || isBlank(data.getEmail())
                        || isBlank(data.getPassword())
                        || isBlank(data.getConfirmPassword())) {

                    throw new IllegalArgumentException(
                            "Mandatory values missing in "
                            + data.getTestDataId());
                }

                if (!data.getPassword().equals(
                        data.getConfirmPassword())) {

                    throw new IllegalArgumentException(
                            "Passwords do not match in "
                            + data.getTestDataId());
                }

                if (!data.getEmail().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

                    throw new IllegalArgumentException(
                            "Invalid email in positive record: "
                            + data.getEmail());
                }
            }

            // Empty records must contain at least one empty field
            if ("EMPTY".equals(category)) {

                boolean hasEmptyField =
                        isBlank(data.getFirstName())
                        || isBlank(data.getLastName())
                        || isBlank(data.getEmail())
                        || isBlank(data.getPassword())
                        || isBlank(data.getConfirmPassword());

                if (!hasEmptyField) {
                    throw new IllegalArgumentException(
                            "EMPTY record has no empty field: "
                            + data.getTestDataId());
                }
            }
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
    

public static void validateCategoryDistribution(
        List<AITestData> dataList) {

    java.util.Map<String, Integer> counts =
            new java.util.HashMap<>();

    for (AITestData data : dataList) {

        String category = data.getCategory()
                .trim().toUpperCase(java.util.Locale.ROOT);

        counts.merge(category, 1, Integer::sum);
    }

    for (String category : ALLOWED_CATEGORIES) {

        int count = counts.getOrDefault(category, 0);

        if (count != 2) {
            throw new IllegalArgumentException(
                    "Expected 2 records for category "
                    + category + " but received " + count);
        }
    }
}

}
