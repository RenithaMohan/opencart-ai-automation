
package com.opencart.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.utils.ConfigReader;

public class OpenCartLaunchTest extends BaseTest {

    @Test(groups = {
    	    "smoke",
    	    "sanity",
    	    "regression",
    	    "framework"
    	})
    public void verifyOpenCartHomePage() {

        String actualTitle = getDriver().getTitle();

        String actualUrl = getDriver().getCurrentUrl();

        String expectedUrl =
                ConfigReader.getProperty("baseUrl");

        System.out.println(
            "Page Title: " + actualTitle
        );

        System.out.println(
            "Current URL: " + actualUrl
        );

        Assert.assertFalse(
            actualTitle.isBlank(),
            "Page title should not be blank"
        );

        Assert.assertTrue(
            actualUrl.startsWith(expectedUrl),
            "Unexpected application URL: " + actualUrl
        );
    }
}
