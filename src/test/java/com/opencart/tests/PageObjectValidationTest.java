package com.opencart.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.pages.HomePage;
import com.opencart.pages.LoginPage;
import com.opencart.pages.RegistrationPage;
import com.opencart.utils.ConfigReader;

@Test(groups = {
	    "regression",
	    "framework"
	})
public class PageObjectValidationTest extends BaseTest {

    @Test
   

    public void verifyHomePageObject() {

        HomePage homePage =
                new HomePage(getDriver());

        Assert.assertTrue(
            homePage.isHomePageDisplayed(),
            "Home page elements are not displayed"
        );
    }

    @Test
    public void verifyLoginPageNavigation() {

        HomePage homePage =
                new HomePage(getDriver());
     
        LoginPage loginPage =
                homePage.navigateToLoginPage();
        
        Assert.assertTrue(
            loginPage.isLoginPageDisplayed(),
            "Login page is not displayed"
        );
    }

    @Test
    public void verifyRegistrationPageNavigation() {

        HomePage homePage =
                new HomePage(getDriver());

        RegistrationPage registrationPage =
                homePage.navigateToRegistrationPage();
        
       

        Assert.assertTrue(
            registrationPage.isRegistrationPageDisplayed(),
            "Registration page is not displayed"
        );
    }

    @Test
    public void verifyInvalidLogin() {

        HomePage homePage =
                new HomePage(getDriver());

        LoginPage loginPage =
                homePage.navigateToLoginPage();

        loginPage.login(
            "nonexistent-user@example.invalid",
            "InvalidPassword123!"
        );

        Assert.assertTrue(
            loginPage.isLoginErrorDisplayed(),
            "Login error message is not displayed"
        );

        String actualError =
                loginPage.getLoginErrorMessage();

        System.out.println(
            "Login error: " + actualError
        );

        Assert.assertFalse(
            actualError.isBlank(),
            "Login error message should not be empty"
        );
    }
}