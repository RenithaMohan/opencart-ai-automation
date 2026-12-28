
package com.opencart.tests;

import org.openqa.selenium.By;
import org.testng.annotations.Listeners;
import com.opencart.listeners.TestListener;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

@Listeners(TestListener.class)
public class AIFailureAnalysisDemoTest extends BaseTest {

    @Test(groups = {"ai-failure-demo"})
    public void verifyMissingEmailElement() {

        // Intentionally incorrect locator
        By emailLocator =
                By.id("incorrect-email-element");

        // This is expected to fail.
        getDriver().findElement(emailLocator);
    }
}
