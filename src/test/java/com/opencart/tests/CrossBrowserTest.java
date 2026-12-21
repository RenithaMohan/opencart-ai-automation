
package com.opencart.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.pages.HomePage;
import com.opencart.pages.LoginPage;
import com.opencart.pages.MyAccountPage;

public class CrossBrowserTest extends BaseTest {

    @Test(
        description = "Verify OpenCart login page across browsers",
        groups = {"crossbrowser", "smoke"}
    )
    public void verifyLoginPageAcrossBrowsers() {

        String browserName =
                getDriver().getClass().getSimpleName();

        System.out.println(
                "Executing test using: " + browserName);

        HomePage homePage =
                new HomePage(getDriver());

        LoginPage loginPage =
                homePage.navigateToLoginPage();

        Assert.assertTrue(
                loginPage.isLoginPageDisplayed(),
                "Login page should be displayed in "
                        + browserName);
    }
}
