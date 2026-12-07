
package com.opencart.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.opencart.base.BaseTest;

import com.opencart.pages.HomePage;
import com.opencart.pages.SearchResultsPage;
import com.opencart.pages.ProductDetailsPage;

import com.opencart.utils.AssertionUtils;
import com.opencart.utils.DataProviderUtils;
import com.opencart.utils.PriceUtils;

public class ProductDetailsTest extends BaseTest {

    @Test(
        groups = {
            "smoke",
            "sanity",
            "regression",
            "product"
        },
        dataProvider = "productSmokeData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyCriticalProductDetails(
            Map<String, String> data) {

        executeProductScenario(data);
    }

    @Test(
        groups = {
            "regression",
            "product"
        },
        dataProvider = "productExtendedData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyExtendedProductDetails(
            Map<String, String> data) {

        executeProductScenario(data);
    }

    private void executeProductScenario(
            Map<String, String> data) {

        String testCaseId =
            data.get("TestCaseID");

        String searchKeyword =
            data.get("SearchKeyword");

        String expectedProduct =
            data.get("ProductName");

        String expectedResult =
            data.get("ExpectedResult");

        System.out.println(
            "Executing test case: " + testCaseId
        );

        HomePage homePage =
            new HomePage(getDriver());

        SearchResultsPage searchPage =
            homePage.searchProduct(searchKeyword);

        searchPage.waitForSearchPage();

        AssertionUtils.assertConditionTrue(
            searchPage.isProductDisplayed(
                expectedProduct
            ),
            "Product prerequisite unavailable: "
            + expectedProduct
        );

        String searchPrice = "";

        if ("PRICE_CONSISTENCY".equals(
                expectedResult)) {

            searchPrice =
                searchPage.getProductPrice(
                    expectedProduct
                );
        }

        ProductDetailsPage productPage =
            searchPage.selectProduct(
                expectedProduct
            );

        productPage.waitForProductDetailsPage();

        AssertionUtils.assertConditionTrue(
            productPage
                .isProductDetailsPageDisplayed(),
            "Product details page is unavailable"
        );

        AssertionUtils.assertTextEquals(
            productPage.getProductName(),
            expectedProduct,
            "Product name"
        );

        switch (expectedResult) {

            case "PRODUCT_INFORMATION":

                validateProductInformation(
                    productPage,
                    data
                );

                break;

            case "PRICE_CONSISTENCY":

                validatePriceConsistency(
                    searchPrice,
                    productPage.getProductPrice()
                );

                break;

            case "AVAILABILITY":

                validateAvailability(
                    productPage,
                    data.get("ExpectedAvailability")
                );

                break;

            case "DESCRIPTION":

                AssertionUtils.assertNotBlank(
                    productPage
                        .getProductDescription(),
                    "Product description"
                );

                break;

            case "IMAGE":

                AssertionUtils.assertConditionTrue(
                    productPage.isProductImageLoaded(),
                    "Product image failed to load"
                );

                break;

            case "DEFAULT_QUANTITY":

                AssertionUtils.assertTextEquals(
                    productPage.getQuantity(),
                    data.get("Quantity"),
                    "Default quantity"
                );

                break;

            case "UPDATE_QUANTITY":

                validateQuantityUpdate(
                    productPage,
                    data.get("Quantity")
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

    private void validateProductInformation(
            ProductDetailsPage productPage,
            Map<String, String> data) {

        String expectedPrice =
            data.get("ExpectedPrice");

        String expectedAvailability =
            data.get("ExpectedAvailability");

        AssertionUtils.assertNotBlank(
            expectedPrice,
            "Expected catalogue price"
        );

        AssertionUtils.assertNotBlank(
            expectedAvailability,
            "Expected availability"
        );

        String actualPrice =
            productPage.getProductPrice();

        String actualAvailability =
            productPage.getProductAvailability();

        SoftAssert softAssert =
            AssertionUtils.createSoftAssert();

        softAssert.assertEquals(
            productPage.getProductName(),
            data.get("ProductName"),
            "Product name mismatch"
        );

        softAssert.assertTrue(
            PriceUtils.arePricesEqual(
                actualPrice,
                expectedPrice
            ),
            "Product price mismatch. Expected: "
            + expectedPrice
            + ", Actual: "
            + actualPrice
        );

        softAssert.assertEquals(
            actualAvailability,
            expectedAvailability,
            "Product availability mismatch"
        );

        softAssert.assertTrue(
            productPage.isAddToCartButtonDisplayed(),
            "Add to Cart button is unavailable"
        );

        softAssert.assertAll();
    }

    private void validatePriceConsistency(
            String searchPrice,
            String detailsPrice) {

        AssertionUtils.assertConditionTrue(
            PriceUtils.arePricesEqual(
                searchPrice,
                detailsPrice
            ),
            "Price mismatch. Search price: "
            + searchPrice
            + ", Details price: "
            + detailsPrice
        );

        System.out.println(
            "Search price: " + searchPrice
        );

        System.out.println(
            "Details price: " + detailsPrice
        );
    }

    private void validateAvailability(
            ProductDetailsPage productPage,
            String expectedAvailability) {

        AssertionUtils.assertNotBlank(
            expectedAvailability,
            "Expected availability"
        );

        AssertionUtils.assertTextEquals(
            productPage.getProductAvailability(),
            expectedAvailability,
            "Product availability"
        );
    }

    private void validateQuantityUpdate(
            ProductDetailsPage productPage,
            String quantity) {

        int numericQuantity =
            Integer.parseInt(quantity);

        AssertionUtils.assertConditionTrue(
            numericQuantity > 0,
            "Test quantity must be positive"
        );

        productPage.enterQuantity(quantity);

        AssertionUtils.assertTextEquals(
            productPage.getQuantity(),
            quantity,
            "Updated quantity"
        );
    }
}
