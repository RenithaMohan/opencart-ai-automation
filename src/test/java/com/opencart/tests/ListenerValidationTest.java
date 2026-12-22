package com.opencart.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

public class ListenerValidationTest extends BaseTest {

    @Test(groups = {"listener"})
    public void verifyListenerSuccess() {

        System.out.println("Testing listener success event");

        Assert.assertTrue(true);
    }

    @Test(groups = {"listener"})
    public void verifyListenerFailure() {

        System.out.println("Testing listener failure event");

        Assert.assertTrue(
                false,
                "Intentional failure to test screenshot capture");
    }

    @Test(
        dependsOnMethods = "verifyListenerFailure",
        groups = {"listener"}
    )
    public void verifyListenerSkipped() {

        System.out.println("This test should be skipped");
    }
}