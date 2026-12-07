package com.opencart.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.pages.HomePage;
import com.opencart.pages.SearchResultsPage;
import com.opencart.pages.ProductDetailsPage;
import com.opencart.utils.AssertionUtils;
import com.opencart.utils.DataProviderUtils;
import com.opencart.utils.JavaScriptUtils;

public class SearchTest extends BaseTest {

    // Critical product search test cases

    @Test(
        groups = {
            "smoke",
            "sanity",
            "regression",
            "search"
        },
        dataProvider = "searchSmokeData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyCriticalProductSearch(
            Map<String, String> data) {

        executeSearchScenario(data);
    }


    // Extended product search test cases

    @Test(
        groups = {
            "regression",
            "search"
        },
        dataProvider = "searchExtendedData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyExtendedProductSearch(
            Map<String, String> data) {

        executeSearchScenario(data);
    }


    // Execute data-driven search scenario

    private void executeSearchScenario(
            Map<String, String> data) {

        String testCaseId =
            data.get("TestCaseID");

        String searchKeyword =
            data.get("SearchKeyword");

        String expectedResult =
            data.get("ExpectedResult");

        String expectedProduct =
            data.get("ExpectedProduct");

        String expectedMessage =
            data.get("ExpectedMessage");

        System.out.println(
            "Executing test case: " + testCaseId
        );

        HomePage homePage =
            new HomePage(getDriver());

        SearchResultsPage searchPage =
            homePage.searchProduct(searchKeyword);

        searchPage.waitForSearchPage();

        AssertionUtils.assertConditionTrue(
            searchPage.isSearchPageDisplayed(),
            "Search results page is unavailable"
        );

        switch (expectedResult) {

            case "PRODUCT_FOUND":

                validateProductFound(
                    searchPage,
                    searchKeyword,
                    expectedProduct
                );

                break;

            case "NO_RESULTS":

                validateNoResults(
                    searchPage,
                    expectedMessage
                );

                break;

            case "PRODUCT_NAVIGATION":

                validateProductNavigation(
                    searchPage,
                    expectedProduct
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


    // Validate successful product search

    private void validateProductFound(
            SearchResultsPage searchPage,
            String searchKeyword,
            String expectedProduct) {

        AssertionUtils.assertNotBlank(
            expectedProduct,
            "Expected product name"
        );

        AssertionUtils.assertConditionTrue(
            searchPage.getProductCount() > 0,
            "No products were displayed"
        );

        AssertionUtils.assertConditionFalse(
            searchPage.hasNoResultsMessage(),
            "Unexpected no-results message"
        );

        AssertionUtils.assertConditionTrue(
            searchPage.isProductDisplayed(
                expectedProduct
            ),
            "Expected product not found: "
            + expectedProduct
        );

        AssertionUtils.assertConditionTrue(
            searchPage.containsMatchingProduct(
                searchKeyword
            ),
            "No displayed product name "
            + "matches the keyword"
        );

        System.out.println(
            "Products found: "
            + searchPage.getProductNames()
        );
    }


    // Validate unsuccessful product search

    private void validateNoResults(
            SearchResultsPage searchPage,
            String expectedMessage) {

        AssertionUtils.assertNotBlank(
            expectedMessage,
            "Expected no-results message"
        );

        AssertionUtils.assertNumberEquals(
            searchPage.getProductCount(),
            0,
            "Search result count"
        );

        AssertionUtils.assertConditionTrue(
            searchPage.hasNoResultsMessage(),
            "No-results message is unavailable"
        );

        AssertionUtils.assertTextContains(
            searchPage.getNoResultsMessage(),
            expectedMessage,
            "Search validation message"
        );
    }


    // Validate navigation to product details page

    private void validateProductNavigation(
            SearchResultsPage searchPage,
            String expectedProduct) {

        AssertionUtils.assertConditionTrue(
            searchPage.isProductDisplayed(
                expectedProduct
            ),
            "Expected product not found"
        );

        ProductDetailsPage productPage =
            searchPage.selectProduct(
                expectedProduct
            );

        productPage.waitForProductDetailsPage();

        AssertionUtils.assertConditionTrue(
            productPage.isProductDetailsPageDisplayed(),
            "Product details page is unavailable"
        );

        AssertionUtils.assertTextEquals(
            productPage.getProductName(),
            expectedProduct,
            "Selected product name"
        );
    }
    
    
    
}