
package com.opencart.tests;

import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.opencart.utils.AssertionUtils;

@Test(groups = {"framework", "regression"})
public class AssertionValidationTest {

    @Test
    public void verifyExactText() {

        AssertionUtils.assertTextEquals(
            "OpenCart",
            "OpenCart",
            "Application name"
        );
    }

    @Test
    public void verifyPartialText() {

        AssertionUtils.assertTextContains(
            "Your Account Has Been Created!",
            "Account",
            "Success message"
        );
    }

    @Test
    public void verifyTrueCondition() {

        AssertionUtils.assertConditionTrue(
            true,
            "Condition should be true"
        );
    }

    @Test
    public void verifyFalseCondition() {

        AssertionUtils.assertConditionFalse(
            false,
            "Condition should be false"
        );
    }

    @Test
    public void verifyNonBlankText() {

        AssertionUtils.assertNotBlank(
            "MacBook",
            "Product name"
        );
    }

    @Test
    public void verifyNumberEquality() {

        AssertionUtils.assertNumberEquals(
            2,
            2,
            "Cart quantity"
        );
    }

    @Test
    public void verifyUrl() {

        AssertionUtils.assertUrlContains(
            "http://localhost/opencart/",
            "/opencart/"
        );
    }

    @Test
    public void verifySoftAssertions() {

        SoftAssert softAssert =
            AssertionUtils.createSoftAssert();

        softAssert.assertEquals(
            "MacBook",
            "MacBook",
            "Product name mismatch"
        );

        softAssert.assertEquals(
            2,
            2,
            "Cart quantity mismatch"
        );

        softAssert.assertTrue(
            true,
            "Product should be available"
        );

        softAssert.assertAll();
    }

    @Test(
        expectedExceptions = AssertionError.class
    )
    public void verifyTextMismatch() {

        AssertionUtils.assertTextEquals(
            "Actual",
            "Expected",
            "Product name"
        );
    }

    @Test(
        expectedExceptions = AssertionError.class
    )
    public void verifyBlankTextFailure() {

        AssertionUtils.assertNotBlank(
            "",
            "Product name"
        );
    }

    @Test(
        expectedExceptions = AssertionError.class
    )
    public void verifyNullTextFailure() {

        AssertionUtils.assertNotBlank(
            null,
            "Product name"
        );
    }

    @Test(
        expectedExceptions = AssertionError.class
    )
    public void verifySoftAssertionFailure() {

        SoftAssert softAssert =
            AssertionUtils.createSoftAssert();

        softAssert.assertEquals(
            "Actual",
            "Expected"
        );

        softAssert.assertAll();
    }
}
