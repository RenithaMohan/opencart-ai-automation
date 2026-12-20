
package com.opencart.tests.admin;

import java.math.BigDecimal;
import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.opencart.base.BaseTest;
import com.opencart.models.ProductData;

import com.opencart.pages.HomePage;
import com.opencart.pages.SearchResultsPage;

import com.opencart.pages.admin.AdminDashboardPage;
import com.opencart.pages.admin.AdminProductsPage;
import com.opencart.pages.admin.AdminProductFormPage;

import com.opencart.utils.AdminTestUtils;
import com.opencart.utils.ConfigReader;
import com.opencart.utils.DataProviderUtils;

public class AdminProductTest extends BaseTest {

    @Test(
        groups = {
            "regression",
            "admin",
            "admin-products"
        },
        dataProvider = "adminProductData",
        dataProviderClass = DataProviderUtils.class
    )
    public void verifyProductManagement(
            Map<String, String> data) {

        System.out.println(
            "Executing: "
            + data.get("TestCaseID")
        );

        AdminDashboardPage dashboard =
            AdminTestUtils.loginAdmin(getDriver());

        String scenario =
                data.get("ExpectedResult");

        BigDecimal expectedPrice =
                new BigDecimal(data.get("Price"));

        int expectedQuantity =
                Integer.parseInt(
                    data.get("Quantity")
                );

        ProductData product =
            AdminTestUtils.createProductData(
                data.get("ProductPrefix"),
                new BigDecimal("100.00"),
                25
            );

        if ("INVALID_NAME".equals(scenario)) {

            verifyInvalidProductName(
                dashboard,
                product
            );

            return;
        }

        if ("CREATE".equals(scenario)
                || "SEARCH".equals(scenario)) {

            product = AdminTestUtils
                .createProductData(
                    data.get("ProductPrefix"),
                    expectedPrice,
                    expectedQuantity
                );
        }

        AdminProductsPage productsPage =
            AdminTestUtils.createProduct(
                dashboard,
                product
            );

        switch (scenario) {

            case "CREATE":

                Assert.assertTrue(
                    productsPage.isProductPresent(
                        product.name()
                    )
                );

                break;

            case "SEARCH":

                productsPage.filterByProductName(
                    product.name()
                );

                Assert.assertTrue(
                    productsPage.isProductPresent(
                        product.name()
                    )
                );

                break;

            case "UPDATE_PRICE":

                verifyPriceUpdate(
                    productsPage,
                    product.name(),
                    expectedPrice
                );

                break;

            case "UPDATE_QUANTITY":

                verifyQuantityUpdate(
                    productsPage,
                    product.name(),
                    expectedQuantity
                );

                break;

            case "DISABLE":

                verifyDisabledProduct(
                    dashboard,
                    product.name()
                );

                break;

            default:

                Assert.fail(
                    "Unsupported scenario: "
                    + scenario
                );
        }
    }

    private void verifyPriceUpdate(
            AdminProductsPage productsPage,
            String productName,
            BigDecimal expectedPrice) {

        AdminProductFormPage form =
                productsPage.editProduct(
                    productName
                );

        form.updatePrice(expectedPrice);

        form.saveProduct();

        productsPage.waitForProductsPage();

        Assert.assertTrue(
            productsPage.getSuccessMessage()
                .contains("Success")
        );

        productsPage.filterByProductName(
            productName
        );

        form = productsPage.editProduct(
            productName
        );

        Assert.assertEquals(
            form.getProductPrice()
                .compareTo(expectedPrice),
            0,
            "Product price was not persisted"
        );
    }

    private void verifyQuantityUpdate(
            AdminProductsPage productsPage,
            String productName,
            int expectedQuantity) {

        AdminProductFormPage form =
                productsPage.editProduct(
                    productName
                );

        form.updateQuantity(expectedQuantity);

        form.saveProduct();

        productsPage.waitForProductsPage();

        Assert.assertTrue(
            productsPage.getSuccessMessage()
                .contains("Success")
        );

        productsPage.filterByProductName(
            productName
        );

        form = productsPage.editProduct(
            productName
        );

        Assert.assertEquals(
            form.getProductQuantity(),
            expectedQuantity,
            "Product quantity was not persisted"
        );
    }

    private void verifyDisabledProduct(
            AdminDashboardPage dashboard,
            String productName) {

        SearchResultsPage searchPage =
                searchStorefront(productName);

        Assert.assertTrue(
            searchPage.isProductDisplayed(
                productName
            ),
            "Enabled product not visible initially"
        );

        dashboard =
            AdminTestUtils.loginAdmin(getDriver());

        AdminProductsPage productsPage =
                dashboard.navigateToProducts();

        productsPage.filterByProductName(
            productName
        );

        AdminProductFormPage form =
                productsPage.editProduct(
                    productName
                );

        form.setProductEnabled(false);

        form.saveProduct();

        productsPage.waitForProductsPage();

        productsPage.filterByProductName(
            productName
        );

        Assert.assertEquals(
            productsPage.getProductStatus(
                productName
            ),
            "Disabled"
        );

        searchPage = searchStorefront(productName);

        Assert.assertFalse(
            searchPage.isProductDisplayed(
                productName
            ),
            "Disabled product visible in storefront"
        );
    }

    private SearchResultsPage searchStorefront(
            String productName) {

        getDriver().get(
            ConfigReader.getProperty("baseUrl")
        );

        HomePage homePage =
                new HomePage(getDriver());

        SearchResultsPage searchPage =
                homePage.searchProduct(
                    productName
                );

        searchPage.waitForSearchPage();

        return searchPage;
    }

    private void verifyInvalidProductName(
            AdminDashboardPage dashboard,
            ProductData product) {

        AdminProductsPage productsPage =
                dashboard.navigateToProducts();

        AdminProductFormPage form =
                productsPage.clickAddNew();

        form.fillProductForm(product);

        form.enterGeneralInformation(
            "",
            product.metaTitle()
        );

        form.saveProduct();

        Assert.assertFalse(
            form.getProductNameError().isBlank(),
            "Product name validation missing"
        );
    }
}
