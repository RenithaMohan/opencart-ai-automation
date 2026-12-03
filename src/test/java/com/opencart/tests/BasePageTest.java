
package com.opencart.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.pages.BasePage;

public class BasePageTest extends BaseTest {

    private static class SamplePage extends BasePage {

        public SamplePage(WebDriver driver) {

            super(driver);
        }

        public boolean isPageBodyDisplayed() {

            return isElementDisplayed(By.tagName("body"));
        }
    }

    @Test(groups = {
    	    "regression",
    	    "framework"
    	})
    public void verifyBasePageMethods() {

        SamplePage page = new SamplePage(getDriver());

        Assert.assertTrue(
            page.isPageBodyDisplayed(),
            "Page body should be visible"
        );

        Assert.assertFalse(
            page.getPageTitle().isBlank(),
            "Page title should not be blank"
        );
    }
}
