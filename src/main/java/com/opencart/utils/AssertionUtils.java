
package com.opencart.utils;

import org.testng.Assert;
import org.testng.asserts.SoftAssert;

public final class AssertionUtils {

    private AssertionUtils() {
        // Prevent object creation
    }

    // Verify exact text

    public static void assertTextEquals(
            String actual,
            String expected,
            String fieldName) {

        Assert.assertEquals(
            actual,
            expected,
            fieldName + " mismatch"
        );
    }

    // Verify partial text

    public static void assertTextContains(
            String actual,
            String expected,
            String fieldName) {

        Assert.assertNotNull(
            actual,
            fieldName + " is null"
        );

        Assert.assertNotNull(
            expected,
            "Expected text is null"
        );

        Assert.assertTrue(
            actual.contains(expected),
            fieldName
                + " does not contain: "
                + expected
                + ". Actual: "
                + actual
        );
    }

    // Verify true condition

    public static void assertConditionTrue(
            boolean condition,
            String message) {

        Assert.assertTrue(
            condition,
            message
        );
    }

    // Verify false condition

    public static void assertConditionFalse(
            boolean condition,
            String message) {

        Assert.assertFalse(
            condition,
            message
        );
    }

    // Verify nonempty text

    public static void assertNotBlank(
            String actual,
            String fieldName) {

        Assert.assertNotNull(
            actual,
            fieldName + " is null"
        );

        Assert.assertFalse(
            actual.isBlank(),
            fieldName + " is blank"
        );
    }

    // Verify numerical values

    public static void assertNumberEquals(
            int actual,
            int expected,
            String fieldName) {

        Assert.assertEquals(
            actual,
            expected,
            fieldName + " mismatch"
        );
    }

    // Verify URL contains expected text

    public static void assertUrlContains(
            String actualUrl,
            String expectedUrlPart) {

        assertTextContains(
            actualUrl,
            expectedUrlPart, "Current URL"
        );
    }

    // Create independent soft assertion

    public static SoftAssert createSoftAssert() {

        return new SoftAssert();
    }
}
