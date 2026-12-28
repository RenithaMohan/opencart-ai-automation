
package com.opencart.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

public class HealeniumSetupTest extends BaseTest {

    @Test(groups = {"healenium"})
    public void verifyHealeniumDriverSetup() {

        WebElement body = getDriver().findElement(
                By.tagName("body"));

        Assert.assertTrue(
                body.isDisplayed(),
                "OpenCart page body should be visible");

        Assert.assertFalse(
                getDriver().getTitle().isBlank(),
                "OpenCart page title should not be empty");
    }
}
