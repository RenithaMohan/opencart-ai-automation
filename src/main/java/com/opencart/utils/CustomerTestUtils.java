
package com.opencart.utils;

import org.openqa.selenium.WebDriver;

import com.opencart.pages.HomePage;
import com.opencart.pages.RegistrationPage;
import com.opencart.pages.AccountSuccessPage;
import com.opencart.pages.LoginPage;
import com.opencart.pages.MyAccountPage;

public final class CustomerTestUtils {

    private CustomerTestUtils() {
    }

    public record Customer(
        String firstName,
        String lastName,
        String email,
        String telephone,
        String password
    ) {
    }

    public static Customer createCustomer(
            WebDriver driver) {

        Customer customer = new Customer(
            "Demo",
            "Customer",
            TestDataUtils.generateUniqueEmail(),
            "9876500001",
            "Demo1234"
        );

        resetBrowserSession(driver);

        HomePage homePage =
            new HomePage(driver);

        RegistrationPage registrationPage =
            homePage.navigateToRegistrationPage();

        registrationPage.registerCustomer(
            customer.firstName(),
            customer.lastName(),
            customer.email(),
            customer.telephone(),
            customer.password()
        );

        AccountSuccessPage successPage =
            new AccountSuccessPage(driver);

        successPage.waitForSuccessPage();

        AssertionUtils.assertConditionTrue(
            successPage.isSuccessPageDisplayed(),
            "Customer prerequisite creation failed"
        );

        AssertionUtils.assertTextContains(
            successPage.getSuccessHeading(),
            "Your Account Has Been Created",
            "Customer prerequisite confirmation"
        );

        resetBrowserSession(driver);

        return customer;
    }

    public static MyAccountPage loginCustomer(
            WebDriver driver,
            Customer customer) {

        HomePage homePage =
            new HomePage(driver);

        LoginPage loginPage =
            homePage.navigateToLoginPage();

        loginPage.login(
            customer.email(),
            customer.password()
        );

        MyAccountPage accountPage =
            new MyAccountPage(driver);

        accountPage.waitForAccountPage();

        AssertionUtils.assertConditionTrue(
            accountPage.isAccountPageDisplayed(),
            "Customer prerequisite login failed"
        );

        return accountPage;
    }

    public static void resetBrowserSession(
            WebDriver driver) {

        driver.get(
            ConfigReader.getProperty("baseUrl")
        );

        driver.manage().deleteAllCookies();

        driver.get(
            ConfigReader.getProperty("baseUrl")
        );
    }
}
