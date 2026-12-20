
package com.opencart.workflows;

import java.math.BigDecimal;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import com.opencart.models.ProductData;
import com.opencart.models.OrderSnapshot;

import com.opencart.pages.admin.AdminDashboardPage;
import com.opencart.pages.admin.AdminProductsPage;
import com.opencart.pages.admin.AdminProductFormPage;
import com.opencart.pages.admin.AdminCategoriesPage;
import com.opencart.pages.admin.AdminCategoryFormPage;
import com.opencart.pages.admin.AdminOrdersPage;
import com.opencart.pages.admin.AdminOrderDetailsPage;

import com.opencart.utils.AdminTestUtils;

public class AdminWorkflow {

    private final WebDriver driver;

    private AdminDashboardPage dashboard;

    public AdminWorkflow(WebDriver driver) {

        this.driver = driver;
    }

    public void login() {

        dashboard =
            AdminTestUtils.loginAdmin(driver);
    }

    public String createCategory() {

        String categoryName =
            AdminTestUtils.uniqueName(
                "QA-E2E-Category"
            );

        AdminCategoriesPage categories =
            dashboard.navigateToCategories();

        AdminCategoryFormPage form =
            categories.clickAddNew();

        form.fillCategoryForm(
            categoryName,
            categoryName
        );

        form.saveCategory();

        categories.waitForCategoriesPage();

        Assert.assertTrue(
            categories.getSuccessMessage()
                .contains("Success")
        );

        Assert.assertTrue(
            categories.findCategory(
                categoryName
            )
        );

        return categoryName;
    }

    public ProductData createPurchasableProduct(
            BigDecimal price,
            int quantity) {

        String categoryName =
            createCategory();

        ProductData product =
            AdminTestUtils.createProductData(

                "QA-E2E-Product",

                price,

                quantity
            );

        AdminProductsPage products =
            dashboard.navigateToProducts();

        AdminProductFormPage form =
            products.clickAddNew();

        form.fillProductForm(product);

        form.selectDefaultStore();

        form.assignCategory(categoryName);

        form.saveProduct();

        products.waitForProductsPage();

        Assert.assertTrue(
            products.getSuccessMessage()
                .contains("Success")
        );

        products.filterByProductName(
            product.name()
        );

        Assert.assertTrue(
            products.isProductPresent(
                product.name()
            )
        );

        return product;
    }

    public void updateProductPrice(
            String productName,
            BigDecimal newPrice) {

        AdminProductsPage products =
            dashboard.navigateToProducts();

        products.filterByProductName(
            productName
        );

        AdminProductFormPage form =
            products.editProduct(
                productName
            );

        form.updatePrice(newPrice);

        form.saveProduct();

        products.waitForProductsPage();

        Assert.assertTrue(
            products.getSuccessMessage()
                .contains("Success")
        );

        products.filterByProductName(
            productName
        );

        form = products.editProduct(
            productName
        );

        Assert.assertEquals(

            form.getProductPrice()
                .compareTo(newPrice),

            0,

            "Updated price not persisted"
        );
    }

    public AdminOrderDetailsPage openOrder(
            String orderId) {

        AdminOrdersPage orders =
            dashboard.navigateToOrders();

        orders.filterByOrderId(orderId);

        Assert.assertTrue(
            orders.isOrderPresent(orderId)
        );

        return orders.openOrder(orderId);
    }

    public OrderSnapshot readOrder(
            String orderId) {

        AdminOrderDetailsPage details =
            openOrder(orderId);

        return new OrderSnapshot(

            orderId,

            details.getOrderItems(),

            details.getOrderGrandTotal()
        );
    }

    public void updateOrderStatus(
            String orderId,
            String targetStatus) {

        AdminOrderDetailsPage details =
            openOrder(orderId);

        String comment =
            AdminTestUtils.uniqueName(
                "QA-E2E-Status"
            );

        details.updateOrderStatus(

            targetStatus,

            comment
        );

        driver.navigate().refresh();

        details.waitForOrderDetails();

        details.waitForHistoryEntry(

            targetStatus,

            comment
        );
    }
}
