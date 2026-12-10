
package com.opencart.tests;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;

import com.opencart.pages.HomePage;
import com.opencart.pages.RegistrationPage;
import com.opencart.pages.AccountSuccessPage;
import com.opencart.pages.LoginPage;
import com.opencart.pages.SearchResultsPage;
import com.opencart.pages.ProductDetailsPage;
import com.opencart.pages.WishlistPage;

import com.opencart.utils.AssertionUtils;
import com.opencart.utils.ConfigReader;
import com.opencart.utils.DataProviderUtils;
import com.opencart.utils.TestDataUtils;

public class WishlistTest extends BaseTest {

    private static final String PASSWORD =
        "Demo1234";

    @Test(
        groups = {
            "smoke",
            "sanity",
            "regression",
            "wishlist"
        },
        dataProvider = "wishlistSmokeData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyCriticalWishlistScenario(
            Map<String, String> data) {

        executeWishlistScenario(data);
    }

    @Test(
        groups = {
            "regression",
            "wishlist"
        },
        dataProvider = "wishlistExtendedData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyExtendedWishlistScenarios(
            Map<String, String> data) {

        executeWishlistScenario(data);
    }

    private void executeWishlistScenario(
            Map<String, String> data) {

        String testCaseId =
            data.get("TestCaseID");

        String product =
            data.get("ProductName");

        String secondProduct =
            data.get("SecondProduct");

        String source =
            data.get("ActionSource");

        String expectedResult =
            data.get("ExpectedResult");

        String expectedMessage =
            data.get("ExpectedMessage");

        System.out.println(
            "Executing test case: " + testCaseId
        );

        if ("GUEST_NOTIFICATION".equals(
                expectedResult)) {

            validateGuestWishlist(
                product,
                source,
                expectedMessage
            );

            return;
        }

        String customerEmail =
            createAuthenticatedCustomer();

        int expectedCount =
            Integer.parseInt(
                data.get("ExpectedCount")
            );

        switch (expectedResult) {

            case "ADD_PRODUCT":

                validateAddProduct(
                    product,
                    source,
                    expectedCount,
                    expectedMessage
                );

                break;

            case "REMOVE_PRODUCT":
            case "REMOVE_LAST_PRODUCT":

                validateRemoveProduct(
                    product,
                    source,
                    expectedCount,
                    expectedMessage
                );

                break;

            case "MULTIPLE_PRODUCTS":

                validateMultipleProducts(
                    product,
                    secondProduct,
                    source,
                    expectedCount
                );

                break;

            case "DUPLICATE_PRODUCT":

                validateDuplicateProduct(
                    product,
                    source,
                    expectedCount
                );

                break;

            case "PERSISTENCE":

                validateWishlistPersistence(
                    customerEmail,
                    product,
                    source,
                    expectedCount
                );

                break;

            case "EMPTY_WISHLIST":

                validateEmptyWishlist(
                    openWishlist(),
                    expectedCount,
                    expectedMessage
                );

                break;

            case "COUNT_VALIDATION":

                validateWishlistCount(
                    product,
                    secondProduct,
                    source,
                    expectedCount
                );

                break;

            case "SELECTIVE_REMOVAL":

                validateSelectiveRemoval(
                    product,
                    secondProduct,
                    source,
                    expectedCount
                );

                break;

            case "CUSTOMER_ISOLATION":

                validateCustomerIsolation(
                    customerEmail,
                    product,
                    source,
                    expectedCount,
                    expectedMessage
                );

                break;

            default:

                Assert.fail(
                    "Unsupported expected result: "
                    + expectedResult
                );
        }

        System.out.println(
            "Validation completed: " + testCaseId
        );
    }

    private String createAuthenticatedCustomer() {

        getDriver().get(
            ConfigReader.getProperty("baseUrl")
        );

        String email =
            TestDataUtils.generateUniqueEmail();

        HomePage homePage =
            new HomePage(getDriver());

        RegistrationPage registrationPage =
            homePage.navigateToRegistrationPage();

        registrationPage.registerCustomer(
            "Wishlist",
            "Customer",
            email,
            "9876500001",
            PASSWORD
        );

        AccountSuccessPage successPage =
            new AccountSuccessPage(getDriver());

        successPage.waitForSuccessPage();

        Assert.assertTrue(
            successPage.isSuccessPageDisplayed(),
            "Test customer registration failed"
        );

        validateEmptyWishlist(
            openWishlist(),
            0,
            "Your wish list is empty"
        );

        return email;
    }

    private String addProduct(
            String product,
            String source) {

        AssertionUtils.assertNotBlank(
            product,
            "Wishlist product name"
        );

        getDriver().get(
            ConfigReader.getProperty("baseUrl")
        );

        HomePage homePage =
            new HomePage(getDriver());

        SearchResultsPage searchPage =
            homePage.searchProduct(product);

        searchPage.waitForSearchPage();

        Assert.assertTrue(
            searchPage.isProductDisplayed(product),
            "Required catalogue product not found: "
            + product
        );

        switch (source) {

            case "SEARCH":

                return searchPage
                    .addProductToWishlist(product);

            case "DETAILS":

                ProductDetailsPage productPage =
                    searchPage.selectProduct(product);

                productPage.waitForProductDetailsPage();

                return productPage
                    .addProductToWishlist();

            default:

                throw new IllegalArgumentException(
                    "Unsupported wishlist source: "
                    + source
                );
        }
    }

    private WishlistPage openWishlist() {

        HomePage homePage =
            new HomePage(getDriver());

        WishlistPage wishlistPage =
            homePage.navigateToWishlistPage();

        wishlistPage.waitForWishlistPage();

        Assert.assertTrue(
            wishlistPage.isWishlistPageDisplayed(),
            "Wishlist page is unavailable"
        );

        return wishlistPage;
    }

    private void addAndVerify(
            String product,
            String source) {

        String message =
            addProduct(product, source);

        Assert.assertTrue(
            message.toLowerCase(Locale.ROOT)
                .contains("success"),
            "Wishlist addition was not confirmed: "
            + message
        );

        Assert.assertTrue(
            message.toLowerCase(Locale.ROOT)
                .contains(
                    product.toLowerCase(Locale.ROOT)
                ),
            "Notification does not identify "
            + "the expected product"
        );

        WishlistPage wishlistPage =
            openWishlist();

        Assert.assertTrue(
            wishlistPage.isProductInWishlist(product),
            "Product was not saved: " + product
        );
    }

    private void validateCount(
            WishlistPage wishlistPage,
            int expectedCount) {

        Assert.assertEquals(
            wishlistPage.getWishlistProductCount(),
            expectedCount,
            "Wishlist product count mismatch"
        );
    }

    private void validateAddProduct(
            String product,
            String source,
            int expectedCount,
            String expectedMessage) {

        String message =
            addProduct(product, source);

        AssertionUtils.assertNotBlank(
            expectedMessage,
            "Expected notification"
        );

        Assert.assertTrue(
            message.contains(expectedMessage),
            "Unexpected wishlist notification: "
            + message
        );

        WishlistPage wishlistPage =
            openWishlist();

        Assert.assertTrue(
            wishlistPage.isProductInWishlist(product),
            "Expected product is not saved"
        );

        validateCount(
            wishlistPage,
            expectedCount
        );
    }

    private void validateRemoveProduct(
            String product,
            String source,
            int expectedCount,
            String expectedMessage) {

        addAndVerify(product, source);

        WishlistPage wishlistPage =
            openWishlist();

        wishlistPage.removeProduct(product);

        Assert.assertFalse(
            wishlistPage.isProductInWishlist(product),
            "Removed product is still present"
        );

        validateEmptyWishlist(
            wishlistPage,
            expectedCount,
            expectedMessage
        );
    }

    private void validateMultipleProducts(
            String product,
            String secondProduct,
            String source,
            int expectedCount) {

        addAndVerify(product, source);

        addAndVerify(secondProduct, source);

        WishlistPage wishlistPage =
            openWishlist();

        List<String> products =
            wishlistPage.getWishlistProductNames();

        Assert.assertTrue(
            products.contains(product),
            "First product is missing"
        );

        Assert.assertTrue(
            products.contains(secondProduct),
            "Second product is missing"
        );

        validateCount(
            wishlistPage,
            expectedCount
        );
    }

    private void validateDuplicateProduct(
            String product,
            String source,
            int expectedCount) {

        addAndVerify(product, source);

        addProduct(product, source);

        WishlistPage wishlistPage =
            openWishlist();

        Assert.assertEquals(
            wishlistPage
                .getProductOccurrenceCount(product),
            1L,
            "Duplicate wishlist entry was created"
        );

        validateCount(
            wishlistPage,
            expectedCount
        );
    }

    private void validateGuestWishlist(
            String product,
            String source,
            String expectedMessage) {

        String message =
            addProduct(product, source);

        AssertionUtils.assertNotBlank(
            expectedMessage,
            "Expected guest notification"
        );

        Assert.assertTrue(
            message.toLowerCase(Locale.ROOT)
                .contains(
                    expectedMessage.toLowerCase(
                        Locale.ROOT
                    )
                ),
            "Guest authentication notification "
            + "was not displayed: " + message
        );

        Assert.assertTrue(
            message.toLowerCase(Locale.ROOT)
                .contains("wish list")
            || message.toLowerCase(Locale.ROOT)
                .contains("wishlist"),
            "Notification is unrelated to wishlist"
        );
    }

    private void validateEmptyWishlist(
            WishlistPage wishlistPage,
            int expectedCount,
            String expectedMessage) {

        validateCount(
            wishlistPage,
            expectedCount
        );

        Assert.assertTrue(
            wishlistPage.isWishlistEmpty(),
            "Wishlist is not empty"
        );

        AssertionUtils.assertNotBlank(
            expectedMessage,
            "Expected empty wishlist message"
        );

        Assert.assertTrue(
            wishlistPage.getEmptyWishlistMessage()
                .contains(expectedMessage),
            "Incorrect empty wishlist message"
        );
    }

    private void validateWishlistPersistence(
            String email,
            String product,
            String source,
            int expectedCount) {

        addAndVerify(product, source);

        logoutCustomer();

        loginCustomer(email);

        WishlistPage wishlistPage =
            openWishlist();

        Assert.assertTrue(
            wishlistPage.isProductInWishlist(product),
            "Wishlist product was lost after re-login"
        );

        validateCount(
            wishlistPage,
            expectedCount
        );
    }

    private void validateWishlistCount(
            String product,
            String secondProduct,
            String source,
            int expectedCount) {

        addAndVerify(product, source);

        addAndVerify(secondProduct, source);

        WishlistPage wishlistPage =
            openWishlist();

        validateCount(
            wishlistPage,
            expectedCount
        );

        HomePage homePage =
            new HomePage(getDriver());

        Assert.assertEquals(
            homePage.getWishlistCount(),
            expectedCount,
            "Header wishlist count mismatch"
        );
    }

    private void validateSelectiveRemoval(
            String product,
            String secondProduct,
            String source,
            int expectedCount) {

        addAndVerify(product, source);

        addAndVerify(secondProduct, source);

        WishlistPage wishlistPage =
            openWishlist();

        wishlistPage.removeProduct(product);

        Assert.assertFalse(
            wishlistPage.isProductInWishlist(product),
            "Removed product is still present"
        );

        Assert.assertTrue(
            wishlistPage.isProductInWishlist(
                secondProduct
            ),
            "Unrelated product was removed"
        );

        validateCount(
            wishlistPage,
            expectedCount
        );
    }

    private void validateCustomerIsolation(
            String firstCustomerEmail,
            String product,
            String source,
            int expectedCount,
            String expectedMessage) {

        addAndVerify(product, source);

        logoutCustomer();

        String secondCustomerEmail =
            createAuthenticatedCustomer();

        Assert.assertNotEquals(
            firstCustomerEmail,
            secondCustomerEmail,
            "Test customers must be different"
        );

        WishlistPage secondWishlist =
            openWishlist();

        Assert.assertFalse(
            secondWishlist.isProductInWishlist(
                product
            ),
            "First customer's product is visible "
            + "to the second customer"
        );

        validateEmptyWishlist(
            secondWishlist,
            expectedCount,
            expectedMessage
        );

        logoutCustomer();

        loginCustomer(firstCustomerEmail);

        WishlistPage firstWishlist =
            openWishlist();

        Assert.assertTrue(
            firstWishlist.isProductInWishlist(product),
            "First customer's saved product is missing"
        );

        validateCount(firstWishlist, 1);
    }

    private void logoutCustomer() {

        String baseUrl =
            ConfigReader.getProperty("baseUrl");

        getDriver().get(
            baseUrl
            + "index.php?route=account/logout"
        );

        org.openqa.selenium.support.ui.WebDriverWait wait =
            new org.openqa.selenium.support.ui.WebDriverWait(
                getDriver(),
                java.time.Duration.ofSeconds(
                    ConfigReader.getIntProperty(
                        "explicitWait"
                    )
                )
            );

        wait.until(
            org.openqa.selenium.support.ui
                .ExpectedConditions.urlContains(
                    "account/logout"
                )
        );

        getDriver().get(baseUrl);

        HomePage homePage =
            new HomePage(getDriver());

        LoginPage loginPage =
            homePage.navigateToLoginPage();

        Assert.assertTrue(
            loginPage.isLoginPageDisplayed(),
            "Customer logout could not be verified"
        );
    }

    private void loginCustomer(String email) {

        getDriver().get(
            ConfigReader.getProperty("baseUrl")
        );

        HomePage homePage =
            new HomePage(getDriver());

        LoginPage loginPage =
            homePage.navigateToLoginPage();

        loginPage.login(email, PASSWORD);

        org.openqa.selenium.support.ui.WebDriverWait wait =
            new org.openqa.selenium.support.ui.WebDriverWait(
                getDriver(),
                java.time.Duration.ofSeconds(
                    ConfigReader.getIntProperty(
                        "explicitWait"
                    )
                )
            );

        wait.until(
            org.openqa.selenium.support.ui
                .ExpectedConditions.urlContains(
                    "account/account"
                )
        );
    }
}
