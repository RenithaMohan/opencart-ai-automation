
package com.opencart.retry;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class RetryAnalyzer implements IRetryAnalyzer {

    private int retryCount = 0;

    private static final int MAX_RETRY_COUNT = 1;

    @Override
    public boolean retry(ITestResult result) {

        if (retryCount < MAX_RETRY_COUNT) {

            retryCount++;

            System.out.println(
                    "Retrying test: " +
                    result.getName());

            System.out.println(
                    "Retry attempt: " +
                    retryCount);

            return true;
        }

        System.out.println(
                "Maximum retry attempts reached for: " +
                result.getName());

        return false;
    }
}
