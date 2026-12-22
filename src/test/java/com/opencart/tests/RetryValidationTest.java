package com.opencart.tests;

import java.util.concurrent.atomic.AtomicInteger;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.retry.RetryAnalyzer;

public class RetryValidationTest {

    private static final AtomicInteger ATTEMPTS =
            new AtomicInteger(0);

    @Test(
        groups = {"retry"},
        retryAnalyzer = RetryAnalyzer.class
    )
    public void verifyRetryMechanism() {

        int currentAttempt =
                ATTEMPTS.incrementAndGet();

        System.out.println(
                "Execution attempt: " + currentAttempt);

        Assert.assertTrue(
                currentAttempt >= 2,
                "Intentional first-attempt failure");
    }
}