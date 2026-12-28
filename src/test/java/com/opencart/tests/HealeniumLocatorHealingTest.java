
package com.opencart.tests;

import java.nio.file.Path;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

public class HealeniumLocatorHealingTest extends BaseTest {

    @Test(groups = {"healenium"})
    public void verifyEmailElementWithSelfHealing()
            throws Exception {

        // Load the same local HTML file on every execution
        Path htmlFile = Path.of(
                "src",
                "test",
                "resources",
                "healenium-demo",
                "login.html"
        ).toAbsolutePath();

        getDriver().get(htmlFile.toUri().toString());

        // Original locator - intentionally unchanged
        By emailLocator = By.id("input-email");

        WebElement email =
                getDriver().findElement(emailLocator);

        // Verify the recovered element's identity
        Assert.assertEquals(
                email.getAttribute("name"),
                "email",
                "Email field should have the correct name"
        );

        Assert.assertEquals(
                email.getAttribute("type"),
                "text",
                "Email field should have the correct type"
        );

        // Perform an interaction
        email.sendKeys("qa@example.com");

        Assert.assertEquals(
                email.getAttribute("value"),
                "qa@example.com",
                "Email value should be entered"
        );

        System.out.println(
                "Actual element ID: "
                + email.getAttribute("id"));

        System.out.println(
                "Healenium demonstration completed");
    }
}
